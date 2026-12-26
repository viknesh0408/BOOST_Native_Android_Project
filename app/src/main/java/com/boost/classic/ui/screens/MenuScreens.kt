package com.boost.classic.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
import com.boost.classic.ui.components.ActorThemePacks
import com.boost.classic.ui.components.AppBuildInfo
import com.boost.classic.ui.components.BoostAvatars
import com.boost.classic.ui.components.BoostIcons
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
                com.boost.classic.ui.components.WoodenBoardTitleCrest(
                    title = "BOOST!",
                    fontSize = logoFontSp.sp,
                    letterSpacing = 3.sp,
                    horizontalPadding = 32.dp,
                    verticalPadding = 16.dp,
                    modifier = Modifier.scale(scale * glowPulse)
                )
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
    onQuickMatch: () -> Unit = {},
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

    com.boost.classic.ui.components.WoodDeskBackground {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        val minContentHeight = maxHeight
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minContentHeight)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Classic Wooden Desk Hero Header ──────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 6.dp, bottom = 10.dp, start = 20.dp, end = 20.dp),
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
                        painter = BoostAvatars.rememberPlayerAvatarPainter(0, isMe = true, myAvatarId = profileAvatarId),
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
                    BoostIcons.SettingsGear(size = 22.dp)
                }
            }

            Spacer(Modifier.height(8.dp))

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
                    label = "BOOST_TOKEN",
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

            // 2D Cartoon Wooden Signboard BOOST! crest
            com.boost.classic.ui.components.WoodenBoardTitleCrest(
                title = "BOOST!",
                fontSize = 48.sp,
                letterSpacing = 4.sp,
                horizontalPadding = 42.dp,
                verticalPadding = 14.dp,
                modifier = Modifier.scale(heroPulse)
            )

            Spacer(Modifier.height(10.dp))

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

        Spacer(Modifier.height(8.dp))

        // ── Classic Mode Parchment Pill Divider ──────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = BrightGold.copy(alpha = 0.45f)
            )
            com.boost.classic.ui.components.ParchmentTitleBanner(
                title = if (isTamil) "ஆட்டத்தைத் தேர்ந்தெடுக்கவும்" else "• CHOOSE GAME MODE •",
                seed = 88
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = BrightGold.copy(alpha = 0.45f)
            )
        }

        Spacer(Modifier.height(10.dp))

        // ── Primary Classic Mode Cards ───────────────────────────────────────
        val menuItems = listOf(
            MenuItemData(
                title    = if (isTamil) "விரைவு ஆட்டம்" else "Quick Match",
                subtitle = null,
                icon     = "QUICK_MATCH",
                badge    = if (isTamil) "விரைவு" else "5P",
                badgeColor = AccentOrange,
                onClick  = onQuickMatch
            ),
            MenuItemData(
                title    = BoostStrings.playOnline(isTamil),
                subtitle = if (isTamil) "அறை உருவாக்கவும் அல்லது குறியீட்டால் இணையவும்" else "Create a room or join by code",
                icon     = "ONLINE",
                badge    = if (isTamil) "மல்டிபிளேயர்" else "MULTIPLAYER",
                badgeColor = Color(0xFF1565C0),
                onClick  = onPlayOnline
            ),
            MenuItemData(
                title    = if (isTamil) "பொது அறை (Public Room)" else "Public Room",
                subtitle = if (isTamil) "திறந்த அறைகளில் உடனே இணையுங்கள்" else "Browse & join open live tables",
                icon     = "PUBLIC",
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
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.weight(1f))

        // ── Classic Vintage Footer ───────────────────────────────────────────
        val menuContext = LocalContext.current
        val appVersionName = remember { AppBuildInfo.getVersionName(menuContext) }
        Text(
            text = "✦  Boost · v$appVersionName · YuvinaTech  ✦",
            fontSize = 11.sp,
            color = PaperLight.copy(alpha = 0.85f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        Spacer(Modifier.height(10.dp))
    }
    }
    }
}

@Composable
private fun StatMiniItem(
    icon: @Composable () -> Unit,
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
        icon()
        Spacer(Modifier.height(3.dp))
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
            if (isHighlighted && targetLabel == "BOOST_TOKEN") {
                BoostIcons.CupToken(size = 18.dp)
            } else {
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

    com.boost.classic.ui.components.SettingsParchmentCard(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .graphicsLayer { translationY = pressOffset.toPx() }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    com.boost.classic.ui.components.SoundEffects.playButtonTap(context)
                    item.onClick()
                }
            ),
        contentPadding = PaddingValues(horizontal = 15.dp, vertical = 15.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Custom 2D cartoon icon box
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(PaperBeige, Color(0xFFFFEDA0)))
                    )
                    .border(2.dp, InkBrown, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                when (item.icon) {
                    "QUICK_MATCH" -> BoostIcons.Bolt(size = 27.dp)
                    "ONLINE" -> BoostIcons.Globe(size = 27.dp)
                    "PUBLIC" -> BoostIcons.Cards(size = 27.dp)
                    else -> BoostIcons.CupToken(size = 27.dp)
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize   = 15.sp,
                        lineHeight = 19.sp,
                        color      = InkBrown,
                        maxLines   = 1,
                        softWrap   = false,
                        overflow   = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier   = Modifier.weight(1f, fill = false)
                    )
                    if (item.badge != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(item.badgeColor)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text       = item.badge,
                                fontSize   = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                color      = Color.White,
                                letterSpacing = 0.25.sp,
                                maxLines   = 1,
                                softWrap   = false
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

    com.boost.classic.ui.components.WoodDeskBackground {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Wooden Desk Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            com.boost.classic.ui.components.StitchedWoodBackButton(
                text = "← " + if (isTamil) "பின்னால்" else "BACK",
                onClick = onBack
            )
            com.boost.classic.ui.components.ParchmentTitleBanner(
                title = BoostStrings.howToPlay(isTamil),
                seed = 81,
                leadingIcon = { BoostIcons.Cards(size = 18.dp) }
            )
            Spacer(Modifier.width(56.dp))
        }

        Spacer(Modifier.height(16.dp))

        // Intro card
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                BoostIcons.Info(size = 20.dp)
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
                com.boost.classic.ui.components.SettingsParchmentCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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

    com.boost.classic.ui.components.WoodDeskBackground {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Wooden Desk Settings Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.boost.classic.ui.components.StitchedWoodBackButton(
                    text = "← " + if (isTamil) "பின்னால்" else "BACK",
                    onClick = onBack
                )
                com.boost.classic.ui.components.ParchmentTitleBanner(
                    title = BoostStrings.settings(isTamil),
                    seed = 83,
                    leadingIcon = { BoostIcons.SettingsGear(size = 18.dp) }
                )
                Spacer(Modifier.width(56.dp))
            }

        Spacer(Modifier.height(20.dp))

        // Settings parchment sheet (9-patch scales dynamically to any screen)
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                SettingsRow(
                    icon     = { BoostIcons.Globe(size = 20.dp) },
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

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    color = InkBrown.copy(alpha = 0.14f)
                )

                SettingsRow(
                    icon     = { BoostIcons.Speaker(isOn = true, size = 20.dp) },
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

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    color = InkBrown.copy(alpha = 0.14f)
                )

                SettingsRow(
                    icon     = { BoostIcons.VibratePhone(size = 20.dp) },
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

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    color = InkBrown.copy(alpha = 0.14f)
                )

                SettingsRow(
                    icon     = { BoostIcons.Book(size = 20.dp) },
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

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    color = InkBrown.copy(alpha = 0.14f)
                )

                SettingsRow(
                    icon     = { BoostIcons.Lock(isLocked = true, size = 20.dp) },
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
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = InkBrown.copy(alpha = 0.14f)
                    )

                    SettingsRow(
                        icon     = { BoostIcons.Refresh(size = 20.dp) },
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

        // Separated Social Footer (parchment strip on wood desk)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp)
        ) {
            val openInstagram = {
                val intent = android.content.Intent(
                    android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://www.instagram.com/ig_vickyftw/")
                )
                context.startActivity(intent)
            }
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clickable { openInstagram() },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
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
                            BoostIcons.Camera(size = 20.dp)
                        }
                        Column {
                            Text(
                                text = if (isTamil) "உருவாக்குநர் • இன்ஸ்டாகிராம்" else "CREATOR • INSTAGRAM",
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
                            .background(com.boost.classic.ui.components.ForestGreen)
                            .border(1.5.dp, InkBrown, RoundedCornerShape(10.dp))
                            .clickable { openInstagram() }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isTamil) "பின்தொடர் →" else "FOLLOW →",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun CardPackManagerDialog(
    isTamil: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var packs by remember { mutableStateOf(ActorThemePacks.getOrderedLobbyPacks(context)) }
    var showCreateForm by remember { mutableStateOf(false) }
    var editingPackId by remember { mutableStateOf<String?>(null) }
    var packNameInput by remember { mutableStateOf("") }
    var packActorsInput by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    fun refreshPacks() {
        packs = ActorThemePacks.getOrderedLobbyPacks(context)
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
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
                        BoostIcons.Cards(size = 18.dp)
                        Text(
                            text = if (isTamil) "சீட்டு தொகுப்புகள்" else "Card Packs",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown
                        )
                    }
                    TextButton(
                        onClick = {
                            if (showCreateForm) {
                                showCreateForm = false
                                editingPackId = null
                                formError = null
                            } else {
                                editingPackId = null
                                packNameInput = ""
                                packActorsInput = ""
                                formError = null
                                showCreateForm = true
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (showCreateForm) (if (isTamil) "மூடு" else "Cancel")
                            else (if (isTamil) "+ புதிய தொகுப்பு" else "+ New Pack"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = WarmBrown
                        )
                    }
                }

                if (showCreateForm) {
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PaperLight.copy(alpha = 0.7f))
                            .border(1.2.dp, PaperBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (editingPackId != null) {
                                if (isTamil) "தொகுப்பைத் திருத்து" else "Edit Custom Pack"
                            } else {
                                if (isTamil) "புதிய சீட்டு தொகுப்பு" else "Create Custom Pack"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = InkBrown
                        )
                        OutlinedTextField(
                            value = packNameInput,
                            onValueChange = { if (it.length <= 24) packNameInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text(if (isTamil) "தொகுப்பு பெயர் (எ.கா. Friends)" else "Pack Name (e.g. Friends)", fontSize = 12.sp) },
                            shape = RoundedCornerShape(10.dp),
                            colors = boostTextFieldColors()
                        )
                        OutlinedTextField(
                            value = packActorsInput,
                            onValueChange = { packActorsInput = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            placeholder = { Text(if (isTamil) "வரிக்கு ஒரு பெயர் (குறைந்தது 3, முழு அறைக்கு 10)" else "1 name per line (min 3, 10 for full room)", fontSize = 12.sp) },
                            shape = RoundedCornerShape(10.dp),
                            colors = boostTextFieldColors()
                        )
                        if (formError != null) {
                            Text(
                                text = formError ?: "",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ErrorRed
                            )
                        }
                        CartoonButton(
                            onClick = {
                                val parsed = packActorsInput.lines()
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() }
                                    .distinct()
                                if (packNameInput.trim().isEmpty()) {
                                    formError = if (isTamil) "பெயர் தேவை" else "Enter a pack name"
                                    return@CartoonButton
                                }
                                if (parsed.size < 3) {
                                    formError = if (isTamil) "குறைந்தது 3 பெயர்கள் தேவை" else "Add at least 3 unique names"
                                    return@CartoonButton
                                }
                                val editId = editingPackId
                                if (editId != null) {
                                    PlayerStatsPrefs.updateCustomSlipPack(context, editId, packNameInput, parsed)
                                } else {
                                    PlayerStatsPrefs.saveCustomSlipPack(context, packNameInput, parsed)
                                }
                                showCreateForm = false
                                editingPackId = null
                                formError = null
                                refreshPacks()
                            },
                            containerColor = com.boost.classic.ui.components.ForestGreen,
                            contentColor = Color.White,
                            height = 42.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isTamil) "சேமி" else "Save Pack",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isTamil) "வரிசைப்படுத்த ▲ ▼ அழுத்தவும்" else "Use ▲ ▼ to arrange pack order",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmBrown.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(6.dp))

                packs.forEachIndexed { idx, pack ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (pack.isCustom) BrightGold.copy(alpha = 0.22f) else PaperLight)
                            .border(1.dp, PaperBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (pack.isCustom) {
                                BoostIcons.Star(size = 15.dp)
                            } else {
                                BoostIcons.PackIcon(packId = pack.iconId, size = 15.dp)
                            }
                            Column {
                                Text(
                                    text = if (isTamil) pack.titleTa else pack.titleEn,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = InkBrown,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (isTamil) "${pack.actors.size} பெயர்கள்" else "${pack.actors.size} names",
                                    fontSize = 10.sp,
                                    color = WarmBrown.copy(alpha = 0.78f)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (pack.isCustom && pack.customId != null) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(PaperBeige)
                                        .border(1.dp, PaperBorder, RoundedCornerShape(6.dp))
                                        .clickable {
                                            editingPackId = pack.customId
                                            packNameInput = pack.titleEn
                                            packActorsInput = pack.actors.joinToString("\n")
                                            formError = null
                                            showCreateForm = true
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    BoostIcons.EditPen(size = 13.dp)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ErrorRed.copy(alpha = 0.14f))
                                        .border(1.dp, ErrorRed.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                        .clickable {
                                            PlayerStatsPrefs.deleteCustomSlipPack(context, pack.customId)
                                            refreshPacks()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("×", fontSize = 14.sp, fontWeight = FontWeight.Black, color = ErrorRed)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (idx > 0) PaperBeige else PaperLight.copy(alpha = 0.5f))
                                    .border(1.dp, PaperBorder, RoundedCornerShape(6.dp))
                                    .clickable(enabled = idx > 0) {
                                        val mutable = packs.toMutableList()
                                        val item = mutable.removeAt(idx)
                                        mutable.add(idx - 1, item)
                                        PlayerStatsPrefs.saveCardPackOrder(context, mutable.map { it.key })
                                        packs = mutable
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("▲", fontSize = 10.sp, fontWeight = FontWeight.Black, color = if (idx > 0) InkBrown else WarmBrown.copy(alpha = 0.3f))
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (idx < packs.lastIndex) PaperBeige else PaperLight.copy(alpha = 0.5f))
                                    .border(1.dp, PaperBorder, RoundedCornerShape(6.dp))
                                    .clickable(enabled = idx < packs.lastIndex) {
                                        val mutable = packs.toMutableList()
                                        val item = mutable.removeAt(idx)
                                        mutable.add(idx + 1, item)
                                        PlayerStatsPrefs.saveCardPackOrder(context, mutable.map { it.key })
                                        packs = mutable
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("▼", fontSize = 10.sp, fontWeight = FontWeight.Black, color = if (idx < packs.lastIndex) InkBrown else WarmBrown.copy(alpha = 0.3f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                CartoonButton(
                    onClick = onDismiss,
                    containerColor = WarmBrown,
                    contentColor = Color.White,
                    height = 44.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isTamil) "முடிந்தது" else "Done",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(
    title: String,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(BrightGold.copy(alpha = 0.88f))
            .border(1.4.dp, InkBrown, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        icon()
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
            color = InkBrown
        )
    }
}

@Composable
private fun SettingsRow(
    icon: @Composable () -> Unit,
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
                    .background(Color(0xFFF6C65B))
                    .border(1.5.dp, InkBrown.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkBrown)
                Text(subtitle, fontSize = 11.sp, color = WarmBrown.copy(alpha = 0.78f))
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
    val coroutineScope = rememberCoroutineScope()
    var selectedAvatar by remember { mutableStateOf(PlayerStatsPrefs.getAvatar(context)) }
    var selectedAvatarId by remember { mutableStateOf(SettingsPrefs.getAvatarId(context)) }
    var customPhotoVersion by remember { mutableLongStateOf(SettingsPrefs.getCustomPhotoVersion(context)) }
    val hasCustomPhoto = customPhotoVersion > 0L && SettingsPrefs.hasCustomProfilePhoto(context)
    val profilePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val saved = withContext(Dispatchers.IO) {
                    SettingsPrefs.saveCustomProfilePhoto(context, uri)
                }
                if (saved) {
                    customPhotoVersion = SettingsPrefs.getCustomPhotoVersion(context)
                    android.widget.Toast.makeText(
                        context,
                        if (isTamil) "சுயவிவரப் படம் புதுப்பிக்கப்பட்டது!" else "Profile photo updated!",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                } else {
                    android.widget.Toast.makeText(
                        context,
                        if (isTamil) "படத்தை ஏற்ற முடியவில்லை" else "Could not load selected photo",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    var selectedBoostVoice by remember { mutableStateOf(SettingsPrefs.getBoostVoiceId(context)) }
    var displayName by remember { mutableStateOf(PlayerStatsPrefs.getDisplayName(context)) }
    var stats by remember { mutableStateOf(PlayerStatsPrefs.getStats(context)) }
    val historyCount = remember { PlayerStatsPrefs.getMatchHistory(context).size }
    var savedNotice by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showCardPackManager by remember { mutableStateOf(false) }

    val winRatePct = if (stats.matchesPlayed > 0) {
        (stats.boostWins * 100) / stats.matchesPlayed
    } else 0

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
                .verticalScroll(rememberScrollState())
        ) {
        // Wooden Desk Profile Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 18.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.boost.classic.ui.components.StitchedWoodBackButton(
                    text = "← " + if (isTamil) "பின்னால்" else "BACK",
                    onClick = onBack
                )
            }
            Spacer(Modifier.height(4.dp))
            Box(contentAlignment = Alignment.TopCenter) {
                key(customPhotoVersion) {
                    Image(
                        painter = BoostAvatars.rememberPlayerAvatarPainter(0, isMe = true, myAvatarId = selectedAvatarId),
                        contentDescription = displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .size(86.dp)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF4D6))
                            .border(3.5.dp, BrightGold, CircleShape)
                            .clickable {
                                profilePhotoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    )
                }
                BoostIcons.Crown(size = 24.dp)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(BrightGold)
                        .border(1.8.dp, InkBrown, CircleShape)
                        .clickable {
                            profilePhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    BoostIcons.Camera(size = 15.dp)
                }
            }
            Spacer(Modifier.height(6.dp))
            com.boost.classic.ui.components.ParchmentTitleBanner(
                title = displayName.ifBlank { "Player 1" },
                seed = 91
            )
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFB71C1C))
                    .border(1.2.dp, BrightGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (isTamil) "பூஸ்ட் வீரர் சுயவிவரம்" else "Boost Player Profile",
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Section 1: Identity (Display Name + Avatar & Custom Photo)
        SettingsSectionLabel(
            title = if (isTamil) "அடையாளம்" else "IDENTITY",
            icon = { BoostIcons.Person(size = 13.dp) }
        )
        Spacer(Modifier.height(6.dp))

        // Card 1: Display Name
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BoostIcons.Person(size = 16.dp)
                    Text(
                        text = if (isTamil) "உங்கள் பெயர்" else "Display Name",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = InkBrown
                    )
                }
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
                        colors = boostTextFieldColors()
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

        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BoostIcons.ReactionFace(size = 16.dp)
                        Text(
                            text = if (isTamil) "அவதாரம் தேர்வு" else "Choose Avatar",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = InkBrown
                        )
                    }
                    val currentOpt = BoostAvatars.all.find { it.id == selectedAvatarId }
                    if (hasCustomPhoto) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SuccessGreen.copy(alpha = 0.22f))
                                .border(1.2.dp, InkBrown, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isTamil) "சுய புகைப்படம்" else "Custom Photo",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = InkBrown
                            )
                        }
                    } else if (currentOpt != null) {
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

                // Upload Custom Photo / Reset Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CartoonButton(
                        onClick = {
                            profilePhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        containerColor = WarmBrown,
                        contentColor = Color.White,
                        height = 40.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BoostIcons.Camera(size = 15.dp)
                            Text(
                                text = if (isTamil) "புகைப்படம் பதிவேற்று" else "Upload Photo",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    if (hasCustomPhoto) {
                        CartoonButton(
                            onClick = {
                                SettingsPrefs.clearCustomProfilePhoto(context)
                                customPhotoVersion = 0L
                            },
                            containerColor = PaperBeige,
                            contentColor = InkBrown,
                            height = 40.dp,
                            modifier = Modifier.width(88.dp)
                        ) {
                            Text(
                                text = if (isTamil) "நீக்கு" else "Reset",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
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
                                .background(if (isSelected) BrightGold.copy(alpha = 0.45f) else PaperLight)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.4.dp,
                                    color = if (isSelected) InkBrown else PaperBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    SettingsPrefs.clearCustomProfilePhoto(context)
                                    customPhotoVersion = 0L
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

        Spacer(Modifier.height(16.dp))

        // Section 2: Game Preferences (Boost Shout Voice + Card Packs)
        SettingsSectionLabel(
            title = if (isTamil) "விளையாட்டு விருப்பங்கள்" else "GAME PREFERENCES",
            icon = { BoostIcons.SettingsGear(size = 13.dp) }
        )
        Spacer(Modifier.height(6.dp))

        // Card 3: Boost Shout Voice
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BoostIcons.Mic(isOn = true, size = 16.dp)
                    Text(
                        text = if (isTamil) "BOOST கூவல் குரல்" else "Boost Shout Voice",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = InkBrown
                    )
                }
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
                                .background(if (isSelected) BrightGold else PaperLight)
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

        Spacer(Modifier.height(12.dp))

        // Card 4: Card Packs Manager (Create & Arrange)
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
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
                    BoostIcons.Cards(size = 20.dp)
                    Column {
                        Text(
                            text = if (isTamil) "சீட்டு தொகுப்புகள்" else "Card Packs",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = InkBrown
                        )
                        Text(
                            text = if (isTamil) "உருவாக்கவும் & வரிசைப்படுத்தவும்" else "Create & arrange card packs",
                            fontSize = 11.sp,
                            color = WarmBrown.copy(alpha = 0.78f)
                        )
                    }
                }
                CartoonButton(
                    onClick = { showCardPackManager = true },
                    containerColor = BrightGold,
                    contentColor = InkBrown,
                    height = 40.dp,
                    modifier = Modifier.width(100.dp)
                ) {
                    Text(
                        text = if (isTamil) "நிர்வகி" else "MANAGE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        if (showCardPackManager) {
            CardPackManagerDialog(
                isTamil = isTamil,
                onDismiss = { showCardPackManager = false }
            )
        }

        Spacer(Modifier.height(16.dp))

        // Section 3: Career & History (Stats + Badges + Match History)
        SettingsSectionLabel(
            title = if (isTamil) "சாதனைகள் & வரலாறு" else "CAREER & HISTORY",
            icon = { BoostIcons.Trophy(size = 13.dp) }
        )
        Spacer(Modifier.height(6.dp))

        // Career Statistics Card (Expandable)
        var statsExpanded by remember { mutableStateOf(false) }
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { statsExpanded = !statsExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BoostIcons.Trophy(size = 16.dp)
                        Text(
                            text = if (isTamil) "உங்கள் சாதனைகள்" else "Career Statistics",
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
                            StatMiniItem(icon = { BoostIcons.Cards(size = 15.dp) }, label = if (isTamil) "ஆட்டங்கள்" else "Matches", value = "${stats.matchesPlayed}", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = { BoostIcons.Trophy(size = 15.dp) }, label = if (isTamil) "வெற்றிகள்" else "Wins", value = "${stats.boostWins}", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = { BoostIcons.Medal(size = 15.dp) }, label = if (isTamil) "வெற்றி %" else "Win Rate", value = "$winRatePct%", modifier = Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatMiniItem(icon = { BoostIcons.Star(size = 15.dp) }, label = if (isTamil) "புள்ளிகள்" else "Points", value = "${stats.totalPoints}", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = { BoostIcons.Bolt(size = 15.dp) }, label = if (isTamil) "தற்போது" else "Streak", value = "${stats.currentStreak}", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = { BoostIcons.Crown(size = 15.dp) }, label = if (isTamil) "சிறந்தது" else "Best Streak", value = "${stats.bestStreak}", modifier = Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatMiniItem(icon = { BoostIcons.CupToken(size = 15.dp) }, label = if (isTamil) "தினசரி" else "Daily Streak", value = "${stats.dailyPlayStreak}d", modifier = Modifier.weight(1f))
                            StatMiniItem(icon = { BoostIcons.Star(size = 15.dp) }, label = if (isTamil) "சிறந்த நாள்" else "Best Daily", value = "${stats.bestDailyPlayStreak}d", modifier = Modifier.weight(1f))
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
        com.boost.classic.ui.components.SettingsParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { badgesExpanded = !badgesExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BoostIcons.Medal(size = 16.dp)
                        Text(
                            text = if (isTamil) "சாதனை பேட்ஜ்கள்" else "Badges & Achievements",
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
                                        if (badge.unlocked) {
                                            BoostIcons.Medal(size = 24.dp)
                                        } else {
                                            BoostIcons.Lock(size = 22.dp, isLocked = true)
                                        }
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
                        Spacer(Modifier.height(6.dp))
                        val playGamesLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                            contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
                        ) { /* User closed Play Games Achievements overlay */ }
                        CartoonButton(
                            onClick = {
                                com.boost.classic.playgames.PlayGamesAchievementsHelper.openAchievements(
                                    context = context,
                                    launcher = playGamesLauncher,
                                    onError = { reason ->
                                        android.widget.Toast.makeText(
                                            context,
                                            reason,
                                            android.widget.Toast.LENGTH_LONG
                                        ).show()
                                    }
                                )
                            },
                            containerColor = com.boost.classic.ui.components.ForestGreen,
                            contentColor = Color.White,
                            height = 44.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BoostIcons.Trophy(size = 16.dp)
                                Text(
                                    text = if (isTamil) "Play Games சாதனைகள்" else "Play Games Achievements",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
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
                    BoostIcons.Book(size = 20.dp)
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

    com.boost.classic.ui.components.WoodDeskBackground {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Wooden Desk Match History Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 12.dp, bottom = 14.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.boost.classic.ui.components.StitchedWoodBackButton(
                    text = "← " + if (isTamil) "பின்னால்" else "BACK",
                    onClick = onBack
                )
                com.boost.classic.ui.components.ParchmentTitleBanner(
                    title = if (isTamil) "ஆட்ட வரலாறு" else "Match History",
                    seed = 85,
                    leadingIcon = { BoostIcons.Trophy(size = 18.dp) }
                )
                if (matchHistory.isNotEmpty()) {
                    com.boost.classic.ui.components.StitchedWoodBackButton(
                        text = if (isTamil) "அழி" else "CLEAR",
                        onClick = { showClearHistoryConfirm = true }
                    )
                } else {
                    Spacer(Modifier.width(56.dp))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (matchHistory.isNotEmpty()) {
            val onlineMatches = matchHistory.filter { it.mode == "ONLINE" }
            val onlineWins = onlineMatches.count { it.myRank == 1 }
            val avgRank = matchHistory.map { it.myRank }.average()

            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniItem(
                        icon = { BoostIcons.Globe(size = 15.dp) },
                        label = if (isTamil) "ஆன்லைன்" else "Online",
                        value = "${onlineWins}W/${onlineMatches.size}",
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniItem(
                        icon = { BoostIcons.Medal(size = 15.dp) },
                        label = if (isTamil) "சராசரி" else "Avg Rank",
                        value = "#${String.format(java.util.Locale.US, "%.1f", avgRank)}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
        }

        if (filteredHistory.isEmpty()) {
            com.boost.classic.ui.components.SettingsParchmentCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (matchHistory.isEmpty()) {
                            if (isTamil) "இதுவரை ஆட்டங்கள் எதுவும் பதிவு செய்யப்படவில்லை."
                            else "No matches recorded yet. Play an online match to see your history!"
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
    val modeLabel = if (entry.mode == "ONLINE") {
        if (isTamil) "ஆன்லைன்" else "Online"
    } else {
        if (isTamil) "உள்ளூர்" else "Local"
    }

    com.boost.classic.ui.components.SettingsParchmentCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = entry.rankings.isNotEmpty()) { expanded = !expanded },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
    Column(
        modifier = Modifier.fillMaxWidth()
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
                if (entry.myRank == 1) {
                    BoostIcons.Trophy(size = 22.dp)
                } else {
                    BoostIcons.Medal(size = 22.dp)
                }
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

        val safeRankings = (entry.rankings as List<com.boost.classic.ui.components.MatchPlayerResult>?).orEmpty()
        if (expanded && safeRankings.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = InkBrown.copy(alpha = 0.15f))
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                safeRankings.forEach { p ->
                    val pName = (p.name as String?).orEmpty().ifBlank { "Player" }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (p.rank == 1) {
                                BoostIcons.Trophy(size = 13.dp)
                            } else {
                                BoostIcons.Medal(size = 13.dp)
                            }
                            Text(
                                text = "#${p.rank} $pName",
                                fontSize = 12.sp,
                                fontWeight = if (p.rank == 1) FontWeight.Bold else FontWeight.Medium,
                                color = InkBrown
                            )
                        }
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
                        val mbWinner = (mb.winnerName as String?).orEmpty().ifBlank { "Winner" }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val actorTag = mb.winningActorName?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                                Text(
                                    text = if (isTamil) "ஆட்டம் ${mb.matchNumber}: $mbWinner$actorTag" else "Match ${mb.matchNumber}: $mbWinner$actorTag",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkBrown
                                )
                                Text(
                                    text = "#${mb.myRank} • +${mb.myPoints} pts",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmBrown
                                )
                            }
                            val perPlayerScores = mb.playerScores.orEmpty().sortedBy { it.rank }
                            if (perPlayerScores.isNotEmpty()) {
                                perPlayerScores.forEach { ps ->
                                    val psName = (ps.name as String?).orEmpty().ifBlank { "Player" }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "#${ps.rank} $psName",
                                            fontSize = 10.sp,
                                            fontWeight = if (ps.rank == 1) FontWeight.Bold else FontWeight.Medium,
                                            color = InkBrown.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = "+${ps.points} pts",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = WarmBrown.copy(alpha = 0.85f)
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
    }
}

private data class TutorialStepData(
    val id: String,
    val badgeEn: String,
    val badgeTa: String,
    val titleEn: String,
    val titleTa: String,
    val bodyEn: String,
    val bodyTa: String
)

@Composable
fun FirstLaunchOnboardingDialog(
    isTamil: Boolean,
    onDismiss: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val steps = remember {
        listOf(
            TutorialStepData(
                id = "PASS",
                badgeEn = "HOW TO PLAY • 1/5",
                badgeTa = "விளையாட்டு முறை • 1/5",
                titleEn = "Pass 1 Slip Clockwise",
                titleTa = "1 சீட்டை பாஸ் பண்ணுங்க",
                bodyEn = "On your turn, tap or swipe UP one folded paper slip to pass it to the next player.",
                bodyTa = "உங்கள் முறையில் ஒரு மடித்த சீட்டை தட்டி அல்லது மேலே ஸ்வைப் செய்து அடுத்தவருக்கு அனுப்புங்கள்."
            ),
            TutorialStepData(
                id = "MATCH",
                badgeEn = "HOW TO PLAY • 2/5",
                badgeTa = "விளையாட்டு முறை • 2/5",
                titleEn = "Match 3 & Shout BOOST!",
                titleTa = "3 ஒரே பெயர் + BOOST!",
                bodyEn = "From Round 2 onward, when all 3 slips match the same name, tap the golden SHOUT BOOST! button.",
                bodyTa = "சுற்று 2 முதல், 3 சீட்டுகளிலும் ஒரே பெயர் இருந்தால் தங்க நிற SHOUT BOOST! பட்டனை அழுத்துங்கள்."
            ),
            TutorialStepData(
                id = "STACK",
                badgeEn = "HOW TO PLAY • 3/5",
                badgeTa = "விளையாட்டு முறை • 3/5",
                titleEn = "Fastest Hand Stack Wins!",
                titleTa = "வேகமான கைக்கே வெற்றி!",
                bodyEn = "When someone shouts BOOST!, tap STACK HAND fast! Fastest hands score high — last hand gets 0 pts.",
                bodyTa = "யாராவது BOOST! கூவியவுடன் உடனே STACK HAND அழுத்துங்கள்! கடைசி கைக்கு 0 புள்ளிகள்."
            ),
            TutorialStepData(
                id = "VOICE",
                badgeEn = "CUSTOMIZE • 4/5",
                badgeTa = "மாற்றிக்கொள்ளலாம் • 4/5",
                titleEn = "Choose Your BOOST! Voice",
                titleTa = "உங்கள் BOOST! குரலை தேர்ந்தெடுங்க",
                bodyEn = "Open My Profile to preview and pick from 4 fun BOOST! shout voices that play when you win.",
                bodyTa = "My Profile-ல் சென்று 4 வெவ்வேறு BOOST! குரல்களில் உங்களுக்குப் பிடித்ததை தேர்ந்தெடுக்கலாம்."
            ),
            TutorialStepData(
                id = "PACK",
                badgeEn = "CUSTOMIZE • 5/5",
                badgeTa = "மாற்றிக்கொள்ளலாம் • 5/5",
                titleEn = "Create Custom Slip Packs",
                titleTa = "சொந்த சீட்டு தொகுப்பு உருவாக்குங்க",
                bodyEn = "Open My Profile → Card Packs to add your own friends, movies, or inside jokes and arrange the order!",
                bodyTa = "My Profile → Card Packs-ல் நண்பர்கள் பெயர், திரைப்படங்கள் என உங்கள் சொந்த தொகுப்பை உருவாக்கலாம்!"
            )
        )
    }

    val current = steps[step]
    val infiniteTransition = rememberInfiniteTransition(label = "tutorialAnim")
    val bobY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobY"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFF6DC), PaperBeige)))
                .border(3.dp, InkBrown, RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top row: Step badge + SKIP button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(InkBrown)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isTamil) current.badgeTa else current.badgeEn,
                            color = BrightGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                    }
                    TextButton(
                        onClick = onDismiss,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isTamil) "தவிர் ✕" else "SKIP ✕",
                            color = WarmBrown,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Visual illustration stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(162.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF6B3D1F), Color(0xFF3E210E))
                            )
                        )
                        .border(2.dp, InkBrown, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    when (current.id) {
                        "PASS" -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    listOf("Ajith", "Vijay", "Suriya").forEachIndexed { idx, name ->
                                        val isMoving = idx == 1
                                        Box(
                                            modifier = Modifier
                                                .graphicsLayer {
                                                    if (isMoving) translationY = bobY.dp.toPx() * 1.4f
                                                }
                                                .size(width = 68.dp, height = 84.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isMoving) Color(0xFFFFF3C4) else PaperLight)
                                                .border(
                                                    width = if (isMoving) 2.5.dp else 1.5.dp,
                                                    color = if (isMoving) BrightGold else InkBrown,
                                                    shape = RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(name, fontSize = 12.sp, fontWeight = FontWeight.Black, color = InkBrown)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (isTamil) "↑ மேலே ஸ்வைப் செய்து பாஸ் செய்" else "↑ Swipe up to pass",
                                    color = BrightGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        "MATCH" -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    repeat(3) {
                                        Box(
                                            modifier = Modifier
                                                .size(width = 66.dp, height = 74.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFFFF3C4))
                                                .border(2.5.dp, BrightGold, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("Vijay", fontSize = 12.sp, fontWeight = FontWeight.Black, color = InkBrown)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .scale(pulseScale)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GoldenYellow)
                                        .border(2.dp, InkBrown, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text("SHOUT BOOST!", fontSize = 12.sp, fontWeight = FontWeight.Black, color = InkBrown)
                                }
                            }
                        }

                        "STACK" -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .scale(pulseScale)
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(GoldenYellow.copy(alpha = 0.28f))
                                        .border(2.5.dp, BrightGold, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    BoostIcons.HandSlap(size = 38.dp)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF15803D))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            if (isTamil) "முதல் = அதிக புள்ளி" else "1st = 100 pts",
                                            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ErrorRed)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            if (isTamil) "கடைசி = 0 புள்ளி" else "Last = 0 pts",
                                            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }

                        "VOICE" -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                BoostIcons.Speaker(isOn = true, size = 34.dp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("V1", "V2", "V3", "V4").forEachIndexed { idx, label ->
                                        val selected = idx == 1
                                        Box(
                                            modifier = Modifier
                                                .scale(if (selected) pulseScale else 1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (selected) GoldenYellow else PaperLight)
                                                .border(2.dp, InkBrown, RoundedCornerShape(10.dp))
                                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text("▶ $label", fontSize = 12.sp, fontWeight = FontWeight.Black, color = InkBrown)
                                        }
                                    }
                                }
                                Text(
                                    text = if (isTamil) "My Profile → BOOST! Voice" else "My Profile → BOOST! Voice",
                                    color = PaperLight, fontSize = 11.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        else -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Actors", "Cricket", "+ Custom").forEachIndexed { idx, label ->
                                        val isCustom = idx == 2
                                        Box(
                                            modifier = Modifier
                                                .scale(if (isCustom) pulseScale else 1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isCustom) GoldenYellow else PaperLight)
                                                .border(2.dp, InkBrown, RoundedCornerShape(10.dp))
                                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                        ) {
                                            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Black, color = InkBrown)
                                        }
                                    }
                                }
                                Text(
                                    text = if (isTamil) "My Profile → Card Packs" else "My Profile → Card Packs",
                                    color = PaperLight, fontSize = 11.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = if (isTamil) current.titleTa else current.titleEn,
                    fontWeight = FontWeight.Black,
                    fontSize = 19.sp,
                    color = InkBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isTamil) current.bodyTa else current.bodyEn,
                    fontSize = 13.sp,
                    color = WarmBrown,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(Modifier.height(14.dp))

                // Progress indicator dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (idx == step) 22.dp else 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (idx == step) InkBrown else WarmBrown.copy(alpha = 0.28f))
                                .clickable { step = idx }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step-- },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(2.dp, InkBrown)
                        ) {
                            Text(
                                text = if (isTamil) "← பின்" else "← BACK",
                                color = InkBrown,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                    CartoonButton(
                        onClick = {
                            if (step < steps.lastIndex) step++ else onDismiss()
                        },
                        containerColor = if (step < steps.lastIndex) GoldenYellow else com.boost.classic.ui.components.ForestGreen,
                        contentColor = if (step < steps.lastIndex) InkBrown else Color.White,
                        height = 46.dp,
                        modifier = Modifier.weight(if (step > 0) 1.3f else 1f)
                    ) {
                        Text(
                            text = if (step < steps.lastIndex) {
                                if (isTamil) "அடுத்தது →" else "NEXT →"
                            } else {
                                if (isTamil) "ஆடலாம்!" else "LET'S PLAY!"
                            },
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
