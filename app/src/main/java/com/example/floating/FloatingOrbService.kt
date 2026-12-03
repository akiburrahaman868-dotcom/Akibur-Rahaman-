package com.example.floating

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.data.remote.GeminiRestClient
import com.example.data.remote.GeminiResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs

class FloatingOrbService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var windowManager: WindowManager
    private var rootContainer: FrameLayout? = null
    private var bubbleView: View? = null
    private var panelView: LinearLayout? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var tts: TextToSpeech? = null
    private var isExpanded = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        _isRunning.value = true
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        tts = TextToSpeech(applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }

        createNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        if (Settings.canDrawOverlays(this)) {
            setupFloatingWindow()
        } else {
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun setupFloatingWindow() {
        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(20)
            y = dp(240)
        }
        layoutParams = params

        val container = FrameLayout(this)
        val orb = buildOrbBubble()
        val panel = buildExpandedPanel()
        panel.visibility = View.GONE

        container.addView(orb)
        container.addView(panel)

        bubbleView = orb
        panelView = panel
        rootContainer = container

        windowManager.addView(container, params)
    }

    private fun buildOrbBubble(): FrameLayout {
        val sizePx = dp(60)
        val orbContainer = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(sizePx, sizePx)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#FFFF5467"), Color.parseColor("#FFFF2A42"), Color.parseColor("#FF7A0B1B"))
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), Color.parseColor("#FFFFB3BA"))
            }
            elevation = dp(10).toFloat()
        }

        val label = TextView(this).apply {
            text = "M"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        orbContainer.addView(label, FrameLayout.LayoutParams(sizePx, sizePx))

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        orbContainer.setOnTouchListener { _, event ->
            val p = layoutParams ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = p.x
                    initialY = p.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) moved = true
                    p.x = initialX + dx
                    p.y = initialY + dy
                    windowManager.updateViewLayout(rootContainer, p)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        toggleExpandedPanel(true)
                    }
                    true
                }
                else -> false
            }
        }
        return orbContainer
    }

    private fun buildExpandedPanel(): LinearLayout {
        val widthPx = dp(290)
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(widthPx, LinearLayout.LayoutParams.WRAP_CONTENT)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F0111119"))
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), Color.parseColor("#FFFF2A42"))
            }
            elevation = dp(14).toFloat()
        }

        // Top Bar
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "MYRA FLOATING CORE"
            setTextColor(Color.parseColor("#FFFF2A42"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val minBtn = makeChipButton("Minimize", "#222230") {
            toggleExpandedPanel(false)
        }
        val closeBtn = makeChipButton("Stop", "#44151D") {
            stopSelf()
        }
        header.addView(title)
        header.addView(minBtn)
        header.addView(space(6))
        header.addView(closeBtn)
        panel.addView(header)
        panel.addView(spaceV(10))

        // Response output box
        val answerText = TextView(this).apply {
            text = "Floating MYRA active over all apps. Type a quick query or launch a Neural Studio tool below."
            setTextColor(Color.parseColor("#FFE4E4EC"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        }
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(96)
            )
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FF0A0A10"))
                cornerRadius = dp(12).toFloat()
                setStroke(1, Color.parseColor("#FF262635"))
            }
            setPadding(dp(10), dp(8), dp(10), dp(8))
            addView(answerText)
        }
        panel.addView(scroll)
        panel.addView(spaceV(10))

        // Input Row
        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val input = EditText(this).apply {
            hint = "Ask MYRA..."
            setHintTextColor(Color.parseColor("#FF6A6A7A"))
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            inputType = InputType.TYPE_CLASS_TEXT
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FF181822"))
                cornerRadius = dp(12).toFloat()
                setStroke(1, Color.parseColor("#FF2E2E3E"))
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val sendBtn = makeChipButton("Ask", "#FFFF2A42") {
            val q = input.text?.toString()?.trim().orEmpty()
            if (q.isNotEmpty()) {
                input.setText("")
                answerText.text = "Synthesizing with Gemini..."
                serviceScope.launch {
                    val res = GeminiRestClient.generateChatReply(
                        history = emptyList(),
                        userPrompt = q,
                        modelDisplayName = "Gemini 2.5 Flash",
                        systemPersona = "You are MYRA AI floating overlay assistant. Be crisp and concise.",
                        useSearchGrounding = false
                    )
                    withContext(Dispatchers.Main) {
                        val reply = when (res) {
                            is GeminiResult.Success -> res.data
                            is GeminiResult.MissingApiKey -> "Add GEMINI_API_KEY in AI Studio Secrets to unlock cloud Gemini answers."
                            is GeminiResult.Error -> "Error: ${res.message}"
                        }
                        answerText.text = reply
                        tts?.speak(reply.take(400), TextToSpeech.QUEUE_FLUSH, null, "floating_reply")
                    }
                }
            }
        }
        inputRow.addView(input)
        inputRow.addView(space(6))
        inputRow.addView(sendBtn)
        panel.addView(inputRow)
        panel.addView(spaceV(10))

        // Quick Launch Row
        val actionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val openAppBtn = makeChipButton("Open MYRA", "#1D1D2B") {
            toggleExpandedPanel(false)
            val launch = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(launch)
        }
        val openGameBtn = makeChipButton("Game", "#1D1D2B") {
            toggleExpandedPanel(false)
            val launch = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra(EXTRA_TARGET_SCREEN, "CYBER_GAME")
            }
            startActivity(launch)
        }
        val open3dBtn = makeChipButton("3D Holo", "#1D1D2B") {
            toggleExpandedPanel(false)
            val launch = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra(EXTRA_TARGET_SCREEN, "HOLOGRAM_3D")
            }
            startActivity(launch)
        }
        actionsRow.addView(openAppBtn)
        actionsRow.addView(space(6))
        actionsRow.addView(openGameBtn)
        actionsRow.addView(space(6))
        actionsRow.addView(open3dBtn)
        panel.addView(actionsRow)

        return panel
    }

    private fun toggleExpandedPanel(expand: Boolean) {
        isExpanded = expand
        val p = layoutParams ?: return
        if (expand) {
            bubbleView?.visibility = View.GONE
            panelView?.visibility = View.VISIBLE
            p.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        } else {
            panelView?.visibility = View.GONE
            bubbleView?.visibility = View.VISIBLE
            p.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
        rootContainer?.let { windowManager.updateViewLayout(it, p) }
    }

    private fun makeChipButton(label: String, bgHex: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setPadding(dp(10), dp(4), dp(10), dp(4))
            minHeight = dp(34)
            minimumHeight = dp(34)
            minWidth = 0
            minimumWidth = 0
            background = GradientDrawable().apply {
                setColor(Color.parseColor(bgHex))
                cornerRadius = dp(10).toFloat()
            }
            setOnClickListener { onClick() }
        }
    }

    private fun space(wDp: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(wDp), 1)
    }

    private fun spaceV(hDp: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(hDp))
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "MYRA Floating Assistant",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps the floating MYRA Orb overlay active across apps"
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = Intent(this, FloatingOrbService::class.java).apply { action = ACTION_STOP }
        val stopPending = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("MYRA Floating Orb Active")
            .setContentText("Tap bubble on screen to ask Gemini or launch tools")
            .setContentIntent(openPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPending)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        _isRunning.value = false
        tts?.stop()
        tts?.shutdown()
        rootContainer?.let {
            runCatching { windowManager.removeView(it) }
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "myra_floating_orb_channel"
        private const val NOTIFICATION_ID = 4201
        const val ACTION_STOP = "com.example.floating.ACTION_STOP"
        const val EXTRA_TARGET_SCREEN = "extra_target_screen"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, FloatingOrbService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FloatingOrbService::class.java))
        }
    }
}
