package com.boost.classic.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.boost.classic.R
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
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

val ForestGreen = Color(0xFF2B6B1E)

@Composable
fun WoodDeskBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.wood_desk_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        content()
    }
}

@Composable
fun ParchmentCard(
    modifier: Modifier = Modifier,
    seed: Int = 42,
    roughness: Float = 0.024f,
    tint: Color = Color(0xFFFFF7E0).copy(alpha = 0.22f),
    borderColor: Color = InkBrown,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = remember(seed, roughness) { organicPaperShape(seed = seed, roughnessFraction = roughness) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, shape)
            .clip(shape)
            .border(2.dp, borderColor, shape)
    ) {
        Image(
            painter = painterResource(id = R.drawable.paper_nameplate_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(tint)
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

@Composable
fun ParchmentTitleBanner(
    title: String,
    modifier: Modifier = Modifier,
    seed: Int = 71,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val shape = remember(seed) { organicPaperShape(seed = seed, roughnessFraction = 0.09f) }
    Box(
        modifier = modifier
            .shadow(5.dp, shape)
            .clip(shape)
            .border(2.dp, InkBrown, shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.paper_nameplate_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color(0xFFFFF8E6).copy(alpha = 0.28f))
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            if (leadingIcon != null) leadingIcon()
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = InkBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StitchedWoodBackButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Box(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF5D3017), Color(0xFF3E1E0D))))
            .border(1.8.dp, BrightGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .clickable {
                SoundEffects.playButtonTap(context)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFFFFF4D6),
            fontWeight = FontWeight.Black,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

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
    paperSeed: Int? = null,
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
    val paperShape = remember(paperSeed) {
        paperSeed?.let { organicPaperShape(seed = it, roughnessFraction = 0.08f) }
    }

    Box(
        modifier = modifier
            .requiredHeight(height)
            .scale(scale)
            .then(
                if (paperShape == null) {
                    Modifier.drawBehind {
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
                } else {
                    Modifier
                }
            )
            .graphicsLayer { translationY = pressOffset.toPx() }
            .then(
                if (paperShape != null) {
                    Modifier
                        .shadow((4.dp - pressOffset).coerceAtLeast(0.dp), paperShape)
                        .clip(paperShape)
                        .border(2.2.dp, activeBorder, paperShape)
                } else {
                    Modifier
                        .clip(RoundedCornerShape(cornerRadius))
                        .background(activeBg)
                        .border(2.5.dp, activeBorder, RoundedCornerShape(cornerRadius))
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    SoundEffects.playButtonTap(context)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (paperShape != null) {
            Image(
                painter = painterResource(id = R.drawable.paper_nameplate_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            val tintAlpha = when {
                !enabled -> 0.72f
                contentColor == Color.White -> 0.84f
                else -> 0.40f
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(activeBg.copy(alpha = tintAlpha))
            )
        }
        CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides activeContent
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
                content = content
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Organic Torn/Deckled Paper Edge Shape (dynamic per seed & dimensions)
// ─────────────────────────────────────────────────────────────────────────────
fun organicPaperShape(
    seed: Int,
    roughnessFraction: Float = 0.038f
): GenericShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@GenericShape

    val rng = kotlin.random.Random(seed)
    val amp = (minOf(w, h) * roughnessFraction).coerceIn(2.2f, 8.5f)
    val stepsH = (w / 11f).roundToInt().coerceIn(8, 28)
    val stepsV = (h / 11f).roundToInt().coerceIn(6, 28)
    val phase1 = rng.nextFloat() * 6.28f
    val phase2 = rng.nextFloat() * 6.28f

    fun jitter(t: Float, freq: Float, p: Float): Float {
        val wave = 0.5f + 0.30f * kotlin.math.sin(t * freq + p) +
            0.20f * kotlin.math.cos(t * (freq * 2.3f) + phase2)
        val micro = (rng.nextFloat() - 0.5f) * 0.55f
        return ((wave + micro).coerceIn(0f, 1f)) * amp
    }

    val startY = jitter(0f, 5f, phase1)
    moveTo(jitter(0f, 4f, phase2) * 0.5f, startY)

    // Top edge (left -> right)
    for (i in 1..stepsH) {
        val t = i.toFloat() / stepsH
        lineTo(t * w, jitter(t, 7.5f, phase1))
    }
    // Right edge (top -> bottom)
    for (i in 1..stepsV) {
        val t = i.toFloat() / stepsV
        lineTo(w - jitter(t, 6.8f, phase2), t * h)
    }
    // Bottom edge (right -> left)
    for (i in 1..stepsH) {
        val t = i.toFloat() / stepsH
        lineTo((1f - t) * w, h - jitter(t, 7.2f, phase1 + 1.3f))
    }
    // Left edge (bottom -> top)
    for (i in 1 until stepsV) {
        val t = i.toFloat() / stepsV
        lineTo(jitter(t, 6.5f, phase2 + 2.1f), (1f - t) * h)
    }
    close()
}

private fun organicSidesPaperShape(
    seed: Int,
    roughnessFraction: Float = 0.12f
): GenericShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@GenericShape

    val rng = kotlin.random.Random(seed)
    val amp = (minOf(w, h) * roughnessFraction).coerceIn(2.2f, 7.0f)
    val stepsV = (h / 8f).roundToInt().coerceIn(5, 18)
    val phase = rng.nextFloat() * 6.28f

    fun jitterX(t: Float, p: Float): Float {
        val wave = 0.5f + 0.35f * kotlin.math.sin(t * 7.2f + p) +
            0.15f * kotlin.math.cos(t * 15f + phase)
        val micro = (rng.nextFloat() - 0.5f) * 0.5f
        return ((wave + micro).coerceIn(0f, 1f)) * amp
    }

    // Straight top edge
    moveTo(jitterX(0f, phase), 0f)
    lineTo(w - jitterX(0f, phase + 1.7f), 0f)
    // Crumpled right edge
    for (i in 1..stepsV) {
        val t = i.toFloat() / stepsV
        lineTo(w - jitterX(t, phase + 1.7f), t * h)
    }
    // Straight bottom edge
    lineTo(jitterX(1f, phase), h)
    // Crumpled left edge
    for (i in 1 until stepsV) {
        val t = i.toFloat() / stepsV
        lineTo(jitterX(1f - t, phase), (1f - t) * h)
    }
    close()
}

// ─────────────────────────────────────────────────────────────────────────────
//  Folded Paper Card  (the authentic Tamil cutting paper slip)
// ─────────────────────────────────────────────────────────────────────────────
internal val paperSlipTextures = listOf(
    R.drawable.paper_slip_1,
    R.drawable.paper_slip_2,
    R.drawable.paper_slip_3,
    R.drawable.paper_slip_4
)

@Composable
fun FoldedCardView(
    card: Card,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    isSelectable: Boolean = true,
    isFolded: Boolean = false,
    compact: Boolean = false,
    badgeText: String? = null,
    isNewlyReceived: Boolean = false,
    isMatchingGlow: Boolean = false,
    variantSeed: Int = 0,
    customCardHeight: Dp? = null,
    flyTargetXOffsetDp: Float = -110f,
    onSwipeUpToPass: (() -> Unit)? = null,
    onSwipeUpToPassWithOrigin: ((Offset, IntSize) -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val dragOffsetY = remember(card.id) { Animatable(0f) }
    val flyOutProgress = remember(card.id) { Animatable(0f) }
    var isFlyingOut by remember(card.id) { mutableStateOf(false) }
    LaunchedEffect(isFlyingOut) {
        if (isFlyingOut) {
            kotlinx.coroutines.delay(600L)
            isFlyingOut = false
        }
    }
    var cardOriginInRoot by remember(card.id) { mutableStateOf(Offset.Zero) }
    var cardSize by remember(card.id) { mutableStateOf(IntSize.Zero) }

    val matchGlow = remember { Animatable(0f) }
    LaunchedEffect(isMatchingGlow) {
        if (isMatchingGlow) {
            while (true) {
                matchGlow.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
                matchGlow.animateTo(0.25f, tween(520, easing = FastOutSlowInEasing))
            }
        } else {
            matchGlow.snapTo(0f)
        }
    }

    // Animated elevation
    val elevation by animateDpAsState(
        targetValue = if (isSelected) 12.dp else if (isMatchingGlow) 8.dp else 4.dp,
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
        targetValue = when {
            isSelected || isMatchingGlow -> BrightGold
            else -> InkBrown
        },
        animationSpec = tween(220),
        label = "cardBorder"
    )

    val cardHeight = customCardHeight ?: if (compact) 130.dp else 140.dp
    val hPadding = if (compact) 6.dp else 10.dp
    val slipTextureRes = remember(card.id, card.actorName, variantSeed) {
        val base = (card.actorName.hashCode() and 0x7FFFFFFF)
        val idx = (base + variantSeed) % paperSlipTextures.size
        paperSlipTextures[idx]
    }
    val slipShape = remember(card.id, card.actorName, variantSeed) {
        organicPaperShape(
            seed = (card.actorName.hashCode() * 31) + variantSeed,
            roughnessFraction = 0.042f
        )
    }

    Box(
        modifier = modifier
            .height(cardHeight)
            .onGloballyPositioned { coords ->
                cardOriginInRoot = coords.positionInRoot()
                cardSize = coords.size
            }
            .graphicsLayer {
                val flyT = flyOutProgress.value
                translationY = dragOffsetY.value - (460.dp.toPx() * flyT)
                translationX = flyTargetXOffsetDp.dp.toPx() * flyT
                cameraDistance = 12f * density
                val dragLift = ((-dragOffsetY.value) / 260f).coerceIn(0f, 0.08f)
                val flyScale = 1f - (0.55f * flyT)
                scaleX = (scale + dragLift) * flyScale
                scaleY = (scale + dragLift) * flyScale
                rotationZ = tilt - (16f * flyT)
                alpha = if (isFlyingOut && onSwipeUpToPassWithOrigin != null) {
                    0f
                } else {
                    (1f - (flyT * 1.15f)).coerceIn(0f, 1f)
                }
            }
            .shadow(elevation, slipShape)
            .clip(slipShape)
            .border(
                width = if (isSelected || dragOffsetY.value < -15f) 3.dp else if (isMatchingGlow) 2.5.dp else 1.8.dp,
                color = if (dragOffsetY.value < -15f) BrightGold else borderColor,
                shape = slipShape
            )
            .pointerInput(card.id, isSelectable, onSwipeUpToPass != null || onSwipeUpToPassWithOrigin != null) {
                if (isSelectable && (onSwipeUpToPass != null || onSwipeUpToPassWithOrigin != null)) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { change, dragAmount ->
                            if (!isFlyingOut) {
                                change.consume()
                                coroutineScope.launch {
                                    dragOffsetY.snapTo((dragOffsetY.value + dragAmount).coerceIn(-160f, 16f))
                                }
                            }
                        },
                        onDragEnd = {
                            if (!isFlyingOut) {
                                coroutineScope.launch {
                                    if (dragOffsetY.value < -55f) {
                                        isFlyingOut = true
                                        if (onSwipeUpToPassWithOrigin != null) {
                                            onSwipeUpToPassWithOrigin(
                                                cardOriginInRoot + Offset(0f, dragOffsetY.value),
                                                cardSize
                                            )
                                        } else {
                                            flyOutProgress.animateTo(
                                                targetValue = 1f,
                                                animationSpec = tween(220, easing = FastOutLinearInEasing)
                                            )
                                            onSwipeUpToPass?.invoke()
                                        }
                                    } else {
                                        dragOffsetY.animateTo(0f, spring(dampingRatio = 0.65f))
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            if (!isFlyingOut) {
                                coroutineScope.launch {
                                    dragOffsetY.animateTo(0f, spring(dampingRatio = 0.65f))
                                }
                            }
                        }
                    )
                }
            }
            .clickable(
                enabled = isSelectable && !isFlyingOut
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = slipTextureRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        if (isSelected || matchGlow.value > 0.02f) {
            val glowAlpha = maxOf(
                if (isSelected) 0.24f else 0f,
                matchGlow.value * 0.34f
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(BrightGold.copy(alpha = glowAlpha))
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = hPadding, vertical = 10.dp)
        ) {
            Spacer(Modifier.height(2.dp))

            // Middle content
            if (isFolded) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BoostIcons.Lock(size = if (compact) 16.dp else 20.dp, isLocked = true)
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
                val maxWordLen = remember(card.actorName) {
                    card.actorName.trim().split(Regex("\\s+")).maxOfOrNull { it.length } ?: len
                }
                val textSize = when {
                    compact && (maxWordLen > 11 || len > 14) -> 9.5.sp
                    compact && (maxWordLen > 8 || len > 10)  -> 10.5.sp
                    compact                                  -> 12.5.sp
                    maxWordLen > 12 || len > 16              -> 10.sp
                    maxWordLen > 9 || len > 12               -> 11.5.sp
                    len > 7                                  -> 13.5.sp
                    else                                     -> 15.5.sp
                }
                Text(
                    text = card.actorName,
                    fontFamily = BoostDisplayFont,
                    fontSize = textSize,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBrown,
                    textAlign = TextAlign.Center,
                    lineHeight = (textSize.value + 3f).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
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
                BoostIcons.CupToken(size = 18.dp)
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BoostIcons.Lock(size = 11.dp, isLocked = isLocked)
                Text(
                    text = if (isLocked) {
                        if (isTamil) "பூட்டப்பட்டுள்ளது" else "LOCKED"
                    } else {
                        if (isTamil) "திறக்கப்பட்டது" else "UNLOCKED"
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
    compact: Boolean = false,
    customCardHeight: Dp? = null,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "handTokenPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = if (isSelected) 1.03f else 0.96f,
        targetValue = if (isSelected) 1.10f else 1.04f,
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
            else -> 5.dp
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tokenElevation"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isLocked -> Color.Gray.copy(alpha = 0.55f)
            isSelected -> BrightGold
            else -> unlockedGlowColor
        },
        animationSpec = tween(200),
        label = "tokenBorder"
    )

    val cardHeight = customCardHeight ?: if (compact) 130.dp else 140.dp
    val isTightHeight = cardHeight < 126.dp
    val hPadding = if (compact) 5.dp else 8.dp
    val vPadding = if (isTightHeight) 5.dp else 7.dp
    val tokenSlipShape = remember { organicPaperShape(seed = 909, roughnessFraction = 0.042f) }

    Box(
        modifier = modifier
            .height(cardHeight)
            .shadow(elevation, tokenSlipShape)
            .clip(tokenSlipShape)
            .background(
                Brush.verticalGradient(
                    if (isLocked) listOf(
                        Color(0xFFF7F2E7),
                        Color(0xFFEFE8D8),
                        Color(0xFFE2D7C0)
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
                width = if (isSelected) 3.dp else if (!isLocked) 2.2.dp else 1.6.dp,
                color = borderColor,
                shape = tokenSlipShape
            )
            .clickable(enabled = effectivelySelectable) { onClick() }
            .padding(horizontal = hPadding, vertical = vPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "TOKEN",
                fontSize = if (isTightHeight) 6.5.sp else 7.5.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                color = WarmBrown.copy(alpha = 0.65f),
                maxLines = 1,
                softWrap = false
            )

            Box(
                modifier = Modifier
                    .size(if (isTightHeight) 24.dp else 30.dp)
                    .scale(if (isLocked) 1f else pulseScale)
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
                BoostIcons.CupToken(size = if (isTightHeight) 14.dp else 18.dp)
            }

            Text(
                text = if (isTamil) "டோக்கன்" else "BOOST",
                fontSize = if (isTightHeight) 9.sp else 10.sp,
                fontWeight = FontWeight.Black,
                color = if (isLocked) Color.DarkGray else InkBrown,
                maxLines = 1,
                softWrap = false
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        when {
                            isLocked -> Color(0xFFEEEEEE)
                            isSelected -> BrightGold
                            else -> Color.White.copy(alpha = 0.88f)
                        }
                    )
                    .border(
                        1.dp,
                        if (isLocked) Color.LightGray else if (isSelected) WarmBrown else GoldenYellow,
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (!isSelected) {
                        BoostIcons.Lock(isLocked = isLocked, size = 8.dp)
                    }
                    Text(
                        text = when {
                            isLocked -> if (isTamil) "பூட்டு" else "LOCKED"
                            isSelected -> "✓ " + if (isTamil) "அனுப்பு" else "PASS"
                            else -> if (isTamil) "தயார்" else "READY"
                        },
                        fontSize = 7.5.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isLocked) Color.Gray else if (isSelected) InkBrown else WarmBrown,
                        maxLines = 1,
                        softWrap = false
                    )
                }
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
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = PaperLight),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BoostIcons.HandSlap(size = 15.dp)
                Text(
                    text = "HAND STACK PILE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = WarmBrown
                )
            }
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
                            0 -> "1st (BOOST Winner)"
                            1 -> "2nd Place"
                            2 -> "3rd Place"
                            else -> "${index + 1}th Place"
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
                                BoostIcons.HandSlap(size = 18.dp)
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
//  Active Player Turn Strip (Classic Cartoon Avatars on Wood Strip)
// ─────────────────────────────────────────────────────────────────────────────
data class AvatarOption(
    val id: String,
    val labelEn: String,
    val labelTa: String,
    val drawableResId: Int
)

object BoostAvatars {
    val all = listOf(
        AvatarOption("male_1", "Boy 1", "சிறுவன் 1", R.drawable.avatar_male_1),
        AvatarOption("male_2", "Boy 2", "சிறுவன் 2", R.drawable.avatar_male_2),
        AvatarOption("friend_2", "Boy 3", "சிறுவன் 3", R.drawable.avatar_friend_2),
        AvatarOption("friend_3", "Boy 4", "சிறுவன் 4", R.drawable.avatar_friend_3),
        AvatarOption("friend_4", "Boy 5", "சிறுவன் 5", R.drawable.avatar_friend_4),
        AvatarOption("female_1", "Girl 1", "சிறுமி 1", R.drawable.avatar_female_1),
        AvatarOption("female_2", "Girl 2", "சிறுமி 2", R.drawable.avatar_female_2),
        AvatarOption("friend_1", "Girl 3", "சிறுமி 3", R.drawable.avatar_friend_1),
        AvatarOption("friend_5", "Girl 4", "சிறுமி 4", R.drawable.avatar_friend_5),
        AvatarOption("friend_6", "Girl 5", "சிறுமி 5", R.drawable.avatar_friend_6),
        AvatarOption("friend_7", "Girl 6", "சிறுமி 6", R.drawable.avatar_friend_7),
        AvatarOption("friend_8", "Girl 7", "சிறுமி 7", R.drawable.avatar_friend_8),
        AvatarOption("friend_9", "Girl 8", "சிறுமி 8", R.drawable.avatar_friend_9)
    )

    fun drawableForId(avatarId: String): Int =
        all.find { it.id == avatarId }?.drawableResId ?: R.drawable.avatar_male_1

    fun drawableForSeat(playerIndex: Int, isMe: Boolean, myAvatarId: String): Int =
        if (isMe) drawableForId(myAvatarId)
        else all[playerIndex % all.size].drawableResId

    @Composable
    fun rememberPlayerAvatarPainter(
        playerIndex: Int,
        isMe: Boolean,
        myAvatarId: String
    ): androidx.compose.ui.graphics.painter.Painter {
        val context = LocalContext.current
        val photoVersion = if (isMe) SettingsPrefs.getCustomPhotoVersion(context) else 0L
        val customBitmap = remember(isMe, photoVersion) {
            if (isMe && photoVersion > 0L) {
                val file = SettingsPrefs.getCustomPhotoFile(context)
                if (file.exists()) {
                    try {
                        android.graphics.BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    } catch (_: Exception) {
                        null
                    }
                } else null
            } else null
        }
        return if (customBitmap != null) {
            remember(customBitmap) {
                androidx.compose.ui.graphics.painter.BitmapPainter(customBitmap)
            }
        } else {
            painterResource(id = drawableForSeat(playerIndex, isMe, myAvatarId))
        }
    }
}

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
    matchNumber: Int = 1,
    turnSecondsRemaining: Int? = null,
    turnSecondsLeftProvider: (() -> Int)? = null,
    turnTotalSeconds: Int = 60,
    isBoostTokenLocked: Boolean = true,
    activeReaction: com.boost.classic.data.network.QuickReaction? = null,
    hideBotBadges: Boolean = false,
    onNextPlayerProfilePositioned: ((Offset) -> Unit)? = null,
    onPrevPlayerProfilePositioned: ((Offset) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (players.isEmpty()) return

    val context = LocalContext.current
    val myAvatarId = SettingsPrefs.getAvatarId(context)
    val playerCount = players.size
    val meIndex = remember(players) {
        players.indexOfFirst { it.isMe }.takeIf { it >= 0 } ?: 0
    }
    val nextTargetIndex = (meIndex + 1) % playerCount
    val prevTargetIndex = (meIndex - 1 + playerCount) % playerCount

    val infiniteTransition = rememberInfiniteTransition(label = "activePlayerGlow")
    val activeBorderColor by infiniteTransition.animateColor(
        initialValue = BrightGold,
        targetValue = Color(0xFFFF8F00),
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "activePlayerBorder"
    )

    val bannerShape = remember {
        GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            val notch = (h * 0.14f).coerceIn(2.5f, 5f)
            moveTo(notch, 0f)
            lineTo(w * 0.30f, 1.5f)
            lineTo(w * 0.55f, 0f)
            lineTo(w * 0.80f, 1.5f)
            lineTo(w - notch, 0f)
            lineTo(w, h * 0.28f)
            lineTo(w - notch * 0.8f, h * 0.52f)
            lineTo(w, h * 0.78f)
            lineTo(w - notch, h)
            lineTo(w * 0.65f, h - 1.5f)
            lineTo(w * 0.35f, h)
            lineTo(notch, h)
            lineTo(0f, h * 0.74f)
            lineTo(notch * 0.8f, h * 0.48f)
            lineTo(0f, h * 0.24f)
            close()
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val availableWidth = maxWidth
        val tableSize = if (maxHeight != Dp.Infinity) {
            minOf(availableWidth, maxHeight).coerceIn(200.dp, 420.dp)
        } else {
            availableWidth.coerceIn(260.dp, 420.dp)
        }

        val baseAvatarSize = when {
            playerCount <= 5 -> (tableSize * 0.145f).coerceIn(40.dp, 54.dp)
            playerCount <= 7 -> (tableSize * 0.125f).coerceIn(35.dp, 46.dp)
            else -> (tableSize * 0.105f).coerceIn(30.dp, 40.dp)
        }
        val activeAvatarSize = baseAvatarSize + 5.dp
        val ringBoxSize = activeAvatarSize + 10.dp
        val nameplateMaxWidth = when {
            playerCount <= 5 -> (tableSize * 0.25f).coerceIn(72.dp, 94.dp)
            playerCount <= 7 -> (tableSize * 0.22f).coerceIn(62.dp, 82.dp)
            else -> (tableSize * 0.19f).coerceIn(52.dp, 72.dp)
        }
        val nameFontSize = when {
            playerCount <= 5 -> 10.sp
            playerCount <= 7 -> 9.5.sp
            else -> 8.5.sp
        }
        val tokenFontSize = if (playerCount >= 8) 9.sp else 10.5.sp

        val density = LocalDensity.current
        val edgePadPx = with(density) { 8.dp.toPx() }
        val estNodeWidthPx = with(density) { nameplateMaxWidth.toPx() }
        val estNodeHeightPx = with(density) { (ringBoxSize + 18.dp).toPx() }

        val tableTransition = rememberInfiniteTransition(label = "tableAmbient")
        val centerPileFloat by tableTransition.animateFloat(
            initialValue = -1.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(3400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "centerPileFloat"
        )
        val centerPileTilt by tableTransition.animateFloat(
            initialValue = -1.8f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(3800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "centerPileTilt"
        )
        val tokenHolderGlowAlpha by tableTransition.animateFloat(
            initialValue = 0.34f,
            targetValue = 0.72f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "tokenHolderGlowAlpha"
        )

        Box(
            modifier = Modifier.size(tableSize)
        ) {
            // Circular wooden tabletop surface (clipped independently so edge badges never clip)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(22.dp, CircleShape)
                    .clip(CircleShape)
                    .border(4.dp, Color(0xFF241006), CircleShape)
            ) {
                // Wooden round tabletop background
                Image(
                    painter = painterResource(id = R.drawable.wooden_table_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Warm overhead lamp spotlight + subtle dark edge vignette
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFE59E).copy(alpha = 0.14f),
                                    Color.Transparent,
                                    Color(0xFF150703).copy(alpha = 0.38f)
                                )
                            )
                        )
                )
                // 3D beveled wooden rim & inner carved groove
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color(0xFFC27D38).copy(alpha = 0.68f),
                                    Color(0xFF1A0904).copy(alpha = 0.78f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .padding(5.dp)
                        .border(1.2.dp, Color(0xFF1E0B05).copy(alpha = 0.45f), CircleShape)
                )
            }

            // Center pile of folded paper chits on the table + directional pass & token-transfer travel animations
            val passGlide = remember { Animatable(1f) }
            var prevTurnIdx by remember { mutableIntStateOf(currentTurnIndex) }
            var passFromIdx by remember { mutableIntStateOf(currentTurnIndex) }
            var passToIdx by remember { mutableIntStateOf(currentTurnIndex) }
            LaunchedEffect(currentTurnIndex) {
                if (prevTurnIdx != currentTurnIndex) {
                    passFromIdx = prevTurnIdx
                    passToIdx = currentTurnIndex
                    prevTurnIdx = currentTurnIndex
                    passGlide.snapTo(0f)
                    passGlide.animateTo(1f, animationSpec = tween(600, easing = FastOutSlowInEasing))
                }
            }

            val tokenTravel = remember { Animatable(1f) }
            val tokenTransferPulse = remember { Animatable(0f) }
            var prevTokenIdx by remember { mutableIntStateOf(boostTokenHolderIndex) }
            var tokenFromIdx by remember { mutableIntStateOf(boostTokenHolderIndex) }
            var tokenToIdx by remember { mutableIntStateOf(boostTokenHolderIndex) }
            LaunchedEffect(boostTokenHolderIndex) {
                if (prevTokenIdx != boostTokenHolderIndex) {
                    tokenFromIdx = prevTokenIdx
                    tokenToIdx = boostTokenHolderIndex
                    prevTokenIdx = boostTokenHolderIndex
                    tokenTravel.snapTo(0f)
                    tokenTransferPulse.snapTo(1f)
                    tokenTravel.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
                    tokenTransferPulse.animateTo(0f, animationSpec = tween(650, easing = FastOutSlowInEasing))
                }
            }

            val slipW = (tableSize * 0.105f).coerceIn(28.dp, 38.dp)
            val slipH = slipW // Square 4-folded chit proportions
            val travelRadiusPx = with(density) { (tableSize * 0.34f).toPx() }
            fun seatAngle(seatIdx: Int): Double {
                val rel = (seatIdx - meIndex + playerCount) % playerCount
                return (PI / 2.0) + (2.0 * PI * rel.toDouble() / playerCount.toDouble())
            }

            // Match-start folded papers drop from top + deal to every player (calm readable speed)
            val dealTimeline = remember(matchNumber) { Animatable(0f) }
            LaunchedEffect(matchNumber, playerCount) {
                dealTimeline.snapTo(0f)
                dealTimeline.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1700, easing = LinearEasing)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.align(Alignment.Center)
            ) {
                val slipConfigs = listOf(
                    Triple(R.drawable.paper_slip_1, -24f, Pair((-8).dp, 4.dp)),
                    Triple(R.drawable.paper_slip_2, 18f, Pair(8.dp, 2.dp)),
                    Triple(R.drawable.paper_slip_3, -8f, Pair((-3).dp, (-4).dp)),
                    Triple(R.drawable.paper_slip_4, 10f, Pair(3.dp, 0.dp))
                )
                slipConfigs.forEachIndexed { idx, (resId, angle, offsetPair) ->
                    val pileShape = remember(idx) { organicPaperShape(seed = 500 + idx, roughnessFraction = 0.04f) }
                    val dir = if (idx % 2 == 0) 1f else -1f
                    Box(
                        modifier = Modifier
                            .offset(x = offsetPair.first, y = offsetPair.second)
                            .graphicsLayer {
                                translationY = centerPileFloat.dp.toPx() * dir
                                rotationZ = angle + (centerPileTilt * dir)
                            }
                            .size(width = slipW, height = slipH)
                            .shadow(4.dp, pileShape)
                            .clip(pileShape)
                            .border(1.1.dp, InkBrown.copy(alpha = 0.65f), pileShape)
                    ) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Folded chit cross-crease lines so center slips look clearly folded
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawLine(
                                color = InkBrown.copy(alpha = 0.28f),
                                start = Offset(size.width * 0.5f, 0f),
                                end = Offset(size.width * 0.5f, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = InkBrown.copy(alpha = 0.28f),
                                start = Offset(0f, size.height * 0.5f),
                                end = Offset(size.width, size.height * 0.5f),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }
                }

                // Paper-passing slip traveling from passing player toward next player
                // (Skip when local player passed, since the swiped card itself flies to the next profile)
                if (passGlide.value < 0.99f && passFromIdx != meIndex) {
                    val glideT = passGlide.value
                    val aFrom = seatAngle(passFromIdx)
                    val aTo = seatAngle(passToIdx)
                    val fromX = travelRadiusPx * cos(aFrom).toFloat()
                    val fromY = travelRadiusPx * sin(aFrom).toFloat()
                    val toX = travelRadiusPx * cos(aTo).toFloat()
                    val toY = travelRadiusPx * sin(aTo).toFloat()
                    val glideShape = remember { organicPaperShape(seed = 777, roughnessFraction = 0.05f) }
                    Image(
                        painter = painterResource(id = R.drawable.paper_slip_1),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .graphicsLayer {
                                translationX = fromX + (toX - fromX) * glideT
                                translationY = (fromY + (toY - fromY) * glideT) - (14.dp.toPx() * sin(glideT * PI).toFloat())
                                rotationZ = -18f + (36f * glideT)
                                alpha = (1f - kotlin.math.abs(glideT - 0.5f) * 1.4f).coerceIn(0.25f, 1f)
                            }
                            .size(width = slipW * 0.92f, height = slipH * 0.92f)
                            .clip(glideShape)
                            .border(1.4.dp, BrightGold, glideShape)
                    )
                }

                // Golden BOOST token traveling from previous holder to next player
                if (tokenTravel.value < 0.99f) {
                    val tokT = tokenTravel.value
                    val aFrom = seatAngle(tokenFromIdx)
                    val aTo = seatAngle(tokenToIdx)
                    val fromX = travelRadiusPx * cos(aFrom).toFloat()
                    val fromY = travelRadiusPx * sin(aFrom).toFloat()
                    val toX = travelRadiusPx * cos(aTo).toFloat()
                    val toY = travelRadiusPx * sin(aTo).toFloat()
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                translationX = fromX + (toX - fromX) * tokT
                                translationY = (fromY + (toY - fromY) * tokT) - (18.dp.toPx() * sin(tokT * PI).toFloat())
                                val sc = 1f + 0.25f * sin(tokT * PI).toFloat()
                                scaleX = sc
                                scaleY = sc
                            }
                            .size(28.dp)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0xFFFFF8C4), BrightGold, Color(0xFF8C4A08))))
                            .border(1.8.dp, InkBrown, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        BoostIcons.CupToken(size = 16.dp)
                    }
                }

                // Golden ripple when BOOST token transfers
                if (tokenTransferPulse.value > 0.01f) {
                    val p = tokenTransferPulse.value
                    Canvas(modifier = Modifier.size(slipW * 2.2f)) {
                        drawCircle(
                            color = BrightGold.copy(alpha = p * 0.65f),
                            radius = (size.minDimension * 0.5f) * (1.15f - p * 0.5f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }

                // Match-start drop from top (0..0.32) & rapid deal to all players (0.32..1.0)
                val dt = dealTimeline.value
                if (dt > 0f && dt < 0.99f) {
                    val dealShape = remember { organicPaperShape(seed = 808, roughnessFraction = 0.05f) }
                    if (dt < 0.34f) {
                        val dropP = (dt / 0.34f).coerceIn(0f, 1f)
                        val easedDrop = 1f - (1f - dropP) * (1f - dropP)
                        for (k in 0 until 4) {
                            Image(
                                painter = painterResource(id = paperSlipTextures[k % paperSlipTextures.size]),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .graphicsLayer {
                                        translationY = (-190.dp.toPx()) * (1f - easedDrop) + ((k - 1.5f) * 3.dp.toPx())
                                        translationX = ((k - 1.5f) * 4.dp.toPx()) * (1f - easedDrop * 0.4f)
                                        rotationZ = (-20f + k * 14f) * (1f - easedDrop * 0.35f)
                                        val s = 1.15f - 0.15f * easedDrop
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .size(width = slipW, height = slipH)
                                    .shadow(6.dp, dealShape)
                                    .clip(dealShape)
                                    .border(1.2.dp, InkBrown.copy(alpha = 0.7f), dealShape)
                            )
                        }
                    } else {
                        val totalDeals = (playerCount * 3).coerceAtMost(24)
                        val dealPhase = ((dt - 0.34f) / 0.66f).coerceIn(0f, 1f)
                        for (d in 0 until totalDeals) {
                            val startFrac = (d.toFloat() / totalDeals.toFloat()) * 0.72f
                            val localT = ((dealPhase - startFrac) / 0.28f).coerceIn(0f, 1f)
                            if (localT > 0.01f && localT < 0.99f) {
                                val targetSeat = d % playerCount
                                val angle = seatAngle(targetSeat)
                                val dx = travelRadiusPx * cos(angle).toFloat()
                                val dy = travelRadiusPx * sin(angle).toFloat()
                                Image(
                                    painter = painterResource(id = paperSlipTextures[d % paperSlipTextures.size]),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .graphicsLayer {
                                            translationX = dx * localT
                                            translationY = dy * localT - (10.dp.toPx() * sin(localT * PI).toFloat())
                                            rotationZ = (d * 25f) + (180f * localT)
                                            val sc = 0.95f - 0.35f * localT
                                            scaleX = sc
                                            scaleY = sc
                                            alpha = (1f - localT * 0.85f).coerceIn(0f, 1f)
                                        }
                                        .size(width = slipW * 0.85f, height = slipH * 0.85f)
                                        .clip(dealShape)
                                        .border(1.dp, InkBrown.copy(alpha = 0.6f), dealShape)
                                )
                            }
                        }
                    }
                }
            }

            // Oval arrangement of all players anchored with local player at bottom center
            androidx.compose.ui.layout.Layout(
                modifier = Modifier.fillMaxSize(),
                content = {
                    players.forEachIndexed { index, player ->
                        val isPlaying = index == currentTurnIndex
                        val hasToken = index == boostTokenHolderIndex
                        val isBot = !hideBotBadges && player.name.startsWith("Bot ", ignoreCase = true)
                        val avatarPainter = BoostAvatars.rememberPlayerAvatarPainter(index, player.isMe, myAvatarId)
                        val showTimerRing = isPlaying && (turnSecondsLeftProvider != null || turnSecondsRemaining != null) && turnTotalSeconds > 0

                        val displayLabel = buildString {
                            append(player.name)
                            if (player.isMe && playerCount <= 6) {
                                append(if (isTamil) " (நீங்கள்)" else " (You)")
                            }
                        }
                        val playerReaction = activeReaction?.takeIf {
                            it.senderId == player.id || it.senderName.equals(player.name, ignoreCase = true)
                        }

                        val tokenReceiveHop = remember(player.id) { Animatable(0f) }
                        LaunchedEffect(hasToken) {
                            if (hasToken) {
                                tokenReceiveHop.snapTo(1f)
                                tokenReceiveHop.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.48f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                        val avatarFocusScale by animateFloatAsState(
                            targetValue = when {
                                isPlaying -> 1.07f
                                hasToken -> 1.04f
                                else -> 1f
                            },
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "avatarFocusScale"
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .widthIn(max = nameplateMaxWidth)
                                .graphicsLayer {
                                    val hop = tokenReceiveHop.value
                                    translationY = (-8.dp.toPx()) * hop
                                    scaleX = avatarFocusScale + (0.10f * hop)
                                    scaleY = avatarFocusScale + (0.10f * hop)
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(ringBoxSize)
                                    .then(
                                        if ((index == nextTargetIndex && onNextPlayerProfilePositioned != null) ||
                                            (index == prevTargetIndex && onPrevPlayerProfilePositioned != null)
                                        ) {
                                            Modifier.onGloballyPositioned { coords ->
                                                val pos = coords.positionInRoot()
                                                val center = Offset(
                                                    pos.x + coords.size.width / 2f,
                                                    pos.y + coords.size.height / 2f
                                                )
                                                if (index == nextTargetIndex) onNextPlayerProfilePositioned?.invoke(center)
                                                if (index == prevTargetIndex) onPrevPlayerProfilePositioned?.invoke(center)
                                            }
                                        } else Modifier
                                    )
                                    .drawBehind {
                                        if (isPlaying) {
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    listOf(
                                                        BrightGold.copy(alpha = tokenHolderGlowAlpha * 0.85f),
                                                        activeBorderColor.copy(alpha = 0.25f),
                                                        Color.Transparent
                                                    )
                                                ),
                                                radius = size.minDimension * 0.66f
                                            )
                                        }
                                    }
                            ) {
                                if (hasToken) {
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(
                                                        BrightGold.copy(alpha = tokenHolderGlowAlpha),
                                                        GoldenYellow.copy(alpha = tokenHolderGlowAlpha * 0.35f),
                                                        Color.Transparent
                                                    )
                                                ),
                                                CircleShape
                                            )
                                    )
                                }
                                if (showTimerRing) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val secs = turnSecondsLeftProvider?.invoke() ?: turnSecondsRemaining ?: 0
                                        val timerProgress = (secs.toFloat() / turnTotalSeconds.toFloat()).coerceIn(0f, 1f)
                                        val timerRingColor = if (secs <= 15) ErrorRed else BrightGold
                                        val strokeW = 3.dp.toPx()
                                        drawArc(
                                            color = Color.Black.copy(alpha = 0.4f),
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = strokeW)
                                        )
                                        drawArc(
                                            color = timerRingColor,
                                            startAngle = -90f,
                                            sweepAngle = 360f * timerProgress,
                                            useCenter = false,
                                            style = Stroke(width = strokeW, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                        )
                                    }
                                }

                                Image(
                                    painter = avatarPainter,
                                    contentDescription = player.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(if (isPlaying) activeAvatarSize else baseAvatarSize)
                                        .shadow(if (isPlaying) 6.dp else 3.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFF4D6))
                                        .border(
                                            width = if (isPlaying && !showTimerRing) 2.5.dp else 1.8.dp,
                                            color = if (isPlaying && !showTimerRing) activeBorderColor else InkBrown,
                                            shape = CircleShape
                                        )
                                )

                                // BOOST Token + Lock/Unlock status badge (top-left, always above avatar & timer ring)
                                if (hasToken) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .offset(x = (-8).dp, y = (-4).dp)
                                            .zIndex(10f)
                                            .shadow(8.dp, RoundedCornerShape(8.dp))
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isBoostTokenLocked) Color(0xFFF2ECE1) else BrightGold)
                                            .border(
                                                width = 1.4.dp,
                                                color = if (isBoostTokenLocked) WarmBrown else InkBrown,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 5.dp, vertical = 2.5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            BoostIcons.CupToken(size = if (playerCount >= 8) 9.dp else 11.dp)
                                            BoostIcons.Lock(isLocked = isBoostTokenLocked, size = if (playerCount >= 8) 8.dp else 10.dp)
                                        }
                                    }
                                }

                                // Animated turn indicator pointer above active player
                                if (isPlaying) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .offset(y = (-8).dp)
                                            .zIndex(11f)
                                            .graphicsLayer {
                                                translationY = centerPileFloat.dp.toPx() * 1.3f
                                            }
                                            .shadow(4.dp, CircleShape)
                                            .clip(CircleShape)
                                            .background(BrightGold)
                                            .border(1.2.dp, InkBrown, CircleShape)
                                            .padding(horizontal = 4.dp, vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "▼",
                                            fontSize = 8.sp,
                                            lineHeight = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            color = InkBrown
                                        )
                                    }
                                }

                                // Live Reaction Bubble near player's profile
                                if (playerReaction != null) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 8.dp, y = (-6).dp)
                                            .zIndex(12f)
                                            .shadow(9.dp, RoundedCornerShape(12.dp))
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DeepBrown)
                                            .border(1.8.dp, BrightGold, RoundedCornerShape(12.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        BoostIcons.ReactionIcon(
                                            code = playerReaction.emoji,
                                            size = 16.dp
                                        )
                                    }
                                }
                            }

                            val playerBannerShape = remember(player.id, index) {
                                organicPaperShape(
                                    seed = (player.id.hashCode() * 31) + index + 77,
                                    roughnessFraction = 0.11f
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .offset(y = (-5).dp)
                                    .shadow(if (isPlaying) 5.dp else 2.dp, playerBannerShape)
                                    .clip(playerBannerShape)
                                    .border(
                                        width = if (isPlaying) 1.8.dp else 1.2.dp,
                                        color = if (isPlaying) activeBorderColor else InkBrown.copy(alpha = 0.85f),
                                        shape = playerBannerShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.paper_nameplate_bg),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                                if (isPlaying) {
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(BrightGold.copy(alpha = 0.30f))
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (player.isConnected) SuccessGreen else Color.Gray)
                                            .border(0.8.dp, InkBrown.copy(alpha = 0.6f), CircleShape)
                                    )
                                    if (isBot) {
                                        BoostIcons.BotBadge(size = 11.dp)
                                    }
                                    Text(
                                        text = displayLabel,
                                        fontSize = nameFontSize,
                                        fontWeight = if (isPlaying || player.isMe) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = InkBrown,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            ) { measurables, constraints ->
                val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
                val placeables = measurables.map { it.measure(childConstraints) }
                val wPx = constraints.maxWidth.toFloat()
                val hPx = constraints.maxHeight.toFloat()
                val rx = (wPx / 2f - estNodeWidthPx / 2f - edgePadPx).coerceAtLeast(10f)
                val ry = (hPx / 2f - estNodeHeightPx / 2f - edgePadPx).coerceAtLeast(10f)
                val radius = minOf(rx, ry)

                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeables.forEachIndexed { index, placeable ->
                        val relativeIndex = (index - meIndex + playerCount) % playerCount
                        val angleRad = (PI / 2.0) + (2.0 * PI * relativeIndex.toDouble() / playerCount.toDouble())
                        val cx = wPx / 2f + radius * cos(angleRad).toFloat()
                        val cy = hPx / 2f + radius * sin(angleRad).toFloat()
                        val x = (cx - placeable.width / 2f).roundToInt().coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0))
                        val y = (cy - placeable.height / 2f).roundToInt().coerceIn(0, (constraints.maxHeight - placeable.height).coerceAtLeast(0))
                        placeable.placeRelative(x, y)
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

    SettingsParchmentCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mic toggle pill (crumpled left & right sides only, fixed equal size)
            val micPaperShape = remember { organicSidesPaperShape(seed = 601, roughnessFraction = 0.14f) }
            Box(
                modifier = Modifier
                    .width(92.dp)
                    .height(34.dp)
                    .shadow(2.dp, micPaperShape)
                    .clip(micPaperShape)
                    .border(1.8.dp, InkBrown, micPaperShape)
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
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.paper_nameplate_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(if (isMicEnabled) SuccessGreen.copy(alpha = 0.82f) else PaperLight.copy(alpha = 0.35f))
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    BoostIcons.Mic(isOn = isMicEnabled, size = 14.dp)
                    Text(
                        text = if (isMicEnabled) {
                            if (isTamil) "மைக் ON" else "MIC ON"
                        } else {
                            if (isTamil) "மைக் OFF" else "MIC OFF"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isMicEnabled) Color.White else InkBrown,
                        maxLines = 1
                    )
                }
            }

            // Voice speaker toggle pill (same size & crumpled left/right sides only)
            val spkPaperShape = remember { organicSidesPaperShape(seed = 602, roughnessFraction = 0.14f) }
            Box(
                modifier = Modifier
                    .width(92.dp)
                    .height(34.dp)
                    .shadow(2.dp, spkPaperShape)
                    .clip(spkPaperShape)
                    .border(1.8.dp, InkBrown, spkPaperShape)
                    .clickable {
                        SoundEffects.playButtonTap(context)
                        onToggleSpeaker()
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.paper_nameplate_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(if (isSpeakerEnabled) PaperBeige.copy(alpha = 0.35f) else Color(0xFFD6CFC2).copy(alpha = 0.7f))
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    BoostIcons.Speaker(isOn = isSpeakerEnabled, size = 14.dp)
                    Text(
                        text = if (isSpeakerEnabled) {
                            if (isTamil) "ஒலி ON" else "SPK ON"
                        } else {
                            if (isTamil) "ஒலி OFF" else "SPK OFF"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = InkBrown,
                        maxLines = 1
                    )
                }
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
                val reactPaperShape = remember { organicPaperShape(seed = 603, roughnessFraction = 0.11f) }
                Box {
                    Box(
                        modifier = Modifier
                            .shadow(2.dp, reactPaperShape)
                            .clip(reactPaperShape)
                            .border(1.8.dp, InkBrown, reactPaperShape)
                            .clickable {
                                SoundEffects.playButtonTap(context)
                                showEmojiPicker = !showEmojiPicker
                            }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.paper_nameplate_bg),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(BrightGold.copy(alpha = 0.45f))
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            BoostIcons.ReactionFace(size = 14.dp)
                            Text(
                                text = if (isTamil) "எமோஜி ▾" else "React ▾",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = InkBrown
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showEmojiPicker,
                        onDismissRequest = { showEmojiPicker = false },
                        modifier = Modifier
                            .background(PaperLight)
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
                                    BoostIcons.ReactionIcon(code = emoji, size = 20.dp)
                                }
                            }
                        }
                    }
                }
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
                    BoostIcons.DoorExit(size = 26.dp)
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
    SettingsParchmentCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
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
            if (isLoadingNotice) {
                BoostIcons.Refresh(size = 16.dp)
            } else {
                BoostIcons.Megaphone(size = 16.dp)
            }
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
                    .background(PaperLight)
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
}

// ─────────────────────────────────────────────────────────────────────────────
//  Classic Cartoon Wooden Table & Parchment Components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ParchmentRibbon(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 15.sp
) {
    Box(
        modifier = modifier
            .cartoonSurface(
                cornerRadius = 14.dp,
                borderWidth = 2.5.dp,
                borderColor = InkBrown,
                shadowOffset = 3.dp,
                backgroundColor = ParchmentCream
            )
            .padding(horizontal = 18.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
            color = InkBrown,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CartoonWoodPlaque(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.verticalGradient(listOf(WoodPlaqueTop, WoodPlaqueDeep)))
            .border(2.5.dp, InkBrown, RoundedCornerShape(cornerRadius)),
        content = content
    )
}

private val seatShirtColors = listOf(
    Color(0xFF3A7BD5), // Blue
    Color(0xFFF2B632), // Warm Yellow
    Color(0xFF4CAF50), // Green
    Color(0xFFE57332), // Orange
    Color(0xFF8E5CC8), // Purple
    Color(0xFFD9433B), // Red
    Color(0xFF2AA198), // Teal
    Color(0xFFD96B98), // Pink
    Color(0xFF6D8B4C), // Olive
    Color(0xFF5D6D7E)  // Slate
)

@Composable
fun CartoonWoodenTableArena(
    players: List<PlayerTurnInfo>,
    currentTurnIndex: Int,
    boostTokenHolderIndex: Int,
    tokenLocked: Boolean,
    isTamil: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (players.isEmpty()) return

    val infiniteTransition = rememberInfiniteTransition(label = "tableTurnGlow")
    val activeGlow by infiniteTransition.animateColor(
        initialValue = BrightGold,
        targetValue = Color(0xFFFF7B00),
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tableTurnGlowColor"
    )

    // Rotate display order so "isMe" sits at the bottom center (index 0 in layout) when present
    val myIdx = players.indexOfFirst { it.isMe }.takeIf { it >= 0 } ?: 0
    val orderedIndices = remember(players.size, myIdx) {
        (0 until players.size).map { offset -> (myIdx + offset) % players.size }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(258.dp),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val boxW = maxWidth
        val boxH = maxHeight
        val boxWPx = with(density) { boxW.toPx() }
        val boxHPx = with(density) { boxH.toPx() }

        // Carved oval cartoon wooden table in the center
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .fillMaxHeight(0.72f)
        ) {
            val w = size.width
            val h = size.height
            // Drop shadow under table
            drawOval(
                color = Color(0x552B1103),
                topLeft = Offset(0f, 10f),
                size = Size(w, h)
            )
            // Thick dark wood outer rim
            drawOval(
                color = WoodTableRim,
                topLeft = Offset.Zero,
                size = Size(w, h)
            )
            drawOval(
                color = InkBrown,
                topLeft = Offset.Zero,
                size = Size(w, h),
                style = Stroke(width = 6f)
            )
            // Main sunny teak wooden tabletop
            val inset = 14f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(WoodTableLight, WoodTableMid),
                    center = Offset(w * 0.48f, h * 0.42f),
                    radius = w * 0.6f
                ),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2, h - inset * 2)
            )
            drawOval(
                color = InkBrown,
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2, h - inset * 2),
                style = Stroke(width = 4f)
            )
            // Subtle inner wood grain ring
            val grainInset = 28f
            drawOval(
                color = Color(0x33FFF0C2),
                topLeft = Offset(grainInset, grainInset),
                size = Size(w - grainInset * 2, h - grainInset * 2),
                style = Stroke(width = 2.5f)
            )
        }

        // Centerpiece on the wooden table: folded paper slips + BOOST Token status
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy((-8).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(-12f, 0f, 12f).forEach { rot ->
                    Box(
                        modifier = Modifier
                            .size(width = 30.dp, height = 22.dp)
                            .rotate(rot)
                            .shadow(2.dp, RoundedCornerShape(4.dp))
                            .clip(RoundedCornerShape(4.dp))
                            .background(ParchmentCream)
                            .border(1.5.dp, InkBrown, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(1.5.dp)
                                .background(PaperBorder)
                        )
                    }
                }
            }
            val tokenHolderName = players.getOrNull(boostTokenHolderIndex)?.name ?: "Player"
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(WoodPlaqueDeep.copy(alpha = 0.9f))
                    .border(1.5.dp, if (tokenLocked) PaperBorder else BrightGold, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BoostIcons.CupToken(size = 12.dp)
                    Text(
                        text = tokenHolderName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = if (tokenLocked) ParchmentCream else BrightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    BoostIcons.Lock(size = 11.dp, isLocked = tokenLocked)
                }
            }
        }

        // Seated cartoon players around the wooden table
        val rx = boxWPx * 0.40f
        val ry = boxHPx * 0.39f
        val badgeW = with(density) { 82.dp.toPx() }
        val badgeH = with(density) { 46.dp.toPx() }

        orderedIndices.forEachIndexed { posIdx, playerIdx ->
            val player = players[playerIdx]
            val isTurn = playerIdx == currentTurnIndex
            val hasToken = playerIdx == boostTokenHolderIndex
            val seatNum = playerIdx + 1

            // Bottom center = PI/2, then clockwise around the table
            val angle = (PI / 2.0) + (2.0 * PI * posIdx / players.size)
            val cx = (boxWPx / 2f) + (rx * cos(angle)).toFloat()
            val cy = (boxHPx / 2f) + (ry * sin(angle)).toFloat()

            val shirtColor = seatShirtColors[playerIdx % seatShirtColors.size]

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (cx - badgeW / 2f).roundToInt(),
                            (cy - badgeH / 2f).roundToInt()
                        )
                    }
                    .width(82.dp)
            ) {
                // Avatar head + seat number
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(if (isTurn) 36.dp else 30.dp)
                            .shadow(if (isTurn) 8.dp else 2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(shirtColor)
                            .border(
                                width = if (isTurn) 2.5.dp else 2.dp,
                                color = if (isTurn) activeGlow else InkBrown,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = player.name.trim().take(1).uppercase().ifEmpty { "P" },
                            fontSize = if (isTurn) 14.sp else 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                    // Seat number / Token badge
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(if (hasToken) BrightGold else ParchmentCream)
                            .border(1.dp, InkBrown, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (hasToken) {
                            BoostIcons.CupToken(size = 11.dp)
                        } else {
                            Text(
                                text = "$seatNum",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = InkBrown
                            )
                        }
                    }
                }

                // Parchment nameplate pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isTurn -> BrightGold
                                player.isMe -> PaperBeige
                                else -> ParchmentCream
                            }
                        )
                        .border(
                            width = if (isTurn) 2.dp else 1.5.dp,
                            color = if (isTurn) activeGlow else InkBrown,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    !player.isConnected -> Color.Gray
                                    isTurn -> SuccessGreen
                                    else -> Color(0xFF4CAF50)
                                }
                            )
                    )
                    Text(
                        text = if (player.isMe && !isTamil) "You" else player.name,
                        fontSize = 10.sp,
                        fontWeight = if (isTurn || player.isMe) FontWeight.Black else FontWeight.Bold,
                        color = InkBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * 2D cartoon wooden signboard plaque with wood grain, beveled frame, and 4 brass corner rivets.
 */
@Composable
fun WoodenBoardTitleCrest(
    title: String = "BOOST!",
    fontSize: androidx.compose.ui.unit.TextUnit = 48.sp,
    letterSpacing: androidx.compose.ui.unit.TextUnit = 4.sp,
    horizontalPadding: Dp = 40.dp,
    verticalPadding: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    val innerShape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .shadow(16.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF6B3515), Color(0xFF47200B), Color(0xFF361606))
                )
            )
            .border(3.dp, InkBrown, shape)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(innerShape)
                .border(1.8.dp, Color(0xFFD4923D).copy(alpha = 0.85f), innerShape),
            contentAlignment = Alignment.Center
        ) {
            // Subtle wood grain & plank texture across the entire plaque
            Image(
                painter = painterResource(id = R.drawable.wood_desk_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = 0.35f }
            )
            // 4 brass corner rivets
            val rivetMod = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFFFE680), GoldenYellow, Color(0xFF8C5A12))))
                .border(1.dp, InkBrown, CircleShape)
            Box(Modifier.align(Alignment.TopStart).padding(8.dp).then(rivetMod))
            Box(Modifier.align(Alignment.TopEnd).padding(8.dp).then(rivetMod))
            Box(Modifier.align(Alignment.BottomStart).padding(8.dp).then(rivetMod))
            Box(Modifier.align(Alignment.BottomEnd).padding(8.dp).then(rivetMod))

            // Carved/painted gold title with crisp dark ink shadow
            Box(
                modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontFamily = BoostDisplayFont,
                    color = InkBrown,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Black,
                    letterSpacing = letterSpacing,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.offset(x = 2.dp, y = 3.dp)
                )
                Text(
                    text = title,
                    fontFamily = BoostDisplayFont,
                    color = Color(0xFFFFDF73),
                    fontSize = fontSize,
                    fontWeight = FontWeight.Black,
                    letterSpacing = letterSpacing,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

private object ParchmentNinePatchCache {
    @Volatile
    private var cachedState: android.graphics.drawable.Drawable.ConstantState? = null

    fun createDrawable(context: android.content.Context): android.graphics.drawable.Drawable? {
        val state = cachedState ?: synchronized(this) {
            cachedState ?: androidx.core.content.ContextCompat.getDrawable(
                context.applicationContext,
                R.drawable.paper_settings_bg
            )?.constantState?.also { cachedState = it }
        }
        return state?.newDrawable(context.resources)?.mutate()
    }
}

/**
 * Dynamic 9-patch aged parchment sheet with curled corners and crumpled edges.
 * Scales cleanly to any mobile screen width and any card height without distorting corners.
 */
@Composable
fun SettingsParchmentCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val parchmentDrawable = remember(context) {
        ParchmentNinePatchCache.createDrawable(context)
    }
    var lastW = remember { -1 }
    var lastH = remember { -1 }
    Box(
        modifier = modifier
            .drawBehind {
                val drawable = parchmentDrawable ?: return@drawBehind
                val w = size.width.roundToInt()
                val h = size.height.roundToInt()
                if (w != lastW || h != lastH) {
                    drawable.setBounds(0, 0, w, h)
                    lastW = w
                    lastH = h
                }
                drawIntoCanvas { canvas ->
                    drawable.draw(canvas.nativeCanvas)
                }
            }
            .padding(contentPadding),
        content = content
    )
}
