package com.boost.classic.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.core.engine.Card
import com.boost.classic.ui.theme.*

/**
 * Traditional folded paper card component replicating the authentic
 * Tamil children's folded paper slips.
 */
@Composable
fun FoldedCardView(
    card: Card,
    isSelected: Boolean,
    isSelectable: Boolean = true,
    isFolded: Boolean = false,
    onClick: () -> Unit = {}
) {
    val targetElevation = if (isSelected) 8.dp else 2.dp
    val elevation by animateDpAsState(targetValue = targetElevation, animationSpec = tween(200), label = "cardElevation")

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) GoldenYellow else PaperBorder,
        animationSpec = tween(200),
        label = "cardBorder"
    )

    val backgroundBrush = if (isSelected) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFFFF7E6), Color(0xFFFFECC4))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(PaperBeige, Color(0xFFF7DE9E))
        )
    }

    Box(
        modifier = Modifier
            .width(105.dp)
            .height(140.dp)
            .shadow(elevation, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(brush = backgroundBrush)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = isSelectable) { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle crease fold line in the center of the paper
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CardFold)
                .align(Alignment.Center)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Top paper flap header
            Text(
                text = "BOOST",
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = WarmBrown.copy(alpha = 0.6f)
            )

            // Secret Actor Name or Folded indicator
            if (isFolded) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "✉", fontSize = 28.sp)
                    Text(
                        text = "FOLDED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmBrown.copy(alpha = 0.7f)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = card.actorName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkBrown,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            // Selection indicator badge
            Text(
                text = if (isSelected) "✓ SELECTED" else "SLIP",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) InkBrown else WarmBrown.copy(alpha = 0.5f)
            )
        }
    }
}

/**
 * Visual badge for the rotating BOOST paper/token.
 */
@Composable
fun BoostTokenBadge(
    holderName: String,
    roundNumber: Int,
    isTamil: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF381F0D), Color(0xFF5E3618), Color(0xFFB57723))
                )
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "⚡ BOOST TOKEN",
                        color = GoldenYellow,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(GoldenYellow.copy(alpha = 0.25f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isTamil) "சுற்று $roundNumber" else "Round $roundNumber",
                            color = LightCream,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isTamil) "இப்போது வைத்துள்ளவர்: $holderName" else "Held by: $holderName",
                    color = LightCream,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Text(
                text = "📜",
                fontSize = 32.sp
            )
        }
    }
}
