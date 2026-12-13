package com.boost.classic.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.core.engine.Card
import com.boost.classic.core.engine.Player
import com.boost.classic.ui.theme.*

// ─────────────────────────────────────────────────────────────────────────────
//  Classic Cartoon UI Building Blocks (Bold Ink Outlines & Bouncy 3D Pop)
// ─────────────────────────────────────────────────────────────────────────────
fun Modifier.cartoonSurface(
    cornerRadius: Dp = 18.dp,
    borderWidth: Dp = 2.5.dp,
    borderColor: Color = InkBrown,
    shadowOffset: Dp = 4.dp,
    backgroundColor: Color = Color.White
): Modifier = this
    .drawBehind {
        val radiusPx = cornerRadius.toPx()
        val offsetPx = shadowOffset.toPx()
        drawRoundRect(
            color = borderColor,
            topLeft = Offset(0f, offsetPx),
            size = size,
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
    }
    .clip(RoundedCornerShape(cornerRadius))
    .background(backgroundColor)
    .border(borderWidth, borderColor, RoundedCornerShape(cornerRadius))

@Composable
fun CartoonCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    borderColor: Color = InkBrown,
    cornerRadius: Dp = 18.dp,
    shadowOffset: Dp = 4.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .cartoonSurface(
                cornerRadius = cornerRadius,
                borderColor = borderColor,
                shadowOffset = shadowOffset,
                backgroundColor = containerColor
            ),
        content = content
    )
}

@Composable
fun CartoonButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = WarmBrown,
    contentColor: Color = Color.White,
    borderColor: Color = InkBrown,
    cornerRadius: Dp = 16.dp,
    height: Dp = 54.dp,
    content: @Composable RowScope.() -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) 3.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cartoonBtnPress"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cartoonBtnScale"
    )

    val activeBg = if (enabled) containerColor else Color(0xFFD6CFC2)
    val activeBorder = if (enabled) borderColor else Color(0xFF9E9689)
    val activeContent = if (enabled) contentColor else Color(0xFF7D7568)

    Box(
        modifier = modifier
            .requiredHeight(height)
            .scale(scale)
            .drawBehind {
                val radiusPx = cornerRadius.toPx()
                val shadowPx = (4.dp - pressOffset).coerceAtLeast(0.dp).toPx()
                if (shadowPx > 0f) {
                    drawRoundRect(
                        color = activeBorder,
                        topLeft = Offset(0f, shadowPx),
                        size = size,
                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                    )
                }
            }
            .graphicsLayer { translationY = pressOffset.toPx() }
            .clip(RoundedCornerShape(cornerRadius))
            .background(activeBg)
            .border(2.5.dp, activeBorder, RoundedCornerShape(cornerRadius))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    SoundEffects.playButtonTap(context)
                    onClick()
                }
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides activeContent
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Cut Paper Slip Shape (serrated scissor-cut top & bottom edges)
// ─────────────────────────────────────────────────────────────────────────────
private val CutPaperSlipShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val teethCount = 10
    val toothW = w / teethCount
    val toothH = (h * 0.032f).coerceIn(4f, 10f)

    moveTo(0f, toothH)
    // Top serrated edge (left -> right)
    for (i in 0 until teethCount) {
        val midX = (i + 0.5f) * toothW
        val endX = (i + 1) * toothW
        lineTo(midX, 0f)
        lineTo(endX, toothH)
    }
    // Right edge
    lineTo(w, h - toothH)
    // Bottom serrated edge (right -> left)
    for (i in teethCount - 1 downTo 0) {
        val midX = (i + 0.5f) * toothW
        val startX = i * toothW
        lineTo(midX, h)
        lineTo(startX, h - toothH)
    }
    close()
}

// ─────────────────────────────────────────────────────────────────────────────
//  Folded Paper Card  (the authentic Tamil cutting paper slip)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun FoldedCardView(
    card: Card,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    isSelectable: Boolean = true,
    isFolded: Boolean = false,
    compact: Boolean = false,
    badgeText: String? = null,
    onClick: () -> Unit = {}
) {
    // Animated elevation
    val elevation by animateDpAsState(
        targetValue = if (isSelected) 12.dp else 4.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardElevation"
    )
    // Animated scale + playful cartoon tilt when selected
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardScale"
    )
    val tilt by animateFloatAsState(
        targetValue = if (isSelected) -2.2f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardTilt"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) BrightGold else InkBrown,
        animationSpec = tween(200),
        label = "cardBorder"
    )

    val cardHeight = if (compact) 130.dp else 140.dp
    val hPadding = if (compact) 6.dp else 10.dp

    Box(
        modifier = modifier
            .height(cardHeight)
            .scale(scale)
            .rotate(tilt)
            .shadow(elevation, CutPaperSlipShape)
            .clip(CutPaperSlipShape)
            .background(
                brush = if (isSelected)
                    Brush.verticalGradient(listOf(Color(0xFFFFFEF7), Color(0xFFFFF3CC), Color(0xFFFFE599)))
                else
                    Brush.verticalGradient(listOf(Color(0xFFFFFDF7), Color(0xFFFFF7E0), Color(0xFFFDE6A8)))
            )
            .drawBehind {
                // Faint notebook ruled horizontal lines
                val lineSpacing = size.height / 7f
                for (row in 1..6) {
                    val y = row * lineSpacing
                    drawLine(
                        color = Color(0xFF90CAF9).copy(alpha = 0.28f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.2f
                    )
                }
                // Faint vertical notebook margin line on the left
                val marginX = size.width * 0.14f
                drawLine(
                    color = Color(0xFFE57373).copy(alpha = 0.30f),
                    start = Offset(marginX, 0f),
                    end = Offset(marginX, size.height),
                    strokeWidth = 1.4f
                )
                // Center horizontal fold crease (shadow + highlight)
                val midY = size.height / 2f
                drawLine(
                    color = Color(0xFF8D6E63).copy(alpha = 0.25f),
                    start = Offset(0f, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 2.0f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(0f, midY + 2f),
                    end = Offset(size.width, midY + 2f),
                    strokeWidth = 1.5f
                )
            }
            .border(
                width = if (isSelected) 3.dp else 1.8.dp,
                color = borderColor,
                shape = CutPaperSlipShape
            )
            .clickable(
                enabled = isSelectable
            ) { onClick() }
            .padding(horizontal = hPadding, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Top mini label
            Text(
                text = "BOOST",
                fontSize = if (compact) 7.sp else 8.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = WarmBrown.copy(alpha = 0.5f)
            )

            // Middle content
            if (isFolded) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🤫", fontSize = if (compact) 16.sp else 20.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "SECRET",
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                        color = WarmBrown.copy(alpha = 0.4f)
                    )
                }
            } else {
                val len = card.actorName.length
                val textSize = when {
                    compact && len > 11 -> 9.sp
                    compact && len > 8  -> 10.sp
                    compact             -> 12.sp
                    len > 13            -> 9.5.sp
                    len > 10            -> 10.5.sp
                    len > 7             -> 12.5.sp
                    else                -> 15.sp
                }
                Text(
                    text = card.actorName,
                    fontSize = textSize,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBrown,
                    textAlign = TextAlign.Center,
                    lineHeight = if (compact) 13.sp else 16.sp,
                    maxLines = 2
                )
            }

            // Bottom mini label
            Text(
                text = "★",
                fontSize = if (compact) 8.sp else 10.sp,
                color = GoldenYellow.copy(alpha = 0.7f)
            )
        }

        if (!badgeText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(BrightGold)
                    .border(1.dp, InkBrown, RoundedCornerShape(5.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Black,
                    color = InkBrown,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  BOOST Token Badge  (rotating golden star token)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun BoostTokenBadge(
    holderName: String,
    roundNumber: Int = 1,
    isTamil: Boolean = false,
    isLocked: Boolean = roundNumber <= 1,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tokenSpin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue  = 8f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tokenRotation"
    )
    val glow by infiniteTransition.animateFloat(
        initialValue = if (isLocked) 0.96f else 0.94f,
        targetValue  = if (isLocked) 1.02f else 1.12f,
        animationSpec = infiniteRepeatable(
            animation  = tween(if (isLocked) 1200 else 750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tokenGlow"
    )
    val unlockedBorderColor by infiniteTransition.animateColor(
        initialValue = BrightGold,
        targetValue = Color(0xFF00E676),
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "unlockedBadgeBorder"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val radiusPx = 16.dp.toPx()
                drawRoundRect(
                    color = InkBrown,
                    topLeft = Offset(0f, 3.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(radiusPx, radiusPx)
                )
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    if (isLocked) {
                        listOf(Color(0xFF381F0D), Color(0xFF5A3416), Color(0xFF8C6239))
                    } else {
                        listOf(Color(0xFF4A250B), Color(0xFF9E5A14), BrightGold)
                    }
                )
            )
            .border(
                width = 2.5.dp,
                color = if (!isLocked) unlockedBorderColor else InkBrown,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .scale(glow)
                    .rotate(rotation)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(BrightGold, GoldenYellow))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("☕", fontSize = 17.sp)
            }
            Column {
                Text(
                    text = if (isTamil) "BOOST டோக்கன் (சுற்று $roundNumber)" else "BOOST TOKEN (ROUND $roundNumber)",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = GoldenYellow
                )
                Text(
                    text = holderName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }

        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isLocked) Color.White.copy(alpha = 0.15f)
                    else Color(0xFF00E676).copy(alpha = 0.25f)
                )
                .border(
                    width = 1.dp,
                    color = if (isLocked) Color.Transparent else Color(0xFF69F0AE),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (isLocked) {
                    if (isTamil) "🔒 பூட்டப்பட்டுள்ளது" else "🔒 LOCKED"
                } else {
                    if (isTamil) "🔓 திறக்கப்பட்டது" else "🔓 UNLOCKED"
                },
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
                color = if (isLocked) GoldenYellow else Color(0xFFB9F6CA),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  BOOST Token Folded Card In Hand (Shown inside the folded cards section)
//  Selectable by the holder to pass to the next player or keep in hand!
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun BoostTokenInHandCard(
    roundNumber: Int = 1,
    isSelected: Boolean = false,
    isTamil: Boolean = false,
    isSelectable: Boolean = true,
    isLocked: Boolean = roundNumber <= 1,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "handTokenPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = if (isSelected) 1.02f else 0.95f,
        targetValue = if (isSelected) 1.09f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tokenPulse"
    )

    val effectivelySelectable = isSelectable && !isLocked

    val unlockedGlowColor by infiniteTransition.animateColor(
        initialValue = BrightGold,
        targetValue = Color(0xFFFF6F00),
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "unlockedHandGlow"
    )

    val elevation by animateDpAsState(
        targetValue = when {
            isLocked -> 2.dp
            isSelected -> 10.dp
            else -> 6.dp
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tokenElevation"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isLocked -> Color.Gray.copy(alpha = 0.5f)
            isSelected -> BrightGold
            else -> unlockedGlowColor
        },
        animationSpec = tween(200),
        label = "tokenBorder"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    if (isLocked) listOf(
                        Color(0xFFF7F2E7),
                        Color(0xFFEFE8D8),
                        Color(0xFFE6DDC8)
                    ) else if (isSelected) listOf(
                        Color(0xFFFFFDE7),
                        Color(0xFFFFE082),
                        Color(0xFFFFCA28)
                    ) else listOf(
                        Color(0xFFFFF8E1),
                        Color(0xFFFFE082),
                        Color(0xFFFFD54F)
                    )
                )
            )
            .border(
                width = if (!isLocked) 2.5.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(enabled = effectivelySelectable) { onClick() }
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        // Horizontal fold crease line simulating authentic paper slip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color(0xFFC49000).copy(alpha = 0.4f), Color.Transparent)
                    )
                )
                .align(Alignment.Center)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Coffee Cup glowing badge
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                if (isLocked)
                                    listOf(Color(0xFF8D6E63), Color(0xFF5D4037), Color(0xFF3E2723))
                                else if (isSelected)
                                    listOf(Color(0xFFFFD54F), Color(0xFFFF8F00), Color(0xFF8B4513))
                                else
                                    listOf(Color(0xFFFF8F00), Color(0xFFD84315), Color(0xFF4E2609))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("☕", fontSize = 19.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isTamil) "☕ BOOST டோக்கன்" else "☕ BOOST TOKEN",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                        color = if (isLocked) Color.DarkGray else InkBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isSelected && !isLocked) {
                        Text(
                            text = if (isTamil) "✓ அனுப்ப தேர்வு!" else "✓ SELECTED TO PASS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmBrown
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = when {
                            isLocked ->
                                if (isTamil) "🔒 முதல் சுற்றில் பூட்டப்பட்டது • அடுத்த சுற்றில் அனுப்பலாம்"
                                else "🔒 Locked for your 1st round • Passable next round"
                            isSelected ->
                                if (isTamil) "✓ அடுத்தவருக்கு அனுப்பப்படும்"
                                else "✓ Will be passed to next player"
                            else ->
                                if (isTamil) "🔓 திறக்கப்பட்டது! தட்டினால் அனுப்பலாம்"
                                else "🔓 Unlocked! Tap to select & pass"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isLocked) Color.Gray else if (isSelected) InkBrown else WarmBrown.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Selection toggle pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when {
                            isLocked -> Color(0xFFEEEEEE)
                            isSelected -> BrightGold
                            else -> Color.White.copy(alpha = 0.7f)
                        }
                    )
                    .border(
                        1.dp,
                        if (isLocked) Color.LightGray else if (isSelected) WarmBrown else GoldenYellow,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Text(
                    text = when {
                        isLocked -> "🔒 " + if (isTamil) "பூட்டப்பட்டது" else "LOCKED"
                        isSelected -> "✓ " + if (isTamil) "அனுப்பு" else "PASS"
                        else -> "✋ " + if (isTamil) "கைவசம்" else "HOLD"
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isLocked) Color.Gray else if (isSelected) InkBrown else WarmBrown,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Hand-Stack Pile View (Overload with players + handStackOrder)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun HandStackPileView(
    players: List<Player>,
    handStackOrder: List<String>,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color.White),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "✋ HAND STACK PILE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = WarmBrown
            )
            Spacer(Modifier.height(8.dp))

            if (handStackOrder.isEmpty()) {
                Text(
                    text = "No hands placed yet.",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    handStackOrder.forEachIndexed { index, playerId ->
                        val player = players.find { it.id == playerId }
                        val medal = when (index) {
                            0 -> "🥇 1st (BOOST Winner)"
                            1 -> "🥈 2nd Place"
                            2 -> "🥉 3rd Place"
                            else -> "🏅 ${index + 1}th Place"
                        }
                        val bgColor = when (index) {
                            0 -> GoldenYellow.copy(alpha = 0.25f)
                            1 -> Color(0xFFE0E0E0).copy(alpha = 0.35f)
                            2 -> Color(0xFFCD7F32).copy(alpha = 0.2f)
                            else -> PaperBeige.copy(alpha = 0.4f)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bgColor)
                                .border(1.dp, PaperBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "✋",
                                    fontSize = 20.sp
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = player?.name ?: playerId,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = InkBrown
                                )
                            }
                            Text(
                                text = medal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = WarmBrown
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Active Player Turn Strip (Highlights who is currently playing)
// ─────────────────────────────────────────────────────────────────────────────
data class PlayerTurnInfo(
    val id: String,
    val name: String,
    val isMe: Boolean = false,
    val isConnected: Boolean = true
)

@Composable
fun PlayerTurnStrip(
    players: List<PlayerTurnInfo>,
    currentTurnIndex: Int,
    boostTokenHolderIndex: Int,
    isTamil: Boolean = false,
    darkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (players.isEmpty()) return

    val listState = rememberLazyListState()
    LaunchedEffect(currentTurnIndex) {
        if (currentTurnIndex in players.indices) {
            listState.animateScrollToItem(currentTurnIndex)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "activePlayerGlow")
    val activeBorderColor by infiniteTransition.animateColor(
        initialValue = BrightGold,
        targetValue = Color(0xFFFF6F00),
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "activePlayerBorder"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = if (isTamil) "ஆட்டக்காரர்கள் வரிசை" else "PLAYERS AT TABLE",
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.1.sp,
            color = if (darkSurface) BrightGold.copy(alpha = 0.9f) else WarmBrown.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 6.dp)
        )
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(players) { index, player ->
                val isPlaying = index == currentTurnIndex
                val hasToken = index == boostTokenHolderIndex

                Row(
                    modifier = Modifier
                        .shadow(
                            elevation = if (isPlaying) 12.dp else 1.dp,
                            shape = RoundedCornerShape(14.dp),
                            ambientColor = if (isPlaying) BrightGold else Color.Black,
                            spotColor = if (isPlaying) Color(0xFFFF8F00) else Color.Black
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isPlaying) {
                                Brush.horizontalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFD54F)))
                            } else {
                                Brush.horizontalGradient(listOf(Color.White, Color(0xFFFAF6EE)))
                            }
                        )
                        .border(
                            width = if (isPlaying) 2.5.dp else 1.8.dp,
                            color = when {
                                isPlaying -> activeBorderColor
                                !player.isConnected -> Color.Gray.copy(alpha = 0.45f)
                                darkSurface -> BrightGold.copy(alpha = 0.35f)
                                else -> InkBrown.copy(alpha = 0.7f)
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!player.isConnected) {
                        Text("📡", fontSize = 11.sp)
                    } else if (isPlaying) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                        )
                    }
                    Text(
                        text = if (isPlaying) {
                            "▶ ${player.name}"
                        } else {
                            player.name
                        },
                        fontSize = if (isPlaying) 13.sp else 12.sp,
                        fontWeight = if (isPlaying) FontWeight.Black else FontWeight.SemiBold,
                        color = if (isPlaying) InkBrown else Color.DarkGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (player.isMe) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isPlaying) WarmBrown else PaperBeige)
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isTamil) "நீங்கள்" else "YOU",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isPlaying) Color.White else WarmBrown
                            )
                        }
                    }
                    if (hasToken) {
                        Text("☕", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Multiplayer Voice Chat Bar (Mic, Speaker & Live Speaking Indicator)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun VoiceChatBar(
    isMicEnabled: Boolean,
    isSpeakerEnabled: Boolean,
    activeSpeakers: Map<String, String>,
    isTamil: Boolean = false,
    onToggleMic: (Boolean) -> Unit,
    onToggleSpeaker: () -> Unit,
    reactionsMuted: Boolean = false,
    onToggleMuteReactions: (() -> Unit)? = null,
    onSendReaction: ((emoji: String, label: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showEmojiPicker by remember { mutableStateOf(false) }
    val micPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleMic(true)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .cartoonSurface(
                cornerRadius = 14.dp,
                borderWidth = 2.dp,
                borderColor = InkBrown,
                shadowOffset = 3.dp,
                backgroundColor = Color.White
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mic toggle pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isMicEnabled) SuccessGreen else PaperLight)
                    .border(1.8.dp, InkBrown, RoundedCornerShape(10.dp))
                    .clickable {
                        SoundEffects.playButtonTap(context)
                        if (isMicEnabled) {
                            onToggleMic(false)
                        } else {
                            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.RECORD_AUDIO
                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onToggleMic(true)
                            } else {
                                micPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isMicEnabled) {
                        if (isTamil) "🎙️ மைக் ON" else "🎙️ MIC ON"
                    } else {
                        if (isTamil) "🔇 மைக் OFF" else "🔇 MIC OFF"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isMicEnabled) Color.White else InkBrown
                )
            }

            // Voice speaker toggle pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSpeakerEnabled) PaperBeige else Color(0xFFEEEEEE))
                    .border(1.8.dp, InkBrown, RoundedCornerShape(10.dp))
                    .clickable {
                        SoundEffects.playButtonTap(context)
                        onToggleSpeaker()
                    }
                    .padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isSpeakerEnabled) "🎧" else "🔈",
                    fontSize = 12.sp
                )
            }
        }

        // Live speaker status + optional Emoji Reaction Picker button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val speakingNames = activeSpeakers.values.toList()
            if (speakingNames.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen)
                    )
                    Text(
                        text = speakingNames.joinToString(", "),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = SuccessGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 72.dp)
                    )
                }
            } else if (onSendReaction == null) {
                Text(
                    text = if (isTamil) "குரல் அரட்டை" else "Voice Chat",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmBrown.copy(alpha = 0.6f)
                )
            }

            if (onSendReaction != null) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrightGold)
                            .border(1.8.dp, InkBrown, RoundedCornerShape(10.dp))
                            .clickable {
                                SoundEffects.playButtonTap(context)
                                showEmojiPicker = !showEmojiPicker
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "😊", fontSize = 12.sp)
                        Text(
                            text = if (isTamil) "எமோஜி ▾" else "React ▾",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown
                        )
                    }

                    DropdownMenu(
                        expanded = showEmojiPicker,
                        onDismissRequest = { showEmojiPicker = false },
                        modifier = Modifier
                            .background(Color.White)
                            .border(2.dp, InkBrown, RoundedCornerShape(14.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        val reactions = listOf(
                            "🔥" to "Fire!",
                            "⚡" to (if (isTamil) "வேகம்!" else "Hurry!"),
                            "👀" to "Hmm...",
                            "☕" to "BOOST!",
                            "😂" to "Haha!",
                            "👏" to (if (isTamil) "சூப்பர்!" else "Nice!"),
                            "😭" to (if (isTamil) "அச்சச்சோ!" else "Oh no!")
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            reactions.forEach { (emoji, label) ->
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(PaperLight)
                                        .border(1.2.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                        .clickable {
                                            triggerStackTapVibration(context)
                                            onSendReaction(emoji, label)
                                            showEmojiPicker = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = emoji, fontSize = 19.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (onToggleMuteReactions != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (reactionsMuted) Color(0xFFFFEBEE) else PaperLight)
                        .border(1.8.dp, InkBrown, RoundedCornerShape(10.dp))
                        .clickable {
                            SoundEffects.playButtonTap(context)
                            onToggleMuteReactions()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = if (reactionsMuted) "🔕" else "🔔", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ConfirmLeaveDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        CartoonCard(
            containerColor = LightCream,
            borderColor = InkBrown,
            cornerRadius = 22.dp,
            shadowOffset = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(PaperBeige)
                        .border(2.5.dp, InkBrown, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🚪", fontSize = 26.sp)
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = InkBrown,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = message,
                    fontSize = 14.sp,
                    color = WarmBrown,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CartoonButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        containerColor = PaperBeige,
                        contentColor = InkBrown,
                        height = 48.dp
                    ) {
                        Text(
                            text = cancelText,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = InkBrown
                        )
                    }

                    CartoonButton(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        containerColor = ErrorRed,
                        contentColor = Color.White,
                        height = 48.dp
                    ) {
                        Text(
                            text = confirmText,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameNoticeBanner(
    message: String,
    isLoadingNotice: Boolean = false,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .cartoonSurface(
                cornerRadius = 16.dp,
                borderWidth = 2.dp,
                borderColor = InkBrown,
                shadowOffset = 3.dp,
                backgroundColor = if (isLoadingNotice) PaperLight else PaperBeige
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(GoldenYellow)
                .border(1.5.dp, InkBrown, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = if (isLoadingNotice) "⏳" else "📣", fontSize = 15.sp)
        }
        Text(
            text = message,
            color = InkBrown,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f)
        )
        if (onDismiss != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .border(1.5.dp, InkBrown, RoundedCornerShape(8.dp))
                    .clickable { onDismiss() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "OK",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = InkBrown
                )
            }
        }
    }
}
