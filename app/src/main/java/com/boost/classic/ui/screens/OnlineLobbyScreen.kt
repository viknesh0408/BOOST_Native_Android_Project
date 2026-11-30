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
    val coroutineScope = rememberCoroutineScope()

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
    var joinCodeInput by remember { mutableStateOf("") }
    var serverUrlInput by remember { 
        mutableStateOf(prefs.getString("server_url", "http://192.168.0.172:8085") ?: "http://192.168.0.172:8085") 
    }
    var showServerConfig by remember { mutableStateOf(false) }
    var isCheckingConnection by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<String?>(null) }
    var testSuccess by remember { mutableStateOf<Boolean?>(null) }
    var copiedNotice by remember { mutableStateOf<String?>(null) }

    // Initialize ViewModel with saved server URL
    LaunchedEffect(Unit) {
        viewModel.setServerUrl(serverUrlInput)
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
        // Top Navigation & Server Switch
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
            TextButton(
                onClick = { showServerConfig = !showServerConfig },
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Text(
                    (if (showServerConfig) "▲ " else "🌐 ") + (if (isTamil) "சர்வர் அமைப்பு" else "ONLINE SERVER"),
                    color = WarmBrown,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Online Server Configuration Banner / Card
        AnimatedVisibility(visible = showServerConfig) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(18.dp),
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
                            text = if (isTamil) "மல்டிபிளேயர் சர்வர் இணைப்பு" else "Online Multiplayer Server",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = WarmBrown
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SuccessGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "4G/5G / Internet",
                                fontSize = 10.sp,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isTamil) 
                            "வெவ்வேறு இணையம் (4G, 5G, பிற Wi-Fi) வழியாக விளையாட பொது URL-ஐ உள்ளிடவும்." 
                            else "To play across different networks (4G/5G, mobile data, any Wi-Fi), enter the public server URL.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = serverUrlInput,
                            onValueChange = {
                                serverUrlInput = it
                                viewModel.setServerUrl(it)
                                prefs.edit().putString("server_url", it).apply()
                                testResult = null
                                testSuccess = null
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            placeholder = { Text("https://... or URL", fontSize = 11.sp) }
                        )

                        Button(
                            onClick = {
                                val clip = clipboardManager.getText()?.text
                                if (!clip.isNullOrBlank()) {
                                    serverUrlInput = clip.trim()
                                    viewModel.setServerUrl(clip.trim())
                                    prefs.edit().putString("server_url", clip.trim()).apply()
                                    testResult = null
                                    testSuccess = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PaperBeige),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("📋 Paste", fontSize = 11.sp, color = InkBrown, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Connection test button & indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                isCheckingConnection = true
                                testResult = null
                                testSuccess = null
                                viewModel.checkConnection(serverUrlInput) { success, msg ->
                                    isCheckingConnection = false
                                    testSuccess = success
                                    testResult = msg
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                if (isCheckingConnection) "Testing..." else "⚡ Test Connection",
                                fontSize = 11.sp,
                                color = WarmBrown,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (testResult != null) {
                            Text(
                                text = (if (testSuccess == true) "● " else "✕ ") + (testResult ?: ""),
                                color = if (testSuccess == true) SuccessGreen else ErrorRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))

                    Text("Presets:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = {
                                serverUrlInput = "http://192.168.0.172:8085"
                                viewModel.setServerUrl("http://192.168.0.172:8085")
                                prefs.edit().putString("server_url", "http://192.168.0.172:8085").apply()
                                testResult = null
                                testSuccess = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Local PC (192.168.0.172)", fontSize = 10.sp, color = InkBrown, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                serverUrlInput = "http://10.0.2.2:8085"
                                viewModel.setServerUrl("http://10.0.2.2:8085")
                                prefs.edit().putString("server_url", "http://10.0.2.2:8085").apply()
                                testResult = null
                                testSuccess = null
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Emulator (10.0.2.2)", fontSize = 10.sp, color = WarmBrown)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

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
            Text(
                text = errorMessage ?: "",
                color = ErrorRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
