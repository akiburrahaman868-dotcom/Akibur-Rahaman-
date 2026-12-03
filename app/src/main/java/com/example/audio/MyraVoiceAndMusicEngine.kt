package com.example.audio

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

class MyraVoiceAndMusicEngine(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isRecordingAudio = MutableStateFlow(false)
    val isRecordingAudio: StateFlow<Boolean> = _isRecordingAudio.asStateFlow()

    private val _isPlayingMusic = MutableStateFlow(false)
    val isPlayingMusic: StateFlow<Boolean> = _isPlayingMusic.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private var recordJob: Job? = null
    private val recordedPcmStream = ByteArrayOutputStream()
    private val sampleRate = 16000

    private var musicJob: Job? = null
    private var speechRecognizer: SpeechRecognizer? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setSpeechRate(1.02f)
                ttsReady = true
            }
        }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
            }
        })
    }

    fun speak(text: String) {
        if (!ttsReady || text.isBlank()) return
        val cleanText = text.replace("**", "").replace("#", "").take(1200)
        _isSpeaking.value = true
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "myra_utt_${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun hasRecordPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun startSpeechToText(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!hasRecordPermission()) {
            onError("Microphone permission required.")
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Speech recognition service unavailable on this device.")
            return
        }

        scope.launch(Dispatchers.Main) {
            runCatching {
                speechRecognizer?.destroy()
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {}
                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {
                            _audioLevel.value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                        }
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {
                            _audioLevel.value = 0f
                        }
                        override fun onError(error: Int) {
                            _audioLevel.value = 0f
                            onError("Speech error code: $error")
                        }
                        override fun onResults(results: Bundle?) {
                            _audioLevel.value = 0f
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val best = matches?.firstOrNull().orEmpty()
                            if (best.isNotBlank()) onFinal(best)
                        }
                        override fun onPartialResults(partialResults: Bundle?) {
                            val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                            if (!partial.isNullOrBlank()) onPartial(partial)
                        }
                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                }
                speechRecognizer?.startListening(intent)
            }.onFailure {
                onError(it.localizedMessage ?: "Failed to start speech recognizer.")
            }
        }
    }

    fun stopSpeechToText() {
        scope.launch(Dispatchers.Main) {
            runCatching { speechRecognizer?.stopListening() }
            _audioLevel.value = 0f
        }
    }

    @SuppressLint("MissingPermission")
    fun startWavRecording(): Boolean {
        if (!hasRecordPermission() || _isRecordingAudio.value) return false

        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val recorder = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf
            )
        }.getOrNull() ?: return false

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return false
        }

        recordedPcmStream.reset()
        _isRecordingAudio.value = true

        recordJob = scope.launch(Dispatchers.IO) {
            val buffer = ByteArray(minBuf)
            runCatching {
                recorder.startRecording()
                while (isActive && _isRecordingAudio.value) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        synchronized(recordedPcmStream) {
                            recordedPcmStream.write(buffer, 0, read)
                        }
                        // Compute RMS for UI spectrum
                        var sum = 0.0
                        var samples = 0
                        var i = 0
                        while (i + 1 < read) {
                            val s = ((buffer[i + 1].toInt() shl 8) or (buffer[i].toInt() and 0xFF)).toShort()
                            sum += s * s
                            samples++
                            i += 2
                        }
                        val rms = if (samples > 0) sqrt(sum / samples) / 12000.0 else 0.0
                        _audioLevel.value = rms.toFloat().coerceIn(0f, 1f)
                    }
                }
            }.also {
                runCatching { recorder.stop() }
                runCatching { recorder.release() }
                _audioLevel.value = 0f
            }
        }
        return true
    }

    fun stopWavRecordingAndGetBytes(): ByteArray {
        _isRecordingAudio.value = false
        recordJob?.cancel()
        recordJob = null
        val pcmBytes = synchronized(recordedPcmStream) {
            recordedPcmStream.toByteArray()
        }
        return wrapPcmAsWav(pcmBytes, sampleRate, 1, 16)
    }

    fun playSynthPattern(notesHz: List<Double>, bpm: Int) {
        stopSynthMusic()
        if (notesHz.isEmpty()) return

        _isPlayingMusic.value = true
        musicJob = scope.launch(Dispatchers.IO) {
            val rate = 22050
            val beatSec = (60.0 / bpm.coerceIn(60, 180)) * 0.5
            val minBuf = AudioTrack.getMinBufferSize(
                rate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(rate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull()

            if (track == null) {
                _isPlayingMusic.value = false
                return@launch
            }

            runCatching {
                track.play()
                var step = 0
                while (isActive && _isPlayingMusic.value) {
                    val freq = notesHz[step % notesHz.size]
                    val bassFreq = freq * 0.5
                    val samplesCount = (rate * beatSec).toInt().coerceAtLeast(1024)
                    val pcm = ShortArray(samplesCount)
                    for (i in 0 until samplesCount) {
                        val t = i.toDouble() / rate
                        val env = when {
                            i < samplesCount * 0.08 -> i / (samplesCount * 0.08)
                            i > samplesCount * 0.72 -> (samplesCount - i) / (samplesCount * 0.28)
                            else -> 1.0
                        }.coerceIn(0.0, 1.0)
                        val lead = sin(2.0 * PI * freq * t) + 0.35 * sin(4.0 * PI * freq * t)
                        val sub = 0.45 * sin(2.0 * PI * bassFreq * t)
                        val mixed = ((lead + sub) * 0.28 * env).coerceIn(-0.95, 0.95)
                        pcm[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
                        if (i % 512 == 0) {
                            _audioLevel.value = abs(mixed).toFloat().coerceIn(0.1f, 1f)
                        }
                    }
                    track.write(pcm, 0, pcm.size)
                    step++
                    if (step >= notesHz.size * 4) {
                        _isPlayingMusic.value = false
                    }
                }
            }.also {
                runCatching { track.stop() }
                runCatching { track.release() }
                _isPlayingMusic.value = false
                _audioLevel.value = 0f
            }
        }
    }

    fun stopSynthMusic() {
        _isPlayingMusic.value = false
        musicJob?.cancel()
        musicJob = null
        _audioLevel.value = 0f
    }

    fun release() {
        stopSpeaking()
        tts?.shutdown()
        tts = null
        stopSynthMusic()
        recordJob?.cancel()
        scope.launch(Dispatchers.Main) {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    private fun wrapPcmAsWav(
        pcmData: ByteArray,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ): ByteArray {
        val totalDataLen = pcmData.size + 36
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(totalDataLen)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1.toShort()) // PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort((channels * bitsPerSample / 8).toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray())
            putInt(pcmData.size)
        }.array()
        return header + pcmData
    }
}
