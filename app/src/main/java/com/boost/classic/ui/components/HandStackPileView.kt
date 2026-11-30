package com.boost.classic.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.core.engine.Player
import com.boost.classic.ui.theme.*

/**
 * Visual pile representation of stacked hands.
 */
@Composable
fun HandStackPileView(
    players: List<Player>,
    handStackOrder: List<String>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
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
                // Stack of hands displayed sequentially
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
