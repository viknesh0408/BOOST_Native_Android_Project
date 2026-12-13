package com.boost.classic.ui.screens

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.core.engine.GamePhase
import com.boost.classic.core.engine.GameState
import com.boost.classic.core.engine.Player
import com.boost.classic.ui.components.BoostTokenBadge
import com.boost.classic.ui.components.BoostTokenInHandCard
import com.boost.classic.ui.components.CartoonButton
import com.boost.classic.ui.components.CartoonCard
import com.boost.classic.ui.components.ConfirmLeaveDialog
import com.boost.classic.ui.components.FoldedCardView
import com.boost.classic.ui.components.GameNoticeBanner
import com.boost.classic.ui.components.HandStackPileView
import com.boost.classic.ui.components.PlayerTurnInfo
import com.boost.classic.ui.components.PlayerTurnStrip
import com.boost.classic.ui.components.SoundEffects
import com.boost.classic.ui.components.cartoonSurface
import com.boost.classic.ui.components.triggerBoostShoutVibration
import com.boost.classic.ui.components.triggerStackTapVibration
import com.boost.classic.ui.components.triggerTurnVibration
import com.boost.classic.ui.i18n.BoostStrings
import com.boost.classic.ui.theme.*
import com.boost.classic.viewmodel.LocalGameViewModel

// ─────────────────────────────────────────────────────────────────────────────
//  Screen 3: Local Game Setup
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun LocalSetupScreen(
    viewModel: LocalGameViewModel,
    onStartGame: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isTamil by viewModel.isTamil.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var playerCount by remember { mutableIntStateOf(3) }
    var matchCount by remember { mutableIntStateOf(1) }
    var playerNamesText by remember {
        mutableStateOf("Player 1\nPlayer 2\nPlayer 3")
    }
    var actorNamesText by remember {
        mutableStateOf(viewModel.defaultTamilActors.take(3).joinToString("\n"))
    }
    var savedPacks by remember { mutableStateOf(com.boost.classic.ui.components.PlayerStatsPrefs.getCustomSlipPacks(context)) }
    var showSavePackDialog by remember { mutableStateOf(false) }
    var newPackName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Text(
                    text = "← " + if (isTamil) "பின்னால்" else "BACK",
                    color = WarmBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Text(
                text = BoostStrings.setupTitle(isTamil),
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = InkBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = { viewModel.toggleLanguage() },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Text(
                    text = BoostStrings.languageToggle(isTamil),
                    color = WarmBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Player count selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BoostStrings.playerCount(isTamil, playerCount),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = InkBrown
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PaperBeige)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$playerCount PLAYERS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = WarmBrown
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Slider(
                    value = playerCount.toFloat(),
                    onValueChange = {
                        val newCount = it.toInt()
                        if (newCount != playerCount) {
                            playerCount = newCount
                            val currentPlayers = playerNamesText.lines().map { l -> l.trim() }.filter { l -> l.isNotEmpty() }
                            val newPlayerLines = (1..playerCount).map { i ->
                                currentPlayers.getOrNull(i - 1) ?: "Player $i"
                            }
                            playerNamesText = newPlayerLines.joinToString("\n")

                            val currentActors = actorNamesText.lines().map { l -> l.trim() }.filter { l -> l.isNotEmpty() }
                            val newActorLines = (0 until playerCount).map { i ->
                                currentActors.getOrNull(i) ?: viewModel.defaultTamilActors.getOrElse(i) { "Actor ${i + 1}" }
                            }
                            actorNamesText = newActorLines.joinToString("\n")
                        }
                    },
                    valueRange = 3f..10f,
                    steps = 6,
                    colors = SliderDefaults.colors(thumbColor = WarmBrown, activeTrackColor = GoldenYellow)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("3 Min", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("10 Max", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Match Count selector (Tournament / Series)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BoostStrings.matchCountLabel(isTamil, matchCount),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = InkBrown
                    )
                    Text(
                        text = if (matchCount == 1) "Single Match" else "$matchCount Matches Series",
                        color = GoldenYellow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 3, 5, 10).forEach { count ->
                        val isSelected = matchCount == count
                        Button(
                            onClick = { matchCount = count },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) WarmBrown else PaperLight
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "$count",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = if (isSelected) Color.White else InkBrown
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Player Names Input
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = BoostStrings.playerNamesLabel(isTamil),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = WarmBrown
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = playerNamesText,
                    onValueChange = { playerNamesText = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Actor Names Input & Preset
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BoostStrings.actorNamesLabel(isTamil),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = WarmBrown
                    )
                    TextButton(
                        onClick = { showSavePackDialog = true },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text(
                            text = if (isTamil) "💾 சேமி" else "💾 Save Pack",
                            color = WarmBrown,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
                Text(
                    text = if (isTamil) "தேவையான நடிகர்கள்: குறைந்தது $playerCount பெயர்கள் (3 சீட்டுகள்/நடிகர்)" else "Required: At least $playerCount names (3 identical folded slips each)",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.boost.classic.ui.components.ActorThemePacks.packs.forEach { pack ->
                        OutlinedButton(
                            onClick = { actorNamesText = pack.actors.take(playerCount).joinToString("\n") },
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
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        savedPacks.forEach { pack ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PaperBeige)
                                    .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                    .clickable { actorNamesText = pack.actors.take(playerCount.coerceAtLeast(pack.actors.size)).joinToString("\n") }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "⭐ ${pack.name}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkBrown
                                )
                                Text(
                                    text = "✕",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = WarmBrown,
                                    modifier = Modifier.clickable {
                                        com.boost.classic.ui.components.PlayerStatsPrefs.deleteCustomSlipPack(context, pack.id)
                                        savedPacks = com.boost.classic.ui.components.PlayerStatsPrefs.getCustomSlipPacks(context)
                                    }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = actorNamesText,
                    onValueChange = { actorNamesText = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            GameNoticeBanner(
                message = errorMessage ?: ""
            )
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = {
                val pNames = playerNamesText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                val aNames = actorNamesText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                viewModel.startTournament(pNames, aNames, matchCount)
                onStartGame()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WarmBrown),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = BoostStrings.startGame(isTamil),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }

        Spacer(Modifier.height(16.dp))
    }

    if (showSavePackDialog) {
        AlertDialog(
            onDismissRequest = { showSavePackDialog = false },
            containerColor = LightCream,
            title = {
                Text(
                    text = if (isTamil) "தனிப்பயன் தொகுப்பை சேமி" else "Save Custom Slip Pack",
                    fontWeight = FontWeight.Black,
                    color = InkBrown
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isTamil) "இந்த பெயர்களின் தொகுப்புக்கு ஒரு பெயர் கொடுக்கவும்:" else "Give this list of names a pack name to reuse in Local & Online games:",
                        fontSize = 12.sp,
                        color = WarmBrown
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPackName,
                        onValueChange = { if (it.length <= 24) newPackName = it },
                        singleLine = true,
                        placeholder = { Text(if (isTamil) "எ.கா. நண்பர்கள் / IPL" else "e.g. Friends / IPL") },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val actors = actorNamesText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                        com.boost.classic.ui.components.PlayerStatsPrefs.saveCustomSlipPack(context, newPackName, actors)
                        savedPacks = com.boost.classic.ui.components.PlayerStatsPrefs.getCustomSlipPacks(context)
                        newPackName = ""
                        showSavePackDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow)
                ) {
                    Text(if (isTamil) "சேமி" else "SAVE", color = InkBrown, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePackDialog = false }) {
                    Text(if (isTamil) "ரத்து" else "CANCEL", color = WarmBrown, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Screen 5: Privacy Handoff Shield
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun PrivacyHandoffView(
    state: GameState,
    isTamil: Boolean,
    onReveal: () -> Unit
) {
    val context = LocalContext.current
    val currentPlayer = state.getCurrentPlayer()

    LaunchedEffect(state.currentTurnPlayerIndex, state.roundNumber) {
        triggerTurnVibration(context)
        SoundEffects.playTurnAlert(context)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "shieldPulse")
    val lockScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue  = 1.05f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lockScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0D0603), DeepBrown, Color(0xFF24150B))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(lockScale)
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🔒", fontSize = 52.sp)
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = BoostStrings.passPhoneTo(isTamil, currentPlayer.name),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = GoldenYellow,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = BoostStrings.privacyWarning(isTamil),
                fontSize = 13.sp,
                color = LightCream.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(36.dp))
            CartoonButton(
                onClick = onReveal,
                modifier = Modifier.fillMaxWidth(),
                containerColor = GoldenYellow,
                contentColor = InkBrown,
                height = 56.dp
            ) {
                Text(
                    text = BoostStrings.revealHandButton(isTamil, currentPlayer.name),
                    color = InkBrown,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Screen 6: Active Local Gameplay
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun LocalGameplayScreen(
    viewModel: LocalGameViewModel,
    state: GameState,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val isTamil by viewModel.isTamil.collectAsState()
    val selectedCardId by viewModel.selectedCardId.collectAsState()
    val isBoostTokenSelected by viewModel.isBoostTokenSelected.collectAsState()
    val tournamentState by viewModel.tournamentState.collectAsState()
    val currentPlayer = state.getCurrentPlayer()
    val boostTokenHolder = state.getBoostTokenHolder()
    val isBoostTokenHolder = boostTokenHolder.id == currentPlayer.id
    val nextPlayer = state.players[(state.currentTurnPlayerIndex + 1) % state.totalPlayers]
    val canShoutBoost = !state.isBoostShoutLocked() && currentPlayer.hasThreeMatchingCards()
    val hasMatchWhileTokenLocked = state.isBoostShoutLocked() && currentPlayer.hasThreeMatchingCards()
    var showExitConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(TableFeltTop, TableFeltDeep)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // Dark Wood Top Game HUD Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(HudWoodTop, HudWoodDeep)))
                .border(1.5.dp, BrightGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        if (tournamentState.totalMatches > 1) {
                            Text(
                                text = "🏆 " + BoostStrings.matchProgress(isTamil, tournamentState.currentMatchNumber, tournamentState.totalMatches),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = BrightGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isTamil) "${BoostStrings.roundLabel(isTamil, state.roundNumber)} • சுற்றில்: ${state.passesCompletedInCurrentRound}/${state.totalPlayers}" else "${BoostStrings.roundLabel(isTamil, state.roundNumber)} • Passes: ${state.passesCompletedInCurrentRound}/${state.totalPlayers}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LightCream.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = "⚡ " + BoostStrings.roundLabel(isTamil, state.roundNumber).uppercase(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = BrightGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isTamil) "சுற்று முன்னேற்றம்: ${state.passesCompletedInCurrentRound}/${state.totalPlayers}" else "Passes in Round: ${state.passesCompletedInCurrentRound}/${state.totalPlayers}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LightCream.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    var soundEnabled by remember { mutableStateOf(com.boost.classic.ui.components.SettingsPrefs.isSoundEnabled(context)) }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (soundEnabled) BrightGold.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f))
                                .border(1.dp, if (soundEnabled) BrightGold.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                .clickable {
                                    soundEnabled = !soundEnabled
                                    com.boost.classic.ui.components.SettingsPrefs.setSoundEnabled(context, soundEnabled)
                                    if (soundEnabled) SoundEffects.playButtonTap(context)
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (soundEnabled) "🎵 SFX" else "🔇 SFX",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (soundEnabled) BrightGold else Color.LightGray,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ErrorRed.copy(alpha = 0.25f))
                                .border(1.dp, ErrorRed.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                .clickable { showExitConfirm = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isTamil) "வெளியேறு" else "EXIT",
                                color = Color(0xFFFFD6D3),
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Round pass progress bar
                LinearProgressIndicator(
                    progress = { state.passesCompletedInCurrentRound.toFloat() / state.totalPlayers },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = BrightGold,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Rotating BOOST Token Card
        BoostTokenBadge(
            holderName = boostTokenHolder.name,
            roundNumber = state.roundNumber,
            isTamil = isTamil,
            isLocked = state.isBoostTokenLocked()
        )

        Spacer(Modifier.height(10.dp))

        // Active Players Turn Strip
        PlayerTurnStrip(
            players = state.players.mapIndexed { idx, p ->
                PlayerTurnInfo(
                    id = p.id,
                    name = p.name,
                    isMe = idx == state.currentTurnPlayerIndex
                )
            },
            currentTurnIndex = state.currentTurnPlayerIndex,
            boostTokenHolderIndex = state.boostTokenHolderIndex,
            isTamil = isTamil,
            darkSurface = true
        )

        Spacer(Modifier.height(10.dp))

        // Recessed Felt Card Hand Tray
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(TableFeltTray)
                .border(1.5.dp, BrightGold.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "🃏 " + BoostStrings.privateCardsTitle(isTamil, currentPlayer.name),
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = LightCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = BoostStrings.selectCardToPass(isTamil),
                            fontSize = 11.sp,
                            color = BrightGold.copy(alpha = 0.85f)
                        )
                    }

                    if (isBoostTokenHolder) {
                        val isLocked = state.isBoostTokenLocked()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isLocked) Color.Black.copy(alpha = 0.35f) else BrightGold.copy(alpha = 0.22f))
                                .border(1.dp, if (isLocked) Color.White.copy(alpha = 0.25f) else BrightGold, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "☕ " + (if (isLocked) (if (isTamil) "🔒 பூட்டு" else "🔒 LOCKED") else (if (isTamil) "🔓 திறப்பு" else "🔓 UNLOCKED")),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isLocked) Color.LightGray else BrightGold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                if (isBoostTokenHolder) {
                    Spacer(Modifier.height(10.dp))
                    BoostTokenInHandCard(
                        roundNumber = state.roundNumber,
                        isSelected = isBoostTokenSelected,
                        isTamil = isTamil,
                        isSelectable = !state.isBoostTokenLocked(),
                        isLocked = state.isBoostTokenLocked(),
                        onClick = {
                            SoundEffects.playCardSelect(context)
                            viewModel.toggleBoostTokenSelection()
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Cards Row (Responsive for 3 or 4 cards in hand)
                val isHoldingFour = currentPlayer.cards.size >= 4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (isHoldingFour) 6.dp else 10.dp)
                ) {
                    currentPlayer.cards.forEach { card ->
                        FoldedCardView(
                            card = card,
                            isSelected = selectedCardId == card.id,
                            modifier = Modifier.weight(1f),
                            compact = isHoldingFour,
                            isSelectable = true,
                            isFolded = false,
                            onClick = {
                                SoundEffects.playCardSelect(context)
                                viewModel.selectCard(card.id)
                            }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Pass Card / Token Clockwise Button
                val isHoldingToken = isBoostTokenHolder
                val isPassEnabled = selectedCardId != null || (isHoldingToken && isBoostTokenSelected)

                val passButtonText = when {
                    isHoldingToken && isBoostTokenSelected ->
                        if (isTamil) "☕ BOOST டோக்கனை ${nextPlayer.name}-க்கு அனுப்பு"
                        else "☕ Pass BOOST Token to ${nextPlayer.name}"

                    selectedCardId != null && isHoldingToken ->
                        if (isTamil) "சீட்டை ${nextPlayer.name}-க்கு அனுப்பு (☕ BOOST டோக்கன் கைவசம்)"
                        else "Pass Card to ${nextPlayer.name} (Keep ☕ BOOST in hand)"

                    else ->
                        BoostStrings.passCardButton(isTamil, nextPlayer.name)
                }

                CartoonButton(
                    onClick = {
                        SoundEffects.playPassCard(context)
                        viewModel.passSelectedCard()
                    },
                    enabled = isPassEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isHoldingToken && isBoostTokenSelected) GoldenYellow else WarmBrown,
                    contentColor = if (isHoldingToken && isBoostTokenSelected) InkBrown else Color.White,
                    height = 54.dp
                ) {
                    Text(
                        text = passButtonText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // BOOST Shout Button (Locked only during Round 1 of the match)
                if (canShoutBoost) {
                    Spacer(Modifier.height(12.dp))
                    CartoonButton(
                        onClick = { viewModel.declareBoost(currentPlayer.id) },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = GoldenYellow,
                        contentColor = InkBrown,
                        height = 56.dp
                    ) {
                        Text(
                            text = BoostStrings.iHaveBoost(isTamil),
                            color = InkBrown,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            letterSpacing = 1.sp
                        )
                    }
                } else if (hasMatchWhileTokenLocked) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(GoldenYellow.copy(alpha = 0.2f))
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isTamil) "✨ 3 ஒரே சீட்டுகள் கிடைத்துள்ளன! முதல் சுற்று (Round 1) முடிந்தவுடன் BOOST கூவலாம்!" else "✨ 3 Matching cards! Complete Round 1 to unlock shouting BOOST.",
                            color = InkBrown,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Notice about Round 1 rule
        if (state.roundNumber <= 1) {
            Text(
                text = BoostStrings.round1BoostNotice(isTamil),
                color = GoldenYellow,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
        }

        // Informative note on BOOST rules
        Text(
            text = BoostStrings.boostTokenDescription(isTamil),
            color = Color.Gray,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showExitConfirm) {
        ConfirmLeaveDialog(
            title = if (isTamil) "ஆட்டத்திலிருந்து வெளியேறவா?" else "Exit Match?",
            message = if (isTamil) "தற்போதைய ஆட்டத்திலிருந்து வெளியேற விரும்புகிறீர்களா? ஆட்டத்தின் முன்னேற்றம் அழிக்கப்படும்." else "Are you sure you want to exit the current match? Your progress will be lost.",
            confirmText = if (isTamil) "வெளியேறு" else "EXIT",
            cancelText = if (isTamil) "தொடரவும்" else "STAY",
            onConfirm = {
                showExitConfirm = false
                onExit()
            },
            onDismiss = { showExitConfirm = false }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Screen 7 & 8: BOOST Announcement & Interactive Hand Stacking
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun BoostAnnouncementAndStackingScreen(
    viewModel: LocalGameViewModel,
    state: GameState,
    onViewResults: () -> Unit
) {
    val context = LocalContext.current
    val isTamil by viewModel.isTamil.collectAsState()
    val winner = state.getWinner()
    val remainingPlayers = state.players.filter { it.id !in state.handStackOrder }

    // Vibrate & play celebration fanfare when a player shouts BOOST!
    LaunchedEffect(state.winnerPlayerId) {
        triggerBoostShoutVibration(context)
        SoundEffects.playBoostShout(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Celebration Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF381F0D), Color(0xFF8B4513), Color(0xFFE7A83E))
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🏆", fontSize = 48.sp)
                Text(
                    text = "BOOST!",
                    color = GoldenYellow,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Text(
                    text = winner?.name ?: "Winner",
                    color = LightCream,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = BoostStrings.winnerCollected(isTamil, winner?.name ?: "", state.winningActorName ?: ""),
                    color = LightCream.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Hand Stacking Pile
        HandStackPileView(
            players = state.players,
            handStackOrder = state.handStackOrder
        )

        Spacer(Modifier.height(18.dp))

        // Hand stacking controls for remaining players
        if (remainingPlayers.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = BoostStrings.stackHandsInstructions(isTamil),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = WarmBrown
                    )
                    Spacer(Modifier.height(12.dp))

                    remainingPlayers.forEach { player ->
                        Button(
                            onClick = {
                                triggerStackTapVibration(context)
                                SoundEffects.playHandStack(context)
                                viewModel.submitHandStack(player.id)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "✋ ${player.name} – " + BoostStrings.stackHandButton(isTamil),
                                color = InkBrown,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = onViewResults,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarmBrown),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = BoostStrings.showFinalResults(isTamil),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Screen 9: Results & Multi-Match Tournament Scoreboard
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ResultsScreen(
    state: GameState,
    tournamentState: com.boost.classic.core.engine.TournamentState,
    isTamil: Boolean,
    onNextMatch: () -> Unit,
    onPlayAgain: () -> Unit,
    onReturnHome: () -> Unit
) {
    val rankedPlayers = state.getRankedPlayers()
    val leaderboard = tournamentState.getLeaderboard()
    val isMultiMatch = tournamentState.totalMatches > 1
    val isFinished = tournamentState.isTournamentFinished || !isMultiMatch
    val context = LocalContext.current

    LaunchedEffect(state.winnerPlayerId, tournamentState.currentMatchNumber) {
        val topPts = com.boost.classic.core.engine.TournamentState.calculatePointsForRank(1, state.totalPlayers)
        com.boost.classic.ui.components.PlayerStatsPrefs.recordMatchResult(context, rank = 1, points = topPts)

        // Record Match History once per series (at the end of the final match) using cumulative totals
        if (isFinished) {
            if (isMultiMatch && leaderboard.isNotEmpty()) {
                val champ = leaderboard.first()
                val seriesRankings = leaderboard.mapIndexed { idx, entry ->
                    com.boost.classic.ui.components.MatchPlayerResult(
                        name = entry.playerName,
                        rank = idx + 1,
                        points = entry.totalPoints
                    )
                }
                com.boost.classic.ui.components.PlayerStatsPrefs.recordMatchHistory(
                    context,
                    com.boost.classic.ui.components.MatchHistoryEntry(
                        mode = "LOCAL",
                        myRank = 1,
                        pointsEarned = champ.totalPoints,
                        winnerName = champ.playerName,
                        winningActorName = "${tournamentState.totalMatches}-Match Series",
                        playerCount = state.totalPlayers,
                        matchNumber = tournamentState.totalMatches,
                        totalMatches = tournamentState.totalMatches,
                        rankings = seriesRankings
                    )
                )
            } else {
                val rankings = rankedPlayers.mapIndexed { idx, player ->
                    val rank = idx + 1
                    com.boost.classic.ui.components.MatchPlayerResult(
                        name = player.name,
                        rank = rank,
                        points = com.boost.classic.core.engine.TournamentState.calculatePointsForRank(rank, state.totalPlayers)
                    )
                }
                com.boost.classic.ui.components.PlayerStatsPrefs.recordMatchHistory(
                    context,
                    com.boost.classic.ui.components.MatchHistoryEntry(
                        mode = "LOCAL",
                        myRank = 1,
                        pointsEarned = topPts,
                        winnerName = state.getWinner()?.name ?: rankedPlayers.firstOrNull()?.name ?: "Winner",
                        winningActorName = state.winningActorName,
                        playerCount = state.totalPlayers,
                        matchNumber = tournamentState.currentMatchNumber,
                        totalMatches = tournamentState.totalMatches,
                        rankings = rankings
                    )
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(10.dp))

        // Match Title
        if (isMultiMatch) {
            Text(
                text = "🏆 " + BoostStrings.matchProgress(isTamil, tournamentState.currentMatchNumber, tournamentState.totalMatches) + " " + if (isTamil) "முடிவுகள்" else "Results",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = WarmBrown,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                text = BoostStrings.finalRankingsTitle(isTamil),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = WarmBrown
            )
        }

        Spacer(Modifier.height(12.dp))

        // This Match Finishing Order
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    text = if (isTamil) "இந்த ஆட்டத்தின் தரவரிசை" else "This Match Finish Order",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = WarmBrown
                )
                Spacer(Modifier.height(8.dp))
                rankedPlayers.forEachIndexed { index, player ->
                    val medal = when (index) {
                        0 -> "🥇"
                        1 -> "🥈"
                        2 -> "🥉"
                        else -> "🏅"
                    }
                    val pts = com.boost.classic.core.engine.TournamentState.calculatePointsForRank(index + 1, state.totalPlayers)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (index == 0) GoldenYellow.copy(alpha = 0.15f) else PaperBeige.copy(alpha = 0.3f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = medal, fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = player.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = InkBrown
                            )
                        }
                        Text(
                            text = "+$pts pts",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = WarmBrown
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Tournament Leaderboard Scoreboard Table (revealed only when the series finishes)
        if (isFinished) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BoostStrings.scoreboardTitle(isTamil),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = InkBrown
                    )
                    if (isMultiMatch) {
                        Text(
                            text = "${tournamentState.currentMatchNumber}/${tournamentState.totalMatches}",
                            color = GoldenYellow,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                leaderboard.forEachIndexed { index, score ->
                    val isFirst = index == 0
                    val medal = when (index) {
                        0 -> "👑"
                        1 -> "🥈"
                        2 -> "🥉"
                        else -> "#${index + 1}"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isFirst) GoldenYellow.copy(alpha = 0.25f) else PaperBeige.copy(alpha = 0.4f))
                            .border(if (isFirst) 1.5.dp else 0.5.dp, if (isFirst) GoldenYellow else PaperBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = medal, fontSize = 20.sp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = score.playerName,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = InkBrown
                                )
                                Text(
                                    text = "${score.matchesWon} " + if (isTamil) "வெற்றிகள்" else "wins",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${score.totalPoints} PTS",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = WarmBrown
                            )
                        }
                    }
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PaperBeige.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Text(
                    text = if (isTamil) "⏳ ஆட்டம் ${tournamentState.currentMatchNumber}/${tournamentState.totalMatches} முடிந்தது — மொத்த புள்ளிகள் ஆட்டம் ${tournamentState.totalMatches} முடிந்தவுடன் காட்டப்படும்!" else "⏳ Match ${tournamentState.currentMatchNumber}/${tournamentState.totalMatches} Complete — Overall total scores will be revealed after Match ${tournamentState.totalMatches}!",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmBrown,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                )
            }
        }

        // Tournament Champion Banner if completed
        if (isMultiMatch && isFinished && leaderboard.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            val champ = leaderboard.first()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF381F0D), Color(0xFF8B4513), GoldenYellow)
                        )
                    )
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "👑", fontSize = 36.sp)
                    Text(
                        text = BoostStrings.tournamentChampion(isTamil),
                        color = GoldenYellow,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                    Text(
                        text = champ.playerName,
                        color = LightCream,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp
                    )
                    Text(
                        text = "${champ.totalPoints} points • ${champ.matchesWon} wins",
                        color = LightCream.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Multi-Match Next Button
        if (isMultiMatch && !tournamentState.isTournamentFinished) {
            Button(
                onClick = onNextMatch,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = BoostStrings.nextMatchButton(isTamil, tournamentState.currentMatchNumber + 1, tournamentState.totalMatches),
                    color = InkBrown,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(10.dp))
        } else {
            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarmBrown),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = BoostStrings.playAgain(isTamil),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        OutlinedButton(
            onClick = onReturnHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = BoostStrings.returnHome(isTamil),
                color = WarmBrown,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}
