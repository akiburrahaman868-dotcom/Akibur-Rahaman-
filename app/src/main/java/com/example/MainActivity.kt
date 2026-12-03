package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.floating.FloatingOrbService
import com.example.model.MessageSender
import com.example.ui.components.AuraBorderOverlay
import com.example.ui.components.InAppFloatingOrb
import com.example.ui.components.MyraBottomBar
import com.example.ui.components.NavDestination
import com.example.ui.screens.ApkDownloadScreen
import com.example.ui.screens.AuraControlScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ConnectorsScreen
import com.example.ui.screens.CreativeStudioScreen
import com.example.ui.screens.CyberOrbGameScreen
import com.example.ui.screens.DeepResearchScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FloatingHubScreen
import com.example.ui.screens.Hologram3DScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImageStudioScreen
import com.example.ui.screens.JarvisModeScreen
import com.example.ui.screens.MapsExplorerScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OrbCustomizationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SqlVaultScreen
import com.example.ui.screens.VisualLensScreen
import com.example.ui.screens.VoiceStudioScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ObsidianBackground
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MyraUiState
import com.example.viewmodel.MyraViewModel
import com.example.viewmodel.SubScreen

class MainActivity : ComponentActivity() {

    private val viewModel: MyraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleTargetIntent(intent)

        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                if (uiState.currentSubScreen != SubScreen.NONE) {
                    BackHandler {
                        viewModel.popSubScreen()
                    }
                } else if (uiState.currentAppScreen != AppScreen.MAIN) {
                    BackHandler {
                        viewModel.navigateToAppScreen(AppScreen.MAIN)
                    }
                } else if (uiState.currentMainTab != NavDestination.HOME) {
                    BackHandler {
                        viewModel.navigateToMainTab(NavDestination.HOME)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBackground)
                ) {
                    when (uiState.currentAppScreen) {
                        AppScreen.SPLASH -> {
                            SplashScreen(
                                onTimeout = { viewModel.navigateToAppScreen(AppScreen.ONBOARDING) }
                            )
                        }

                        AppScreen.ONBOARDING -> {
                            OnboardingScreen(
                                onFinish = { viewModel.navigateToAppScreen(AppScreen.AUTH) }
                            )
                        }

                        AppScreen.AUTH -> {
                            AuthScreen(
                                viewModel = viewModel,
                                uiState = uiState,
                                onSuccess = { viewModel.navigateToAppScreen(AppScreen.MAIN) }
                            )
                        }

                        AppScreen.MAIN -> {
                            MainContentHost(
                                viewModel = viewModel,
                                uiState = uiState
                            )
                        }
                    }

                    // Dynamic In-App Draggable Floating MYRA Orb
                    if (
                        uiState.currentAppScreen == AppScreen.MAIN &&
                        uiState.auraSettings.inAppFloatingOrb &&
                        uiState.currentSubScreen != SubScreen.CYBER_GAME
                    ) {
                        val latestMyra = uiState.chatMessages.lastOrNull { it.sender == MessageSender.MYRA }?.text
                            ?: uiState.activeThought
                        InAppFloatingOrb(
                            accentColor = uiState.auraSettings.auraSignature.color,
                            orbSizeDp = uiState.auraSettings.floatingOrbSizeDp,
                            isListening = uiState.isListening,
                            latestReply = latestMyra,
                            onQuickAsk = { q -> viewModel.sendUserMessage(q) },
                            onToggleVoice = { viewModel.toggleVoiceListening() },
                            onNavigateSubScreen = { sub -> viewModel.navigateToSubScreen(sub) },
                            onOpenChat = { viewModel.navigateToMainTab(NavDestination.CHAT) }
                        )
                    }

                    // Dynamic Screen-Border Aura Mode
                    if (uiState.auraSettings.auraBorderMode) {
                        AuraBorderOverlay(signature = uiState.auraSettings.auraSignature)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleTargetIntent(intent)
    }

    private fun handleTargetIntent(intent: Intent?) {
        when (intent?.getStringExtra(FloatingOrbService.EXTRA_TARGET_SCREEN)) {
            "CYBER_GAME" -> {
                viewModel.navigateToAppScreen(AppScreen.MAIN)
                viewModel.navigateToSubScreen(SubScreen.CYBER_GAME)
            }
            "HOLOGRAM_3D" -> {
                viewModel.navigateToAppScreen(AppScreen.MAIN)
                viewModel.navigateToSubScreen(SubScreen.HOLOGRAM_3D)
            }
        }
    }
}

@Composable
fun MainContentHost(
    viewModel: MyraViewModel,
    uiState: MyraUiState
) {
    if (uiState.currentSubScreen != SubScreen.NONE) {
        when (uiState.currentSubScreen) {
            SubScreen.CONNECTORS -> ConnectorsScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.AURA_CONTROL -> AuraControlScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() },
                onNavigateOrbCustomization = { viewModel.navigateToSubScreen(SubScreen.ORB_CUSTOMIZATION) }
            )

            SubScreen.ORB_CUSTOMIZATION -> OrbCustomizationScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.VISUAL_LENS -> VisualLensScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.DEEP_RESEARCH -> DeepResearchScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.JARVIS_MODE -> JarvisModeScreen(
                viewModel = viewModel,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.APK_DOWNLOAD -> ApkDownloadScreen(
                viewModel = viewModel,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.FLOATING_HUB -> FloatingHubScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.IMAGE_STUDIO -> ImageStudioScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.VOICE_STUDIO -> VoiceStudioScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.CREATIVE_STUDIO -> CreativeStudioScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.MAPS_EXPLORER -> MapsExplorerScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.HOLOGRAM_3D -> Hologram3DScreen(
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.CYBER_GAME -> CyberOrbGameScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.SQL_VAULT -> SqlVaultScreen(
                viewModel = viewModel,
                uiState = uiState,
                onBack = { viewModel.popSubScreen() }
            )

            SubScreen.NONE -> {}
        }
    } else {
        Scaffold(
            bottomBar = {
                MyraBottomBar(
                    currentDestination = uiState.currentMainTab,
                    onNavigate = { tab -> viewModel.navigateToMainTab(tab) },
                    onCenterOrbClick = {
                        viewModel.navigateToSubScreen(SubScreen.VOICE_STUDIO)
                    }
                )
            },
            containerColor = ObsidianBackground
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = uiState.currentMainTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tab_transition"
                ) { targetTab ->
                    when (targetTab) {
                        NavDestination.HOME -> HomeScreen(
                            viewModel = viewModel,
                            uiState = uiState,
                            onNavigateTab = { tab -> viewModel.navigateToMainTab(tab) }
                        )

                        NavDestination.CHAT -> ChatScreen(
                            viewModel = viewModel,
                            uiState = uiState
                        )

                        NavDestination.DISCOVER -> DiscoverScreen(
                            viewModel = viewModel,
                            onNavigateTab = { tab -> viewModel.navigateToMainTab(tab) }
                        )

                        NavDestination.SETTINGS -> SettingsScreen(
                            viewModel = viewModel,
                            uiState = uiState,
                            onNavigateSubScreen = { sub -> viewModel.navigateToSubScreen(sub) }
                        )
                    }
                }
            }
        }
    }
}
