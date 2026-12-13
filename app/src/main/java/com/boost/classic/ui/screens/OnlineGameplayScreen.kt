package com.boost.classic.ui.screens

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.core.engine.Card
import com.boost.classic.data.network.PublicPlayer
import com.boost.classic.data.network.PublicRoomState
import com.boost.classic.ui.components.BoostTokenBadge
import com.boost.classic.ui.components.BoostTokenInHandCard
import com.boost.classic.ui.components.CartoonButton
import com.boost.classic.ui.components.CartoonCard
import com.boost.classic.ui.components.ConfirmLeaveDialog
import com.boost.classic.ui.components.FoldedCardView
import com.boost.classic.ui.components.GameNoticeBanner
import com.boost.classic.ui.components.PlayerTurnInfo
import com.boost.classic.ui.components.PlayerTurnStrip
import com.boost.classic.ui.components.SoundEffects
import com.boost.classic.ui.components.VoiceChatBar
import com.boost.classic.ui.components.triggerBoostShoutVibration
import com.boost.classic.ui.components.triggerStackTapVibration
import com.boost.classic.ui.components.triggerTurnVibration
import com.boost.classic.ui.i18n.BoostStrings
import com.boost.classic.ui.theme.*
import com.boost.classic.viewmodel.OnlineGameViewModel

@Composable
fun OnlineGameplayScreen(
    viewModel: OnlineGameViewModel,
    isTamil: Boolean,
    publicState: PublicRoomState,
    onExit: () -> Unit
) {
    val privateState by viewModel.privatePlayerState.collectAsState()
    val selectedCardId by viewModel.selectedCardId.collectAsState()
    val isBoostTokenSelected by viewModel.isBoostTokenSelected.collectAsState()
    val myPlayerId by viewModel.myPlayerId.collectAsState()
    val isMicEnabled by viewModel.isMicEnabled.collectAsState()
    val isSpeakerEnabled by viewModel.isSpeakerEnabled.collectAsState()
    val activeSpeakers by viewModel.activeSpeakers.collectAsState()
    val latestReaction by viewModel.latestReaction.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val context = LocalContext.current

    var secondsLeft by remember(publicState.currentTurnPlayerIndex, publicState.roundNumber, publicState.passesCompletedInCurrentRound) {
        mutableIntStateOf(publicState.turnSecondsRemaining.coerceIn(0, 60))
    }
    LaunchedEffect(publicState.currentTurnPlayerIndex, publicState.roundNumber, publicState.passesCompletedInCurrentRound) {
        while (secondsLeft > 0) {
            kotlinx.coroutines.delay(1000L)
            secondsLeft = (secondsLeft - 1).coerceAtLeast(0)
        }
    }

    var reactionsMuted by remember { mutableStateOf(com.boost.classic.ui.components.SettingsPrefs.isReactionsMuted(context)) }
    var soundEnabled by remember { mutableStateOf(com.boost.classic.ui.components.SettingsPrefs.isSoundEnabled(context)) }

    var visibleReaction by remember { mutableStateOf<com.boost.classic.data.network.QuickReaction?>(null) }
    LaunchedEffect(latestReaction?.timestamp) {
        val r = latestReaction ?: return@LaunchedEffect
        if (reactionsMuted && r.senderId != myPlayerId) {
            viewModel.clearLatestReaction()
            return@LaunchedEffect
        }
        visibleReaction = r
        SoundEffects.playReactionPop(context)
        kotlinx.coroutines.delay(3000L)
        if (visibleReaction?.timestamp == r.timestamp) {
            visibleReaction = null
        }
        viewModel.clearLatestReaction()
    }

    val secretCardIds = privateState?.secretCards?.map { it.id } ?: emptyList()
    var previousCardIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var newlyReceivedCardId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(secretCardIds) {
        if (previousCardIds.isNotEmpty()) {
            val added = secretCardIds.firstOrNull { it !in previousCardIds }
            if (added != null) {
                newlyReceivedCardId = added
            }
        }
        previousCardIds = secretCardIds.toSet()
    }

    val myPlayer = publicState.players.find { it.id == myPlayerId }
    val isMyTurn = myPlayer != null && myPlayer.seatPosition == publicState.currentTurnPlayerIndex
    val tokenHolder = publicState.players.getOrNull(publicState.boostTokenHolderIndex)
    val nextPlayerIdx = (publicState.currentTurnPlayerIndex + 1) % publicState.totalPlayers
    val nextPlayer = publicState.players.getOrNull(nextPlayerIdx)
    val isBoostTokenHolder = tokenHolder?.id == myPlayerId
    var showLeaveConfirm by remember { mutableStateOf(false) }

    // Vibrate & chime whenever it becomes this player's turn
    LaunchedEffect(isMyTurn) {
        if (isMyTurn) {
            triggerTurnVibration(context)
            SoundEffects.playTurnAlert(context)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightCream)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
        // Clean Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.5.dp, InkBrown.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                    .clickable { showLeaveConfirm = true }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isTamil) "← வெளியேறு" else "← LEAVE",
                    color = WarmBrown,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isTamil) "🌐 ஆட்டம் ${publicState.matchNumber}/${publicState.totalMatches} • ${BoostStrings.roundLabel(isTamil, publicState.roundNumber)}" else "🌐 Match ${publicState.matchNumber}/${publicState.totalMatches} • ${BoostStrings.roundLabel(isTamil, publicState.roundNumber)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = InkBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isTamil) "அறை: ${publicState.roomCode} • சுற்றில்: ${publicState.passesCompletedInCurrentRound}/${publicState.totalPlayers}" else "Room: ${publicState.roomCode} • Passes: ${publicState.passesCompletedInCurrentRound}/${publicState.totalPlayers}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = WarmBrown.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (soundEnabled) PaperBeige else Color(0xFFEEEEEE))
                    .border(1.5.dp, InkBrown.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                    .clickable {
                        soundEnabled = !soundEnabled
                        com.boost.classic.ui.components.SettingsPrefs.setSoundEnabled(context, soundEnabled)
                        if (soundEnabled) SoundEffects.playButtonTap(context)
                    }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (soundEnabled) "🎵 SFX" else "🔇 SFX",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (soundEnabled) InkBrown else Color.Gray,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { publicState.passesCompletedInCurrentRound.toFloat() / publicState.totalPlayers },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = GoldenYellow,
            trackColor = PaperBorder.copy(alpha = 0.25f)
        )

        Spacer(Modifier.height(10.dp))

        // Compact 1-line BOOST Token Status Chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (publicState.isBoostTokenLocked()) Color.White else PaperLight)
                .border(
                    width = 1.dp,
                    color = if (publicState.isBoostTokenLocked()) PaperBorder.copy(alpha = 0.45f) else GoldenYellow,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "☕ " + (if (isTamil) "BOOST டோக்கன்: ${tokenHolder?.displayName ?: "Player"}" else "BOOST Token: ${tokenHolder?.displayName ?: "Player"}"),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = InkBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Text(
                text = if (publicState.isBoostTokenLocked()) (if (isTamil) "🔒 சுற்று 1" else "🔒 Locked") else (if (isTamil) "🔓 தயார்" else "🔓 Ready"),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = if (publicState.isBoostTokenLocked()) Color.Gray else SuccessGreen,
                maxLines = 1,
                softWrap = false
            )
        }

        Spacer(Modifier.height(10.dp))

        // Voice Chat & Quick Reactions Bar
        VoiceChatBar(
            isMicEnabled = isMicEnabled,
            isSpeakerEnabled = isSpeakerEnabled,
            activeSpeakers = activeSpeakers,
            isTamil = isTamil,
            onToggleMic = { viewModel.setMicEnabled(it) },
            onToggleSpeaker = { viewModel.toggleSpeaker() },
            reactionsMuted = reactionsMuted,
            onToggleMuteReactions = {
                reactionsMuted = !reactionsMuted
                com.boost.classic.ui.components.SettingsPrefs.setReactionsMuted(context, reactionsMuted)
                if (reactionsMuted) visibleReaction = null
            },
            onSendReaction = { emoji, label -> viewModel.sendReaction(emoji, label) }
        )

        Spacer(Modifier.height(10.dp))

        // Clean Active Players Turn Strip
        PlayerTurnStrip(
            players = publicState.players.map { p ->
                PlayerTurnInfo(
                    id = p.id,
                    name = p.displayName,
                    isMe = p.id == myPlayerId,
                    isConnected = p.isConnected
                )
            },
            currentTurnIndex = publicState.currentTurnPlayerIndex,
            boostTokenHolderIndex = publicState.boostTokenHolderIndex,
            isTamil = isTamil
        )

        Spacer(Modifier.height(10.dp))

        // Clean Turn Status & Timer Banner
        val turnPlayer = publicState.players.getOrNull(publicState.currentTurnPlayerIndex)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (isMyTurn) BrightGold.copy(alpha = 0.24f) else Color.White)
                .border(
                    width = if (isMyTurn) 2.dp else 1.dp,
                    color = if (isMyTurn) GoldenYellow else PaperBorder.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isMyTurn) "⚡ YOUR TURN!" else "⏳ WAITING",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = if (isMyTurn) InkBrown else Color.Gray,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isMyTurn) (if (isTamil) "ஒரு சீட்டைத் தேர்வு செய்யவும்" else "Tap a slip to pass") else (if (isTamil) "மாற்றுபவர்: ${turnPlayer?.displayName}" else "${turnPlayer?.displayName}'s turn"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkBrown.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (secondsLeft <= 15) ErrorRed.copy(alpha = 0.15f) else PaperBeige)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "⏱ ${secondsLeft}s",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (secondsLeft <= 15) ErrorRed else WarmBrown,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Error banner
        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            GameNoticeBanner(
                message = errorMessage ?: "",
                onDismiss = { viewModel.clearError() }
            )
        }

        Spacer(Modifier.height(12.dp))

        // Clean Secret Folded Cards Stage
        CartoonCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = Color.White,
            borderColor = InkBrown,
            cornerRadius = 20.dp,
            shadowOffset = 3.dp
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🃏 " + BoostStrings.privateCardsTitle(isTamil, myPlayer?.displayName ?: "You"),
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = InkBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PaperLight)
                            .border(1.dp, PaperBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isTamil) "👁️ ரகசியம்" else "👁️ Private",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                val secretCards = privateState?.secretCards ?: emptyList()
                if (secretCards.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GoldenYellow)
                    }
                } else {
                    val totalInHand = secretCards.size + (if (isBoostTokenHolder) 1 else 0)
                    val isCompactRow = totalInHand >= 4
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactRow) 5.dp else 10.dp)
                    ) {
                        secretCards.forEach { c ->
                            val cardModel = Card(id = c.id, actorName = c.actorName)
                            val isNewCard = c.id == newlyReceivedCardId
                            FoldedCardView(
                                card = cardModel,
                                isSelected = selectedCardId == c.id,
                                modifier = Modifier.weight(1f),
                                compact = isCompactRow,
                                isSelectable = isMyTurn,
                                isFolded = false,
                                badgeText = if (isNewCard) (if (isTamil) "புதிய" else "NEW") else null,
                                onClick = {
                                    if (isMyTurn) {
                                        SoundEffects.playCardSelect(context)
                                        viewModel.selectCard(c.id)
                                    }
                                }
                            )
                        }
                        if (isBoostTokenHolder) {
                            BoostTokenInHandCard(
                                roundNumber = publicState.roundNumber,
                                isSelected = isBoostTokenSelected,
                                isTamil = isTamil,
                                isSelectable = isMyTurn && !publicState.isBoostTokenLocked(),
                                isLocked = publicState.isBoostTokenLocked(),
                                compact = isCompactRow,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (isMyTurn && !publicState.isBoostTokenLocked()) {
                                        SoundEffects.playCardSelect(context)
                                        viewModel.toggleBoostTokenSelection()
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Pass Button
                val isHoldingToken = isBoostTokenHolder
                val isPassEnabled = isMyTurn && (selectedCardId != null || (isHoldingToken && isBoostTokenSelected))

                val passButtonText = when {
                    !isMyTurn ->
                        if (isTamil) "உங்கள் முறைக்கு காத்திருக்கவும்" else "WAITING FOR YOUR TURN"

                    isHoldingToken && isBoostTokenSelected ->
                        if (isTamil) "☕ BOOST டோக்கனை ${nextPlayer?.displayName ?: "அடுத்தவர்"}-க்கு அனுப்பு"
                        else "☕ Pass BOOST Token to ${nextPlayer?.displayName ?: "Next"}"

                    selectedCardId != null && isHoldingToken ->
                        if (isTamil) "சீட்டை ${nextPlayer?.displayName ?: "அடுத்தவர்"}-க்கு அனுப்பு (☕ BOOST டோக்கன் கைவசம்)"
                        else "Pass Card to ${nextPlayer?.displayName ?: "Next"} (Keep ☕ BOOST in hand)"

                    else ->
                        BoostStrings.passCardButton(isTamil, nextPlayer?.displayName ?: "Next Player")
                }

                CartoonButton(
                    onClick = {
                        SoundEffects.playPassCard(context)
                        viewModel.passSelectedCard()
                    },
                    enabled = isPassEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isHoldingToken && isBoostTokenSelected && isMyTurn) GoldenYellow else WarmBrown,
                    contentColor = if (isHoldingToken && isBoostTokenSelected && isMyTurn) InkBrown else Color.White,
                    height = 54.dp
                ) {
                    Text(
                        text = passButtonText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // If holding 3 matching cards -> SHOUT BOOST! (Only on your turn, and locked during Round 1)
                if (isMyTurn && !publicState.isBoostShoutLocked() && privateState?.hasThreeMatchingCards == true) {
                    Spacer(Modifier.height(12.dp))
                    CartoonButton(
                        onClick = { viewModel.declareBoost() },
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
                } else if (!isMyTurn && !publicState.isBoostShoutLocked() && privateState?.hasThreeMatchingCards == true) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isTamil) "✨ 3 ஒரே பெயர் கிடைத்துள்ளது! உங்கள் முறை வரும்போது BOOST கூவலாம்." else "✨ 3 Matching cards! Wait for your turn to shout BOOST.",
                        fontSize = 11.sp,
                        color = GoldenYellow,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                } else if (publicState.isBoostShoutLocked() && privateState?.hasThreeMatchingCards == true) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isTamil) "✨ 3 ஒரே பெயர் கிடைத்துள்ளது! முதல் சுற்று (Round 1) முடிந்தவுடன் BOOST கூவலாம்." else "✨ 3 Matching cards! Complete Round 1 to unlock shouting BOOST.",
                        fontSize = 11.sp,
                        color = GoldenYellow,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

        // Floating Animated Quick Reaction Bubble (overlay — never shifts gameplay layout)
        androidx.compose.animation.AnimatedVisibility(
            visible = visibleReaction != null,
            enter = androidx.compose.animation.fadeIn(tween(180)) +
                androidx.compose.animation.slideInVertically(
                    initialOffsetY = { -it / 2 },
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ) +
                androidx.compose.animation.scaleIn(initialScale = 0.85f),
            exit = androidx.compose.animation.fadeOut(tween(220)) +
                androidx.compose.animation.slideOutVertically(targetOffsetY = { -it / 2 }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp, start = 20.dp, end = 20.dp)
        ) {
            visibleReaction?.let { rx ->
                Row(
                    modifier = Modifier
                        .shadow(10.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.horizontalGradient(listOf(DeepBrown, Color(0xFF4A2010))))
                        .border(2.dp, GoldenYellow, RoundedCornerShape(24.dp))
                        .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(GoldenYellow)
                            .border(1.5.dp, InkBrown, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = rx.emoji, fontSize = 16.sp)
                    }
                    Text(
                        text = rx.senderName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = GoldenYellow,
                        maxLines = 1
                    )
                    if (!rx.label.isNullOrBlank()) {
                        Text(
                            text = rx.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    if (showLeaveConfirm) {
        ConfirmLeaveDialog(
            title = if (isTamil) "அறையிலிருந்து வெளியேறவா?" else "Leave Match?",
            message = if (isTamil) "நீங்கள் இந்த ஆன்லைன் அறையிலிருந்து வெளியேற விரும்புகிறீர்களா?" else "Are you sure you want to leave this online match?",
            confirmText = if (isTamil) "வெளியேறு" else "LEAVE",
            cancelText = if (isTamil) "தொடரவும்" else "STAY",
            onConfirm = {
                showLeaveConfirm = false
                com.boost.classic.ui.components.SettingsPrefs.setLastRoomCode(context, null)
                onExit()
            },
            onDismiss = { showLeaveConfirm = false }
        )
    }
}

/**
 * Online Hand Stacking and Announcement Screen
 */
@Composable
fun OnlineBoostAndStackingScreen(
    viewModel: OnlineGameViewModel,
    isTamil: Boolean,
    publicState: PublicRoomState,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val myPlayerId by viewModel.myPlayerId.collectAsState()
    val isMicEnabled by viewModel.isMicEnabled.collectAsState()
    val isSpeakerEnabled by viewModel.isSpeakerEnabled.collectAsState()
    val activeSpeakers by viewModel.activeSpeakers.collectAsState()
    val hasStacked = publicState.handStackOrder.contains(myPlayerId)
    val winner = publicState.players.find { it.id == publicState.winnerPlayerId }

    // Vibrate & play celebration fanfare when a player shouts BOOST!
    LaunchedEffect(publicState.winnerPlayerId) {
        triggerBoostShoutVibration(context)
        SoundEffects.playBoostShout(context)
    }

    LaunchedEffect(publicState.status, publicState.matchNumber) {
        if (publicState.status == "COMPLETED" && myPlayerId != null) {
            val rankIdx = publicState.handStackOrder.indexOf(myPlayerId)
            if (rankIdx >= 0) {
                val rank = rankIdx + 1
                val pts = com.boost.classic.core.engine.TournamentState.calculatePointsForRank(rank, publicState.players.size)
                com.boost.classic.ui.components.PlayerStatsPrefs.recordMatchResult(context, rank, pts)

                // Record Match History once per series (when the final match completes) using cumulative totals
                if (publicState.matchNumber >= publicState.totalMatches) {
                    val isSeries = publicState.totalMatches > 1
                    if (isSeries) {
                        val seriesSorted = publicState.players.sortedByDescending { it.totalScore }
                        val seriesRank = (seriesSorted.indexOfFirst { it.id == myPlayerId } + 1).coerceAtLeast(1)
                        val myTotalPts = seriesSorted.find { it.id == myPlayerId }?.totalScore ?: pts
                        val championName = seriesSorted.firstOrNull()?.displayName ?: (winner?.displayName ?: "Champion")
                        val seriesRankings = seriesSorted.mapIndexed { idx, p ->
                            com.boost.classic.ui.components.MatchPlayerResult(
                                name = p.displayName,
                                rank = idx + 1,
                                points = p.totalScore
                            )
                        }
                        com.boost.classic.ui.components.PlayerStatsPrefs.recordMatchHistory(
                            context,
                            com.boost.classic.ui.components.MatchHistoryEntry(
                                mode = "ONLINE",
                                myRank = seriesRank,
                                pointsEarned = myTotalPts,
                                winnerName = championName,
                                winningActorName = "${publicState.totalMatches}-Match Series",
                                playerCount = publicState.players.size,
                                matchNumber = publicState.totalMatches,
                                totalMatches = publicState.totalMatches,
                                roomCode = publicState.roomCode,
                                rankings = seriesRankings
                            )
                        )
                    } else {
                        val rankings = publicState.handStackOrder.mapIndexedNotNull { idx, pId ->
                            val player = publicState.players.find { it.id == pId } ?: return@mapIndexedNotNull null
                            val pRank = idx + 1
                            com.boost.classic.ui.components.MatchPlayerResult(
                                name = player.displayName,
                                rank = pRank,
                                points = com.boost.classic.core.engine.TournamentState.calculatePointsForRank(pRank, publicState.players.size)
                            )
                        }
                        com.boost.classic.ui.components.PlayerStatsPrefs.recordMatchHistory(
                            context,
                            com.boost.classic.ui.components.MatchHistoryEntry(
                                mode = "ONLINE",
                                myRank = rank,
                                pointsEarned = pts,
                                winnerName = winner?.displayName ?: "Winner",
                                winningActorName = publicState.winningActorName,
                                playerCount = publicState.players.size,
                                matchNumber = publicState.matchNumber,
                                totalMatches = publicState.totalMatches,
                                roomCode = publicState.roomCode,
                                rankings = rankings
                            )
                        )
                    }
                    val otherHumans = publicState.players
                        .filter { it.id != myPlayerId && !it.isBot }
                        .map { it.displayName }
                    com.boost.classic.ui.components.PlayerStatsPrefs.recordRecentPlayers(context, otherHumans)
                }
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
        // Celebration Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF381F0D), Color(0xFF8B4513), GoldenYellow)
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
                    text = winner?.displayName ?: "Winner",
                    color = LightCream,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = BoostStrings.winnerCollected(isTamil, winner?.displayName ?: "", publicState.winningActorName ?: ""),
                    color = LightCream.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        VoiceChatBar(
            isMicEnabled = isMicEnabled,
            isSpeakerEnabled = isSpeakerEnabled,
            activeSpeakers = activeSpeakers,
            isTamil = isTamil,
            onToggleMic = { viewModel.setMicEnabled(it) },
            onToggleSpeaker = { viewModel.toggleSpeaker() }
        )

        Spacer(Modifier.height(14.dp))

        // Large Rectangular Stack Hand Slam Zone for current player
        if (!hasStacked && publicState.status != "COMPLETED") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .shadow(8.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(BrightGold, GoldenYellow)))
                    .border(3.dp, InkBrown, RoundedCornerShape(22.dp))
                    .clickable {
                        triggerStackTapVibration(context)
                        SoundEffects.playHandStack(context)
                        viewModel.submitHandStack()
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "✋",
                        fontSize = 54.sp
                    )
                    Text(
                        text = if (isTamil) "கையை வை!" else "STACK HAND!",
                        color = InkBrown,
                        fontWeight = FontWeight.Black,
                        fontSize = 26.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (isTamil) "வேகமாக இங்கே தட்டவும்!" else "Tap anywhere in this box fast!",
                        color = WarmBrown,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Live Hand Stack Order
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = "✋ " + BoostStrings.handStackedOrderTitle(isTamil),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = WarmBrown
                )
                Spacer(Modifier.height(10.dp))

                publicState.handStackOrder.forEachIndexed { idx, pId ->
                    val p = publicState.players.find { it.id == pId }
                    val pts = com.boost.classic.core.engine.TournamentState.calculatePointsForRank(idx + 1, publicState.players.size)
                    val medal = when (idx) {
                        0 -> "🥇 1st"
                        1 -> "🥈 2nd"
                        2 -> "🥉 3rd"
                        else -> "🏅 ${idx + 1}th"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PaperBeige.copy(alpha = 0.6f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "✋", fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = p?.displayName ?: pId,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = InkBrown
                            )
                        }
                        Text(
                            text = "$pts PTS • $medal",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = WarmBrown
                        )
                    }
                }
            }
        }

        if (publicState.status == "COMPLETED") {
            val isHost = publicState.hostPlayerId == myPlayerId
            val hasMoreMatches = publicState.matchNumber < publicState.totalMatches
            Spacer(Modifier.height(16.dp))

            if (!hasMoreMatches) {
                // Cumulative Match Leaderboard (revealed only when the full series finishes)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            text = if (isTamil) "🏆 மொத்த தொடர் புள்ளிகள் (${publicState.totalMatches} ஆட்டங்கள்)" else "🏆 Cumulative Standings (${publicState.totalMatches} Matches)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = WarmBrown
                        )
                        Spacer(Modifier.height(8.dp))
                        publicState.players.sortedByDescending { it.totalScore }.forEachIndexed { idx, p ->
                            val rankInMatch = publicState.handStackOrder.indexOf(p.id).let { if (it >= 0) it + 1 else publicState.players.size }
                            val matchPts = com.boost.classic.core.engine.TournamentState.calculatePointsForRank(rankInMatch, publicState.players.size)
                            val medal = when (idx) {
                                0 -> "🥇"
                                1 -> "🥈"
                                2 -> "🥉"
                                else -> "🏅"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (idx == 0) GoldenYellow.copy(alpha = 0.22f) else PaperLight)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$medal #${idx + 1} " + (if (p.isBot) "🤖 " else "") + p.displayName,
                                    fontSize = 13.sp,
                                    fontWeight = if (idx == 0) FontWeight.Black else FontWeight.Bold,
                                    color = InkBrown
                                )
                                Text(
                                    text = "+$matchPts • ${p.totalScore} PTS",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = WarmBrown
                                )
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
                        text = if (isTamil) "⏳ ஆட்டம் ${publicState.matchNumber}/${publicState.totalMatches} முடிந்தது — மொத்த புள்ளிகள் ஆட்டம் ${publicState.totalMatches} முடிந்தவுடன் காட்டப்படும்!" else "⏳ Match ${publicState.matchNumber}/${publicState.totalMatches} Complete — Overall total scores will be revealed after Match ${publicState.totalMatches}!",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmBrown,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (!hasMoreMatches) {
                val seriesChampion = publicState.players.maxByOrNull { it.totalScore }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldenYellow.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isTamil) "🎉 தொடர் முடிந்தது!" else "🎉 SERIES COMPLETE!",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = InkBrown
                        )
                        if (seriesChampion != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isTamil) "🏆 வெற்றியாளர்: ${seriesChampion.displayName} (${seriesChampion.totalScore} PTS)" else "🏆 Champion: ${seriesChampion.displayName} (${seriesChampion.totalScore} PTS)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = WarmBrown
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            } else if (isHost) {
                CartoonButton(
                    onClick = { viewModel.startNextMatch() },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = GoldenYellow,
                    contentColor = InkBrown,
                    height = 52.dp
                ) {
                    Text(
                        text = if (isTamil) "அடுத்த ஆட்டம் தொடங்கு (${publicState.matchNumber + 1}/${publicState.totalMatches})" else "▶ Play Next Match (${publicState.matchNumber + 1}/${publicState.totalMatches})",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
            } else {
                Text(
                    text = if (isTamil) "அடுத்த ஆட்டத்திற்கு ஹோஸ்டுக்காக காத்திருக்கிறது..." else "Waiting for host to start the next match...",
                    fontSize = 12.sp,
                    color = WarmBrown,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
            }

            var showReturnHomeConfirm by remember { mutableStateOf(false) }
            CartoonButton(
                onClick = { showReturnHomeConfirm = true },
                modifier = Modifier.fillMaxWidth(),
                containerColor = WarmBrown,
                contentColor = Color.White,
                height = 52.dp
            ) {
                Text(
                    text = BoostStrings.returnHome(isTamil),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            if (showReturnHomeConfirm) {
                ConfirmLeaveDialog(
                    title = if (isTamil) "முகப்புக்குச் செல்லவா?" else "Return to Main Menu?",
                    message = if (hasMoreMatches) {
                        if (isTamil) "இந்த ஆட்டத் தொடர் இன்னும் முடியவில்லை. வெளியேறி முகப்புப் பக்கத்திற்குச் செல்ல விரும்புகிறீர்களா?"
                        else "This match series is still in progress. Are you sure you want to leave and return to the main menu?"
                    } else {
                        if (isTamil) "இந்த ஆட்டத்திலிருந்து வெளியேறி முகப்புப் பக்கத்திற்குச் செல்ல விரும்புகிறீர்களா?"
                        else "Are you sure you want to return to the main menu?"
                    },
                    confirmText = if (isTamil) "ஆம், வெளியேறு" else "LEAVE",
                    cancelText = if (isTamil) "தொடரவும்" else "STAY",
                    onConfirm = {
                        showReturnHomeConfirm = false
                        com.boost.classic.ui.components.SettingsPrefs.setLastRoomCode(context, null)
                        onFinish()
                    },
                    onDismiss = { showReturnHomeConfirm = false }
                )
            }
        }
    }
}
