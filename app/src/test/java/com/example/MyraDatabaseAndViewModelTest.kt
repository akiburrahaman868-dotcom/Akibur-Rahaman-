package com.example

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MyraDatabase
import com.example.data.repository.MyraRepository
import com.example.model.ChatMessage
import com.example.model.MessageSender
import com.example.viewmodel.MyraViewModel
import com.example.viewmodel.SubScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MyraDatabaseAndViewModelTest {

    @Test
    fun `room repository persists chat messages and game scores`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, MyraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = MyraRepository(db)

        repo.saveChatMessage(
            ChatMessage(
                id = "t1",
                sender = MessageSender.USER,
                text = "Test neural query",
                modelUsed = "Gemini 2.5 Flash"
            )
        )
        repo.recordGameScore(score = 450, wave = 3, shards = 12, durationSec = 42)
        repo.savePlace(
            name = "Neural Cafe",
            category = "Cafe",
            address = "Sector 7",
            latitude = 23.81,
            longitude = 90.41
        )

        val msgs = repo.chatMessages.first()
        val scores = repo.topScores.first()
        val places = repo.savedPlaces.first()

        assertEquals(1, msgs.size)
        assertEquals("Test neural query", msgs[0].text)
        assertEquals(450, scores[0].score)
        assertEquals("Neural Cafe", places[0].name)
        db.close()
    }

    @Test
    fun `viewmodel navigates to floating hub and studio subscreens`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MyraViewModel(app)

        vm.navigateToSubScreen(SubScreen.FLOATING_HUB)
        assertEquals(SubScreen.FLOATING_HUB, vm.uiState.value.currentSubScreen)

        vm.updateAuraSettings { it.copy(inAppFloatingOrb = false) }
        assertTrue(!vm.uiState.value.auraSettings.inAppFloatingOrb)

        vm.navigateToSubScreen(SubScreen.HOLOGRAM_3D)
        assertEquals(SubScreen.HOLOGRAM_3D, vm.uiState.value.currentSubScreen)

        vm.popSubScreen()
        assertEquals(SubScreen.NONE, vm.uiState.value.currentSubScreen)
    }
}
