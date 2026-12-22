package com.boost.classic

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.boost.classic.notifications.BoostNotificationScheduler
import com.boost.classic.ui.components.CartoonButton
import com.boost.classic.ui.components.ConfirmLeaveDialog
import com.boost.classic.ui.screens.*
import com.boost.classic.ui.theme.*
import com.boost.classic.viewmodel.OnlineGameViewModel

class MainActivity : ComponentActivity() {

    private val onlineGameViewModel: OnlineGameViewModel by viewModels()
    private var pendingJoinCode by mutableStateOf<String?>(null)
    private var playUpdateManager: AppUpdateManager? = null
    private var hasCheckedPlayUpdate = false

    private val playUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { /* User accepted or dismissed Google Play update dialog */ }

    private val playInstallStateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            playUpdateManager?.completeUpdate()
        }
    }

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
        com.boost.classic.playgames.PlayGamesAchievementsHelper.initialize(this)
        try {
            com.google.android.gms.ads.MobileAds.initialize(this) {}
        } catch (_: Throwable) {
        }

        if (!com.boost.classic.ui.components.AppBuildInfo.isInAppUpdateEnabled(this)) {
            initPlayStoreInAppUpdate()
        }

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

        pendingJoinCode = extractRoomCodeFromIntent(intent)

        setContent {
            BoostTheme {
                MainAppNavHost(
                    onlineViewModel = onlineGameViewModel,
                    pendingJoinCode = pendingJoinCode,
                    onDeepLinkHandled = { pendingJoinCode = null }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val manager = playUpdateManager ?: return
        try {
            manager.appUpdateInfo.addOnSuccessListener { info ->
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    manager.completeUpdate()
                } else if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                    try {
                        manager.startUpdateFlowForResult(
                            info,
                            playUpdateLauncher,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                        )
                    } catch (_: Exception) {
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun initPlayStoreInAppUpdate() {
        try {
            val manager = AppUpdateManagerFactory.create(this)
            playUpdateManager = manager
            manager.registerListener(playInstallStateListener)
            if (hasCheckedPlayUpdate) return
            hasCheckedPlayUpdate = true

            manager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
                if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                    manager.completeUpdate()
                } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                ) {
                    try {
                        manager.startUpdateFlowForResult(
                            appUpdateInfo,
                            playUpdateLauncher,
                            AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                        )
                    } catch (_: Exception) {
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    override fun onStart() {
        super.onStart()
        onlineGameViewModel.setAppForeground(true)
    }

    override fun onStop() {
        super.onStop()
        onlineGameViewModel.setAppForeground(false)
    }

    override fun onDestroy() {
        try {
            playUpdateManager?.unregisterListener(playInstallStateListener)
        } catch (_: Exception) {
        }
        if (!isChangingConfigurations) {
            onlineGameViewModel.leaveRoom()
        }
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractRoomCodeFromIntent(intent)?.let { code ->
            pendingJoinCode = code
        }
    }

    private fun extractRoomCodeFromIntent(intent: Intent?): String? {
        val data = intent?.data ?: return null
        val rawCode = when {
            data.scheme == "boost" && data.host == "join" -> data.lastPathSegment
            (data.scheme == "https" || data.scheme == "http") &&
                data.pathSegments.size >= 2 &&
                data.pathSegments[0].equals("join", ignoreCase = true) -> data.pathSegments[1]
            else -> null
        } ?: return null
        val normalized = rawCode.trim().uppercase()
        return normalized.takeIf { it.length == 6 && it.all { ch -> ch.isLetterOrDigit() } }
    }
}

enum class ScreenRoute {
    SPLASH,
    MENU,
    ONLINE_LOBBY,
    PUBLIC_ROOMS,
    ONLINE_GAMEPLAY,
    PROFILE,
    MATCH_HISTORY,
    HOW_TO_PLAY,
    SETTINGS
}

@Composable
fun MainAppNavHost(
    onlineViewModel: OnlineGameViewModel,
    pendingJoinCode: String? = null,
    onDeepLinkHandled: () -> Unit = {}
) {
    var currentRoute by remember { mutableStateOf(ScreenRoute.SPLASH) }
    var showExitAppConfirm by remember { mutableStateOf(false) }
    var isTamil by remember { mutableStateOf(false) }
    val onlinePublicState by onlineViewModel.publicRoomState.collectAsState()
    val kickedToMenuReason by onlineViewModel.kickedToMenuReason.collectAsState()
    val availableUpdate by onlineViewModel.availableUpdate.collectAsState()
    val updateCheckStatus by onlineViewModel.updateCheckStatus.collectAsState()
    val updateDownloadProgress by onlineViewModel.updateDownloadProgress.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(kickedToMenuReason) {
        val reason = kickedToMenuReason ?: return@LaunchedEffect
        com.boost.classic.ui.components.SettingsPrefs.setLastRoomCode(context, null)
        currentRoute = ScreenRoute.MENU
        android.widget.Toast.makeText(
            context,
            reason,
            android.widget.Toast.LENGTH_LONG
        ).show()
        onlineViewModel.clearKickedToMenuReason()
    }

    // Check for a newer app update in the background on startup and initialize persistent clientId
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("boost_online_prefs", Context.MODE_PRIVATE)
        val storedClientId = prefs.getString("client_id", null)
            ?: java.util.UUID.randomUUID().toString().also { newId ->
                prefs.edit().putString("client_id", newId).apply()
            }
        onlineViewModel.setClientId(storedClientId)
        if (com.boost.classic.ui.components.AppBuildInfo.isInAppUpdateEnabled(context)) {
            onlineViewModel.checkForAppUpdate(com.boost.classic.ui.components.AppBuildInfo.getVersionCode(context), manual = false)
        }
    }

    // Automatically open the online lobby and join the room when launched via a deep link
    LaunchedEffect(pendingJoinCode) {
        val code = pendingJoinCode ?: return@LaunchedEffect
        val prefs = context.getSharedPreferences("boost_online_prefs", Context.MODE_PRIVATE)
        val storedClientId = prefs.getString("client_id", null)
            ?: java.util.UUID.randomUUID().toString().also { newId ->
                prefs.edit().putString("client_id", newId).apply()
            }
        onlineViewModel.setClientId(storedClientId)
        val savedName = prefs.getString("display_name", "Player 1")
            ?.takeIf { it.isNotBlank() } ?: "Player 1"
        onlineViewModel.setServerUrl("https://boost-native-android-project.onrender.com")
        currentRoute = ScreenRoute.ONLINE_LOBBY
        onlineViewModel.joinRoom(code, savedName)
        onDeepLinkHandled()
    }

    // Dynamically adjust status bar & navigation bar icon colors for every screen
    val view = LocalView.current
    val isFullDarkScreen = true
    val isDarkHeaderScreen = true

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDarkHeaderScreen
            controller.isAppearanceLightNavigationBars = !isFullDarkScreen
        }
    }

    // Keep screen awake while in an active online lobby or match
    val keepScreenAwake = currentRoute == ScreenRoute.ONLINE_GAMEPLAY || currentRoute == ScreenRoute.ONLINE_LOBBY
    DisposableEffect(keepScreenAwake) {
        view.keepScreenOn = keepScreenAwake
        onDispose {
            view.keepScreenOn = false
        }
    }

    // Handle mobile Back button: go 1 step back or ask exit confirmation on Main Menu
    BackHandler(enabled = currentRoute != ScreenRoute.SPLASH) {
        when (currentRoute) {
            ScreenRoute.PUBLIC_ROOMS -> {
                currentRoute = ScreenRoute.MENU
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
            ScreenRoute.MATCH_HISTORY -> {
                currentRoute = ScreenRoute.PROFILE
            }
            ScreenRoute.PROFILE,
            ScreenRoute.SETTINGS -> {
                currentRoute = ScreenRoute.MENU
            }
            ScreenRoute.MENU -> {
                showExitAppConfirm = true
            }
            ScreenRoute.SPLASH -> Unit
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

    val showBannerAd = currentRoute == ScreenRoute.MENU ||
        currentRoute == ScreenRoute.ONLINE_LOBBY ||
        currentRoute == ScreenRoute.PUBLIC_ROOMS

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        when (currentRoute) {
            ScreenRoute.SPLASH -> {
                SplashScreen(
                    isTamil = isTamil,
                    onFinish = { currentRoute = ScreenRoute.MENU }
                )
            }

            ScreenRoute.MENU -> {
                val publicRooms by onlineViewModel.publicRooms.collectAsState()
                var showOnboarding by remember {
                    mutableStateOf(!com.boost.classic.ui.components.SettingsPrefs.hasSeenOnboarding(context))
                }
                LaunchedEffect(Unit) {
                    onlineViewModel.refreshPublicRooms()
                }
                MainMenuScreen(
                    isTamil = isTamil,
                    openPublicRoomsCount = publicRooms.size,
                    onQuickMatch = {
                        val name = com.boost.classic.ui.components.PlayerStatsPrefs.getDisplayName(context)
                        onlineViewModel.quickMatch(name)
                        currentRoute = ScreenRoute.ONLINE_LOBBY
                    },
                    onPlayOnline = { currentRoute = ScreenRoute.ONLINE_LOBBY },
                    onPublicRooms = { currentRoute = ScreenRoute.PUBLIC_ROOMS },
                    onProfile = { currentRoute = ScreenRoute.PROFILE },
                    onSettings = { currentRoute = ScreenRoute.SETTINGS }
                )
                if (showOnboarding) {
                    FirstLaunchOnboardingDialog(
                        isTamil = isTamil,
                        onDismiss = {
                            com.boost.classic.ui.components.SettingsPrefs.setOnboardingSeen(context)
                            showOnboarding = false
                        }
                    )
                }
            }

            ScreenRoute.PROFILE -> {
                ProfileScreen(
                    isTamil = isTamil,
                    onOpenHistory = { currentRoute = ScreenRoute.MATCH_HISTORY },
                    onBack = { currentRoute = ScreenRoute.MENU }
                )
            }

            ScreenRoute.MATCH_HISTORY -> {
                MatchHistoryScreen(
                    isTamil = isTamil,
                    onBack = { currentRoute = ScreenRoute.PROFILE }
                )
            }

            ScreenRoute.ONLINE_LOBBY -> {
                OnlineLobbyScreen(
                    viewModel = onlineViewModel,
                    isTamil = isTamil,
                    onBack = { currentRoute = ScreenRoute.MENU }
                )
            }

            ScreenRoute.PUBLIC_ROOMS -> {
                LaunchedEffect(onlinePublicState?.roomCode) {
                    if (onlinePublicState != null && currentRoute == ScreenRoute.PUBLIC_ROOMS) {
                        currentRoute = ScreenRoute.ONLINE_LOBBY
                    }
                }
                PublicRoomsScreen(
                    viewModel = onlineViewModel,
                    isTamil = isTamil,
                    onHostPublicRoom = { currentRoute = ScreenRoute.ONLINE_LOBBY },
                    onBack = { currentRoute = ScreenRoute.MENU }
                )
            }

            ScreenRoute.ONLINE_GAMEPLAY -> {
                val pubState = onlinePublicState
                if (pubState == null) {
                    currentRoute = ScreenRoute.MENU
                } else if (pubState.status == "WAITING" || pubState.status == "READY") {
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
                    updateCheckStatus = updateCheckStatus,
                    onCheckForUpdate = {
                        onlineViewModel.checkForAppUpdate(com.boost.classic.ui.components.AppBuildInfo.getVersionCode(context), manual = true)
                    },
                    onToggleLanguage = { isTamil = !isTamil },
                    onHowToPlay = { currentRoute = ScreenRoute.HOW_TO_PLAY },
                    onBack = { currentRoute = ScreenRoute.MENU }
                )
            }
        }
            }
            if (showBannerAd) {
                com.boost.classic.ui.components.BoostBannerAd()
            }
        }

        // In-game New Update Available Dialog
        val update = availableUpdate
        if (update != null) {
            AlertDialog(
                onDismissRequest = {
                    if (!update.forceUpdate) onlineViewModel.dismissAppUpdate()
                },
                containerColor = LightCream,
                shape = RoundedCornerShape(22.dp),
                title = {
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.boost.classic.ui.components.BoostIcons.Refresh(size = 20.dp)
                        Text(
                            text = if (isTamil) {
                                "புதிய பதிப்பு தயார்! (v${update.latestVersionName})"
                            } else {
                                "New Update Available! (v${update.latestVersionName})"
                            },
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = InkBrown
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isTamil) {
                                "புதிய அம்சங்களுடன் Boost மேம்படுத்தப்பட்டுள்ளது:"
                            } else {
                                "A new version of Boost is ready to download:"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown
                        )
                        Text(
                            text = update.releaseNotes,
                            fontSize = 13.sp,
                            color = InkBrown,
                            lineHeight = 18.sp
                        )
                        val dlProgress = updateDownloadProgress
                        if (dlProgress != null) {
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { dlProgress / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = GoldenYellow,
                                trackColor = PaperBeige
                            )
                            Text(
                                text = if (isTamil) "பதிவிறக்குகிறது... $dlProgress%" else "Downloading update... $dlProgress%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmBrown
                            )
                        }
                    }
                },
                confirmButton = {
                    val isDownloading = updateDownloadProgress != null
                    CartoonButton(
                        onClick = {
                            onlineViewModel.downloadAndInstallUpdate(context, update.downloadUrl)
                        },
                        enabled = !isDownloading,
                        containerColor = GoldenYellow,
                        contentColor = InkBrown,
                        height = 44.dp
                    ) {
                        Text(
                            text = if (isDownloading) {
                                "${updateDownloadProgress ?: 0}%"
                            } else if (isTamil) "இப்போது புதுப்பி" else "Update Now",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                },
                dismissButton = {
                    if (!update.forceUpdate) {
                        TextButton(onClick = { onlineViewModel.dismissAppUpdate() }) {
                            Text(
                                text = if (isTamil) "பிறகு" else "Later",
                                color = WarmBrown,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            )
        }

        if (showExitAppConfirm) {
            ConfirmLeaveDialog(
                title = if (isTamil) "செயலியிலிருந்து வெளியேறவா?" else "Exit Boost?",
                message = if (isTamil) "நீங்கள் Boost செயலியை மூட விரும்புகிறீர்களா?" else "Are you sure you want to exit the game?",
                confirmText = if (isTamil) "வெளியேறு" else "EXIT",
                cancelText = if (isTamil) "தொடரவும்" else "STAY",
                onConfirm = {
                    showExitAppConfirm = false
                    (context as? Activity)?.finish()
                },
                onDismiss = { showExitAppConfirm = false }
            )
        }
    }
}
