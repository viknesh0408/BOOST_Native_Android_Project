package com.boost.classic.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.core.engine.Card
import com.boost.classic.core.engine.Player
import com.boost.classic.ui.theme.*

// ─────────────────────────────────────────────────────────────────────────────
//  Folded Paper Card  (the authentic Tamil slip)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun FoldedCardView(
    card: Card,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    isSelectable: Boolean = true,
    isFolded: Boolean = false,
    compact: Boolean = false,
    onClick: () -> Unit = {}
) {
    // Animated elevation
    val elevation by animateDpAsState(
        targetValue = if (isSelected) 12.dp else 3.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardElevation"
    )
    // Animated scale (subtle lift when selected)
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) BrightGold else PaperBorder,
        animationSpec = tween(200),
        label = "cardBorder"
    )

    val cardHeight = if (compact) 128.dp else 138.dp
    val hPadding = if (compact) 4.dp else 8.dp

    Box(
        modifier = modifier
            .height(cardHeight)
            .scale(scale)
            .shadow(elevation, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = if (isSelected)
                    Brush.verticalGradient(listOf(Color(0xFFFFFBF0), PaperBeige))
                else
                    Brush.verticalGradient(listOf(PaperLight, Color(0xFFFFDF88)))
            )
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(
                enabled = isSelectable
            ) { onClick() }
            .padding(horizontal = hPadding, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        // Horizontal fold crease line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, CardFold, Color.Transparent)
                    )
                )
                .align(Alignment.Center)
        )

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
                    compact && len > 8 -> 10.sp
                    compact -> 12.sp
                    len > 10 -> 11.sp
                    len > 7  -> 13.sp
                    else     -> 15.sp
                }
                Text(
                    text = card.actorName,
                    fontSize = textSize,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBrown,
                    textAlign = TextAlign.Center,
                    lineHeight = if (compact) 14.sp else 18.sp,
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
        initialValue = 0.94f,
        targetValue  = 1.06f,
        animationSpec = infiniteRepeatable(
            animation  = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tokenGlow"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF381F0D), Color(0xFF6E3E18), GoldenYellow))
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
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

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.15f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (isTamil) "மாறாது" else "LOCKED",
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
                color = GoldenYellow
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  BOOST Token Folded Card In Hand (Shown inside the folded cards section)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun BoostTokenInHandCard(
    roundNumber: Int = 1,
    isTamil: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "handTokenPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tokenPulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFFFFF6DF),
                        Color(0xFFFFECB3),
                        Color(0xFFFFD54F)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                color = GoldenYellow,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Coffee Cup glowing badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFFF8F00), Color(0xFFD84315), Color(0xFF4E2609))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("☕", fontSize = 18.sp)
                }

                Column {
                    Text(
                        text = if (isTamil) "☕ BOOST டோக்கன் உங்கள் கையில் உள்ளது" else "☕ BOOST TOKEN IN YOUR HAND",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                        color = InkBrown
                    )
                    Text(
                        text = if (isTamil) "சுற்று $roundNumber டோக்கன் • இதை அனுப்ப முடியாது (தானாக மாறும்)" else "Round $roundNumber Token • Cannot be passed (rotates next round)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WarmBrown.copy(alpha = 0.85f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(InkBrown.copy(alpha = 0.12f))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "🔒 " + if (isTamil) "மாறாது" else "LOCKED",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = InkBrown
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
