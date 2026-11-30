package com.boost.classic.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
    val myPlayerId by viewModel.myPlayerId.collectAsState()

    var displayName by remember { 
        mutableStateOf(prefs.getString("display_name", "Player 1") ?: "Player 1") 
    }
    val defaultUrl = "https://boost-native-android-project.onrender.com"
    var serverUrlInput by remember { 
        val raw = prefs.getString("server_url", null)
        val validUrl = if (raw.isNullOrBlank() || raw.contains("192.168.") || raw.contains("boost-classic-backend")) {
            defaultUrl
        } else {
            raw
        }
        mutableStateOf(validUrl) 
    }
    var isServerConnected by remember { mutableStateOf<Boolean?>(null) }
    var showServerDialog by remember { mutableStateOf(false) }
    var isTestingConnection by remember { mutableStateOf(false) }
    var testStatusMessage by remember { mutableStateOf<String?>(null) }
    var testSuccess by remember { mutableStateOf<Boolean?>(null) }
    var joinCodeInput by remember { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf<String?>(null) }

    // Initialize with live cloud server URL and check health
    LaunchedEffect(Unit) {
        val raw = prefs.getString("server_url", null)
        val targetUrl = if (raw.isNullOrBlank() || raw.contains("192.168.") || raw.contains("boost-classic-backend")) {
            prefs.edit().putString("server_url", defaultUrl).apply()
            defaultUrl
        } else {
            raw
        }
        serverUrlInput = targetUrl
        viewModel.setServerUrl(targetUrl)
        viewModel.checkConnection(targetUrl) { success, _ ->
            isServerConnected = success
        }
    }

    val myPlayer = publicState?.players?.find { it.id == myPlayerId }
    val isReady = myPlayer?.isReady ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .padding(18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Navigation Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    viewModel.leaveRoom()
                    onBack()
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Text("← " + if (isTamil) "முதன்மைப் பக்கம்" else "HOME", color = WarmBrown, fontWeight = FontWeight.Bold)
            }

            Surface(
                onClick = {
                    testStatusMessage = null
                    testSuccess = null
                    showServerDialog = true
                },
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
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
                            .background(
                                when (isServerConnected) {
                                    true -> SuccessGreen
                                    false -> ErrorRed
                                    null -> GoldenYellow
                                }
                            )
                    )
                    Text(
                        text = when (isServerConnected) {
                            true -> if (isTamil) "ஆன்லைன் (இணைக்கப்பட்டது)" else "ONLINE (Connected)"
                            false -> if (isTamil) "சர்வர் இல்லை (OFFLINE)" else "SERVER OFFLINE"
                            null -> if (isTamil) "சரிபார்க்கிறது..." else "CONNECTING..."
                        },
                        color = InkBrown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text("⚙️", fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (roomCode == null) {
            // Not in room yet -> Create or Join
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = { viewModel.createRoom(displayName) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmBrown),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isTamil) "புதிய அறை உருவாக்கு (CREATE ROOM)" else "Create Online Room",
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
                        enabled = joinCodeInput.length == 6,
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
                        text = if (isTamil) "அறை குறியீடு (ROOM CODE)" else "ONLINE ROOM CODE",
                        fontSize = 11.sp,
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
                        text = if (isTamil) "நண்பர்களிடம் இந்த குறியீட்டைக் கொடுத்து இணையச் சொல்லுங்கள் (3-10 வீரர்கள்)" else "Share this 6-character code with friends on any phone (3–10 players)",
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
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Join my BOOST Classic game!")
                                    putExtra(Intent.EXTRA_TEXT, "Join my BOOST Classic online game! Room Code: $code")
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

            Spacer(Modifier.height(14.dp))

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
                                text = "${idx + 1}. ${p.displayName}" + (if (isMe) " (You)" else ""),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = InkBrown
                            )
                            Text(
                                text = if (p.isReady) "READY ✓" else "WAITING...",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = if (p.isReady) SuccessGreen else Color.Gray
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
                Button(
                    onClick = { viewModel.toggleReady(!isReady) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isReady) SuccessGreen else WarmBrown
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (isReady) (if (isTamil) "தயார் ✓" else "READY ✓") else (if (isTamil) "தயாராகுங்கள்" else "SET READY"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                if (isHost) {
                    Button(
                        onClick = { viewModel.startMatch() },
                        enabled = players.size >= 3,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isTamil) "தொடங்கு (${players.size}/3+)" else "START MATCH",
                            color = InkBrown,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.08f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed.copy(alpha = 0.3f))
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        text = "⚠️ " + (errorMessage ?: ""),
                        color = ErrorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            testStatusMessage = null
                            testSuccess = null
                            showServerDialog = true
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "⚙️ " + (if (isTamil) "சர்வர் முகவரியை மாற்று" else "Configure Server URL"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown
                        )
                    }
                }
            }
        }
    }

    // Server Settings Dialog
    if (showServerDialog) {
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = {
                Text(
                    text = "⚙️ " + if (isTamil) "மல்டிபிளேயர் சர்வர் இணைப்பு" else "Multiplayer Server Connection",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBrown
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isTamil) "சர்வர் முகவரி (URL / IP):" else "Backend Server Address (URL / IP):",
                        fontSize = 12.sp,
                        color = WarmBrown,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = serverUrlInput,
                        onValueChange = { 
                            serverUrlInput = it 
                            testStatusMessage = null
                            testSuccess = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("e.g. https://boost-native-android-project.onrender.com") },
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                isTestingConnection = true
                                testStatusMessage = null
                                testSuccess = null
                                viewModel.checkConnection(serverUrlInput) { success, msg ->
                                    isTestingConnection = false
                                    testSuccess = success
                                    testStatusMessage = msg
                                    if (success) {
                                        isServerConnected = true
                                    }
                                }
                            },
                            enabled = !isTestingConnection && serverUrlInput.isNotBlank(),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                text = if (isTestingConnection) "Testing..." else "⚡ Test Connection",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmBrown
                            )
                        }

                        if (testStatusMessage != null) {
                            Text(
                                text = (if (testSuccess == true) "● " else "✕ ") + (testStatusMessage ?: ""),
                                color = if (testSuccess == true) SuccessGreen else ErrorRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Quick Presets:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                serverUrlInput = "http://192.168.0.172:8085"
                                testStatusMessage = null
                                testSuccess = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(32.dp)
                        ) {
                            Text("Local PC (192.168.0.172)", fontSize = 9.sp, color = InkBrown, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                serverUrlInput = "https://boost-native-android-project.onrender.com"
                                testStatusMessage = null
                                testSuccess = null
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(32.dp)
                        ) {
                            Text("Cloud (Render)", fontSize = 9.sp, color = WarmBrown, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = serverUrlInput.trim()
                        prefs.edit().putString("server_url", trimmed).apply()
                        viewModel.setServerUrl(trimmed)
                        viewModel.checkConnection(trimmed) { success, _ ->
                            isServerConnected = success
                        }
                        showServerDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarmBrown),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isTamil) "சேமி & இணை" else "Save & Connect", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showServerDialog = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isTamil) "ரத்து" else "Cancel", color = Color.Gray)
                }
            }
        )
    }
}
