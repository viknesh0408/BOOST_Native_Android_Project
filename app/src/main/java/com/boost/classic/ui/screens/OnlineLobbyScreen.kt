package com.boost.classic.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.data.network.PublicPlayer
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
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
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
    var customActorsText by remember { mutableStateOf("") }
    var showCustomActors by remember { mutableStateOf(false) }
    var isPublicRoom by remember { mutableStateOf(false) }
    var publicRoomName by remember { mutableStateOf("") }
    var selectedMatchCount by remember { mutableIntStateOf(5) }
    var copiedNotice by remember { mutableStateOf<String?>(null) }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        // Top Navigation Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    if (roomCode != null) {
                        showLeaveConfirm = true
                    } else {
                        viewModel.leaveRoom()
                        onBack()
                    }
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Text(
                    text = "← " + if (isTamil) "முதன்மைப் பக்கம்" else "HOME",
                    color = WarmBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isServerConnected) SuccessGreen.copy(alpha = 0.12f) else Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isServerConnected) SuccessGreen else GoldenYellow)
                    )
                    Text(
                        text = if (isServerConnected) {
                            if (isTamil) "இணைக்கப்பட்டது" else "CONNECTED"
                        } else {
                            if (isTamil) "இணைக்கிறது..." else "CONNECTING..."
                        },
                        color = if (isServerConnected) SuccessGreen else WarmBrown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        LaunchedEffect(roomCode) {
            if (!roomCode.isNullOrBlank()) {
                com.boost.classic.ui.components.SettingsPrefs.setLastRoomCode(context, roomCode)
            }
        }

        if (roomCode == null) {
            var rejoinableCode by remember {
                mutableStateOf(com.boost.classic.ui.components.SettingsPrefs.getLastRoomCode(context))
            }
            if (rejoinableCode != null) {
                CartoonCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = Color(0xFFFFF4D2),
                    borderColor = InkBrown,
                    cornerRadius = 16.dp,
                    shadowOffset = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isTamil) "🔄 முந்தைய அறை: $rejoinableCode" else "🔄 Rejoin Room: $rejoinableCode",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = InkBrown
                            )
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
                                    .background(Color.White)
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

            // Not in room yet -> Create or Join
            CartoonCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.White,
                cornerRadius = 20.dp
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        text = if (isTamil) "உங்கள் பெயர்" else "Your Display Name",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = WarmBrown
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { 
                            displayName = it
                            prefs.edit().putString("display_name", it).apply()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(10.dp))

                    TextButton(
                        onClick = { showCustomActors = !showCustomActors },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = (if (showCustomActors) "▼ " else "▶ ") +
                                (if (isTamil) "விருப்ப நடிகர்கள் (Custom Actors)" else "Custom Actors (Optional)"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown
                        )
                    }

                    if (showCustomActors) {
                        val savedPacks = remember { com.boost.classic.ui.components.PlayerStatsPrefs.getCustomSlipPacks(context) }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            com.boost.classic.ui.components.ActorThemePacks.packs.forEach { pack ->
                                OutlinedButton(
                                    onClick = { customActorsText = pack.actors.joinToString("\n") },
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${pack.icon} ${if (isTamil) pack.titleTa else pack.titleEn}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmBrown,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (savedPacks.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                savedPacks.forEach { pack ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(PaperBeige)
                                            .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                            .clickable { customActorsText = pack.actors.joinToString("\n") }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "⭐ ${pack.name}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkBrown
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = customActorsText,
                            onValueChange = { customActorsText = it },
                            modifier = Modifier.fillMaxWidth().height(92.dp),
                            placeholder = { Text(if (isTamil) "வரிக்கு ஒரு பெயர் (Ajith, Vijay...)" else "1 actor per line (e.g. Ajith, Vijay...)", fontSize = 12.sp) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTamil) "🏆 மொத்த ஆட்டங்கள்" else "🏆 Number of Matches",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown
                        )
                        Text(
                            text = if (isTamil) "$selectedMatchCount ஆட்டங்கள்" else "$selectedMatchCount Matches",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldenYellow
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

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTamil) "🌐 பொது அறை (எவரும் இணையலாம்)" else "🌐 Public Room (Open Match)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown
                        )
                        Switch(
                            checked = isPublicRoom,
                            onCheckedChange = { isPublicRoom = it }
                        )
                    }

                    if (isPublicRoom) {
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = publicRoomName,
                            onValueChange = { if (it.length <= 28) publicRoomName = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(if (isTamil) "அறையின் பெயர் (எ.கா. Chennai Boys)" else "Room Name (e.g. Chennai Boys)", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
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
                        containerColor = WarmBrown,
                        height = 52.dp
                    ) {
                        Text(
                            text = if (isLoading) {
                                if (isTamil) "தயவுசெய்து காத்திருக்கவும்..." else "Please wait..."
                            } else {
                                if (isTamil) "புதிய அறை உருவாக்கு (CREATE ROOM)" else "Create Online Room"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = if (isTamil) "அல்லது அறை குறியீட்டுடன் இணையவும்" else "Or Join Existing Room",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = WarmBrown
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = joinCodeInput,
                        onValueChange = { if (it.length <= 6) joinCodeInput = it.uppercase() },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. B7X2K9") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { viewModel.joinRoom(joinCodeInput, displayName) },
                        enabled = joinCodeInput.length == 6 && !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isTamil) "அறையில் இணை (JOIN ROOM)" else "Join Room",
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTamil) "🌐 திறந்த பொது அறைகள்" else "🌐 Open Public Rooms",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = InkBrown
                        )
                        TextButton(
                            onClick = { viewModel.refreshPublicRooms() },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(if (isTamil) "↻ புதுப்பி" else "↻ Refresh", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = WarmBrown)
                        }
                    }

                    if (publicRooms.isEmpty()) {
                        Text(
                            text = if (isTamil) "தற்போது பொது அறைகள் இல்லை." else "No open public rooms right now.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    } else {
                        Spacer(Modifier.height(6.dp))
                        publicRooms.forEach { pub ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PaperBeige.copy(alpha = 0.45f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pub.roomName?.takeIf { it.isNotBlank() } ?: "${pub.hostName}'s Room",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = InkBrown
                                    )
                                    Text(
                                        text = "${pub.hostName} • ${pub.roomCode} • ${pub.playerCount}/${pub.maxPlayers} players",
                                        fontSize = 11.sp,
                                        color = WarmBrown
                                    )
                                }
                                Button(
                                    onClick = { viewModel.joinRoom(pub.roomCode, displayName) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text(if (isTamil) "இணை" else "JOIN", fontSize = 11.sp, fontWeight = FontWeight.Black, color = InkBrown)
                                }
                            }
                        }
                    }
                }
            }

            val recentPlayers = remember { com.boost.classic.ui.components.PlayerStatsPrefs.getRecentPlayers(context) }
            if (recentPlayers.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            text = if (isTamil) "👥 சமீபத்தில் ஆடியவர்கள்" else "👥 Recent Online Players",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = WarmBrown
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            recentPlayers.forEach { name ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(PaperLight)
                                        .border(1.dp, InkBrown.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "👤 $name",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkBrown
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // In room -> Lobby
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    Modifier.padding(20.dp),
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
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = roomCode ?: "",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp,
                        color = GoldenYellow
                    )
                    Text(
                        text = if (isTamil) "நண்பர்களிடம் இந்த குறியீட்டைக் கொடுத்து இணையச் சொல்லுங்கள் (3-10 வீரர்கள்) • 🏆 ${publicState?.totalMatches ?: 5} ஆட்டங்கள்" else "Share this 6-character code with friends (3–10 players) • 🏆 ${publicState?.totalMatches ?: 5} Matches",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(12.dp))

                    // Share Room Code buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                val code = roomCode ?: ""
                                clipboardManager.setText(AnnotatedString(code))
                                copiedNotice = "Code Copied!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PaperBeige),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("📋 Copy Code", fontSize = 12.sp, color = InkBrown, fontWeight = FontWeight.Bold)
                        }

                        Button(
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
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("📤 Share Invite", fontSize = 12.sp, color = InkBrown, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (copiedNotice != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(copiedNotice ?: "", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTamil) "இணைந்துள்ள வீரர்கள் (${players.size}/10)" else "Players In Room (${players.size}/10)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = InkBrown
                        )
                        Text(
                            text = "● $connectionStatus",
                            color = if (connectionStatus == "Connected") SuccessGreen else Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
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
                            Text(
                                text = "${idx + 1}. " + (if (p.isBot) "🤖 " else "") + p.displayName + (if (isMe) " (You)" else ""),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = InkBrown,
                                modifier = Modifier.weight(1f)
                            )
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
                                if (isHost && !isMe) {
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

                    if (isHost && players.size < 10) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.addBot() },
                            modifier = Modifier.fillMaxWidth().requiredHeight(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isTamil) "🤖 போட் வீரரைச் சேர் (Add Bot)" else "🤖 Add AI Bot Player",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = WarmBrown
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Ready & Start Controls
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

        if (isLoading || (!isServerConnected && roomCode == null && errorMessage.isNullOrBlank())) {
            Spacer(Modifier.height(14.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = GoldenYellow.copy(alpha = 0.16f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldenYellow.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = WarmBrown
                    )
                    Text(
                        text = if (isLoading) {
                            if (isTamil) "சர்வர் தயாராகிறது, தயவுசெய்து காத்திருக்கவும்..." else "Preparing server, please wait..."
                        } else {
                            if (isTamil) "ஆன்லைன் சர்வர் இணைக்கப்படுகிறது, காத்திருக்கவும்..." else "Server is waking up, please wait a moment..."
                        },
                        color = InkBrown,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else if (!errorMessage.isNullOrBlank()) {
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
