package com.boost.classic.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.data.network.PublicPlayer
import com.boost.classic.ui.components.BoostAvatars
import com.boost.classic.ui.components.BoostIcons
import com.boost.classic.ui.components.CartoonButton
import com.boost.classic.ui.components.CartoonCard
import com.boost.classic.ui.components.ConfirmLeaveDialog
import com.boost.classic.ui.components.GameNoticeBanner
import com.boost.classic.ui.components.VoiceChatBar
import com.boost.classic.ui.theme.*
import com.boost.classic.viewmodel.OnlineGameViewModel
import kotlinx.coroutines.launch

@Composable
fun OnlineLobbyScreen(
    viewModel: OnlineGameViewModel,
    isTamil: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val prefs = remember { context.getSharedPreferences("boost_online_prefs", Context.MODE_PRIVATE) }

    val roomCode by viewModel.roomCode.collectAsState()
    val isHost by viewModel.isHost.collectAsState()
    val publicState by viewModel.publicRoomState.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isQuickMatching by viewModel.isQuickMatching.collectAsState()
    val inQuickMatchFlow = isQuickMatching || (roomCode != null && publicState?.isQuickMatch == true)
    val myPlayerId by viewModel.myPlayerId.collectAsState()
    val isMicEnabled by viewModel.isMicEnabled.collectAsState()
    val isSpeakerEnabled by viewModel.isSpeakerEnabled.collectAsState()
    val activeSpeakers by viewModel.activeSpeakers.collectAsState()
    val publicRooms by viewModel.publicRooms.collectAsState()

    var displayName by remember { 
        mutableStateOf(prefs.getString("display_name", "Player 1") ?: "Player 1") 
    }
    val cloudServerUrl = "https://boost-native-android-project.onrender.com"
    var isServerConnected by remember { mutableStateOf(false) }
    var joinCodeInput by remember { mutableStateOf("") }
    val orderedPacks = remember { com.boost.classic.ui.components.ActorThemePacks.getOrderedLobbyPacks(context) }
    var customActorsText by remember { mutableStateOf(orderedPacks.firstOrNull()?.actors?.joinToString("\n") ?: "") }
    var selectedPackId by remember { mutableStateOf(orderedPacks.firstOrNull()?.key ?: "kollywood") }
    var showCustomActors by remember { mutableStateOf(false) }
    var isPublicRoom by remember { mutableStateOf(false) }
    var publicRoomName by remember { mutableStateOf("") }
    var selectedMatchCount by remember { mutableIntStateOf(5) }
    var copiedNotice by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(copiedNotice) {
        if (copiedNotice != null) {
            kotlinx.coroutines.delay(2500L)
            copiedNotice = null
        }
    }
    var showLeaveConfirm by remember { mutableStateOf(false) }

    // Always connect to the default Render cloud server and poll until connected
    LaunchedEffect(Unit) {
        viewModel.setServerUrl(cloudServerUrl)
        while (true) {
            viewModel.checkConnection(cloudServerUrl) { success, _ ->
                isServerConnected = success
            }
            kotlinx.coroutines.delay(if (isServerConnected) 15000L else 3000L)
        }
    }

    LaunchedEffect(isServerConnected, roomCode) {
        while (isServerConnected && roomCode == null) {
            viewModel.refreshPublicRooms()
            kotlinx.coroutines.delay(5000L)
        }
    }

    val myPlayer = publicState?.players?.find { it.id == myPlayerId }
    val isReady = myPlayer?.isReady ?: false

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = com.boost.classic.R.drawable.wood_desk_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Wooden Desk Top Bar (Stitched Wood Back + Torn Parchment Title + 3-10 Gold Badge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.boost.classic.ui.components.StitchedWoodBackButton(
                    text = "← " + if (isTamil) "முகப்பு" else "HOME",
                    onClick = {
                        if (roomCode != null) {
                            showLeaveConfirm = true
                        } else {
                            viewModel.leaveRoom()
                            onBack()
                        }
                    }
                )

                com.boost.classic.ui.components.ParchmentTitleBanner(
                    title = when {
                        inQuickMatchFlow -> if (isTamil) "விரைவு ஆட்டம்" else "Quick Match"
                        roomCode == null -> if (isTamil) "அறை ஆட்டம்" else "Room Match"
                        else -> if (isTamil) "அறை: $roomCode" else "Room: $roomCode"
                    },
                    seed = 73,
                    leadingIcon = {
                        if (inQuickMatchFlow) {
                            BoostIcons.Bolt(size = 18.dp)
                        } else {
                            BoostIcons.Globe(size = 18.dp)
                        }
                    }
                )

                Spacer(Modifier.width(68.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {

        LaunchedEffect(roomCode, publicState?.isQuickMatch) {
            if (!roomCode.isNullOrBlank() && publicState != null && publicState?.isQuickMatch != true) {
                com.boost.classic.ui.components.SettingsPrefs.setLastRoomCode(context, roomCode)
            }
        }

        LaunchedEffect(roomCode, publicState?.isQuickMatch, publicState?.status) {
            val code = roomCode ?: return@LaunchedEffect
            if (publicState?.isQuickMatch == true &&
                (publicState?.status == "WAITING" || publicState?.status == "READY")
            ) {
                while (true) {
                    kotlinx.coroutines.delay(1500L)
                    viewModel.fetchRoomStatus(code)
                }
            }
        }

        if ((roomCode == null || publicState == null) && isQuickMatching) {
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 22.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BoostIcons.Bolt(size = 22.dp)
                        Text(
                            text = if (isTamil) "5 வீரர்கள் தேடுகிறது..." else "Finding 5 Players...",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown
                        )
                    }
                    if (isLoading || errorMessage == null) {
                        CircularProgressIndicator(
                            color = WarmBrown,
                            modifier = Modifier.size(32.dp),
                            strokeWidth = 3.dp
                        )
                    }
                    Text(
                        text = if (isLoading) {
                            if (isTamil) "ஆட்ட அறையில் இணைகிறது..." else "Connecting to matchmaking table..."
                        } else if (errorMessage != null) {
                            errorMessage ?: ""
                        } else {
                            if (isTamil) "ஆட்ட அறையில் இணைகிறது..." else "Connecting to matchmaking table..."
                        },
                        fontSize = 12.sp,
                        color = if (!isLoading && errorMessage != null) ErrorRed else WarmBrown,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (!isLoading && errorMessage != null) {
                        Spacer(Modifier.height(4.dp))
                        CartoonButton(
                            onClick = {
                                val name = com.boost.classic.ui.components.PlayerStatsPrefs.getDisplayName(context)
                                viewModel.clearError()
                                viewModel.quickMatch(name)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = GoldenYellow,
                            contentColor = InkBrown,
                            height = 46.dp
                        ) {
                            Text(
                                text = if (isTamil) "மீண்டும் முயற்சிக்கவும்" else "Retry Quick Match",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = InkBrown
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            CartoonButton(
                onClick = {
                    viewModel.leaveRoom()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                containerColor = PaperLight,
                contentColor = InkBrown,
                height = 48.dp
            ) {
                Text(
                    text = if (isTamil) "ரத்து செய்" else "Cancel Quick Match",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = InkBrown
                )
            }
        } else if (roomCode == null) {
            var rejoinableCode by remember {
                mutableStateOf(com.boost.classic.ui.components.SettingsPrefs.getLastRoomCode(context))
            }
            LaunchedEffect(errorMessage) {
                val lower = errorMessage?.lowercase() ?: return@LaunchedEffect
                if (lower.contains("host left") || lower.contains("removed") || lower.contains("expired") ||
                    lower.contains("not found") || lower.contains("closed") || lower.contains("404") || lower.contains("410")
                ) {
                    com.boost.classic.ui.components.SettingsPrefs.setLastRoomCode(context, null)
                    rejoinableCode = null
                }
            }
            LaunchedEffect(rejoinableCode, isServerConnected) {
                val code = rejoinableCode ?: return@LaunchedEffect
                if (!isServerConnected) return@LaunchedEffect
                if (!viewModel.isRoomStillOpen(code)) {
                    com.boost.classic.ui.components.SettingsPrefs.setLastRoomCode(context, null)
                    rejoinableCode = null
                }
            }
            if (rejoinableCode != null) {
                com.boost.classic.ui.components.SettingsParchmentCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BoostIcons.Refresh(size = 15.dp)
                                Text(
                                    text = if (isTamil) "முந்தைய அறை: $rejoinableCode" else "Rejoin Room: $rejoinableCode",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = InkBrown
                                )
                            }
                            Text(
                                text = if (isTamil) "நேரம் முடிவதற்குள் மீண்டும் இணையவும்" else "Tap to jump back into your active match",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = WarmBrown
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = {
                                    val code = rejoinableCode ?: return@Button
                                    viewModel.joinRoom(code, displayName)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = if (isTamil) "இணை" else "REJOIN",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkBrown
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(PaperLight)
                                    .border(1.dp, InkBrown.copy(alpha = 0.35f), CircleShape)
                                    .clickable {
                                        com.boost.classic.ui.components.SettingsPrefs.setLastRoomCode(context, null)
                                        rejoinableCode = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✕", fontSize = 12.sp, fontWeight = FontWeight.Black, color = InkBrown)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Card 1: Player Identity
            val selectedAvatarId = com.boost.classic.ui.components.SettingsPrefs.getAvatarId(context)
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = BoostAvatars.rememberPlayerAvatarPainter(0, isMe = true, myAvatarId = selectedAvatarId),
                        contentDescription = displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF4D6))
                            .border(2.5.dp, InkBrown, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTamil) "உங்கள் பெயர்" else "Display Name",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = WarmBrown
                        )
                        Spacer(Modifier.height(4.dp))
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = {
                                displayName = it
                                prefs.edit().putString("display_name", it).apply()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = boostTextFieldColors()
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Card 2: Host a Match (Create Online Room)
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BoostIcons.House(size = 17.dp)
                            Text(
                                text = if (isTamil) "புதிய அறை உருவாக்கு" else "Host a Match",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = InkBrown
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PaperLight)
                                .border(1.dp, PaperBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isTamil) "$selectedMatchCount ஆட்டங்கள்" else "$selectedMatchCount Matches",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = WarmBrown
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BoostIcons.CupToken(size = 15.dp)
                        Text(
                            text = if (isTamil) "மொத்த ஆட்டங்கள்" else "Number of Matches",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 20, 30).forEach { count ->
                            val isSelected = selectedMatchCount == count
                            Button(
                                onClick = { selectedMatchCount = count },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) WarmBrown else PaperLight
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "$count",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = if (isSelected) Color.White else InkBrown
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PaperLight.copy(alpha = 0.72f))
                            .border(1.dp, PaperBorder.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BoostIcons.Globe(size = 15.dp)
                                Text(
                                    text = if (isTamil) "பொது அறை" else "Public Room",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkBrown
                                )
                            }
                            Text(
                                text = if (isTamil) "யார் வேண்டுமானாலும் இணையலாம்" else "Anyone can join from Open Rooms",
                                fontSize = 10.sp,
                                color = WarmBrown.copy(alpha = 0.75f)
                            )
                        }
                        Switch(
                            checked = isPublicRoom,
                            onCheckedChange = { isPublicRoom = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = BrightGold,
                                checkedTrackColor = WarmBrown,
                                uncheckedThumbColor = WarmBrown,
                                uncheckedTrackColor = PaperBeige,
                                uncheckedBorderColor = PaperBorder
                            )
                        )
                    }

                    if (isPublicRoom) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = publicRoomName,
                            onValueChange = { if (it.length <= 28) publicRoomName = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(if (isTamil) "அறையின் பெயர்" else "Room Name", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = boostTextFieldColors()
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BoostIcons.Cards(size = 15.dp)
                        Text(
                            text = if (isTamil) "சீட்டு தொகுப்பு" else "Card Pack",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        orderedPacks.forEach { pack ->
                            val isPackSelected = selectedPackId == pack.key && !showCustomActors
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isPackSelected) GoldenYellow else if (pack.isCustom) PaperBeige else PaperLight)
                                    .border(
                                        width = if (isPackSelected) 2.dp else 1.dp,
                                        color = if (isPackSelected) InkBrown else PaperBorder,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        selectedPackId = pack.key
                                        showCustomActors = false
                                        customActorsText = pack.actors.joinToString("\n")
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (pack.isCustom) {
                                        BoostIcons.Star(size = 14.dp)
                                    } else {
                                        BoostIcons.PackIcon(packId = pack.iconId, size = 14.dp)
                                    }
                                    Text(
                                        text = if (isTamil) pack.titleTa else pack.titleEn,
                                        fontSize = 11.sp,
                                        fontWeight = if (isPackSelected) FontWeight.Black else FontWeight.Bold,
                                        color = InkBrown,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (showCustomActors) GoldenYellow else PaperLight)
                                .border(
                                    width = if (showCustomActors) 2.dp else 1.dp,
                                    color = if (showCustomActors) InkBrown else WarmBrown.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    showCustomActors = !showCustomActors
                                    if (showCustomActors) selectedPackId = "custom"
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                BoostIcons.EditPen(size = 14.dp)
                                Text(
                                    text = if (isTamil) "தனிப்பயன்" else "Custom",
                                    fontSize = 11.sp,
                                    fontWeight = if (showCustomActors) FontWeight.Black else FontWeight.Bold,
                                    color = InkBrown,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    if (showCustomActors) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customActorsText,
                            onValueChange = { customActorsText = it },
                            modifier = Modifier.fillMaxWidth().height(92.dp),
                            placeholder = { Text(if (isTamil) "வரிக்கு ஒரு பெயர் (Apple, Dhoni, Vijay...)" else "1 name per line (e.g. Apple, Dhoni, Vijay...)", fontSize = 12.sp) },
                            shape = RoundedCornerShape(12.dp),
                            colors = boostTextFieldColors()
                        )
                    }

                    val parsedPackCount = customActorsText.lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                        .size
                    if (parsedPackCount in 1..9) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isTamil) {
                                "இந்தத் தொகுப்பில் $parsedPackCount பெயர்கள் உள்ளன. அதற்கு மேல் வீரர்கள் சேர்ந்தால் மீதி இடங்களுக்கு இயல்புப் பெயர்கள் சேர்க்கப்படும்."
                            } else {
                                "This pack has $parsedPackCount names. If more than $parsedPackCount players join, extra seats will use default names."
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WarmBrown.copy(alpha = 0.85f),
                            lineHeight = 13.sp
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    CartoonButton(
                        onClick = {
                            val parsedActors = customActorsText.lines()
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .distinct()
                                .takeIf { it.isNotEmpty() }
                            val trimmedRoomName = publicRoomName.trim().takeIf { isPublicRoom && it.isNotEmpty() }
                            viewModel.createRoom(displayName, parsedActors, isPublicRoom, trimmedRoomName, selectedMatchCount)
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = com.boost.classic.ui.components.ForestGreen,
                        contentColor = Color.White,
                        height = 50.dp
                    ) {
                        Text(
                            text = if (isLoading) {
                                if (isTamil) "தயவுசெய்து காத்திருக்கவும்..." else "Creating Room..."
                            } else {
                                if (isTamil) "புதிய அறை உருவாக்கு" else "Create Online Room"
                            },
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Card 3: Join Existing Room + Open Public Rooms
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BoostIcons.Key(size = 16.dp)
                        Text(
                            text = if (isTamil) "அறை குறியீட்டுடன் இணை" else "Join Existing Room",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = InkBrown
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = joinCodeInput,
                            onValueChange = { if (it.length <= 6) joinCodeInput = it.uppercase() },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text(if (isTamil) "அறை குறியீடு" else "Enter Room Code") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = boostTextFieldColors()
                        )
                        CartoonButton(
                            onClick = { viewModel.joinRoom(joinCodeInput, displayName) },
                            enabled = joinCodeInput.length == 6 && !isLoading,
                            modifier = Modifier.width(104.dp),
                            containerColor = WarmBrown,
                            contentColor = Color.White,
                            height = 54.dp
                        ) {
                            Text(
                                text = if (isTamil) "இணை" else "JOIN",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        } else {
            // In room -> 2D Cartoon Waiting Room Lobby
            if (publicState?.isQuickMatch == true) {
                val serverSecs = (publicState?.quickMatchSecondsRemaining ?: 15).coerceAtLeast(0)
                var quickSecsLeft by remember(publicState?.roomCode) {
                    mutableIntStateOf(serverSecs)
                }
                LaunchedEffect(serverSecs) {
                    if (kotlin.math.abs(quickSecsLeft - serverSecs) >= 2 || serverSecs == 0) {
                        quickSecsLeft = serverSecs
                    }
                }
                LaunchedEffect(publicState?.roomCode) {
                    while (true) {
                        kotlinx.coroutines.delay(1000L)
                        if (quickSecsLeft > 0) {
                            quickSecsLeft = (quickSecsLeft - 1).coerceAtLeast(0)
                        }
                    }
                }
                val currentCount = publicState?.players?.size ?: 1
                val targetCount = (publicState?.targetPlayers ?: 5).coerceAtLeast(3)
                com.boost.classic.ui.components.SettingsParchmentCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BoostIcons.Bolt(size = 20.dp)
                            Text(
                                text = if (isTamil) "5 வீரர்கள் தேடுகிறது..." else "Finding 5 Players...",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = InkBrown
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF3E210E), Color(0xFF5D2E12))))
                                .border(2.5.dp, BrightGold, RoundedCornerShape(14.dp))
                                .padding(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "$currentCount / $targetCount",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                color = BrightGold
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        val timerUrgent = quickSecsLeft in 1..5
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (timerUrgent) ErrorRed.copy(alpha = 0.14f) else PaperLight)
                                .border(
                                    1.5.dp,
                                    if (timerUrgent) ErrorRed else PaperBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (quickSecsLeft > 0) {
                                    if (isTamil) "ஆட்டம் தொடங்கும் நேரம்: ${quickSecsLeft}வி" else "Match timer: ${quickSecsLeft}s"
                                } else {
                                    if (isTamil) "ஆட்டம் தொடங்குகிறது..." else "Starting match..."
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (timerUrgent) ErrorRed else InkBrown
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val timerFrac = (quickSecsLeft / 15f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(PaperBeige)
                                .border(1.dp, PaperBorder, RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(timerFrac)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (timerUrgent) ErrorRed else AccentOrange)
                            )
                        }
                    }
                }
            } else {
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = publicState?.roomName?.takeIf { it.isNotBlank() }
                            ?: (if (isTamil) "அறை குறியீடு (ROOM CODE)" else "ONLINE ROOM CODE"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = WarmBrown
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF3E210E), Color(0xFF5D2E12))))
                            .border(2.5.dp, BrightGold, RoundedCornerShape(14.dp))
                            .padding(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = roomCode ?: "",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 5.sp,
                            color = BrightGold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isTamil) "நண்பர்களிடம் இந்த குறியீட்டைக் கொடுத்து இணையச் சொல்லுங்கள் (3-10 வீரர்கள்) • ${publicState?.totalMatches ?: 5} ஆட்டங்கள்" else "Share this 6-character code with friends (3–10 players) • ${publicState?.totalMatches ?: 5} Matches",
                        fontSize = 11.sp,
                        color = WarmBrown,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(12.dp))

                    // Share Room Code Cartoon Buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CartoonButton(
                            onClick = {
                                val code = roomCode ?: ""
                                clipboardManager.setText(AnnotatedString(code))
                                copiedNotice = "Code Copied!"
                            },
                            containerColor = PaperLight,
                            contentColor = InkBrown,
                            height = 42.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                BoostIcons.Clipboard(size = 14.dp)
                                Text("Copy Code", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            }
                        }

                        CartoonButton(
                            onClick = {
                                val code = roomCode ?: ""
                                val matchesCount = publicState?.totalMatches ?: 5
                                val inviteLink = "https://boost-native-android-project.onrender.com/join/$code"
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Join my Boost Classic game!")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "☕ Join my BOOST Classic online match!\nRoom Code: $code ($matchesCount-Match Series)\nTap to join: $inviteLink"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Room Code"))
                            },
                            containerColor = BrightGold,
                            contentColor = InkBrown,
                            height = 42.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                BoostIcons.Share(size = 14.dp)
                                Text("Share Invite", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }

                    if (copiedNotice != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(copiedNotice ?: "", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            }

            Spacer(Modifier.height(10.dp))

            // Voice Chat Bar
            VoiceChatBar(
                isMicEnabled = isMicEnabled,
                isSpeakerEnabled = isSpeakerEnabled,
                activeSpeakers = activeSpeakers,
                isTamil = isTamil,
                onToggleMic = { viewModel.setMicEnabled(it) },
                onToggleSpeaker = { viewModel.toggleSpeaker() }
            )

            Spacer(Modifier.height(10.dp))

            // Player List
            val players = publicState?.players ?: emptyList()
            val isQuickMatchRoom = publicState?.isQuickMatch == true
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val maxCap = if (isQuickMatchRoom) (publicState?.targetPlayers ?: 5) else 10
                        Text(
                            text = if (isTamil) "இணைந்துள்ள வீரர்கள் (${players.size}/$maxCap)" else "Players In Room (${players.size}/$maxCap)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = InkBrown
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    players.forEachIndexed { idx, p ->
                        val isMe = p.id == myPlayerId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isMe) GoldenYellow.copy(alpha = 0.2f) else PaperBeige.copy(alpha = 0.4f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (p.isBot && !isQuickMatchRoom) {
                                    BoostIcons.BotBadge(size = 15.dp)
                                }
                                Text(
                                    text = "${idx + 1}. " + p.displayName + (if (isMe) " (You)" else ""),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = InkBrown
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (p.isReady) "READY ✓" else "WAITING...",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = if (p.isReady) SuccessGreen else Color.Gray,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (isHost && !isMe && !isQuickMatchRoom) {
                                    TextButton(
                                        onClick = {
                                            if (p.isBot) viewModel.removeBot(p.id)
                                            else viewModel.kickPlayer(p.id)
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                        modifier = Modifier.height(26.dp)
                                    ) {
                                        Text("✕", color = WarmBrown, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }

                    if (isHost && !isQuickMatchRoom && players.size < 10) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.addBot() },
                            modifier = Modifier.fillMaxWidth().requiredHeight(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BoostIcons.BotBadge(size = 16.dp)
                                Text(
                                    text = if (isTamil) "போட் வீரரைச் சேர் (Add Bot)" else "Add AI Bot Player",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = WarmBrown
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Ready & Start Controls (hidden in Quick Match; auto-starts at 5P or after 15s)
            if (isQuickMatchRoom) {
                CartoonButton(
                    onClick = {
                        viewModel.leaveRoom()
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PaperLight,
                    contentColor = InkBrown,
                    height = 48.dp
                ) {
                    Text(
                        text = if (isTamil) "ரத்து செய்" else "Cancel Quick Match",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = InkBrown
                    )
                }
            } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CartoonButton(
                    onClick = { viewModel.toggleReady(!isReady) },
                    modifier = Modifier.weight(1f),
                    containerColor = if (isReady) SuccessGreen else WarmBrown,
                    contentColor = Color.White,
                    height = 52.dp
                ) {
                    Text(
                        text = if (isReady) (if (isTamil) "தயார் ✓" else "READY ✓") else (if (isTamil) "தயாராகுங்கள்" else "SET READY"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                if (isHost) {
                    CartoonButton(
                        onClick = { viewModel.startMatch() },
                        enabled = players.size >= 3,
                        modifier = Modifier.weight(1f),
                        containerColor = GoldenYellow,
                        contentColor = InkBrown,
                        height = 52.dp
                    ) {
                        Text(
                            text = if (isTamil) "தொடங்கு (${players.size}/3+)" else "START MATCH",
                            color = InkBrown,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            val isWakeupMsg = errorMessage?.contains("waking up", ignoreCase = true) == true ||
                errorMessage?.contains("Please wait", ignoreCase = true) == true
            GameNoticeBanner(
                message = errorMessage ?: "",
                isLoadingNotice = isWakeupMsg,
                onDismiss = if (isWakeupMsg) null else ({ viewModel.clearError() })
            )
        }
            }
        }
    }

    if (showLeaveConfirm) {
        ConfirmLeaveDialog(
            title = if (isTamil) "அறையிலிருந்து வெளியேறவா?" else "Leave Room?",
            message = if (isTamil) "நீங்கள் அறை $roomCode-இல் உள்ளீர்கள். வெளியேறி முகப்புக்குச் செல்லவா?" else "You are currently in room $roomCode. Leave this room and return home?",
            confirmText = if (isTamil) "வெளியேறு" else "LEAVE",
            cancelText = if (isTamil) "தொடரவும்" else "STAY",
            onConfirm = {
                showLeaveConfirm = false
                com.boost.classic.ui.components.SettingsPrefs.setLastRoomCode(context, null)
                viewModel.leaveRoom()
                onBack()
            },
            onDismiss = { showLeaveConfirm = false }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  DEDICATED PUBLIC ROOMS BROWSER SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun PublicRoomsScreen(
    viewModel: OnlineGameViewModel,
    isTamil: Boolean,
    onHostPublicRoom: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("boost_online_prefs", android.content.Context.MODE_PRIVATE) }
    val displayName = remember {
        prefs.getString("display_name", "Player 1")?.takeIf { it.isNotBlank() } ?: "Player 1"
    }
    val myAvatarId = remember { com.boost.classic.ui.components.SettingsPrefs.getAvatarId(context) }

    val publicRooms by viewModel.publicRooms.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var onlyOpenSeats by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.setServerUrl("https://boost-native-android-project.onrender.com")
        while (true) {
            viewModel.refreshPublicRooms()
            kotlinx.coroutines.delay(5000L)
        }
    }

    val filteredRooms = remember(publicRooms, searchQuery, onlyOpenSeats) {
        val q = searchQuery.trim().lowercase()
        publicRooms.filter { room ->
            val matchesQuery = q.isEmpty() ||
                (room.roomName?.lowercase()?.contains(q) == true) ||
                room.hostName.lowercase().contains(q) ||
                room.roomCode.lowercase().contains(q)
            val matchesSeats = !onlyOpenSeats || room.playerCount < room.maxPlayers
            matchesQuery && matchesSeats
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = com.boost.classic.R.drawable.wood_desk_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Wooden Desk Top Bar for Public Rooms
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.boost.classic.ui.components.StitchedWoodBackButton(
                    text = if (isTamil) "← முகப்பு" else "← HOME",
                    onClick = onBack
                )

                com.boost.classic.ui.components.ParchmentTitleBanner(
                    title = if (isTamil) "பொது அறைகள்" else "Public Rooms",
                    seed = 77,
                    leadingIcon = { com.boost.classic.ui.components.BoostIcons.Globe(size = 18.dp) }
                )

                Box(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (publicRooms.isNotEmpty()) SuccessGreen else BrightGold)
                        .border(1.8.dp, InkBrown, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (publicRooms.isNotEmpty()) "${publicRooms.size} OPEN" else "LIVE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = if (publicRooms.isNotEmpty()) Color.White else InkBrown
                    )
                }
            }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Joining-as identity pill + Host CTA
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = BoostAvatars.rememberPlayerAvatarPainter(0, isMe = true, myAvatarId = myAvatarId),
                            contentDescription = displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(PaperLight)
                                .border(1.8.dp, InkBrown, CircleShape)
                        )
                        Column {
                            Text(
                                text = if (isTamil) "இணையும் பெயர்" else "JOINING AS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = WarmBrown.copy(alpha = 0.75f),
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = displayName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = InkBrown,
                                maxLines = 1
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(PaperLight)
                            .border(1.5.dp, InkBrown, RoundedCornerShape(10.dp))
                            .clickable { onHostPublicRoom() }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (isTamil) "+ அறை உருவாக்கு" else "+ Host Public",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown
                        )
                    }
                }
            }

            // Search & Filter Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = if (isTamil) "அறை / ஹோஸ்ட் / குறியீடு தேடு..." else "Search room, host or code...",
                            fontSize = 12.sp,
                            color = WarmBrown.copy(alpha = 0.6f)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = boostTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (onlyOpenSeats) BrightGold else PaperLight)
                        .border(1.6.dp, if (onlyOpenSeats) InkBrown else PaperBorder, RoundedCornerShape(12.dp))
                        .clickable { onlyOpenSeats = !onlyOpenSeats }
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = if (isTamil) "இடம் உள்ளவை" else "Open Seats",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = InkBrown
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                GameNoticeBanner(
                    message = errorMessage ?: "",
                    onDismiss = { viewModel.clearError() }
                )
            }

            if (filteredRooms.isEmpty()) {
                com.boost.classic.ui.components.SettingsParchmentCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BoostIcons.Globe(size = 38.dp)
                        Text(
                            text = if (publicRooms.isEmpty()) {
                                if (isTamil) "தற்போது திறந்த பொது அறைகள் இல்லை" else "No Open Public Rooms Right Now"
                            } else {
                                if (isTamil) "தேடலுக்கு பொருந்தும் அறைகள் இல்லை" else "No Rooms Match Your Search"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isTamil) "புதிய பொது அறையை உருவாக்கி நண்பர்களுடன் விளையாடுங்கள் அல்லது புதுப்பிக்கவும்." else "Start your own public table for others to join, or refresh in a moment.",
                            fontSize = 12.sp,
                            color = WarmBrown.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CartoonButton(
                                onClick = { viewModel.refreshPublicRooms() },
                                modifier = Modifier.weight(1f),
                                containerColor = PaperLight,
                                contentColor = InkBrown
                            ) {
                                Text(
                                    text = if (isTamil) "↻ புதுப்பி" else "↻ Refresh",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = InkBrown
                                )
                            }
                            CartoonButton(
                                onClick = onHostPublicRoom,
                                modifier = Modifier.weight(1f),
                                containerColor = BrightGold,
                                contentColor = InkBrown
                            ) {
                                Text(
                                    text = if (isTamil) "அறை உருவாக்கு" else "Host Public",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = InkBrown
                                )
                            }
                        }
                    }
                }
            } else {
                filteredRooms.forEach { pub ->
                    val seatsLeft = (pub.maxPlayers - pub.playerCount).coerceAtLeast(0)
                    val isFull = seatsLeft == 0
                    val occupancy = (pub.playerCount.toFloat() / pub.maxPlayers.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

                    com.boost.classic.ui.components.SettingsParchmentCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = pub.roomName?.takeIf { it.isNotBlank() } ?: "${pub.hostName}'s Table",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        color = InkBrown,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        BoostIcons.Crown(size = 14.dp)
                                        Text(
                                            text = if (isTamil) "ஹோஸ்ட்: ${pub.hostName}" else "Host: ${pub.hostName}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = WarmBrown
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PaperLight)
                                        .border(1.2.dp, PaperBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "#${pub.roomCode}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = InkBrown
                                    )
                                }
                            }

                            // Occupancy bar + seats pill
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        BoostIcons.GroupUsers(size = 14.dp)
                                        Text(
                                            text = if (isTamil) "${pub.playerCount}/${pub.maxPlayers} வீரர்கள்" else "${pub.playerCount}/${pub.maxPlayers} Players",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkBrown
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isFull) Color(0xFFEEEEEE) else SuccessGreen.copy(alpha = 0.16f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (isFull) {
                                                if (isTamil) "நிரம்பியது" else "FULL"
                                            } else {
                                                if (isTamil) "$seatsLeft இடம் காலி" else "$seatsLeft seats left"
                                            },
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isFull) Color.Gray else SuccessGreen
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { occupancy },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (isFull) Color.Gray else BrightGold,
                                    trackColor = PaperLight
                                )
                            }

                            CartoonButton(
                                onClick = {
                                    if (!isFull && !isLoading) {
                                        viewModel.joinRoom(pub.roomCode, displayName)
                                    }
                                },
                                enabled = !isFull && !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = BrightGold,
                                contentColor = InkBrown
                            ) {
                                Text(
                                    text = if (isLoading) {
                                        if (isTamil) "இணைகிறது..." else "Joining..."
                                    } else if (isFull) {
                                        if (isTamil) "அறை நிரம்பியது" else "Room Full"
                                    } else {
                                        if (isTamil) "அறையில் இணைக" else "JOIN TABLE"
                                    },
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = InkBrown
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }
}
