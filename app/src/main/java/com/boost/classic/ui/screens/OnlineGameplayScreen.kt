package com.boost.classic.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import com.boost.classic.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import com.boost.classic.core.engine.Card
import com.boost.classic.data.network.PublicPlayer
import com.boost.classic.data.network.PublicRoomState
import com.boost.classic.ui.components.BoostIcons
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
    val isTurnMineNow = publicState.players.getOrNull(publicState.currentTurnPlayerIndex)?.id == myPlayerId
    LaunchedEffect(publicState.currentTurnPlayerIndex, publicState.roundNumber, publicState.passesCompletedInCurrentRound, isTurnMineNow) {
        while (secondsLeft > 0) {
            kotlinx.coroutines.delay(1000L)
            val next = (secondsLeft - 1).coerceAtLeast(0)
            secondsLeft = next
            if (isTurnMineNow && next in 1..9) {
                com.boost.classic.ui.components.triggerTurnUrgencyHeartbeat(context)
            }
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
    var incomingFlyingCardId by remember { mutableStateOf<String?>(null) }
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var nextPlayerAvatarCenterInRoot by remember { mutableStateOf<Offset?>(null) }
    var prevPlayerAvatarCenterInRoot by remember { mutableStateOf<Offset?>(null) }
    var flyingPapers by remember { mutableStateOf<List<FlyingPaperState>>(emptyList()) }
    val cardSlotBounds = remember { mutableStateMapOf<String, Pair<Offset, IntSize>>() }
    var handTrayBounds by remember { mutableStateOf<Pair<Offset, IntSize>?>(null) }

    LaunchedEffect(incomingFlyingCardId) {
        if (incomingFlyingCardId != null) {
            kotlinx.coroutines.delay(480L)
            incomingFlyingCardId = null
        }
    }

    LaunchedEffect(secretCardIds) {
        if (secretCardIds.size <= 3) {
            incomingFlyingCardId = null
        }
        if (previousCardIds.isNotEmpty()) {
            val addedCards = (privateState?.secretCards ?: emptyList()).filter { it.id !in previousCardIds }
            if (addedCards.size == 1) {
                val addedCard = addedCards.first()
                newlyReceivedCardId = addedCard.id
                incomingFlyingCardId = addedCard.id
                val slot = cardSlotBounds[addedCard.id]
                val tray = handTrayBounds
                val targetCenter = when {
                    slot != null -> Offset(
                        x = (slot.first.x - rootOriginInWindow.x) + slot.second.width / 2f,
                        y = (slot.first.y - rootOriginInWindow.y) + slot.second.height / 2f
                    )
                    tray != null -> Offset(
                        x = (tray.first.x - rootOriginInWindow.x) + tray.second.width * 0.78f,
                        y = (tray.first.y - rootOriginInWindow.y) + tray.second.height / 2f
                    )
                    else -> Offset(200f, 900f)
                }
                val startCenter = (prevPlayerAvatarCenterInRoot
                    ?: (targetCenter + Offset(-120f, -340f))) - rootOriginInWindow
                val idx = secretCardIds.indexOf(addedCard.id).coerceAtLeast(0)
                val texRes = com.boost.classic.ui.components.paperSlipTextures[
                    ((addedCard.actorName.hashCode() and 0x7FFFFFFF) + idx) %
                        com.boost.classic.ui.components.paperSlipTextures.size
                ]
                flyingPapers = flyingPapers + FlyingPaperState(
                    id = "in_${addedCard.id}_${System.nanoTime()}",
                    startTopLeft = startCenter,
                    cardSize = slot?.second ?: IntSize(180, 220),
                    targetCenter = targetCenter,
                    slipTextureRes = texRes,
                    variantSeed = idx,
                    actorName = addedCard.actorName,
                    isIncoming = true,
                    linkedCardId = addedCard.id
                )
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
    var showSwipeTutorial by remember {
        mutableStateOf(!com.boost.classic.ui.components.SettingsPrefs.hasSeenSwipePassTutorial(context))
    }

    // Vibrate & chime whenever it becomes this player's turn
    LaunchedEffect(isMyTurn) {
        if (isMyTurn) {
            triggerTurnVibration(context)
            SoundEffects.playTurnAlert(context)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords -> rootOriginInWindow = coords.positionInRoot() }
    ) {
        val isSmallHeight = maxHeight < 710.dp
        val isVerySmallHeight = maxHeight < 630.dp
        val vGap = if (isVerySmallHeight) 4.dp else if (isSmallHeight) 5.dp else 7.dp
        val adaptiveCardHeight = if (isVerySmallHeight) 84.dp else if (isSmallHeight) 98.dp else 116.dp
        val adaptiveBtnHeight = if (isVerySmallHeight) 44.dp else if (isSmallHeight) 48.dp else 52.dp

        Image(
            painter = painterResource(id = R.drawable.wood_desk_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = if (isSmallHeight) 8.dp else 10.dp)
        ) {
        // Tactile Game HUD Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.clickable { showLeaveConfirm = true },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text(
                    text = if (isTamil) "← வெளியேறு" else "← LEAVE",
                    color = InkBrown,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }

            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val roundFlipX = remember { Animatable(0f) }
                    LaunchedEffect(publicState.roundNumber) {
                        roundFlipX.snapTo(90f)
                        roundFlipX.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.graphicsLayer {
                            rotationX = roundFlipX.value
                            cameraDistance = 10f * density
                        }
                    ) {
                        BoostIcons.Globe(size = 15.dp)
                        Text(
                            text = if (isTamil) "ஆட்டம் ${publicState.matchNumber}/${publicState.totalMatches} • ${BoostStrings.roundLabel(isTamil, publicState.roundNumber)}" else "Match ${publicState.matchNumber}/${publicState.totalMatches} • ${BoostStrings.roundLabel(isTamil, publicState.roundNumber)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.width(64.dp))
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

        val tokenLocked = publicState.isBoostTokenLocked()
        Spacer(Modifier.height(vGap))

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

        Spacer(Modifier.height(vGap))

        // Clean Active Players Round Table (fills remaining vertical space cleanly without scrolling)
        val turnPlayers = remember(publicState.players, myPlayerId) {
            publicState.players.map { p ->
                PlayerTurnInfo(
                    id = p.id,
                    name = p.displayName,
                    isMe = p.id == myPlayerId,
                    isConnected = p.isConnected
                )
            }
        }
        PlayerTurnStrip(
            players = turnPlayers,
            currentTurnIndex = publicState.currentTurnPlayerIndex,
            boostTokenHolderIndex = publicState.boostTokenHolderIndex,
            isTamil = isTamil,
            matchNumber = publicState.matchNumber,
            turnSecondsLeftProvider = { secondsLeft },
            isBoostTokenLocked = tokenLocked,
            activeReaction = visibleReaction,
            hideBotBadges = publicState.isQuickMatch,
            onNextPlayerProfilePositioned = { nextPlayerAvatarCenterInRoot = it },
            onPrevPlayerProfilePositioned = { prevPlayerAvatarCenterInRoot = it },
            modifier = Modifier.weight(1f)
        )

        // Inactivity warning banner when turn timer drops below 10s
        if (isMyTurn && secondsLeft in 1..9) {
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ErrorRed.copy(alpha = 0.92f))
                    .border(1.5.dp, BrightGold, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BoostIcons.Bolt(size = 14.dp)
                    Text(
                        text = if (isTamil) "விரைவில் ஆடுங்கள்! ${secondsLeft} வினாடிகளில் வெளியேற்றப்படுவீர்கள்!"
                        else "Play now! ${secondsLeft}s left before inactivity kick!",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Error banner
        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            GameNoticeBanner(
                message = errorMessage ?: "",
                onDismiss = { viewModel.clearError() }
            )
        }

        Spacer(Modifier.height(vGap))

        // Old parchment paper mat for Your Secret Papers
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                horizontal = if (isSmallHeight) 12.dp else 16.dp,
                vertical = if (isSmallHeight) 12.dp else 14.dp
            )
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BoostIcons.Cards(size = if (isSmallHeight) 16.dp else 18.dp)
                    Text(
                        text = BoostStrings.privateCardsTitle(isTamil, myPlayer?.displayName ?: "You"),
                        fontWeight = FontWeight.Black,
                        fontSize = if (isSmallHeight) 14.sp else 16.sp,
                        color = InkBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedVisibility(visible = isMyTurn && showSwipeTutorial) {
                    val bounceTransition = rememberInfiniteTransition(label = "swipeTipBounce")
                    val arrowOffsetY by bounceTransition.animateFloat(
                        initialValue = 2f,
                        targetValue = -4f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(550, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "swipeArrowY"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrightGold.copy(alpha = 0.28f))
                            .border(1.5.dp, InkBrown.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .clickable {
                                showSwipeTutorial = false
                                com.boost.classic.ui.components.SettingsPrefs.setSwipePassTutorialSeen(context)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer { translationY = arrowOffsetY.dp.toPx() }
                                    .clip(CircleShape)
                                    .background(BrightGold)
                                    .border(1.2.dp, InkBrown, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "↑",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkBrown
                                )
                            }
                            Text(
                                text = if (isTamil) "சீட்டை மேலே ஸ்வைப் செய்து அடுத்தவருக்கு அனுப்பலாம்!" else "Tip: Swipe any paper up to pass it to the next player!",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBrown
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isTamil) "சரி" else "Got it",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = WarmBrown
                        )
                    }
                }

                Spacer(Modifier.height(if (isSmallHeight) 8.dp else 10.dp))

                val secretCards = privateState?.secretCards ?: emptyList()
                if (secretCards.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(adaptiveCardHeight),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GoldenYellow)
                    }
                } else {
                    val totalInHand = secretCards.size + (if (isBoostTokenHolder) 1 else 0)
                    val isCompactRow = totalInHand >= 4
                    val matchingActorName = remember(secretCards) {
                        secretCards.groupingBy { it.actorName }.eachCount().entries
                            .firstOrNull { it.value >= 3 }?.key
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coords ->
                                handTrayBounds = coords.positionInRoot() to coords.size
                            },
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactRow) 5.dp else 10.dp)
                    ) {
                        secretCards.forEachIndexed { idx, c ->
                            val cardModel = Card(id = c.id, actorName = c.actorName)
                            val isNewCard = c.id == newlyReceivedCardId
                            val isThisCardMatching = matchingActorName != null && c.actorName == matchingActorName
                            FoldedCardView(
                                card = cardModel,
                                isSelected = selectedCardId == c.id,
                                modifier = Modifier
                                    .weight(1f)
                                    .onGloballyPositioned { coords ->
                                        cardSlotBounds[c.id] = coords.positionInRoot() to coords.size
                                    }
                                    .graphicsLayer {
                                        if (incomingFlyingCardId == c.id) alpha = 0f
                                    },
                                compact = isCompactRow,
                                isSelectable = isMyTurn,
                                isFolded = false,
                                badgeText = if (isNewCard) (if (isTamil) "புதிய" else "NEW") else null,
                                isNewlyReceived = isNewCard,
                                isMatchingGlow = isThisCardMatching,
                                variantSeed = idx,
                                customCardHeight = adaptiveCardHeight,
                                onSwipeUpToPassWithOrigin = { startOriginInRoot, cardSize ->
                                    if (isMyTurn) {
                                        if (showSwipeTutorial) {
                                            showSwipeTutorial = false
                                            com.boost.classic.ui.components.SettingsPrefs.setSwipePassTutorialSeen(context)
                                        }
                                        val startLocal = startOriginInRoot - rootOriginInWindow
                                        val targetLocal = (nextPlayerAvatarCenterInRoot
                                            ?: (startOriginInRoot + Offset(-120f, -360f))) - rootOriginInWindow
                                        val texRes = com.boost.classic.ui.components.paperSlipTextures[
                                            ((c.actorName.hashCode() and 0x7FFFFFFF) + idx) %
                                                com.boost.classic.ui.components.paperSlipTextures.size
                                        ]
                                        flyingPapers = flyingPapers + FlyingPaperState(
                                            id = "${c.id}_${System.nanoTime()}",
                                            startTopLeft = startLocal,
                                            cardSize = cardSize,
                                            targetCenter = targetLocal,
                                            slipTextureRes = texRes,
                                            variantSeed = idx,
                                            actorName = c.actorName
                                        )
                                        SoundEffects.playPassCard(context)
                                        viewModel.passCard(c.id)
                                    }
                                },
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
                                customCardHeight = adaptiveCardHeight,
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

                Spacer(Modifier.height(if (isSmallHeight) 10.dp else 14.dp))

                // Pass Button
                val isHoldingToken = isBoostTokenHolder
                val isPassEnabled = isMyTurn && (selectedCardId != null || (isHoldingToken && isBoostTokenSelected))
                val canShoutBoost = isMyTurn && !publicState.isBoostShoutLocked() && privateState?.hasThreeMatchingCards == true

                val passButtonText = when {
                    !isMyTurn ->
                        if (isTamil) "உங்கள் முறைக்கு காத்திருக்கவும்" else "WAITING FOR YOUR TURN"

                    isHoldingToken && isBoostTokenSelected ->
                        if (isTamil) "BOOST டோக்கனை அனுப்பு"
                        else "Pass BOOST Token"

                    else ->
                        BoostStrings.passCardButton(isTamil, nextPlayer?.displayName ?: "Next Player")
                }

                if (canShoutBoost) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CartoonButton(
                            onClick = {
                                SoundEffects.playPassCard(context)
                                viewModel.passSelectedCard()
                            },
                            enabled = isPassEnabled,
                            modifier = Modifier.weight(0.95f),
                            containerColor = if (isHoldingToken && isBoostTokenSelected) GoldenYellow else WarmBrown,
                            contentColor = if (isHoldingToken && isBoostTokenSelected) InkBrown else Color.White,
                            height = adaptiveBtnHeight,
                            paperSeed = 202
                        ) {
                            Text(
                                text = passButtonText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val shoutTransition = rememberInfiniteTransition(label = "shoutGlow")
                        val shoutGlowAlpha by shoutTransition.animateFloat(
                            initialValue = 0.35f,
                            targetValue = 0.95f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(520, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "shoutGlowAlpha"
                        )
                        val shoutScale by shoutTransition.animateFloat(
                            initialValue = 1.0f,
                            targetValue = 1.035f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(520, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "shoutGlowScale"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1.35f)
                                .graphicsLayer {
                                    scaleX = shoutScale
                                    scaleY = shoutScale
                                }
                                .shadow(
                                    elevation = 14.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = BrightGold,
                                    spotColor = BrightGold
                                )
                                .border(
                                    width = 2.5.dp,
                                    color = Color(0xFFFFF3B0).copy(alpha = shoutGlowAlpha),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(2.dp)
                        ) {
                            CartoonButton(
                                onClick = { viewModel.declareBoost() },
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = BrightGold,
                                contentColor = InkBrown,
                                height = adaptiveBtnHeight,
                                paperSeed = 303
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    BoostIcons.Trophy(size = 16.dp)
                                    Text(
                                        text = BoostStrings.iHaveBoost(isTamil),
                                        color = InkBrown,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                } else {
                    CartoonButton(
                        onClick = {
                            SoundEffects.playPassCard(context)
                            viewModel.passSelectedCard()
                        },
                        enabled = isPassEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (isHoldingToken && isBoostTokenSelected && isMyTurn) GoldenYellow else WarmBrown,
                        contentColor = if (isHoldingToken && isBoostTokenSelected && isMyTurn) InkBrown else Color.White,
                        height = adaptiveBtnHeight,
                        paperSeed = 202
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isHoldingToken && isBoostTokenSelected) {
                                BoostIcons.CupToken(size = 16.dp)
                            }
                            Text(
                                text = passButtonText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!isMyTurn && !publicState.isBoostShoutLocked() && privateState?.hasThreeMatchingCards == true) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isTamil) "3 ஒரே பெயர் கிடைத்துள்ளது! உங்கள் முறை வரும்போது BOOST கூவலாம்." else "3 Matching cards! Wait for your turn to shout BOOST.",
                        fontSize = 11.sp,
                        color = WarmBrown,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (publicState.isBoostShoutLocked() && privateState?.hasThreeMatchingCards == true) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isTamil) "3 ஒரே பெயர் கிடைத்துள்ளது! முதல் சுற்று முடிந்தவுடன் BOOST கூவலாம்." else "3 Matching cards! Complete Round 1 to unlock shouting BOOST.",
                        fontSize = 11.sp,
                        color = WarmBrown,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Unclipped full-screen paper-fly overlay directly to next player's profile avatar
    flyingPapers.forEach { flight ->
        key(flight.id) {
            FlyingPaperFlightOverlay(
                flight = flight,
                onFinished = {
                    if (flight.linkedCardId != null && incomingFlyingCardId == flight.linkedCardId) {
                        incomingFlyingCardId = null
                    }
                    flyingPapers = flyingPapers.filterNot { it.id == flight.id }
                }
            )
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
    val winnerIndex = publicState.players.indexOfFirst { it.id == publicState.winnerPlayerId }.coerceAtLeast(0)
    val winner = publicState.players.getOrNull(winnerIndex)
    val myAvatarId = remember { com.boost.classic.ui.components.SettingsPrefs.getAvatarId(context) }
    var showFinalStandingsScreen by remember(publicState.matchNumber, publicState.status) { mutableStateOf(false) }

    val isWaitingToStack = !hasStacked && publicState.status != "COMPLETED"
    val urgencyAnim = remember(publicState.matchNumber, publicState.status) { Animatable(1f) }
    LaunchedEffect(isWaitingToStack, publicState.matchNumber) {
        if (isWaitingToStack) {
            urgencyAnim.snapTo(1f)
            urgencyAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 5500, easing = LinearEasing)
            )
        }
    }
    LaunchedEffect(isWaitingToStack, publicState.matchNumber) {
        if (!isWaitingToStack) return@LaunchedEffect
        var step = 0
        kotlinx.coroutines.delay(450L)
        while (true) {
            com.boost.classic.ui.components.triggerStackUrgencyPulse(context)
            SoundEffects.playStackUrgencyTick(context, step++)
            kotlinx.coroutines.delay(520L)
        }
    }
    val panicTransition = rememberInfiniteTransition(label = "stackPanic")
    val pulseScale by panicTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.036f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stackPulseScale"
    )
    val handShakeDeg by panicTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stackHandShake"
    )
    val panicAlpha by panicTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stackPanicAlpha"
    )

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
                val matchPlayerScores = publicState.handStackOrder.mapIndexedNotNull { idx, pId ->
                    val player = publicState.players.find { it.id == pId } ?: return@mapIndexedNotNull null
                    val pRank = idx + 1
                    com.boost.classic.ui.components.MatchPlayerResult(
                        name = player.displayName,
                        rank = pRank,
                        points = com.boost.classic.core.engine.TournamentState.calculatePointsForRank(pRank, publicState.players.size)
                    )
                }
                viewModel.recordSeriesMatchBreakdown(
                    com.boost.classic.ui.components.MatchRoundBreakdown(
                        matchNumber = publicState.matchNumber,
                        winnerName = winner?.displayName ?: "Winner",
                        winningActorName = publicState.winningActorName,
                        myRank = rank,
                        myPoints = pts,
                        playerScores = matchPlayerScores
                    )
                )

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
                                rankings = seriesRankings,
                                matchBreakdowns = viewModel.getSeriesMatchBreakdowns()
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

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.wood_desk_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (isWaitingToStack) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                ErrorRed.copy(alpha = panicAlpha * 0.58f)
                            )
                        )
                    )
            )
        } else if (publicState.status == "COMPLETED") {
            val confettiFall by panicTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2600, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "victoryConfetti"
            )
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val confettiColors = listOf(BrightGold, GoldenYellow, Color(0xFFFFF3B0), Color(0xFFFF8F00))
                for (i in 0 until 18) {
                    val xFrac = ((i * 37 + 13) % 100) / 100f
                    val yOffset = ((confettiFall + (i * 0.13f)) % 1f)
                    val cx = size.width * xFrac + kotlin.math.sin((confettiFall * 6.28f + i).toDouble()).toFloat() * 14f
                    val cy = size.height * yOffset
                    drawCircle(
                        color = confettiColors[i % confettiColors.size].copy(alpha = 0.72f),
                        radius = (4 + (i % 4) * 2).dp.toPx() * 0.45f,
                        center = androidx.compose.ui.geometry.Offset(cx, cy)
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        val isSeriesFinished = publicState.status == "COMPLETED" && publicState.matchNumber >= publicState.totalMatches
        val isHost = publicState.hostPlayerId == myPlayerId
        val hasMoreMatches = publicState.matchNumber < publicState.totalMatches

        if (isSeriesFinished && showFinalStandingsScreen) {
            // ─────────────────────────────────────────────────────────────────
            //  OVERALL SERIES FINAL STANDINGS SCREEN
            // ─────────────────────────────────────────────────────────────────
            val sortedStandings = publicState.players.sortedByDescending { it.totalScore }
            val seriesChampion = sortedStandings.firstOrNull()

            if (seriesChampion != null) {
                val champSeatIndex = publicState.players.indexOfFirst { it.id == seriesChampion.id }.coerceAtLeast(0)
                val champAvatarPainter = com.boost.classic.ui.components.BoostAvatars.rememberPlayerAvatarPainter(
                    playerIndex = champSeatIndex,
                    isMe = seriesChampion.id == myPlayerId,
                    myAvatarId = myAvatarId
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF2D160A), Color(0xFF5D2E12), Color(0xFF9C5718))
                            )
                        )
                        .border(3.dp, BrightGold, RoundedCornerShape(22.dp))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(BrightGold)
                                .border(1.5.dp, InkBrown, RoundedCornerShape(20.dp))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                BoostIcons.Crown(size = 14.dp)
                                Text(
                                    text = if (isTamil) "தொடர் சாம்பியன்" else "SERIES CHAMPION",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkBrown,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Image(
                                painter = champAvatarPainter,
                                contentDescription = seriesChampion.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(86.dp)
                                    .shadow(10.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFF4D6))
                                    .border(4.dp, BrightGold, CircleShape)
                            )
                            BoostIcons.Trophy(size = 26.dp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (seriesChampion.isBot && !publicState.isQuickMatch) {
                                BoostIcons.BotBadge(size = 20.dp)
                            }
                            Text(
                                text = seriesChampion.displayName,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(1.5.dp, BrightGold.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${seriesChampion.totalScore} PTS",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = BrightGold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            VoiceChatBar(
                isMicEnabled = isMicEnabled,
                isSpeakerEnabled = isSpeakerEnabled,
                activeSpeakers = activeSpeakers,
                isTamil = isTamil,
                onToggleMic = { viewModel.setMicEnabled(it) },
                onToggleSpeaker = { viewModel.toggleSpeaker() }
            )

            Spacer(Modifier.height(14.dp))

            // Cumulative Match Leaderboard (total points only, no last match delta)
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BoostIcons.Trophy(size = 16.dp)
                        Text(
                            text = if (isTamil) "மொத்த தொடர் புள்ளிகள் (${publicState.totalMatches} ஆட்டங்கள்)" else "Overall Standings (${publicState.totalMatches} Matches)",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = InkBrown
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    sortedStandings.forEachIndexed { idx, p ->
                        val seatIdx = publicState.players.indexOfFirst { it.id == p.id }.coerceAtLeast(0)
                        val avatarPainter = com.boost.classic.ui.components.BoostAvatars.rememberPlayerAvatarPainter(
                            playerIndex = seatIdx,
                            isMe = p.id == myPlayerId,
                            myAvatarId = myAvatarId
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (idx == 0) BrightGold.copy(alpha = 0.35f) else PaperLight)
                                .border(
                                    width = if (idx == 0) 1.8.dp else 1.dp,
                                    color = if (idx == 0) InkBrown else PaperBorder.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (idx == 0) {
                                    BoostIcons.Trophy(size = 15.dp)
                                } else {
                                    BoostIcons.Medal(size = 15.dp)
                                }
                                Spacer(Modifier.width(4.dp))
                                Text(text = "#${idx + 1}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = InkBrown)
                                Spacer(Modifier.width(8.dp))
                                Image(
                                    painter = avatarPainter,
                                    contentDescription = p.displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .border(1.4.dp, InkBrown, CircleShape)
                                )
                                Spacer(Modifier.width(8.dp))
                                if (p.isBot && !publicState.isQuickMatch) {
                                    BoostIcons.BotBadge(size = 14.dp)
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = p.displayName,
                                    fontSize = 13.sp,
                                    fontWeight = if (idx == 0) FontWeight.Black else FontWeight.Bold,
                                    color = InkBrown
                                )
                            }
                            Text(
                                text = "${p.totalScore} PTS",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (idx == 0) InkBrown else WarmBrown
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            CartoonButton(
                onClick = { showFinalStandingsScreen = false },
                modifier = Modifier.fillMaxWidth(),
                containerColor = PaperLight,
                contentColor = InkBrown,
                height = 46.dp,
                paperSeed = 501
            ) {
                Text(
                    text = if (isTamil) "← கடைசி ஆட்ட முடிவைப் பார்" else "← View Last Match Result",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(10.dp))

            if (isHost) {
                CartoonButton(
                    onClick = { viewModel.startNextMatch() },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = BrightGold,
                    contentColor = InkBrown,
                    height = 52.dp,
                    paperSeed = 502
                ) {
                    Text(
                        text = if (isTamil) "▶ அதே வீரர்களுடன் தொடரவும் (${publicState.totalMatches} ஆட்டங்கள்)" else "▶ Continue Next Match (Same Players)",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
            } else {
                Text(
                    text = if (isTamil) "புதிய ஆட்டத்திற்கு ஹோஸ்டுக்காக காத்திருக்கிறது..." else "Waiting for host to continue or return to menu...",
                    fontSize = 12.sp,
                    color = WarmBrown,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
            }
        } else {
        // ─────────────────────────────────────────────────────────────────────
        //  MATCH RESULT SCREEN (Last Match Winner + Hand Stack Order)
        // ─────────────────────────────────────────────────────────────────────
        // Celebration Banner with Winner Profile Picture + Collected Card Nameplate
        val winnerAvatarPainter = com.boost.classic.ui.components.BoostAvatars.rememberPlayerAvatarPainter(
            playerIndex = winnerIndex,
            isMe = winner?.id == myPlayerId,
            myAvatarId = myAvatarId
        )
        val collectedCardName = publicState.winningActorName ?: ""
        val nameplateShape = remember(collectedCardName) {
            com.boost.classic.ui.components.organicPaperShape(
                seed = collectedCardName.hashCode() + 333,
                roughnessFraction = 0.085f
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF3E210E), Color(0xFF6E3814), Color(0xFFA65E1E))
                    )
                )
                .border(2.5.dp, InkBrown, RoundedCornerShape(22.dp))
                .padding(horizontal = 18.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BoostIcons.Trophy(size = 30.dp)
                    Text(
                        text = "BOOST!",
                        color = BrightGold,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                }
                Spacer(Modifier.height(10.dp))

                // Winner Profile Picture + Crown Badge
                Box(contentAlignment = Alignment.TopCenter) {
                    Image(
                        painter = winnerAvatarPainter,
                        contentDescription = winner?.displayName ?: "Winner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .size(78.dp)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF4D6))
                            .border(3.5.dp, BrightGold, CircleShape)
                    )
                    BoostIcons.Crown(size = 24.dp)
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = winner?.displayName ?: "Winner",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )

                if (collectedCardName.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isTamil) "சேகரித்த 3 ஒரே சீட்டுகள்:" else "Collected 3 Matching Cards",
                        color = LightCream.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .shadow(5.dp, nameplateShape)
                            .clip(nameplateShape)
                            .border(2.dp, BrightGold, nameplateShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.paper_nameplate_bg),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                        ) {
                            BoostIcons.Cards(size = 18.dp)
                            Text(
                                text = collectedCardName,
                                fontFamily = PaperSlipFont,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = InkBrown
                            )
                        }
                    }
                }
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
        if (isWaitingToStack) {
            val stackedCount = publicState.handStackOrder.size
            val spotsLeft = (publicState.totalPlayers - stackedCount).coerceAtLeast(1)
            val urgencyFraction = urgencyAnim.value.coerceIn(0f, 1f)
            val panicBorderColor = androidx.compose.ui.graphics.lerp(InkBrown, ErrorRed, panicAlpha)
            val urgencyBarColor = when {
                urgencyFraction < 0.35f -> ErrorRed
                urgencyFraction < 0.68f -> Color(0xFFE65100)
                else -> com.boost.classic.ui.components.ForestGreen
            }
            val pressureText = when {
                spotsLeft == 1 && stackedCount > 0 ->
                    if (isTamil) "கடைசி இடம்! இப்போதே தட்டுங்க (+100 pts தவிர்க்க)!"
                    else "LAST SPOT LEFT! Tap now or get +100 pts!"
                stackedCount > 0 ->
                    if (isTamil) "$stackedCount/${publicState.totalPlayers} கை வச்சாச்சு • $spotsLeft இடம் மிச்சம்!"
                    else "$stackedCount/${publicState.totalPlayers} stacked • $spotsLeft spots left!"
                else ->
                    if (isTamil) "முதல்ல கை வச்சு 0 pts பெறுங்க!"
                    else "First to stack scores 0 pts!"
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(232.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
                    .shadow(12.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(BrightGold, GoldenYellow)))
                    .border(3.5.dp, panicBorderColor, RoundedCornerShape(22.dp))
                    .clickable {
                        triggerStackTapVibration(context)
                        SoundEffects.playHandStack(context)
                        viewModel.submitHandStack()
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (spotsLeft == 1 && stackedCount > 0) ErrorRed else InkBrown)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = pressureText,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BoostIcons.HandSlap(
                        size = 54.dp,
                        modifier = Modifier.graphicsLayer { rotationZ = handShakeDeg }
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
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(InkBrown.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(urgencyFraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(6.dp))
                                .background(urgencyBarColor)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Live Hand Stack Order
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BoostIcons.HandSlap(size = 16.dp)
                    Text(
                        text = BoostStrings.handStackedOrderTitle(isTamil),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = InkBrown
                    )
                }
                Spacer(Modifier.height(10.dp))

                publicState.handStackOrder.forEachIndexed { idx, pId ->
                    val pIndex = publicState.players.indexOfFirst { it.id == pId }.coerceAtLeast(0)
                    val p = publicState.players.getOrNull(pIndex)
                    val avatarPainter = com.boost.classic.ui.components.BoostAvatars.rememberPlayerAvatarPainter(
                        playerIndex = pIndex,
                        isMe = p?.id == myPlayerId,
                        myAvatarId = myAvatarId
                    )
                    val pts = com.boost.classic.core.engine.TournamentState.calculatePointsForRank(idx + 1, publicState.players.size)
                    val medal = when (idx) {
                        0 -> "1st"
                        1 -> "2nd"
                        2 -> "3rd"
                        else -> "${idx + 1}th"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (idx == 0) BrightGold.copy(alpha = 0.28f) else PaperLight)
                            .border(
                                width = if (idx == 0) 1.5.dp else 1.dp,
                                color = if (idx == 0) InkBrown.copy(alpha = 0.5f) else PaperBorder.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = avatarPainter,
                                contentDescription = p?.displayName ?: pId,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, InkBrown, CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = p?.displayName ?: pId,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = InkBrown
                            )
                        }
                        Text(
                            text = "$pts PTS • $medal",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = WarmBrown
                        )
                    }
                }
            }
        }

        if (publicState.status == "COMPLETED" && !(isSeriesFinished && showFinalStandingsScreen)) {
            Spacer(Modifier.height(16.dp))

            if (!hasMoreMatches) {
                CartoonButton(
                    onClick = { showFinalStandingsScreen = true },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = BrightGold,
                    contentColor = InkBrown,
                    height = 54.dp,
                    paperSeed = 503
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BoostIcons.Trophy(size = 18.dp)
                        Text(
                            text = if (isTamil) "இறுதி தரவரிசையைக் காட்டு" else "Show Final Rank",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            } else {
                com.boost.classic.ui.components.SettingsParchmentCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = if (isTamil) "ஆட்டம் ${publicState.matchNumber}/${publicState.totalMatches} முடிந்தது — மொத்த புள்ளிகள் ஆட்டம் ${publicState.totalMatches} முடிந்தவுடன் காட்டப்படும்!" else "Match ${publicState.matchNumber}/${publicState.totalMatches} Complete — Overall total scores will be revealed after Match ${publicState.totalMatches}!",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmBrown,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(14.dp))

                if (isHost) {
                    CartoonButton(
                        onClick = { viewModel.startNextMatch() },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = GoldenYellow,
                        contentColor = InkBrown,
                        height = 52.dp,
                        paperSeed = 504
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
            }
        }
        }

        if (publicState.status == "COMPLETED") {

            var showReturnHomeConfirm by remember { mutableStateOf(false) }
            CartoonButton(
                onClick = { showReturnHomeConfirm = true },
                modifier = Modifier.fillMaxWidth(),
                containerColor = WarmBrown,
                contentColor = Color.White,
                height = 52.dp,
                paperSeed = 505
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
}

private data class FlyingPaperState(
    val id: String,
    val startTopLeft: Offset,
    val cardSize: IntSize,
    val targetCenter: Offset,
    val slipTextureRes: Int,
    val variantSeed: Int,
    val actorName: String,
    val isIncoming: Boolean = false,
    val linkedCardId: String? = null
)

@Composable
private fun FlyingPaperFlightOverlay(
    flight: FlyingPaperState,
    onFinished: () -> Unit
) {
    val localDensity = LocalDensity.current
    val progress = remember(flight.id) { Animatable(0f) }

    LaunchedEffect(flight.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 420,
                easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
            )
        )
        onFinished()
    }

    val t = progress.value
    val startCenter = if (flight.isIncoming) {
        flight.startTopLeft
    } else {
        Offset(
            x = flight.startTopLeft.x + flight.cardSize.width / 2f,
            y = flight.startTopLeft.y + flight.cardSize.height / 2f
        )
    }
    val endCenter = flight.targetCenter
    val arcLiftPx = with(localDensity) { 64.dp.toPx() }
    val arcSwingPx = with(localDensity) { if (flight.isIncoming) -36.dp.toPx() else 42.dp.toPx() }
    val controlPoint = Offset(
        x = ((startCenter.x + endCenter.x) * 0.5f) + arcSwingPx,
        y = minOf(startCenter.y, endCenter.y) - arcLiftPx
    )

    fun bezierAt(u: Float): Offset {
        val inv = 1f - u
        return Offset(
            x = (inv * inv * startCenter.x) + (2f * inv * u * controlPoint.x) + (u * u * endCenter.x),
            y = (inv * inv * startCenter.y) + (2f * inv * u * controlPoint.y) + (u * u * endCenter.y)
        )
    }

    val curCenter = bezierAt(t)
    val cardW = flight.cardSize.width.coerceAtLeast(1)
    val cardH = flight.cardSize.height.coerceAtLeast(1)
    val cardWDp = with(localDensity) { cardW.toDp() }
    val cardHDp = with(localDensity) { cardH.toDp() }
    val slipShape = remember(flight.id) {
        com.boost.classic.ui.components.organicPaperShape(
            seed = (flight.actorName.hashCode() * 31) + flight.variantSeed,
            roughnessFraction = 0.042f
        )
    }
    val midArcLift = sin(t * PI).toFloat()
    val paperScale = if (flight.isIncoming) {
        (0.28f + (0.72f * t)) + (0.06f * midArcLift)
    } else {
        (1f - (0.72f * t)) + (0.08f * midArcLift)
    }
    val paperAlpha = if (flight.isIncoming) {
        1f
    } else if (t < 0.85f) {
        1f
    } else {
        ((1f - t) / 0.15f).coerceIn(0f, 1f)
    }

    // Motion trail dots along the Bezier curve + golden landing ring on target avatar
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(99f)
    ) {
        listOf(0.06f, 0.12f, 0.18f).forEachIndexed { idx, lag ->
            val trailT = (t - lag).coerceIn(0f, 1f)
            if (trailT > 0.02f && t < 0.92f) {
                val pt = bezierAt(trailT)
                val trailAlpha = (0.45f - idx * 0.12f) * (1f - t)
                drawCircle(
                    color = BrightGold.copy(alpha = trailAlpha.coerceIn(0f, 1f)),
                    radius = (10f - idx * 2.5f).dp.toPx(),
                    center = pt
                )
            }
        }
        if (t > 0.72f) {
            val landT = ((t - 0.72f) / 0.28f).coerceIn(0f, 1f)
            drawCircle(
                color = BrightGold.copy(alpha = (1f - landT) * 0.9f),
                radius = (16.dp.toPx() + (22.dp.toPx() * landT)),
                center = endCenter,
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }

    // The flying folded paper slip itself
    Box(
        modifier = Modifier
            .zIndex(100f)
            .offset {
                IntOffset(
                    x = (curCenter.x - cardW / 2f).roundToInt(),
                    y = (curCenter.y - cardH / 2f).roundToInt()
                )
            }
            .size(width = cardWDp, height = cardHDp)
            .graphicsLayer {
                scaleX = paperScale
                scaleY = paperScale
                rotationY = if (flight.isIncoming) 0f else 180f * t
                rotationX = if (flight.isIncoming) 14f * midArcLift else 28f * midArcLift
                rotationZ = if (flight.isIncoming) 10f * (1f - t) else -22f * t
                cameraDistance = 14f * density
                alpha = paperAlpha
            }
            .shadow((6f + 14f * midArcLift).dp, slipShape)
            .clip(slipShape)
            .border(2.dp, BrightGold, slipShape)
    ) {
        Image(
            painter = painterResource(id = flight.slipTextureRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
    }
}
