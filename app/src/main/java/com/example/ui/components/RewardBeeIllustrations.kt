package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldCoinDark
import com.example.ui.theme.GoldCoinLight
import com.example.ui.theme.GoldCoinMid

/**
 * 3-step winners' podium icon (2nd left, 1st tall center, 3rd right) for Leaderboard navigation.
 */
@Composable
fun PodiumStageIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barWidth = w * 0.25f
        val gap = w * 0.08f
        val startX = (w - (barWidth * 3 + gap * 2)) / 2f
        val radius = CornerRadius(barWidth * 0.25f, barWidth * 0.25f)

        // Left step (2nd place)
        drawRoundRect(
            color = tint,
            topLeft = Offset(startX, h * 0.44f),
            size = Size(barWidth, h * 0.56f),
            cornerRadius = radius
        )
        // Center step (1st place - tallest)
        drawRoundRect(
            color = tint,
            topLeft = Offset(startX + barWidth + gap, h * 0.14f),
            size = Size(barWidth, h * 0.86f),
            cornerRadius = radius
        )
        // Right step (3rd place)
        drawRoundRect(
            color = tint,
            topLeft = Offset(startX + (barWidth + gap) * 2f, h * 0.58f),
            size = Size(barWidth, h * 0.42f),
            cornerRadius = radius
        )
    }
}

/**
 * Cascading gold coins artwork for the green RewardBee hero banner.
 */
@Composable
fun GoldCoinsBannerArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle golden glow behind coins
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55FFF59D), Color.Transparent),
                center = Offset(w * 0.55f, h * 0.55f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.55f, h * 0.55f)
        )

        data class CoinSpec(
            val cx: Float,
            val cy: Float,
            val rx: Float,
            val ry: Float,
            val angle: Float,
            val thickness: Float
        )

        val coins = listOf(
            CoinSpec(0.18f, 0.78f, 0.11f, 0.09f, -15f, 4f),
            CoinSpec(0.36f, 0.30f, 0.09f, 0.075f, 18f, 3.5f),
            CoinSpec(0.68f, 0.22f, 0.11f, 0.085f, -20f, 4f),
            CoinSpec(0.86f, 0.48f, 0.10f, 0.085f, 12f, 4f),
            CoinSpec(0.32f, 0.62f, 0.14f, 0.125f, -10f, 5.5f),
            CoinSpec(0.60f, 0.68f, 0.15f, 0.12f, 14f, 6f),
            CoinSpec(0.49f, 0.48f, 0.175f, 0.155f, -8f, 6.5f),
            CoinSpec(0.82f, 0.80f, 0.125f, 0.105f, -18f, 5f)
        )

        coins.forEach { coin ->
            val center = Offset(w * coin.cx, h * coin.cy)
            val rx = w * coin.rx
            val ry = h * coin.ry
            rotate(degrees = coin.angle, pivot = center) {
                // Coin extruded edge
                drawOval(
                    color = GoldCoinDark,
                    topLeft = Offset(center.x - rx, center.y - ry + coin.thickness),
                    size = Size(rx * 2f, ry * 2f)
                )
                // Main coin face
                drawOval(
                    brush = Brush.linearGradient(
                        colors = listOf(GoldCoinLight, GoldCoinMid, GoldCoinDark),
                        start = Offset(center.x - rx, center.y - ry),
                        end = Offset(center.x + rx, center.y + ry)
                    ),
                    topLeft = Offset(center.x - rx, center.y - ry),
                    size = Size(rx * 2f, ry * 2f)
                )
                // Inner bevel ring
                drawOval(
                    color = Color(0xFFFFF7B2),
                    topLeft = Offset(center.x - rx * 0.72f, center.y - ry * 0.72f),
                    size = Size(rx * 1.44f, ry * 1.44f),
                    style = Stroke(width = 2.2f)
                )
                // Specular gloss dot
                drawCircle(
                    color = Color(0xAAFFFFFF),
                    radius = rx * 0.16f,
                    center = Offset(center.x - rx * 0.34f, center.y - ry * 0.30f)
                )
            }
        }

        // Sparkle stars
        val stars = listOf(
            Offset(w * 0.16f, h * 0.24f) to 5.5f,
            Offset(w * 0.85f, h * 0.18f) to 6.5f,
            Offset(w * 0.12f, h * 0.50f) to 4.5f
        )
        stars.forEach { (pt, r) ->
            drawLine(Color.White, Offset(pt.x - r, pt.y), Offset(pt.x + r, pt.y), strokeWidth = 2f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(pt.x, pt.y - r), Offset(pt.x, pt.y + r), strokeWidth = 2f, cap = StrokeCap.Round)
        }
    }
}

/**
 * Playful launching rocket with ringed planet & stars for the coral "Invite your friends" card.
 */
@Composable
fun RocketInviteArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Mini ringed planet (top-left)
        val planetCenter = Offset(w * 0.20f, h * 0.30f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF93C5FD), Color(0xFF3B82F6)),
                center = planetCenter,
                radius = w * 0.08f
            ),
            radius = w * 0.075f,
            center = planetCenter
        )
        rotate(-18f, pivot = planetCenter) {
            drawOval(
                color = Color(0xFFFFE082),
                topLeft = Offset(planetCenter.x - w * 0.13f, planetCenter.y - h * 0.03f),
                size = Size(w * 0.26f, h * 0.06f),
                style = Stroke(width = 3f)
            )
        }

        // Small mint moon
        drawCircle(
            color = Color(0xFF86EFAC),
            radius = w * 0.042f,
            center = Offset(w * 0.12f, h * 0.62f)
        )

        // Gold stars
        drawCircle(color = Color(0xFFFFEB3B), radius = 5f, center = Offset(w * 0.84f, h * 0.16f))
        drawCircle(color = Color(0xFFFFF59D), radius = 3.5f, center = Offset(w * 0.90f, h * 0.66f))

        // Rocket angled slightly right
        val rocketCenter = Offset(w * 0.58f, h * 0.50f)
        rotate(degrees = 18f, pivot = rocketCenter) {
            val bodyW = w * 0.26f
            val bodyH = h * 0.56f
            val left = rocketCenter.x - bodyW / 2f
            val top = rocketCenter.y - bodyH / 2f

            // Exhaust flame
            val flamePath = Path().apply {
                moveTo(rocketCenter.x - bodyW * 0.28f, top + bodyH + 2f)
                quadraticTo(
                    rocketCenter.x,
                    top + bodyH + h * 0.26f,
                    rocketCenter.x + bodyW * 0.28f,
                    top + bodyH + 2f
                )
                close()
            }
            drawPath(
                path = flamePath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFFF5722)),
                    startY = top + bodyH,
                    endY = top + bodyH + h * 0.24f
                )
            )

            // Left & right red fins
            val leftFin = Path().apply {
                moveTo(left + 2f, top + bodyH * 0.58f)
                lineTo(left - bodyW * 0.45f, top + bodyH * 0.95f)
                lineTo(left + bodyW * 0.15f, top + bodyH * 0.92f)
                close()
            }
            val rightFin = Path().apply {
                moveTo(left + bodyW - 2f, top + bodyH * 0.58f)
                lineTo(left + bodyW + bodyW * 0.45f, top + bodyH * 0.95f)
                lineTo(left + bodyW * 0.85f, top + bodyH * 0.92f)
                close()
            }
            drawPath(leftFin, color = Color(0xFFFF3B30))
            drawPath(rightFin, color = Color(0xFFE11D48))

            // Metallic nozzle
            drawRoundRect(
                color = Color(0xFF94A3B8),
                topLeft = Offset(rocketCenter.x - bodyW * 0.26f, top + bodyH - 4f),
                size = Size(bodyW * 0.52f, 10f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Rocket body (oval capsule)
            drawOval(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFFCBD5E1)),
                    startX = left,
                    endX = left + bodyW
                ),
                topLeft = Offset(left, top),
                size = Size(bodyW, bodyH)
            )

            // Red nose cone
            val nosePath = Path().apply {
                moveTo(rocketCenter.x, top - 2f)
                quadraticTo(left + bodyW * 0.14f, top + bodyH * 0.12f, left + bodyW * 0.10f, top + bodyH * 0.25f)
                lineTo(left + bodyW * 0.90f, top + bodyH * 0.25f)
                quadraticTo(left + bodyW * 0.86f, top + bodyH * 0.12f, rocketCenter.x, top - 2f)
                close()
            }
            drawPath(nosePath, color = Color(0xFFFF3B30))

            // Porthole window
            drawCircle(
                color = Color(0xFF475569),
                radius = bodyW * 0.26f,
                center = Offset(rocketCenter.x, top + bodyH * 0.44f)
            )
            drawCircle(
                color = Color(0xFF0F172A),
                radius = bodyW * 0.18f,
                center = Offset(rocketCenter.x, top + bodyH * 0.44f)
            )
            drawCircle(
                color = Color(0x88FFFFFF),
                radius = bodyW * 0.055f,
                center = Offset(rocketCenter.x - bodyW * 0.06f, top + bodyH * 0.40f)
            )
        }
    }
}

/**
 * Floating neon smartphone & social bubbles for the dark purple "Follow Us!" card.
 */
@Composable
fun SocialChallengesArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Ambient violet glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66C084FC), Color.Transparent),
                center = Offset(w * 0.52f, h * 0.56f),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.52f, h * 0.56f)
        )

        // Tilted smartphone card
        val phoneCenter = Offset(w * 0.52f, h * 0.58f)
        rotate(degrees = 26f, pivot = phoneCenter) {
            val pw = w * 0.36f
            val ph = h * 0.56f
            // Phone shadow depth
            drawRoundRect(
                color = Color(0xFF4C1D95),
                topLeft = Offset(phoneCenter.x - pw / 2f + 5f, phoneCenter.y - ph / 2f + 6f),
                size = Size(pw, ph),
                cornerRadius = CornerRadius(14f, 14f)
            )
            // Phone screen
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFF0ABFC), Color(0xFFA855F7), Color(0xFF6366F1)),
                    start = Offset(phoneCenter.x - pw / 2f, phoneCenter.y - ph / 2f),
                    end = Offset(phoneCenter.x + pw / 2f, phoneCenter.y + ph / 2f)
                ),
                topLeft = Offset(phoneCenter.x - pw / 2f, phoneCenter.y - ph / 2f),
                size = Size(pw, ph),
                cornerRadius = CornerRadius(14f, 14f)
            )
            // Avatar circle inside screen
            drawCircle(
                color = Color(0x66FFFFFF),
                radius = pw * 0.24f,
                center = Offset(phoneCenter.x, phoneCenter.y - ph * 0.08f)
            )
            drawRoundRect(
                color = Color(0x55FFFFFF),
                topLeft = Offset(phoneCenter.x - pw * 0.28f, phoneCenter.y + ph * 0.14f),
                size = Size(pw * 0.56f, 6f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }

        // Floating social cubes
        val badges = listOf(
            Triple(Offset(w * 0.20f, h * 0.42f), Color(0xFFC084FC), 16f),
            Triple(Offset(w * 0.48f, h * 0.20f), Color(0xFFF472B6), 19f),
            Triple(Offset(w * 0.80f, h * 0.28f), Color(0xFF818CF8), 18f),
            Triple(Offset(w * 0.78f, h * 0.78f), Color(0xFF60A5FA), 16f)
        )
        badges.forEach { (pt, color, sz) ->
            drawRoundRect(
                color = color,
                topLeft = Offset(pt.x - sz, pt.y - sz),
                size = Size(sz * 2f, sz * 2f),
                cornerRadius = CornerRadius(9f, 9f)
            )
            drawCircle(
                color = Color.White,
                radius = sz * 0.34f,
                center = pt
            )
        }

        // Decorative glowing spheres
        drawCircle(color = Color(0xFFE879F9), radius = 7f, center = Offset(w * 0.88f, h * 0.56f))
        drawCircle(color = Color(0xFFA78BFA), radius = 5f, center = Offset(w * 0.16f, h * 0.76f))
    }
}
