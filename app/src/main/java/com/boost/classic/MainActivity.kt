package com.boost.classic

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.boost.classic.core.engine.GamePhase
import com.boost.classic.notifications.BoostNotificationScheduler
import com.boost.classic.ui.screens.*
import com.boost.classic.ui.theme.BoostTheme
import com.boost.classic.viewmodel.LocalGameViewModel
import com.boost.classic.viewmodel.OnlineGameViewModel

class MainActivity : ComponentActivity() {

    private val localGameViewModel: LocalGameViewModel by viewModels()
    private val onlineGameViewModel: OnlineGameViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            BoostNotificationScheduler.scheduleDailyNotifications(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        BoostNotificationScheduler.createNotificationChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                BoostNotificationScheduler.scheduleDailyNotifications(this)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            BoostNotificationScheduler.scheduleDailyNotifications(this)
        }

        setContent {
            BoostTheme {
                MainAppNavHost(
                    localViewModel = localGameViewModel,
                    onlineViewModel = onlineGameViewModel
                )
            }
        }
    }
}

enum class ScreenRoute {
    SPLASH,
    MENU,
    LOCAL_SETUP,
    LOCAL_GAMEPLAY,
    ONLINE_LOBBY,
    ONLINE_GAMEPLAY,
    HOW_TO_PLAY,
    SETTINGS
}

@Composable
fun MainAppNavHost(
    localViewModel: LocalGameViewModel,
    onlineViewModel: OnlineGameViewModel
) {
    var currentRoute by remember { mutableStateOf(ScreenRoute.SPLASH) }
    val isTamil by localViewModel.isTamil.collectAsState()
    val localGameState by localViewModel.gameState.collectAsState()
    val onlinePublicState by onlineViewModel.publicRoomState.collectAsState()

    // Dynamically adjust status bar & navigation bar icon colors for every screen
    val view = LocalView.current
    val isFullDarkScreen = currentRoute == ScreenRoute.SPLASH ||
        (currentRoute == ScreenRoute.LOCAL_GAMEPLAY && localGameState?.phase == GamePhase.HANDOFF_PRIVACY)
    val isDarkHeaderScreen = isFullDarkScreen ||
        currentRoute == ScreenRoute.MENU ||
        currentRoute == ScreenRoute.HOW_TO_PLAY ||
        currentRoute == ScreenRoute.SETTINGS

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDarkHeaderScreen
            controller.isAppearanceLightNavigationBars = !isFullDarkScreen
        }
    }

    // Handle mobile Back button: go 1 step back instead of closing the app
    BackHandler(enabled = currentRoute != ScreenRoute.MENU && currentRoute != ScreenRoute.SPLASH) {
        when (currentRoute) {
            ScreenRoute.LOCAL_SETUP -> {
                currentRoute = ScreenRoute.MENU
            }
            ScreenRoute.LOCAL_GAMEPLAY -> {
                localViewModel.returnToMenu()
                currentRoute = ScreenRoute.LOCAL_SETUP
            }
            ScreenRoute.ONLINE_LOBBY -> {
                if (onlineViewModel.roomCode.value != null) {
                    onlineViewModel.leaveRoom()
                } else {
                    currentRoute = ScreenRoute.MENU
                }
            }
            ScreenRoute.ONLINE_GAMEPLAY -> {
                onlineViewModel.leaveRoom()
                currentRoute = ScreenRoute.ONLINE_LOBBY
            }
            ScreenRoute.HOW_TO_PLAY -> {
                currentRoute = ScreenRoute.SETTINGS
            }
            ScreenRoute.SETTINGS -> {
                currentRoute = ScreenRoute.MENU
            }
            ScreenRoute.SPLASH,
            ScreenRoute.MENU -> Unit
        }
    }

    // Automatically transition to Online Gameplay when match starts
    LaunchedEffect(onlinePublicState?.status) {
        val status = onlinePublicState?.status
        if (status == "PLAYING" || status == "BOOST_DECLARED" || status == "STACKING" || status == "COMPLETED") {
            if (currentRoute == ScreenRoute.ONLINE_LOBBY) {
                currentRoute = ScreenRoute.ONLINE_GAMEPLAY
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (currentRoute) {
            ScreenRoute.SPLASH -> {
                SplashScreen(
                    isTamil = isTamil,
                    onFinish = { currentRoute = ScreenRoute.MENU }
                )
            }

            ScreenRoute.MENU -> {
                MainMenuScreen(
                    isTamil = isTamil,
                    onPlayLocal = { currentRoute = ScreenRoute.LOCAL_SETUP },
                    onPlayOnline = { currentRoute = ScreenRoute.ONLINE_LOBBY },
                    onSettings = { currentRoute = ScreenRoute.SETTINGS },
                    onToggleLanguage = { localViewModel.toggleLanguage() }
                )
            }

            ScreenRoute.LOCAL_SETUP -> {
                LocalSetupScreen(
                    viewModel = localViewModel,
                    onStartGame = {
                        if (localViewModel.gameState.value != null) {
                            currentRoute = ScreenRoute.LOCAL_GAMEPLAY
                        }
                    },
                    onBack = { currentRoute = ScreenRoute.MENU }
                )
            }

            ScreenRoute.LOCAL_GAMEPLAY -> {
                val state = localGameState
                if (state == null) {
                    currentRoute = ScreenRoute.LOCAL_SETUP
                } else {
                    when (state.phase) {
                        GamePhase.HANDOFF_PRIVACY -> {
                            PrivacyHandoffView(
                                state = state,
                                isTamil = isTamil,
                                onReveal = { localViewModel.confirmHandoff() }
                            )
                        }

                        GamePhase.BOOST_DECLARED, GamePhase.STACKING -> {
                            BoostAnnouncementAndStackingScreen(
                                viewModel = localViewModel,
                                state = state,
                                onViewResults = { /* transitions to FINISHED when all stacked */ }
                            )
                        }

                        GamePhase.FINISHED -> {
                            val tournamentState by localViewModel.tournamentState.collectAsState()
                            ResultsScreen(
                                state = state,
                                tournamentState = tournamentState,
                                isTamil = isTamil,
                                onNextMatch = {
                                    localViewModel.startNextMatch()
                                },
                                onPlayAgain = {
                                    val players = state.players.map { it.name }
                                    val actors = state.players.flatMap { it.cards.map { c -> c.actorName } }.distinct()
                                    localViewModel.startTournament(players, actors, tournamentState.totalMatches)
                                },
                                onReturnHome = {
                                    localViewModel.returnToMenu()
                                    currentRoute = ScreenRoute.MENU
                                }
                            )
                        }

                        else -> {
                            LocalGameplayScreen(
                                viewModel = localViewModel,
                                state = state,
                                onExit = {
                                    localViewModel.returnToMenu()
                                    currentRoute = ScreenRoute.MENU
                                }
                            )
                        }
                    }
                }
            }

            ScreenRoute.ONLINE_LOBBY -> {
                OnlineLobbyScreen(
                    viewModel = onlineViewModel,
                    isTamil = isTamil,
                    onBack = { currentRoute = ScreenRoute.MENU }
                )
            }

            ScreenRoute.ONLINE_GAMEPLAY -> {
                val pubState = onlinePublicState
                if (pubState == null) {
                    currentRoute = ScreenRoute.ONLINE_LOBBY
                } else {
                    when (pubState.status) {
                        "BOOST_DECLARED", "STACKING", "COMPLETED" -> {
                            OnlineBoostAndStackingScreen(
                                viewModel = onlineViewModel,
                                isTamil = isTamil,
                                publicState = pubState,
                                onFinish = {
                                    onlineViewModel.leaveRoom()
                                    currentRoute = ScreenRoute.MENU
                                }
                            )
                        }
                        else -> {
                            OnlineGameplayScreen(
                                viewModel = onlineViewModel,
                                isTamil = isTamil,
                                publicState = pubState,
                                onExit = {
                                    onlineViewModel.leaveRoom()
                                    currentRoute = ScreenRoute.MENU
                                }
                            )
                        }
                    }
                }
            }

            ScreenRoute.HOW_TO_PLAY -> {
                HowToPlayScreen(
                    isTamil = isTamil,
                    onBack = { currentRoute = ScreenRoute.SETTINGS }
                )
            }

            ScreenRoute.SETTINGS -> {
                SettingsScreen(
                    isTamil = isTamil,
                    onToggleLanguage = { localViewModel.toggleLanguage() },
                    onHowToPlay = { currentRoute = ScreenRoute.HOW_TO_PLAY },
                    onBack = { currentRoute = ScreenRoute.MENU }
                )
            }
        }
    }
}
