package com.boost.classic.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.boost.classic.ui.theme.*

/**
 * Custom 2D cartoon vector/Canvas icons matching the BOOST Classic
 * warm golden-cream, espresso-ink, and wooden-table game theme.
 */
object BoostIcons {

    @Composable
    fun CupToken(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp,
        tint: Color = BrightGold
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.09f).coerceIn(1.4f, 3.2f)

            // Steam wisps
            for (i in 0..1) {
                val sx = w * (0.40f + i * 0.18f)
                val steam = Path().apply {
                    moveTo(sx, h * 0.30f)
                    cubicTo(sx - w * 0.06f, h * 0.22f, sx + w * 0.06f, h * 0.14f, sx, h * 0.08f)
                }
                drawPath(steam, InkBrown, style = Stroke(width = stroke * 0.75f, cap = StrokeCap.Round))
            }

            // Saucer
            drawOval(
                color = PaperLight,
                topLeft = Offset(w * 0.14f, h * 0.74f),
                size = Size(w * 0.66f, h * 0.16f)
            )
            drawOval(
                color = InkBrown,
                topLeft = Offset(w * 0.14f, h * 0.74f),
                size = Size(w * 0.66f, h * 0.16f),
                style = Stroke(width = stroke * 0.85f)
            )

            // Cup handle
            drawArc(
                color = InkBrown,
                startAngle = -80f,
                sweepAngle = 175f,
                useCenter = false,
                topLeft = Offset(w * 0.62f, h * 0.42f),
                size = Size(w * 0.24f, h * 0.24f),
                style = Stroke(width = stroke * 1.1f, cap = StrokeCap.Round)
            )

            // Cup body
            val cupPath = Path().apply {
                moveTo(w * 0.22f, h * 0.38f)
                lineTo(w * 0.72f, h * 0.38f)
                quadraticTo(w * 0.70f, h * 0.76f, w * 0.47f, h * 0.76f)
                quadraticTo(w * 0.24f, h * 0.76f, w * 0.22f, h * 0.38f)
                close()
            }
            drawPath(cupPath, tint)
            drawPath(cupPath, InkBrown, style = Stroke(width = stroke, join = StrokeJoin.Round))

            // Coffee top
            drawOval(
                color = WarmBrown,
                topLeft = Offset(w * 0.24f, h * 0.34f),
                size = Size(w * 0.46f, h * 0.10f)
            )
            drawOval(
                color = InkBrown,
                topLeft = Offset(w * 0.24f, h * 0.34f),
                size = Size(w * 0.46f, h * 0.10f),
                style = Stroke(width = stroke * 0.75f)
            )
        }
    }

    @Composable
    fun Lock(
        isLocked: Boolean,
        modifier: Modifier = Modifier,
        size: Dp = 16.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.10f).coerceIn(1.3f, 2.8f)

            // Shackle
            val shackleOffset = if (isLocked) 0f else -w * 0.08f
            drawArc(
                color = InkBrown,
                startAngle = 180f,
                sweepAngle = if (isLocked) 180f else 145f,
                useCenter = false,
                topLeft = Offset(w * 0.28f + shackleOffset, h * 0.14f),
                size = Size(w * 0.44f, h * 0.40f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // Body
            val bodyColor = if (isLocked) Color(0xFFE0D4BE) else BrightGold
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(w * 0.20f, h * 0.42f),
                size = Size(w * 0.60f, h * 0.46f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.20f, h * 0.42f),
                size = Size(w * 0.60f, h * 0.46f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = Stroke(width = stroke)
            )

            // Keyhole dot
            drawCircle(
                color = InkBrown,
                radius = w * 0.075f,
                center = Offset(w * 0.50f, h * 0.63f)
            )
        }
    }

    @Composable
    fun Trophy(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp,
        cupColor: Color = BrightGold
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.09f).coerceIn(1.3f, 3f)

            // Left & right handles
            drawArc(
                color = InkBrown,
                startAngle = 90f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.12f, h * 0.18f),
                size = Size(w * 0.24f, h * 0.28f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = InkBrown,
                startAngle = -90f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.64f, h * 0.18f),
                size = Size(w * 0.24f, h * 0.28f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // Cup bowl
            val bowl = Path().apply {
                moveTo(w * 0.26f, h * 0.14f)
                lineTo(w * 0.74f, h * 0.14f)
                quadraticTo(w * 0.72f, h * 0.58f, w * 0.50f, h * 0.60f)
                quadraticTo(w * 0.28f, h * 0.58f, w * 0.26f, h * 0.14f)
                close()
            }
            drawPath(bowl, cupColor)
            drawPath(bowl, InkBrown, style = Stroke(width = stroke, join = StrokeJoin.Round))

            // Stem & Base
            drawRect(
                color = cupColor,
                topLeft = Offset(w * 0.44f, h * 0.60f),
                size = Size(w * 0.12f, h * 0.16f)
            )
            drawRoundRect(
                color = WarmBrown,
                topLeft = Offset(w * 0.28f, h * 0.75f),
                size = Size(w * 0.44f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.28f, h * 0.75f),
                size = Size(w * 0.44f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                style = Stroke(width = stroke * 0.85f)
            )
        }
    }

    @Composable
    fun Crown(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.09f).coerceIn(1.3f, 2.8f)

            val crown = Path().apply {
                moveTo(w * 0.12f, h * 0.76f)
                lineTo(w * 0.10f, h * 0.30f)
                lineTo(w * 0.34f, h * 0.52f)
                lineTo(w * 0.50f, h * 0.20f)
                lineTo(w * 0.66f, h * 0.52f)
                lineTo(w * 0.90f, h * 0.30f)
                lineTo(w * 0.88f, h * 0.76f)
                close()
            }
            drawPath(crown, BrightGold)
            drawPath(crown, InkBrown, style = Stroke(width = stroke, join = StrokeJoin.Round))
            drawCircle(ErrorRed, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.60f))
        }
    }

    @Composable
    fun Cards(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.09f).coerceIn(1.3f, 2.8f)

            // Back slip
            drawRoundRect(
                color = PaperBeige,
                topLeft = Offset(w * 0.14f, h * 0.18f),
                size = Size(w * 0.48f, h * 0.66f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.14f, h * 0.18f),
                size = Size(w * 0.48f, h * 0.66f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                style = Stroke(width = stroke)
            )

            // Front slip
            drawRoundRect(
                color = BrightGold,
                topLeft = Offset(w * 0.38f, h * 0.12f),
                size = Size(w * 0.48f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.38f, h * 0.12f),
                size = Size(w * 0.48f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                style = Stroke(width = stroke)
            )
        }
    }

    @Composable
    fun Globe(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp,
        fillColor: Color = Color(0xFF4FC3F7)
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.09f).coerceIn(1.3f, 2.8f)
            val r = w * 0.40f
            val c = Offset(w / 2f, h / 2f)

            drawCircle(fillColor, radius = r, center = c)
            drawOval(
                color = InkBrown,
                topLeft = Offset(c.x - r * 0.45f, c.y - r),
                size = Size(r * 0.90f, r * 2f),
                style = Stroke(width = stroke * 0.75f)
            )
            drawLine(InkBrown, Offset(c.x - r, c.y), Offset(c.x + r, c.y), strokeWidth = stroke * 0.75f)
            drawCircle(InkBrown, radius = r, center = c, style = Stroke(width = stroke))
        }
    }

    @Composable
    fun Mic(
        isOn: Boolean,
        modifier: Modifier = Modifier,
        size: Dp = 16.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.10f).coerceIn(1.3f, 2.6f)
            val color = if (isOn) Color.White else InkBrown

            drawRoundRect(
                color = if (isOn) BrightGold else PaperBeige,
                topLeft = Offset(w * 0.34f, h * 0.12f),
                size = Size(w * 0.32f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.34f, h * 0.12f),
                size = Size(w * 0.32f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                style = Stroke(width = stroke)
            )
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.22f, h * 0.36f),
                size = Size(w * 0.56f, h * 0.36f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawLine(color, Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.88f), strokeWidth = stroke, cap = StrokeCap.Round)
            if (!isOn) {
                drawLine(ErrorRed, Offset(w * 0.16f, h * 0.84f), Offset(w * 0.84f, h * 0.16f), strokeWidth = stroke * 1.15f, cap = StrokeCap.Round)
            }
        }
    }

    @Composable
    fun Speaker(
        isOn: Boolean,
        modifier: Modifier = Modifier,
        size: Dp = 16.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.10f).coerceIn(1.3f, 2.6f)

            val body = Path().apply {
                moveTo(w * 0.14f, h * 0.38f)
                lineTo(w * 0.34f, h * 0.38f)
                lineTo(w * 0.56f, h * 0.20f)
                lineTo(w * 0.56f, h * 0.80f)
                lineTo(w * 0.34f, h * 0.62f)
                lineTo(w * 0.14f, h * 0.62f)
                close()
            }
            drawPath(body, BrightGold)
            drawPath(body, InkBrown, style = Stroke(width = stroke, join = StrokeJoin.Round))

            if (isOn) {
                drawArc(
                    color = InkBrown,
                    startAngle = -50f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(w * 0.52f, h * 0.32f),
                    size = Size(w * 0.28f, h * 0.36f),
                    style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round)
                )
            } else {
                drawLine(ErrorRed, Offset(w * 0.64f, h * 0.34f), Offset(w * 0.88f, h * 0.66f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(ErrorRed, Offset(w * 0.88f, h * 0.34f), Offset(w * 0.64f, h * 0.66f), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
    }

    @Composable
    fun ReactionFace(
        modifier: Modifier = Modifier,
        size: Dp = 16.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.10f).coerceIn(1.2f, 2.5f)
            val c = Offset(w / 2f, h / 2f)
            drawCircle(BrightGold, radius = w * 0.42f, center = c)
            drawCircle(InkBrown, radius = w * 0.42f, center = c, style = Stroke(width = stroke))
            drawCircle(InkBrown, radius = w * 0.055f, center = Offset(w * 0.37f, h * 0.42f))
            drawCircle(InkBrown, radius = w * 0.055f, center = Offset(w * 0.63f, h * 0.42f))
            drawArc(
                color = InkBrown,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.30f, h * 0.42f),
                size = Size(w * 0.40f, h * 0.28f),
                style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round)
            )
        }
    }

    @Composable
    fun SettingsGear(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp,
        tint: Color = BrightGold
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.09f).coerceIn(1.3f, 2.8f)
            val c = Offset(w / 2f, h / 2f)
            // 6 gear teeth
            for (i in 0 until 6) {
                val angle = i * 60.0 * Math.PI / 180.0
                val tx = c.x + (w * 0.34f) * kotlin.math.cos(angle).toFloat()
                val ty = c.y + (h * 0.34f) * kotlin.math.sin(angle).toFloat()
                drawCircle(tint, radius = w * 0.11f, center = Offset(tx, ty))
                drawCircle(InkBrown, radius = w * 0.11f, center = Offset(tx, ty), style = Stroke(width = stroke * 0.8f))
            }
            drawCircle(tint, radius = w * 0.28f, center = c)
            drawCircle(InkBrown, radius = w * 0.28f, center = c, style = Stroke(width = stroke))
            drawCircle(DeepBrown, radius = w * 0.11f, center = c)
        }
    }

    @Composable
    fun BotBadge(
        modifier: Modifier = Modifier,
        size: Dp = 14.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.11f).coerceIn(1.1f, 2.2f)
            drawLine(InkBrown, Offset(w * 0.5f, h * 0.08f), Offset(w * 0.5f, h * 0.26f), strokeWidth = stroke)
            drawCircle(BrightGold, radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.10f))
            drawRoundRect(
                color = Color(0xFFB3E5FC),
                topLeft = Offset(w * 0.16f, h * 0.26f),
                size = Size(w * 0.68f, h * 0.58f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.16f, h * 0.26f),
                size = Size(w * 0.68f, h * 0.58f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                style = Stroke(width = stroke)
            )
            drawCircle(InkBrown, radius = w * 0.07f, center = Offset(w * 0.36f, h * 0.50f))
            drawCircle(InkBrown, radius = w * 0.07f, center = Offset(w * 0.64f, h * 0.50f))
            drawLine(InkBrown, Offset(w * 0.34f, h * 0.68f), Offset(w * 0.66f, h * 0.68f), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}
