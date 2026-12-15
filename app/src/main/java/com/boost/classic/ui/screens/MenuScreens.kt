package com.boost.classic.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.ui.components.AppBuildInfo
import com.boost.classic.ui.components.BoostAvatars
import com.boost.classic.ui.components.CartoonButton
import com.boost.classic.ui.components.CartoonCard
import com.boost.classic.ui.components.ConfirmLeaveDialog
import com.boost.classic.ui.components.MatchHistoryEntry
import com.boost.classic.ui.components.PlayerStatsPrefs
import com.boost.classic.ui.components.SettingsPrefs
import com.boost.classic.ui.components.SoundEffects
import com.boost.classic.ui.components.cartoonSurface
import com.boost.classic.ui.i18n.BoostStrings
import com.boost.classic.ui.theme.*
import kotlinx.coroutines.delay

// ─────────────────────────────────────────────────────────────────────────────
//  SPLASH SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SplashScreen(
    isTamil: Boolean,
    onFinish: () -> Unit
) {
    // Entrance zoom
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness    = Spring.StiffnessLow
        ),
        label = "splashScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(500),
        label = "splashAlpha"
    )

    // Infinite glow pulse
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 1.07f,
        animationSpec = infiniteRepeatable(
            animation  = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    LaunchedEffect(Unit) {
        delay(100)
        visible = true
        delay(2000)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0D0603), DeepBrown, Color(0xFF3B1E0A)))
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background rings
        Box(
            modifier = Modifier
                .size(340.dp)
                .scale(glowPulse * 0.98f)
                .clip(CircleShape)
                .background(GoldenYellow.copy(alpha = 0.05f))
        )
        Box(
            modifier = Modifier
                .size(240.dp)
                .scale(glowPulse)
                .clip(CircleShape)
                .background(GoldenYellow.copy(alpha = 0.08f))
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            // Main logo (responsive sizing prevents wrapping/overlap on narrow or large-font devices)
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
                val logoFontSp = ((maxWidth.value * 0.145f) / fontScale).coerceIn(32f, 52f)
                Box(
                    modifier = Modifier
                        .scale(scale * glowPulse)
                        .shadow(24.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF7A3E10), GoldenYellow, BrightGold)
                            )
                        )
                        .border(2.5.dp, BrightGold.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
                        .padding(horizontal = 32.dp, vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BOOST!",
                        color = Color.White,
                        fontSize = logoFontSp.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = BoostStrings.subtitle(isTamil),
                color = GoldenYellow,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.scale(scale)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = BoostStrings.tagline(isTamil),
                color = LightCream.copy(alpha = 0.65f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.scale(alpha)
            )

            Spacer(Modifier.height(44.dp))

            // Loading dots
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(600))
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 200, 400).forEach { delayMs ->
                        val dotTrans = rememberInfiniteTransition(label = "dot$delayMs")
                        val dotScale by dotTrans.animateFloat(
                            initialValue = 0.6f,
                            targetValue  = 1.2f,
                            animationSpec = infiniteRepeatable(
                                animation  = tween(500, delayMillis = delayMs),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "dotScale$delayMs"
                        )
                        Box(
                            modifier = Modifier
                                .scale(dotScale)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(GoldenYellow)
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  MAIN MENU SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun MainMenuScreen(
    isTamil: Boolean,
    openPublicRoomsCount: Int = 0,
    onPlayOnline: () -> Unit,
    onPublicRooms: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "menuGlow")
    val heroPulse by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue  = 1.015f,
        animationSpec = infiniteRepeatable(
            animation  = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroPulse"
    )

    var itemsVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(80)
        itemsVisible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(LightCream, Color(0xFFFFF2D6), Color(0xFFFCE8BA))
                )
            )
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Classic Vintage Hero Header ──────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF120803), DeepBrown, Color(0xFF4A2010))
                    )
                )
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 28.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Classic Cartoon Profile pill (left) + Settings gear icon (right)
            val context = LocalContext.current
            val profileAvatarId = SettingsPrefs.getAvatarId(context)
            val profileName = PlayerStatsPrefs.getDisplayName(context)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(PaperBeige)
                        .border(2.dp, InkBrown, RoundedCornerShape(21.dp))
                        .clickable { onProfile() }
                        .padding(start = 5.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Image(
                        painter = painterResource(id = BoostAvatars.drawableForId(profileAvatarId)),
                        contentDescription = profileName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF4D6))
                            .border(1.5.dp, InkBrown, CircleShape)
                    )
                    Text(
                        text = profileName,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = InkBrown,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = onSettings,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.dp, GoldenYellow.copy(alpha = 0.35f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = BoostStrings.settings(isTamil),
                        tint = GoldenYellow,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Fanned classic cartoon paper slips peeking above the crest
            val slipBob1 by infiniteTransition.animateFloat(
                initialValue = -2f,
                targetValue  = 2f,
                animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "slipBob1"
            )
            val slipBob2 by infiniteTransition.animateFloat(
                initialValue = 2f,
                targetValue  = -2f,
                animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "slipBob2"
            )
            val slipThemes = remember {
                listOf("Ajith" to "Vijay", "Dhoni" to "Kohli", "Doraemon" to "Shinchan")
            }
            var slipThemeIdx by remember { mutableIntStateOf(0) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(3200L)
                    slipThemeIdx = (slipThemeIdx + 1) % slipThemes.size
                }
            }
            val (leftSlip, rightSlip) = slipThemes[slipThemeIdx]

            Row(
                horizontalArrangement = Arrangement.spacedBy((-10).dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { slipThemeIdx = (slipThemeIdx + 1) % slipThemes.size }
            ) {
                ClassicMiniSlip(
                    label = leftSlip,
                    rotationDeg = -11f,
                    slideDirection = 1,
                    modifier = Modifier.graphicsLayer { translationY = slipBob1.dp.toPx() }
                )
                ClassicMiniSlip(
                    label = "☕",
                    rotationDeg = 0f,
                    isHighlighted = true,
                    modifier = Modifier.graphicsLayer { translationY = slipBob2.dp.toPx() }
                )
                ClassicMiniSlip(
                    label = rightSlip,
                    rotationDeg = 11f,
                    slideDirection = -1,
                    modifier = Modifier.graphicsLayer { translationY = slipBob1.dp.toPx() }
                )
            }

            // Double-framed vintage BOOST! crest with crisp cartoon ink outline
            Box(
                modifier = Modifier
                    .scale(heroPulse)
                    .shadow(18.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF7A3E10), GoldenYellow, BrightGold))
                    )
                    .border(2.5.dp, InkBrown, RoundedCornerShape(24.dp))
                    .padding(3.dp)
                    .border(1.5.dp, Color(0xFFFFF3C4), RoundedCornerShape(21.dp))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(19.dp))
                        .border(1.dp, Color(0xFF5D2E0C).copy(alpha = 0.45f), RoundedCornerShape(19.dp))
                        .padding(horizontal = 42.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BOOST!",
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = BoostStrings.subtitle(isTamil),
                color = GoldenYellow,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = BoostStrings.tagline(isTamil),
                color = LightCream.copy(alpha = 0.75f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(26.dp))

        // ── Classic Mode Divider ─────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = WarmBrown.copy(alpha = 0.25f)
            )
            Text(
                text = if (isTamil) "✦ ஆட்டத்தைத் தேர்ந்தெடுக்கவும் ✦" else "✦ CHOOSE GAME MODE ✦",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp,
                color = WarmBrown.copy(alpha = 0.75f)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = WarmBrown.copy(alpha = 0.25f)
            )
        }

        Spacer(Modifier.height(18.dp))

        // ── Primary Classic Mode Cards ───────────────────────────────────────
        val menuItems = listOf(
            MenuItemData(
                title    = BoostStrings.playOnline(isTamil),
                subtitle = if (isTamil) "அறை உருவாக்கவும் அல்லது குறியீட்டால் இணையவும்" else "Create a room or join by code",
                icon     = "🌐",
                badge    = if (isTamil) "ஆன்லைன்" else "ONLINE",
                badgeColor = Color(0xFF1565C0),
                onClick  = onPlayOnline
            ),
            MenuItemData(
                title    = if (isTamil) "பொது அறை (Public Room)" else "Public Room",
                subtitle = if (isTamil) "திறந்த அறைகளில் உடனே இணையுங்கள்" else "Browse & join open live tables",
                icon     = "🌍",
                badge    = if (openPublicRoomsCount > 0) {
                    if (isTamil) "● $openPublicRoomsCount திறந்தது" else "● $openPublicRoomsCount OPEN"
                } else {
                    if (isTamil) "நேரலை" else "LIVE"
                },
                badgeColor = if (openPublicRoomsCount > 0) SuccessGreen else WarmBrown,
                onClick  = onPublicRooms
            )
        )

        menuItems.forEachIndexed { idx, item ->
            AnimatedVisibility(
                visible = itemsVisible,
                enter   = slideInVertically(
                    initialOffsetY  = { 50 },
                    animationSpec   = tween(380, delayMillis = idx * 90)
                ) + fadeIn(tween(380, delayMillis = idx * 90))
            ) {
                MenuCardButton(item = item, modifier = Modifier.padding(horizontal = 20.dp))
            }
            Spacer(Modifier.height(14.dp))
        }

        Spacer(Modifier.weight(1f))

        // ── Classic Vintage Footer ───────────────────────────────────────────
        val menuContext = LocalContext.current
        val appVersionName = remember { AppBuildInfo.getVersionName(menuContext) }
        Text(
            text = "✦  Boost · v$appVersionName · YuvinaTech  ✦",
            fontSize = 11.sp,
            color = WarmBrown.copy(alpha = 0.6f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StatMiniItem(
    icon: String,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PaperLight)
            .border(1.5.dp, PaperBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = icon, fontSize = 13.sp)
        Spacer(Modifier.height(2.dp))
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Black, color = InkBrown)
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = WarmBrown.copy(alpha = 0.8f),
            maxLines = 1
        )
    }
}

@Composable
private fun ClassicMiniSlip(
    label: String,
    rotationDeg: Float,
    isHighlighted: Boolean = false,
    slideDirection: Int = 1,
    modifier: Modifier = Modifier
) {
    val easeOut = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    Box(
        modifier = modifier
            .rotate(rotationDeg)
            .width(if (isHighlighted) 42.dp else 80.dp)
            .shadow(5.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isHighlighted) Brush.verticalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFD54F)))
                else Brush.verticalGradient(listOf(PaperLight, PaperBeige))
            )
            .border(
                width = 2.dp,
                color = InkBrown,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = label,
            modifier = Modifier.clipToBounds(),
            transitionSpec = {
                (slideInVertically(tween(340, easing = easeOut)) { height -> slideDirection * (height / 2 + 6) } +
                    fadeIn(tween(260, delayMillis = 40))) togetherWith
                    (slideOutVertically(tween(220, easing = FastOutLinearInEasing)) { height -> -slideDirection * (height / 2 + 6) } +
                        fadeOut(tween(160)))
            },
            label = "slipNameRoll"
        ) { targetLabel ->
            Text(
                text = targetLabel,
                fontSize = if (isHighlighted) 15.sp else 11.sp,
                fontWeight = FontWeight.Black,
                color = InkBrown,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

data class MenuItemData(
    val title: String,
    val subtitle: String?,
    val icon: String,
    val badge: String?,
    val badgeColor: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MenuCardButton(
    item: MenuItemData,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue  = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label        = "menuBtnScale"
    )
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 3.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "menuBtnPress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .graphicsLayer { translationY = pressOffset.toPx() }
            .cartoonSurface(
                cornerRadius = 18.dp,
                borderWidth = 2.5.dp,
                borderColor = InkBrown,
                shadowOffset = if (isPressed) 1.dp else 4.dp,
                backgroundColor = Color.White
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    com.boost.classic.ui.components.SoundEffects.playButtonTap(context)
                    item.onClick()
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cartoon icon box
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(PaperBeige, Color(0xFFFFEDA0)))
                    )
                    .border(2.dp, InkBrown, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.icon, fontSize = 26.sp)
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize   = 15.sp,
                        lineHeight = 20.sp,
                        color      = InkBrown
                    )
                    if (item.badge != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(item.badgeColor)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text       = item.badge,
                                fontSize   = 9.sp,
                                fontWeight = FontWeight.Black,
                                color      = Color.White,
                                letterSpacing = 0.5.sp,
                                maxLines   = 1
                            )
                        }
                    }
                }
                if (!item.subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text     = item.subtitle,
                        fontSize = 12.sp,
                        color    = Color.Gray,
                        lineHeight = 16.sp
                    )
                }
            }

            // Arrow chevron
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(LightCream),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "›",
                    fontSize   = 22.sp,
                    color      = WarmBrown,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  HOW TO PLAY SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun HowToPlayScreen(
    isTamil: Boolean,
    onBack: () -> Unit
) {
    val rules = BoostStrings.rulesList(isTamil)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(DeepBrown, Color(0xFF4A2010)))
                )
                .statusBarsPadding()
                .padding(top = 16.dp, bottom = 24.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Text("← " + if (isTamil) "பின்னால்" else "BACK", color = GoldenYellow, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "📖",
                fontSize = 32.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text       = BoostStrings.howToPlay(isTamil),
                fontSize   = 22.sp,
                fontWeight = FontWeight.Black,
                color      = Color.White,
                letterSpacing = 1.sp
            )
        }

        Spacer(Modifier.height(16.dp))

        // Intro card
        Card(
            modifier  = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape     = RoundedCornerShape(16.dp),
            colors    = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(PaperBeige, PaperLight))
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text("ℹ️", fontSize = 20.sp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text       = BoostStrings.rulesIntro(isTamil),
                    fontSize   = 13.sp,
                    lineHeight = 20.sp,
                    color      = InkBrown
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        rules.forEachIndexed { index, rule ->
            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(index.toLong() * 60)
                visible = true
            }
            AnimatedVisibility(
                visible = visible,
                enter   = slideInHorizontally(initialOffsetX = { 50 }, animationSpec = tween(300)) +
                          fadeIn(tween(300))
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape     = RoundedCornerShape(14.dp),
                    colors    = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(listOf(GoldenYellow, BrightGold))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text       = "${index + 1}",
                                fontWeight = FontWeight.Black,
                                fontSize   = 14.sp,
                                color      = InkBrown
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text       = rule,
                            fontSize   = 13.sp,
                            color      = InkBrown,
                            lineHeight = 20.sp,
                            modifier   = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  SETTINGS SCREEN
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SettingsScreen(
    isTamil: Boolean,
    updateCheckStatus: String? = null,
    onCheckForUpdate: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onHowToPlay: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var soundEnabled by remember { mutableStateOf(SettingsPrefs.isSoundEnabled(context)) }
    var hapticsEnabled by remember { mutableStateOf(SettingsPrefs.isHapticsEnabled(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(DeepBrown, Color(0xFF4A2010))))
                .statusBarsPadding()
                .padding(top = 16.dp, bottom = 24.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick  = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Text("← " + if (isTamil) "பின்னால்" else "BACK", color = GoldenYellow, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("⚙️", fontSize = 32.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text       = BoostStrings.settings(isTamil),
                fontSize   = 22.sp,
                fontWeight = FontWeight.Black,
                color      = Color.White
            )
        }

        Spacer(Modifier.height(20.dp))

        // Settings card
        Card(
            modifier  = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape     = RoundedCornerShape(18.dp),
            colors    = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(Modifier.padding(4.dp)) {
                SettingsRow(
                    icon     = "🌐",
                    title    = if (isTamil) "மொழி / Language" else "Language",
                    subtitle = if (isTamil) "தற்போது: தமிழ்" else "Current: English"
                ) {
                    Button(
                        onClick = onToggleLanguage,
                        shape  = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmBrown)
                    ) {
                        Text(BoostStrings.languageToggle(isTamil), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                SettingsRow(
                    icon     = "🔊",
                    title    = if (isTamil) "ஒலி விளைவுகள்" else "Sound Effects",
                    subtitle = if (isTamil) "BOOST கூவல் & சீட்டு சத்தம்" else "Card pass & BOOST shout sounds"
                ) {
                    Switch(
                        checked         = soundEnabled,
                        onCheckedChange = {
                            soundEnabled = it
                            SettingsPrefs.setSoundEnabled(context, it)
                        },
                        colors          = SwitchDefaults.colors(checkedThumbColor = GoldenYellow, checkedTrackColor = WarmBrown)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                SettingsRow(
                    icon     = "📳",
                    title    = if (isTamil) "அதிர்வு (Haptics)" else "Haptic Feedback",
                    subtitle = if (isTamil) "முறை & BOOST கூவல் அதிர்வு" else "Vibration on turns, stacking & BOOST!"
                ) {
                    Switch(
                        checked         = hapticsEnabled,
                        onCheckedChange = {
                            hapticsEnabled = it
                            SettingsPrefs.setHapticsEnabled(context, it)
                        },
                        colors          = SwitchDefaults.colors(checkedThumbColor = GoldenYellow, checkedTrackColor = WarmBrown)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                SettingsRow(
                    icon     = "📖",
                    title    = BoostStrings.howToPlay(isTamil),
                    subtitle = if (isTamil) "விதிகள், டோக்கன் & மதிப்பெண் முறை" else "Rules, token lock & scoring"
                ) {
                    Button(
                        onClick = onHowToPlay,
                        shape  = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow)
                    ) {
                        Text(
                            text = if (isTamil) "பார்க்க" else "VIEW",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                SettingsRow(
                    icon     = "🔒",
                    title    = if (isTamil) "தனியுரிமைக் கொள்கை" else "Privacy Policy",
                    subtitle = if (isTamil) "தரவு & அனுமதிகள் விவரம்" else "How we handle data & permissions"
                ) {
                    Button(
                        onClick = {
                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://boost-native-android-project.onrender.com/privacy-policy")
                            )
                            context.startActivity(intent)
                        },
                        shape  = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PaperBeige)
                    ) {
                        Text(
                            text = if (isTamil) "திற" else "OPEN",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown
                        )
                    }
                }

                if (AppBuildInfo.isInAppUpdateEnabled(context)) {
                    val currentVer = remember { AppBuildInfo.getVersionName(context) }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsRow(
                        icon     = "🔄",
                        title    = if (isTamil) "புதிய பதிப்பைச் சரிபார்" else "Check for Updates",
                        subtitle = updateCheckStatus ?: (if (isTamil) "தற்போதைய பதிப்பு: v$currentVer" else "Current version: v$currentVer")
                    ) {
                        Button(
                            onClick = onCheckForUpdate,
                            shape  = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WarmBrown)
                        ) {
                            Text(
                                text = if (isTamil) "சரிபார்" else "CHECK",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

            Spacer(Modifier.height(24.dp))
        }

        // Separated Social Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightCream)
                .padding(top = 6.dp, bottom = 12.dp)
        ) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp),
                color = InkBrown.copy(alpha = 0.12f)
            )
            Spacer(Modifier.height(10.dp))

            val openInstagram = {
                val intent = android.content.Intent(
                    android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://www.instagram.com/ig_vickyftw/")
                )
                context.startActivity(intent)
            }
            CartoonCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { openInstagram() },
                containerColor = Color(0xFFFFF4D2),
                borderColor = InkBrown,
                cornerRadius = 14.dp,
                shadowOffset = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFFF58529),
                                            Color(0xFFDD2A7B),
                                            Color(0xFF8134AF)
                                        )
                                    )
                                )
                                .border(1.5.dp, InkBrown, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "📸", fontSize = 18.sp)
                        }
                        Column {
                            Text(
                                text = if (isTamil) "🎨 உருவாக்குநர் • இன்ஸ்டாகிராம்" else "🎨 CREATOR • INSTAGRAM",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.7.sp,
                                color = WarmBrown
                            )
                            Text(
                                text = "@ig_vickyftw",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = InkBrown
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrightGold)
                            .border(1.5.dp, InkBrown, RoundedCornerShape(10.dp))
                            .clickable { openInstagram() }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isTamil) "பின்தொடர் →" else "FOLLOW →",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: String,
    title: String,
    subtitle: String,
    control: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PaperBeige),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 18.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkBrown)
                Text(subtitle, fontSize = 11.sp, color = Color.Gray)
            }
        }
        control()
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  PROFILE & CAREER STATS SCREEN (Classic Cartoon Design)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ProfileScreen(
    isTamil: Boolean,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedAvatar by remember { mutableStateOf(PlayerStatsPrefs.getAvatar(context)) }
    var selectedAvatarId by remember { mutableStateOf(SettingsPrefs.getAvatarId(context)) }
    var selectedBoostVoice by remember { mutableStateOf(SettingsPrefs.getBoostVoiceId(context)) }
    var displayName by remember { mutableStateOf(PlayerStatsPrefs.getDisplayName(context)) }
    var stats by remember { mutableStateOf(PlayerStatsPrefs.getStats(context)) }
    val historyCount = remember { PlayerStatsPrefs.getMatchHistory(context).size }
    var savedNotice by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val winRatePct = if (stats.matchesPlayed > 0) {
        (stats.boostWins * 100) / stats.matchesPlayed
    } else 0

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = com.boost.classic.R.drawable.game_bg_texture),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
        // Classic Cartoon Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF120803), DeepBrown, Color(0xFF4A2010))))
                .statusBarsPadding()
                .padding(top = 12.dp, bottom = 24.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = "← " + if (isTamil) "பின்னால்" else "BACK",
                        color = GoldenYellow,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Image(
                painter = painterResource(id = BoostAvatars.drawableForId(selectedAvatarId)),
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(86.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF4D6))
                    .border(3.dp, BrightGold, CircleShape)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = displayName.ifBlank { "Player 1" },
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = if (isTamil) "பூஸ்ட் வீரர் சுயவிவரம்" else "Boost Player Profile",
                fontSize = 12.sp,
                color = GoldenYellow.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        // Card 1: Display Name
        CartoonCard(
            modifier = Modifier.padding(horizontal = 16.dp),
            containerColor = Color(0xFFFFF8E8),
            borderColor = InkBrown,
            cornerRadius = 18.dp,
            shadowOffset = 3.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isTamil) "👤 உங்கள் பெயர்" else "👤 Display Name",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = InkBrown
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = {
                            if (it.length <= 20) {
                                displayName = it
                                savedNotice = false
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = InkBrown,
                            unfocusedBorderColor = PaperBorder
                        )
                    )
                    CartoonButton(
                        onClick = {
                            PlayerStatsPrefs.setDisplayName(context, displayName)
                            displayName = PlayerStatsPrefs.getDisplayName(context)
                            savedNotice = true
                        },
                        containerColor = BrightGold,
                        contentColor = InkBrown,
                        height = 50.dp,
                        modifier = Modifier.width(86.dp)
                    ) {
                        Text(
                            text = if (isTamil) "சேமி" else "SAVE",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                }
                if (savedNotice) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isTamil) "✓ பெயர் சேமிக்கப்பட்டது!" else "✓ Name saved!",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Card 2: Choose Avatar (Filter Pills + Smooth Horizontal Carousel)
        var avatarFilter by remember { mutableStateOf("ALL") } // "ALL", "BOYS", "GIRLS"
        val filteredAvatars = remember(avatarFilter) {
            when (avatarFilter) {
                "BOYS" -> BoostAvatars.all.filter { it.labelEn.startsWith("Boy") }
                "GIRLS" -> BoostAvatars.all.filter { it.labelEn.startsWith("Girl") }
                else -> BoostAvatars.all
            }
        }
        val avatarListState = rememberLazyListState()
        LaunchedEffect(avatarFilter) {
            val selIdx = filteredAvatars.indexOfFirst { it.id == selectedAvatarId }
            if (selIdx >= 0) avatarListState.animateScrollToItem(selIdx)
        }

        CartoonCard(
            modifier = Modifier.padding(horizontal = 16.dp),
            containerColor = Color(0xFFFFF8E8),
            borderColor = InkBrown,
            cornerRadius = 18.dp,
            shadowOffset = 3.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTamil) "🎭 அவதாரம் தேர்வு" else "🎭 Choose Avatar",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = InkBrown
                    )
                    val currentOpt = BoostAvatars.all.find { it.id == selectedAvatarId }
                    if (currentOpt != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrightGold.copy(alpha = 0.45f))
                                .border(1.2.dp, InkBrown, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isTamil) currentOpt.labelTa else currentOpt.labelEn,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = InkBrown
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Filter Chips: All / Boys / Girls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf(
                        Triple("ALL", if (isTamil) "அனைத்தும் (${BoostAvatars.all.size})" else "All (${BoostAvatars.all.size})", null),
                        Triple("BOYS", if (isTamil) "சிறுவர்கள் (5)" else "Boys (5)", null),
                        Triple("GIRLS", if (isTamil) "சிறுமிகள் (8)" else "Girls (8)", null)
                    )
                    filters.forEach { (key, label, _) ->
                        val active = avatarFilter == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) InkBrown else PaperLight)
                                .border(1.4.dp, InkBrown, RoundedCornerShape(10.dp))
                                .clickable { avatarFilter = key }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (active) BrightGold else InkBrown
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyRow(
                    state = avatarListState,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filteredAvatars, key = { it.id }) { avatar ->
                        val isSelected = avatar.id == selectedAvatarId
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) BrightGold.copy(alpha = 0.45f) else Color.White)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.4.dp,
                                    color = if (isSelected) InkBrown else PaperBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    selectedAvatarId = avatar.id
                                    SettingsPrefs.setAvatarId(context, avatar.id)
                                }
                                .padding(vertical = 8.dp, horizontal = 6.dp)
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Image(
                                    painter = painterResource(id = avatar.drawableResId),
                                    contentDescription = avatar.labelEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, InkBrown, CircleShape)
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(SuccessGreen)
                                            .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("✓", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = if (isTamil) avatar.labelTa else avatar.labelEn,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                color = InkBrown,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Card 3: Boost Shout Voice
        CartoonCard(
            modifier = Modifier.padding(horizontal = 16.dp),
            containerColor = Color(0xFFFFF8E8),
            borderColor = InkBrown,
            cornerRadius = 18.dp,
            shadowOffset = 3.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isTamil) "🎙️ BOOST கூவல் குரல்" else "🎙️ Boost Shout Voice",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = InkBrown
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isTamil) "கேட்க மற்றும் தேர்ந்தெடுக்க தட்டவும்" else "Tap a voice to preview & select",
                    fontSize = 11.sp,
                    color = WarmBrown.copy(alpha = 0.75f)
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SoundEffects.boostVoices.forEach { voice ->
                        val isSelected = selectedBoostVoice == voice.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) BrightGold else Color.White)
                                .border(
                                    width = if (isSelected) 2.2.dp else 1.2.dp,
                                    color = if (isSelected) InkBrown else PaperBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedBoostVoice = voice.id
                                    SettingsPrefs.setBoostVoiceId(context, voice.id)
                                    SoundEffects.previewBoostVoice(context, voice.id)
                                }
                                .padding(vertical = 9.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "▶ " + (if (isTamil) voice.labelTa else voice.labelEn),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                color = InkBrown,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Career Statistics Card (Expandable)
        var statsExpanded by remember { mutableStateOf(false) }
        CartoonCard(
            modifier = Modifier.padding(horizontal = 16.dp),
            containerColor = Color(0xFFFFF8E8),
            borderColor = InkBrown,
            cornerRadius = 18.dp,
            shadowOffset = 3.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { statsExpanded = !statsExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTamil) "🏆 உங்கள் சாதனைகள்" else "🏆 Career Statistics",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = InkBrown
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PaperLight)
                                .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${stats.boostWins}W / ${stats.matchesPlayed}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = WarmBrown
                            )
                        }
                        Text(
                            text = if (statsExpanded) "▲" else "▼",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = WarmBrown
                        )
                    }
                }

                AnimatedVisibility(visible = statsExpanded) {
                    Column {
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatMiniItem(icon = "🎮", label = if (isTamil) "ஆட்டங்கள்" else "Matches", value = "${stats.matchesPlayed}", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = "🥇", label = if (isTamil) "வெற்றிகள்" else "Wins", value = "${stats.boostWins}", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = "📈", label = if (isTamil) "வெற்றி %" else "Win Rate", value = "$winRatePct%", modifier = Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatMiniItem(icon = "⭐", label = if (isTamil) "புள்ளிகள்" else "Points", value = "${stats.totalPoints}", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = "⚡", label = if (isTamil) "தற்போது" else "Streak", value = "${stats.currentStreak}", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = "🔥", label = if (isTamil) "சிறந்தது" else "Best Streak", value = "${stats.bestStreak}", modifier = Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatMiniItem(icon = "📅", label = if (isTamil) "தினசரி" else "Daily Streak", value = "${stats.dailyPlayStreak}d", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = "🌟", label = if (isTamil) "சிறந்த நாள்" else "Best Daily", value = "${stats.bestDailyPlayStreak}d", modifier = Modifier.weight(1f))
                        }

                        if (stats.matchesPlayed > 0) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { showResetConfirm = true },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(
                                        text = if (isTamil) "புள்ளிகளை மீட்டமை" else "Reset Stats",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmBrown
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Achievements & Badges Card (Expandable)
        val badges = remember(stats) { PlayerStatsPrefs.getEarnedBadges(context) }
        val unlockedCount = badges.count { it.unlocked }
        var badgesExpanded by remember { mutableStateOf(false) }
        CartoonCard(
            modifier = Modifier.padding(horizontal = 16.dp),
            containerColor = Color.White,
            borderColor = InkBrown,
            cornerRadius = 18.dp,
            shadowOffset = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { badgesExpanded = !badgesExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTamil) "🏅 சாதனை பேட்ஜ்கள்" else "🏅 Badges & Achievements",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = InkBrown
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PaperLight)
                                .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$unlockedCount/${badges.size}",
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = WarmBrown
                            )
                        }
                        Text(
                            text = if (badgesExpanded) "▲" else "▼",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = WarmBrown
                        )
                    }
                }

                AnimatedVisibility(visible = badgesExpanded) {
                    Column {
                        Spacer(Modifier.height(12.dp))
                        badges.chunked(2).forEach { rowBadges ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowBadges.forEach { badge ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (badge.unlocked) GoldenYellow.copy(alpha = 0.2f) else PaperLight)
                                            .border(
                                                width = if (badge.unlocked) 1.5.dp else 1.dp,
                                                color = if (badge.unlocked) InkBrown else InkBrown.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (badge.unlocked) badge.icon else "🔒",
                                            fontSize = 22.sp
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = if (isTamil) badge.titleTa else badge.titleEn,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (badge.unlocked) InkBrown else WarmBrown.copy(alpha = 0.7f),
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = if (isTamil) badge.descTa else badge.descEn,
                                            fontSize = 9.sp,
                                            color = WarmBrown.copy(alpha = if (badge.unlocked) 0.9f else 0.55f),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Match History Entry Button
        CartoonButton(
            onClick = onOpenHistory,
            containerColor = GoldenYellow,
            contentColor = InkBrown,
            height = 58.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "📜", fontSize = 20.sp)
                    Text(
                        text = if (isTamil) "ஆட்ட வரலாறு" else "Match History",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = InkBrown
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.85f))
                            .border(1.5.dp, InkBrown, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$historyCount",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown
                        )
                    }
                    Text(
                        text = "→",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = InkBrown
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
    }

    if (showResetConfirm) {
        ConfirmLeaveDialog(
            title = if (isTamil) "புள்ளிகளை மீட்டமைக்கவா?" else "Reset Career Stats?",
            message = if (isTamil) "உங்கள் அனைத்து ஆட்டப் புள்ளிகளும் அழிக்கப்படும்." else "Are you sure you want to clear all saved career statistics?",
            confirmText = if (isTamil) "மீட்டமை" else "RESET",
            cancelText = if (isTamil) "ரத்து" else "CANCEL",
            onConfirm = {
                PlayerStatsPrefs.resetStats(context)
                stats = PlayerStatsPrefs.getStats(context)
                showResetConfirm = false
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  MATCH HISTORY SCREEN (Dedicated Page)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun MatchHistoryScreen(
    isTamil: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var matchHistory by remember { mutableStateOf(PlayerStatsPrefs.getMatchHistory(context)) }
    var historyFilter by remember { mutableStateOf("ALL") }
    var showClearHistoryConfirm by remember { mutableStateOf(false) }

    val filteredHistory = remember(matchHistory, historyFilter) {
        when (historyFilter) {
            "LOCAL" -> matchHistory.filter { it.mode == "LOCAL" }
            "ONLINE" -> matchHistory.filter { it.mode == "ONLINE" }
            else -> matchHistory
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Classic Cartoon Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF120803), DeepBrown, Color(0xFF4A2010))))
                .statusBarsPadding()
                .padding(top = 12.dp, bottom = 22.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = "← " + if (isTamil) "பின்னால்" else "BACK",
                        color = GoldenYellow,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (matchHistory.isNotEmpty()) {
                    TextButton(
                        onClick = { showClearHistoryConfirm = true },
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Text(
                            text = if (isTamil) "அழி" else "CLEAR",
                            color = GoldenYellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isTamil) "📜 ஆட்ட வரலாறு" else "📜 Match History",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = if (isTamil) "சமீபத்திய ஆன்லைன் ஆட்டங்கள்" else "Recent Online Matches",
                fontSize = 12.sp,
                color = GoldenYellow.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        if (matchHistory.isNotEmpty()) {
            val onlineMatches = matchHistory.filter { it.mode == "ONLINE" }
            val onlineWins = onlineMatches.count { it.myRank == 1 }
            val avgRank = matchHistory.map { it.myRank }.average()

            CartoonCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                containerColor = Color.White,
                borderColor = InkBrown,
                cornerRadius = 16.dp,
                shadowOffset = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniItem(
                        icon = "🌐",
                        label = if (isTamil) "ஆன்லைன்" else "Online",
                        value = "${onlineWins}W/${onlineMatches.size}",
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniItem(
                        icon = "📊",
                        label = if (isTamil) "சராசரி" else "Avg Rank",
                        value = "#${String.format(java.util.Locale.US, "%.1f", avgRank)}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
        }

        if (filteredHistory.isEmpty()) {
            CartoonCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                containerColor = Color.White,
                borderColor = InkBrown,
                cornerRadius = 18.dp,
                shadowOffset = 4.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (matchHistory.isEmpty()) {
                            if (isTamil) "இதுவரை ஆட்டங்கள் எதுவும் பதிவு செய்யப்படவில்லை."
                            else "No matches recorded yet. Play a local or online match to see your history!"
                        } else {
                            if (isTamil) "இந்த பிரிவில் ஆட்டங்கள் இல்லை."
                            else "No matches found for this filter."
                        },
                        fontSize = 13.sp,
                        color = WarmBrown,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                filteredHistory.forEach { entry ->
                    MatchHistoryRow(entry = entry, isTamil = isTamil)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showClearHistoryConfirm) {
        ConfirmLeaveDialog(
            title = if (isTamil) "ஆட்ட வரலாற்றை அழிக்கவா?" else "Clear Match History?",
            message = if (isTamil) "சேமிக்கப்பட்ட அனைத்து ஆட்ட வரலாறும் அழிக்கப்படும்." else "Are you sure you want to clear all saved match history?",
            confirmText = if (isTamil) "அழி" else "CLEAR",
            cancelText = if (isTamil) "ரத்து" else "CANCEL",
            onConfirm = {
                PlayerStatsPrefs.clearMatchHistory(context)
                matchHistory = emptyList()
                showClearHistoryConfirm = false
            },
            onDismiss = { showClearHistoryConfirm = false }
        )
    }
}

@Composable
private fun MatchHistoryRow(
    entry: MatchHistoryEntry,
    isTamil: Boolean
) {
    var expanded by remember { mutableStateOf(false) }
    val dateText = remember(entry.timestampMillis) {
        java.text.SimpleDateFormat("MMM dd, hh:mm a", java.util.Locale.getDefault())
            .format(java.util.Date(entry.timestampMillis))
    }
    val medal = when (entry.myRank) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "🏅"
    }
    val modeLabel = if (entry.mode == "ONLINE") {
        if (isTamil) "🌐 ஆன்லைன்" else "🌐 Online"
    } else {
        if (isTamil) "📱 உள்ளூர்" else "📱 Local"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (entry.myRank == 1) GoldenYellow.copy(alpha = 0.14f) else PaperLight)
            .border(1.5.dp, InkBrown.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable(enabled = entry.rankings.isNotEmpty()) { expanded = !expanded }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (entry.mode == "ONLINE") Color(0xFFE3F2FD) else Color(0xFFFFF3E0))
                        .border(1.dp, InkBrown.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = buildString {
                            append(modeLabel)
                            if (!entry.roomCode.isNullOrBlank()) {
                                append(" • ")
                                append(entry.roomCode)
                            }
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = InkBrown
                    )
                }
                if (entry.totalMatches > 1) {
                    Text(
                        text = "M${entry.matchNumber}/${entry.totalMatches}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmBrown
                    )
                }
            }
            Text(
                text = dateText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = WarmBrown
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = medal, fontSize = 22.sp)
                Column {
                    Text(
                        text = if (entry.mode == "LOCAL") {
                            if (isTamil) "வெற்றியாளர்: ${entry.winnerName}" else "Winner: ${entry.winnerName}"
                        } else {
                            if (isTamil) "#${entry.myRank} இடம் • வெற்றியாளர்: ${entry.winnerName}"
                            else "Rank #${entry.myRank} • Winner: ${entry.winnerName}"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = InkBrown
                    )
                    val actorSuffix = entry.winningActorName?.takeIf { it.isNotBlank() }?.let { " • \"$it\"" } ?: ""
                    Text(
                        text = if (isTamil) "${entry.playerCount} வீரர்கள்$actorSuffix" else "${entry.playerCount} Players$actorSuffix",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = WarmBrown
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${entry.pointsEarned} pts",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = WarmBrown
                )
                if (entry.rankings.isNotEmpty()) {
                    Text(
                        text = if (expanded) {
                            if (isTamil) "சுருக்கு ▲" else "Hide ▲"
                        } else {
                            if (isTamil) "விவரம் ▼" else "Details ▼"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmBrown.copy(alpha = 0.8f)
                    )
                }
            }
        }

        if (expanded && entry.rankings.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = InkBrown.copy(alpha = 0.15f))
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                entry.rankings.forEach { p ->
                    val pMedal = when (p.rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> "🏅"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$pMedal #${p.rank} ${p.name}",
                            fontSize = 12.sp,
                            fontWeight = if (p.rank == 1) FontWeight.Bold else FontWeight.Medium,
                            color = InkBrown
                        )
                        Text(
                            text = "${p.points} pts",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrown
                        )
                    }
                }
            }

            val breakdowns = entry.matchBreakdowns.orEmpty()
            if (breakdowns.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = InkBrown.copy(alpha = 0.15f))
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isTamil) "தனிப்பட்ட ஆட்டப் புள்ளிகள்" else "Individual Match Scores",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = WarmBrown
                )
                Spacer(Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    breakdowns.forEach { mb ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val actorTag = mb.winningActorName?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                            Text(
                                text = if (isTamil) "ஆட்டம் ${mb.matchNumber}: ${mb.winnerName}$actorTag" else "Match ${mb.matchNumber}: ${mb.winnerName}$actorTag",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = InkBrown
                            )
                            Text(
                                text = "#${mb.myRank} • +${mb.myPoints} pts",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmBrown
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FirstLaunchOnboardingDialog(
    isTamil: Boolean,
    onDismiss: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val steps = listOf(
        Triple(
            "🃏",
            if (isTamil) "1. சீட்டை பாஸ் பண்ணுங்க" else "1. Pass 1 Slip Clockwise",
            if (isTamil) "ஒவ்வொரு சுற்றிலும் உங்கள் கையிலிருந்து ஒரு சீட்டை வலது பக்கம் உள்ளவருக்கு அனுப்புங்கள்."
            else "On your turn, pick one folded paper slip and pass it clockwise to the next player."
        ),
        Triple(
            "☕",
            if (isTamil) "2. மூணு ஒரே பெயர் + BOOST!" else "2. Match 3 & Shout BOOST!",
            if (isTamil) "சுற்று 2 முதல், ஒரே நடிகர் பெயர் 3 சீட்டுகள் கிடைத்தவுடன் உங்கள் முறையில் BOOST கூவுங்கள்!"
            else "From Round 2 onward, collect 3 matching slips and tap SHOUT BOOST! on your turn."
        ),
        Triple(
            "✋",
            if (isTamil) "3. வேகமான கைக்கே வெற்றி!" else "3. Fastest Hand Stack Wins!",
            if (isTamil) "யாராவது BOOST கூவியவுடன் உடனே கை வையுங்கள்! முதல் இடத்திற்கு அதிக புள்ளிகள்."
            else "When someone shouts BOOST, stack your hand fast! First to stack scores the most points."
        )
    )
    val (icon, title, body) = steps[step]

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LightCream,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = icon, fontSize = 42.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = InkBrown,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = body,
                    fontSize = 13.sp,
                    color = WarmBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    steps.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .size(if (idx == step) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (idx == step) GoldenYellow else WarmBrown.copy(alpha = 0.3f))
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (step < steps.lastIndex) {
                        step++
                    } else {
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow)
            ) {
                Text(
                    text = if (step < steps.lastIndex) {
                        if (isTamil) "அடுத்தது →" else "NEXT →"
                    } else {
                        if (isTamil) "ஆடலாம்!" else "LET'S PLAY!"
                    },
                    color = InkBrown,
                    fontWeight = FontWeight.Black
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isTamil) "தவிர்" else "SKIP",
                    color = WarmBrown,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}
