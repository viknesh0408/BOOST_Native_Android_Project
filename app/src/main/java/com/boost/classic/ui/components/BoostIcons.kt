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

    /** Custom 2D cartoon house icon for Host a Match. */
    @Composable
    fun House(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.10f).coerceIn(1.2f, 2.5f)
            val bodyLeft = w * 0.20f
            val bodyTop = h * 0.46f
            val bodyW = w * 0.60f
            val bodyH = h * 0.42f
            drawRoundRect(
                color = Color(0xFFFFF3C4),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                style = Stroke(width = stroke)
            )
            val roof = Path().apply {
                moveTo(w * 0.10f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.14f)
                lineTo(w * 0.90f, h * 0.50f)
                close()
            }
            drawPath(roof, color = Color(0xFFD96B43))
            drawPath(roof, color = InkBrown, style = Stroke(width = stroke))
            drawRoundRect(
                color = WarmBrown,
                topLeft = Offset(w * 0.41f, h * 0.60f),
                size = Size(w * 0.18f, h * 0.28f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.41f, h * 0.60f),
                size = Size(w * 0.18f, h * 0.28f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                style = Stroke(width = stroke * 0.85f)
            )
        }
    }

    /** Custom 2D cartoon key icon for Join Room. */
    @Composable
    fun Key(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.10f).coerceIn(1.2f, 2.5f)
            val ringCenter = Offset(w * 0.30f, h * 0.50f)
            val ringRadius = w * 0.18f
            drawCircle(GoldenYellow, radius = ringRadius, center = ringCenter)
            drawCircle(InkBrown, radius = ringRadius, center = ringCenter, style = Stroke(width = stroke))
            drawCircle(Color(0xFFFFF8E6), radius = ringRadius * 0.42f, center = ringCenter)
            drawCircle(InkBrown, radius = ringRadius * 0.42f, center = ringCenter, style = Stroke(width = stroke * 0.8f))
            drawLine(GoldenYellow, Offset(w * 0.47f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = stroke * 1.4f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.47f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.70f, h * 0.50f), Offset(w * 0.70f, h * 0.68f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.83f, h * 0.50f), Offset(w * 0.83f, h * 0.66f), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }

    /** Custom 2D cartoon clipboard icon for Copy Code. */
    @Composable
    fun Clipboard(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.2f, 2.4f)
            drawRoundRect(
                color = Color(0xFFFFF8E6),
                topLeft = Offset(w * 0.22f, h * 0.20f),
                size = Size(w * 0.56f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.22f, h * 0.20f),
                size = Size(w * 0.56f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = Stroke(width = stroke)
            )
            drawRoundRect(
                color = GoldenYellow,
                topLeft = Offset(w * 0.36f, h * 0.11f),
                size = Size(w * 0.28f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.36f, h * 0.11f),
                size = Size(w * 0.28f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                style = Stroke(width = stroke * 0.85f)
            )
            drawLine(InkBrown, Offset(w * 0.34f, h * 0.44f), Offset(w * 0.66f, h * 0.44f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.34f, h * 0.58f), Offset(w * 0.66f, h * 0.58f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.34f, h * 0.72f), Offset(w * 0.55f, h * 0.72f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
        }
    }

    /** Custom 2D cartoon share / invite arrow icon. */
    @Composable
    fun Share(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.10f).coerceIn(1.2f, 2.4f)
            val p1 = Offset(w * 0.26f, h * 0.50f)
            val p2 = Offset(w * 0.72f, h * 0.24f)
            val p3 = Offset(w * 0.72f, h * 0.76f)
            drawLine(InkBrown, p1, p2, strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(InkBrown, p1, p3, strokeWidth = stroke, cap = StrokeCap.Round)
            listOf(p1, p2, p3).forEach { center ->
                drawCircle(GoldenYellow, radius = w * 0.12f, center = center)
                drawCircle(InkBrown, radius = w * 0.12f, center = center, style = Stroke(width = stroke * 0.9f))
            }
        }
    }

    /** Custom 2D cartoon open hand slap icon for Stack Hand. */
    @Composable
    fun HandSlap(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.065f).coerceIn(1.3f, 2.8f)

            // Unified smooth 2D cartoon open hand silhouette
            val handPath = Path().apply {
                // Wrist base left
                moveTo(w * 0.34f, h * 0.88f)
                quadraticTo(w * 0.30f, h * 0.74f, w * 0.24f, h * 0.64f)
                // Thumb
                lineTo(w * 0.14f, h * 0.50f)
                quadraticTo(w * 0.11f, h * 0.43f, w * 0.17f, h * 0.40f)
                quadraticTo(w * 0.22f, h * 0.38f, w * 0.27f, h * 0.45f)
                lineTo(w * 0.32f, h * 0.52f)
                // Index finger
                lineTo(w * 0.31f, h * 0.23f)
                quadraticTo(w * 0.31f, h * 0.16f, w * 0.37f, h * 0.16f)
                quadraticTo(w * 0.42f, h * 0.16f, w * 0.42f, h * 0.23f)
                lineTo(w * 0.43f, h * 0.44f)
                // Middle finger (tallest)
                lineTo(w * 0.45f, h * 0.16f)
                quadraticTo(w * 0.45f, h * 0.09f, w * 0.51f, h * 0.09f)
                quadraticTo(w * 0.56f, h * 0.09f, w * 0.56f, h * 0.16f)
                lineTo(w * 0.56f, h * 0.44f)
                // Ring finger
                lineTo(w * 0.59f, h * 0.20f)
                quadraticTo(w * 0.59f, h * 0.13f, w * 0.65f, h * 0.13f)
                quadraticTo(w * 0.70f, h * 0.13f, w * 0.70f, h * 0.21f)
                lineTo(w * 0.68f, h * 0.48f)
                // Pinky finger
                lineTo(w * 0.74f, h * 0.29f)
                quadraticTo(w * 0.75f, h * 0.23f, w * 0.80f, h * 0.24f)
                quadraticTo(w * 0.85f, h * 0.25f, w * 0.84f, h * 0.32f)
                lineTo(w * 0.77f, h * 0.64f)
                // Right palm & wrist base
                quadraticTo(w * 0.74f, h * 0.78f, w * 0.66f, h * 0.88f)
                close()
            }
            drawPath(handPath, color = Color(0xFFFFD470))
            drawPath(handPath, color = InkBrown, style = Stroke(width = stroke, join = StrokeJoin.Round, cap = StrokeCap.Round))

            // Palm crease line for depth
            val crease = Path().apply {
                moveTo(w * 0.36f, h * 0.62f)
                quadraticTo(w * 0.50f, h * 0.56f, w * 0.64f, h * 0.63f)
            }
            drawPath(crease, color = InkBrown.copy(alpha = 0.55f), style = Stroke(width = stroke * 0.75f, cap = StrokeCap.Round))

            // Crisp impact lines around the hand
            drawLine(InkBrown, Offset(w * 0.18f, h * 0.20f), Offset(w * 0.24f, h * 0.26f), strokeWidth = stroke * 0.75f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.88f, h * 0.14f), Offset(w * 0.82f, h * 0.20f), strokeWidth = stroke * 0.75f, cap = StrokeCap.Round)
        }
    }

    /** Custom 2D cartoon megaphone icon for Shout Boost / announcements. */
    @Composable
    fun Megaphone(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.2f, 2.4f)
            val cone = Path().apply {
                moveTo(w * 0.18f, h * 0.42f)
                lineTo(w * 0.72f, h * 0.20f)
                lineTo(w * 0.72f, h * 0.74f)
                lineTo(w * 0.18f, h * 0.56f)
                close()
            }
            drawPath(cone, color = BrightGold)
            drawPath(cone, color = InkBrown, style = Stroke(width = stroke))
            drawLine(InkBrown, Offset(w * 0.28f, h * 0.58f), Offset(w * 0.34f, h * 0.82f), strokeWidth = stroke * 1.2f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.82f, h * 0.34f), Offset(w * 0.90f, h * 0.28f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.82f, h * 0.48f), Offset(w * 0.92f, h * 0.48f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.82f, h * 0.62f), Offset(w * 0.90f, h * 0.68f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
        }
    }

    /** Custom 2D cartoon exit door icon. */
    @Composable
    fun DoorExit(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.2f, 2.4f)
            drawRoundRect(
                color = WarmBrown,
                topLeft = Offset(w * 0.18f, h * 0.14f),
                size = Size(w * 0.46f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.18f, h * 0.14f),
                size = Size(w * 0.46f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                style = Stroke(width = stroke)
            )
            drawCircle(BrightGold, radius = w * 0.045f, center = Offset(w * 0.54f, h * 0.50f))
            // Outward arrow
            drawLine(InkBrown, Offset(w * 0.56f, h * 0.50f), Offset(w * 0.88f, h * 0.50f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.76f, h * 0.38f), Offset(w * 0.88f, h * 0.50f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.76f, h * 0.62f), Offset(w * 0.88f, h * 0.50f), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }

    /** Custom 2D cartoon single person silhouette icon. */
    @Composable
    fun Person(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.2f, 2.4f)
            drawCircle(Color(0xFFFFF3C4), radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.32f))
            drawCircle(InkBrown, radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.32f), style = Stroke(width = stroke))
            val shoulders = Path().apply {
                moveTo(w * 0.18f, h * 0.84f)
                quadraticTo(w * 0.18f, h * 0.56f, w * 0.50f, h * 0.56f)
                quadraticTo(w * 0.82f, h * 0.56f, w * 0.82f, h * 0.84f)
                close()
            }
            drawPath(shoulders, color = GoldenYellow)
            drawPath(shoulders, color = InkBrown, style = Stroke(width = stroke))
        }
    }

    /** Custom 2D cartoon group of players icon. */
    @Composable
    fun GroupUsers(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.085f).coerceIn(1.1f, 2.2f)
            // Back person
            drawCircle(Color(0xFFFFE0A3), radius = w * 0.13f, center = Offset(w * 0.66f, h * 0.34f))
            drawCircle(InkBrown, radius = w * 0.13f, center = Offset(w * 0.66f, h * 0.34f), style = Stroke(width = stroke))
            val backBody = Path().apply {
                moveTo(w * 0.46f, h * 0.80f)
                quadraticTo(w * 0.48f, h * 0.54f, w * 0.66f, h * 0.54f)
                quadraticTo(w * 0.86f, h * 0.54f, w * 0.88f, h * 0.80f)
                close()
            }
            drawPath(backBody, color = WarmBrown)
            drawPath(backBody, color = InkBrown, style = Stroke(width = stroke))
            // Front person
            drawCircle(Color(0xFFFFF3C4), radius = w * 0.15f, center = Offset(w * 0.36f, h * 0.34f))
            drawCircle(InkBrown, radius = w * 0.15f, center = Offset(w * 0.36f, h * 0.34f), style = Stroke(width = stroke))
            val frontBody = Path().apply {
                moveTo(w * 0.12f, h * 0.84f)
                quadraticTo(w * 0.14f, h * 0.56f, w * 0.36f, h * 0.56f)
                quadraticTo(w * 0.60f, h * 0.56f, w * 0.62f, h * 0.84f)
                close()
            }
            drawPath(frontBody, color = GoldenYellow)
            drawPath(frontBody, color = InkBrown, style = Stroke(width = stroke))
        }
    }

    /** Custom 2D cartoon open book icon for How To Play / Rules. */
    @Composable
    fun Book(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.09f).coerceIn(1.2f, 2.3f)
            drawRoundRect(
                color = Color(0xFFFFF8E6),
                topLeft = Offset(w * 0.12f, h * 0.20f),
                size = Size(w * 0.38f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.12f, h * 0.20f),
                size = Size(w * 0.38f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                style = Stroke(width = stroke)
            )
            drawRoundRect(
                color = Color(0xFFFFF3C4),
                topLeft = Offset(w * 0.50f, h * 0.20f),
                size = Size(w * 0.38f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.50f, h * 0.20f),
                size = Size(w * 0.38f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                style = Stroke(width = stroke)
            )
            drawLine(InkBrown, Offset(w * 0.20f, h * 0.38f), Offset(w * 0.42f, h * 0.38f), strokeWidth = stroke * 0.8f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.20f, h * 0.52f), Offset(w * 0.42f, h * 0.52f), strokeWidth = stroke * 0.8f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.58f, h * 0.38f), Offset(w * 0.80f, h * 0.38f), strokeWidth = stroke * 0.8f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.58f, h * 0.52f), Offset(w * 0.80f, h * 0.52f), strokeWidth = stroke * 0.8f, cap = StrokeCap.Round)
        }
    }

    /** Custom 2D cartoon circular info badge icon. */
    @Composable
    fun Info(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.2f, 2.4f)
            val center = Offset(w * 0.50f, h * 0.50f)
            drawCircle(Color(0xFFFFF3C4), radius = w * 0.38f, center = center)
            drawCircle(InkBrown, radius = w * 0.38f, center = center, style = Stroke(width = stroke))
            drawCircle(InkBrown, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.32f))
            drawLine(InkBrown, Offset(w * 0.50f, h * 0.44f), Offset(w * 0.50f, h * 0.70f), strokeWidth = stroke * 1.15f, cap = StrokeCap.Round)
        }
    }

    /** Custom 2D cartoon circular refresh / rejoin icon. */
    @Composable
    fun Refresh(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.11f).coerceIn(1.3f, 2.6f)
            drawArc(
                color = InkBrown,
                startAngle = 35f,
                sweepAngle = 285f,
                useCenter = false,
                topLeft = Offset(w * 0.16f, h * 0.16f),
                size = Size(w * 0.68f, h * 0.68f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawLine(InkBrown, Offset(w * 0.68f, h * 0.16f), Offset(w * 0.84f, h * 0.32f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.64f, h * 0.34f), Offset(w * 0.84f, h * 0.32f), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }

    /** Custom 2D cartoon lightning bolt icon for Shout Boost / Quick action. */
    @Composable
    fun Bolt(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.09f).coerceIn(1.2f, 2.3f)
            val bolt = Path().apply {
                moveTo(w * 0.58f, h * 0.08f)
                lineTo(w * 0.24f, h * 0.54f)
                lineTo(w * 0.50f, h * 0.54f)
                lineTo(w * 0.40f, h * 0.92f)
                lineTo(w * 0.78f, h * 0.44f)
                lineTo(w * 0.52f, h * 0.44f)
                close()
            }
            drawPath(bolt, color = BrightGold)
            drawPath(bolt, color = InkBrown, style = Stroke(width = stroke))
        }
    }

    /** Custom 2D cartoon star icon for saved packs & highlights. */
    @Composable
    fun Star(
        modifier: Modifier = Modifier,
        size: Dp = 16.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.1f, 2.2f)
            val star = Path().apply {
                moveTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.62f, h * 0.38f)
                lineTo(w * 0.92f, h * 0.40f)
                lineTo(w * 0.68f, h * 0.60f)
                lineTo(w * 0.76f, h * 0.90f)
                lineTo(w * 0.50f, h * 0.73f)
                lineTo(w * 0.24f, h * 0.90f)
                lineTo(w * 0.32f, h * 0.60f)
                lineTo(w * 0.08f, h * 0.40f)
                lineTo(w * 0.38f, h * 0.38f)
                close()
            }
            drawPath(star, color = BrightGold)
            drawPath(star, color = InkBrown, style = Stroke(width = stroke))
        }
    }

    /** Custom 2D cartoon medal icon for achievements & ranks. */
    @Composable
    fun Medal(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.2f, 2.4f)
            // Ribbon
            drawLine(Color(0xFFD96B43), Offset(w * 0.30f, h * 0.12f), Offset(w * 0.46f, h * 0.42f), strokeWidth = stroke * 1.4f, cap = StrokeCap.Round)
            drawLine(Color(0xFFD96B43), Offset(w * 0.70f, h * 0.12f), Offset(w * 0.54f, h * 0.42f), strokeWidth = stroke * 1.4f, cap = StrokeCap.Round)
            // Coin
            val center = Offset(w * 0.50f, h * 0.62f)
            drawCircle(BrightGold, radius = w * 0.26f, center = center)
            drawCircle(InkBrown, radius = w * 0.26f, center = center, style = Stroke(width = stroke))
            drawCircle(Color(0xFFFFF8E6), radius = w * 0.10f, center = center)
        }
    }

    /** Custom 2D cartoon pencil icon for custom pack / edit. */
    @Composable
    fun EditPen(
        modifier: Modifier = Modifier,
        size: Dp = 16.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.1f, 2.2f)
            val body = Path().apply {
                moveTo(w * 0.68f, h * 0.14f)
                lineTo(w * 0.86f, h * 0.32f)
                lineTo(w * 0.34f, h * 0.84f)
                lineTo(w * 0.14f, h * 0.86f)
                lineTo(w * 0.16f, h * 0.66f)
                close()
            }
            drawPath(body, color = GoldenYellow)
            drawPath(body, color = InkBrown, style = Stroke(width = stroke))
            drawLine(InkBrown, Offset(w * 0.58f, h * 0.24f), Offset(w * 0.76f, h * 0.42f), strokeWidth = stroke * 0.85f)
        }
    }

    /** Custom 2D cartoon camera icon for avatar picker. */
    @Composable
    fun Camera(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.2f, 2.3f)
            drawRoundRect(
                color = Color(0xFFFFF3C4),
                topLeft = Offset(w * 0.12f, h * 0.28f),
                size = Size(w * 0.76f, h * 0.54f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.12f, h * 0.28f),
                size = Size(w * 0.76f, h * 0.54f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = Stroke(width = stroke)
            )
            drawRoundRect(
                color = GoldenYellow,
                topLeft = Offset(w * 0.34f, h * 0.18f),
                size = Size(w * 0.32f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            drawCircle(WarmBrown, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.55f))
            drawCircle(InkBrown, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.55f), style = Stroke(width = stroke))
        }
    }

    /** Custom 2D cartoon vibrating phone icon for haptics setting. */
    @Composable
    fun VibratePhone(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.095f).coerceIn(1.2f, 2.3f)
            drawRoundRect(
                color = Color(0xFFFFF8E6),
                topLeft = Offset(w * 0.32f, h * 0.14f),
                size = Size(w * 0.36f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            drawRoundRect(
                color = InkBrown,
                topLeft = Offset(w * 0.32f, h * 0.14f),
                size = Size(w * 0.36f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                style = Stroke(width = stroke)
            )
            drawLine(InkBrown, Offset(w * 0.18f, h * 0.34f), Offset(w * 0.14f, h * 0.50f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.18f, h * 0.66f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.82f, h * 0.34f), Offset(w * 0.86f, h * 0.50f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
            drawLine(InkBrown, Offset(w * 0.86f, h * 0.50f), Offset(w * 0.82f, h * 0.66f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
        }
    }

    /** Custom 2D cartoon Slip Pack icon matching each theme (actors, actress, cricket, cartoons, fruits, custom). */
    @Composable
    fun PackIcon(
        packId: String,
        modifier: Modifier = Modifier,
        size: Dp = 16.dp
    ) {
        when (packId.lowercase()) {
            "actors" -> {
                // Clapperboard
                Canvas(modifier = modifier.size(size)) {
                    val w = this.size.width
                    val h = this.size.height
                    val stroke = (w * 0.095f).coerceIn(1.1f, 2.2f)
                    drawRoundRect(
                        color = Color(0xFF3E2723),
                        topLeft = Offset(w * 0.12f, h * 0.32f),
                        size = Size(w * 0.76f, h * 0.52f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                    )
                    drawRoundRect(
                        color = GoldenYellow,
                        topLeft = Offset(w * 0.12f, h * 0.18f),
                        size = Size(w * 0.76f, h * 0.18f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                    drawRoundRect(
                        color = InkBrown,
                        topLeft = Offset(w * 0.12f, h * 0.18f),
                        size = Size(w * 0.76f, h * 0.66f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                        style = Stroke(width = stroke)
                    )
                    drawLine(InkBrown, Offset(w * 0.12f, h * 0.36f), Offset(w * 0.88f, h * 0.36f), strokeWidth = stroke)
                }
            }
            "actress" -> Star(modifier = modifier, size = size)
            "cricket" -> {
                // Cricket bat & ball
                Canvas(modifier = modifier.size(size)) {
                    val w = this.size.width
                    val h = this.size.height
                    val stroke = (w * 0.095f).coerceIn(1.1f, 2.2f)
                    drawLine(WarmBrown, Offset(w * 0.24f, h * 0.78f), Offset(w * 0.66f, h * 0.34f), strokeWidth = w * 0.18f, cap = StrokeCap.Round)
                    drawLine(InkBrown, Offset(w * 0.24f, h * 0.78f), Offset(w * 0.78f, h * 0.22f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawCircle(Color(0xFFC62828), radius = w * 0.13f, center = Offset(w * 0.74f, h * 0.72f))
                    drawCircle(InkBrown, radius = w * 0.13f, center = Offset(w * 0.74f, h * 0.72f), style = Stroke(width = stroke * 0.85f))
                }
            }
            "cartoons" -> ReactionFace(modifier = modifier, size = size)
            "fruits" -> {
                // Apple
                Canvas(modifier = modifier.size(size)) {
                    val w = this.size.width
                    val h = this.size.height
                    val stroke = (w * 0.095f).coerceIn(1.1f, 2.2f)
                    drawCircle(Color(0xFFD9534F), radius = w * 0.30f, center = Offset(w * 0.50f, h * 0.58f))
                    drawCircle(InkBrown, radius = w * 0.30f, center = Offset(w * 0.50f, h * 0.58f), style = Stroke(width = stroke))
                    drawLine(InkBrown, Offset(w * 0.50f, h * 0.28f), Offset(w * 0.56f, h * 0.14f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawCircle(Color(0xFF4CAF50), radius = w * 0.10f, center = Offset(w * 0.65f, h * 0.24f))
                }
            }
            "custom" -> EditPen(modifier = modifier, size = size)
            else -> Cards(modifier = modifier, size = size)
        }
    }

    /** Custom 2D cartoon reaction icons replacing Android system emojis in VoiceChatBar & player bubbles. */
    @Composable
    fun ReactionIcon(
        code: String,
        modifier: Modifier = Modifier,
        size: Dp = 18.dp
    ) {
        when (code) {
            "🔥" -> {
                Canvas(modifier = modifier.size(size)) {
                    val w = this.size.width
                    val h = this.size.height
                    val stroke = (w * 0.09f).coerceIn(1.1f, 2.2f)
                    val outer = Path().apply {
                        moveTo(w * 0.50f, h * 0.10f)
                        quadraticTo(w * 0.86f, h * 0.42f, w * 0.78f, h * 0.72f)
                        quadraticTo(w * 0.68f, h * 0.90f, w * 0.50f, h * 0.90f)
                        quadraticTo(w * 0.32f, h * 0.90f, w * 0.22f, h * 0.72f)
                        quadraticTo(w * 0.14f, h * 0.42f, w * 0.50f, h * 0.10f)
                        close()
                    }
                    drawPath(outer, color = Color(0xFFFF6D00))
                    drawPath(outer, color = InkBrown, style = Stroke(width = stroke))
                    val inner = Path().apply {
                        moveTo(w * 0.50f, h * 0.40f)
                        quadraticTo(w * 0.68f, h * 0.60f, w * 0.62f, h * 0.78f)
                        quadraticTo(w * 0.56f, h * 0.86f, w * 0.50f, h * 0.86f)
                        quadraticTo(w * 0.44f, h * 0.86f, w * 0.38f, h * 0.78f)
                        quadraticTo(w * 0.32f, h * 0.60f, w * 0.50f, h * 0.40f)
                        close()
                    }
                    drawPath(inner, color = BrightGold)
                }
            }
            "⚡" -> Bolt(modifier = modifier, size = size)
            "👀" -> {
                Canvas(modifier = modifier.size(size)) {
                    val w = this.size.width
                    val h = this.size.height
                    val stroke = (w * 0.09f).coerceIn(1.1f, 2.2f)
                    listOf(0.32f, 0.68f).forEach { cx ->
                        drawOval(Color(0xFFFFF8E6), topLeft = Offset(w * (cx - 0.16f), h * 0.22f), size = Size(w * 0.32f, h * 0.56f))
                        drawOval(InkBrown, topLeft = Offset(w * (cx - 0.16f), h * 0.22f), size = Size(w * 0.32f, h * 0.56f), style = Stroke(width = stroke))
                        drawCircle(InkBrown, radius = w * 0.08f, center = Offset(w * (cx + 0.04f), h * 0.52f))
                    }
                }
            }
            "☕" -> CupToken(modifier = modifier, size = size)
            "😂" -> {
                Canvas(modifier = modifier.size(size)) {
                    val w = this.size.width
                    val h = this.size.height
                    val stroke = (w * 0.09f).coerceIn(1.1f, 2.2f)
                    val c = Offset(w * 0.5f, h * 0.5f)
                    drawCircle(BrightGold, radius = w * 0.40f, center = c)
                    drawCircle(InkBrown, radius = w * 0.40f, center = c, style = Stroke(width = stroke))
                    drawLine(InkBrown, Offset(w * 0.28f, h * 0.42f), Offset(w * 0.42f, h * 0.36f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(InkBrown, Offset(w * 0.72f, h * 0.42f), Offset(w * 0.58f, h * 0.36f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawArc(InkBrown, startAngle = 15f, sweepAngle = 150f, useCenter = false, topLeft = Offset(w * 0.28f, h * 0.48f), size = Size(w * 0.44f, h * 0.28f), style = Stroke(width = stroke, cap = StrokeCap.Round))
                    drawCircle(Color(0xFF4FC3F7), radius = w * 0.07f, center = Offset(w * 0.22f, h * 0.56f))
                    drawCircle(Color(0xFF4FC3F7), radius = w * 0.07f, center = Offset(w * 0.78f, h * 0.56f))
                }
            }
            "👏" -> HandSlap(modifier = modifier, size = size)
            "😭" -> {
                Canvas(modifier = modifier.size(size)) {
                    val w = this.size.width
                    val h = this.size.height
                    val stroke = (w * 0.09f).coerceIn(1.1f, 2.2f)
                    val c = Offset(w * 0.5f, h * 0.5f)
                    drawCircle(BrightGold, radius = w * 0.40f, center = c)
                    drawCircle(InkBrown, radius = w * 0.40f, center = c, style = Stroke(width = stroke))
                    drawLine(Color(0xFF4FC3F7), Offset(w * 0.34f, h * 0.46f), Offset(w * 0.34f, h * 0.80f), strokeWidth = stroke * 1.4f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF4FC3F7), Offset(w * 0.66f, h * 0.46f), Offset(w * 0.66f, h * 0.80f), strokeWidth = stroke * 1.4f, cap = StrokeCap.Round)
                    drawLine(InkBrown, Offset(w * 0.28f, h * 0.42f), Offset(w * 0.42f, h * 0.42f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(InkBrown, Offset(w * 0.58f, h * 0.42f), Offset(w * 0.72f, h * 0.42f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawArc(InkBrown, startAngle = 200f, sweepAngle = 140f, useCenter = false, topLeft = Offset(w * 0.34f, h * 0.62f), size = Size(w * 0.32f, h * 0.22f), style = Stroke(width = stroke, cap = StrokeCap.Round))
                }
            }
            else -> ReactionFace(modifier = modifier, size = size)
        }
    }
}
