package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders original, glossy 3D-styled toy & gadget illustrations and tool icons
 * entirely with Compose Canvas for crisp scaling and zero copyright risk.
 */
object ToyArtRenderer {

    fun DrawScope.drawToy(
        toyId: ToyId,
        center: Offset,
        radius: Float,
        inflationFactor: Float = 1f,
    ) {
        // Soft contact shadow below object
        drawOval(
            color = Color.Black.copy(alpha = 0.24f),
            topLeft = Offset(center.x - radius * 0.88f, center.y + radius * 0.72f),
            size = Size(radius * 1.76f, radius * 0.34f),
        )
        when (toyId) {
            ToyId.FOOTBALL -> drawFootball(center, radius, inflationFactor)
            ToyId.TOY_CAR -> drawToyCar(center, radius)
            ToyId.BUNNY_DOLL -> drawBunnyDoll(center, radius)
            ToyId.SMARTPHONE -> drawSmartphone(center, radius)
            ToyId.RUBBER_DUCK -> drawRubberDuck(center, radius)
            ToyId.RETRO_ROBOT -> drawRetroRobot(center, radius)
            ToyId.ROCKET_SHIP -> drawRocketShip(center, radius)
            ToyId.GAMEPAD -> drawGamepad(center, radius)
        }
    }

    private fun DrawScope.drawFootball(center: Offset, r: Float, inflation: Float) {
        val rx = r * (1.06f - 0.06f * inflation)
        val ry = r * (0.78f + 0.22f * inflation)
        val ballRect = Offset(center.x - rx, center.y - ry)
        val ballSize = Size(rx * 2f, ry * 2f)

        // Base glossy golden-yellow leather sphere
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF176), Color(0xFFFFCA28), Color(0xFFCB8A00)),
                center = Offset(center.x - rx * 0.28f, center.y - ry * 0.32f),
                radius = r * 1.35f,
            ),
            topLeft = ballRect,
            size = ballSize,
        )

        // Blue hexagon/pentagon panels (vibrant yellow-and-blue sporty palette)
        val panelBlue = Brush.linearGradient(
            listOf(Color(0xFF39A0ED), Color(0xFF1565C0)),
            start = Offset(center.x - rx, center.y - ry),
            end = Offset(center.x + rx, center.y + ry),
        )
        fun panelPoly(cx: Float, cy: Float, pr: Float, sides: Int, rot: Float): Path {
            return Path().apply {
                for (i in 0 until sides) {
                    val a = rot + (2f * PI.toFloat() * i) / sides
                    val px = cx + cos(a) * pr * (rx / r)
                    val py = cy + sin(a) * pr * (ry / r)
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
        }
        val stitchColor = Color(0xFF5D4037).copy(alpha = 0.32f)
        // Center yellow panel outline
        drawPath(
            path = panelPoly(center.x, center.y - ry * 0.02f, r * 0.34f, 6, PI.toFloat() / 6f),
            color = stitchColor,
            style = Stroke(width = r * 0.025f, join = StrokeJoin.Round),
        )
        // Surrounding blue patches
        val angles = listOf(-90f, -18f, 54f, 126f, 198f)
        angles.forEach { deg ->
            val rad = Math.toRadians(deg.toDouble())
            val pcx = center.x + cos(rad).toFloat() * rx * 0.68f
            val pcy = center.y + sin(rad).toFloat() * ry * 0.64f
            val p = panelPoly(pcx, pcy, r * 0.25f, 5, rad.toFloat())
            drawPath(p, brush = panelBlue)
            drawPath(p, color = stitchColor, style = Stroke(width = r * 0.022f, join = StrokeJoin.Round))
        }
        // Subtle seam spokes connecting center hexagon to patches
        for (i in 0 until 6) {
            val a = PI.toFloat() / 6f + (2f * PI.toFloat() * i) / 6f
            val p1 = Offset(center.x + cos(a) * rx * 0.33f, center.y + sin(a) * ry * 0.33f)
            val p2 = Offset(center.x + cos(a) * rx * 0.88f, center.y + sin(a) * ry * 0.84f)
            drawLine(stitchColor, p1, p2, strokeWidth = r * 0.022f)
        }
        // Glossy specular highlight
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.48f), Color.Transparent),
                center = Offset(center.x - rx * 0.34f, center.y - ry * 0.4f),
                radius = r * 0.45f,
            ),
            topLeft = Offset(center.x - rx * 0.65f, center.y - ry * 0.68f),
            size = Size(rx * 0.62f, ry * 0.48f),
        )
        // Outer crisp shading rim
        drawOval(
            color = Color(0xFF4E342E).copy(alpha = 0.28f),
            topLeft = ballRect,
            size = ballSize,
            style = Stroke(width = r * 0.025f),
        )
    }

    private fun DrawScope.drawToyCar(center: Offset, r: Float) {
        val bodyW = r * 1.92f
        val bodyH = r * 0.72f
        val bodyLeft = center.x - bodyW / 2f
        val bodyTop = center.y - r * 0.02f

        // Rear spoiler
        drawRoundRect(
            color = Color(0xFFB71C1C),
            topLeft = Offset(bodyLeft + bodyW * 0.03f, center.y - r * 0.48f),
            size = Size(r * 0.16f, r * 0.48f),
            cornerRadius = CornerRadius(r * 0.05f),
        )
        drawRoundRect(
            color = Color(0xFFFFCA28),
            topLeft = Offset(bodyLeft - r * 0.03f, center.y - r * 0.56f),
            size = Size(r * 0.34f, r * 0.12f),
            cornerRadius = CornerRadius(r * 0.06f),
        )
        // Cabin roof
        val cabin = Path().apply {
            moveTo(center.x - r * 0.66f, bodyTop + r * 0.05f)
            quadraticTo(center.x - r * 0.45f, center.y - r * 0.66f, center.x - r * 0.05f, center.y - r * 0.64f)
            lineTo(center.x + r * 0.38f, center.y - r * 0.54f)
            quadraticTo(center.x + r * 0.58f, center.y - r * 0.28f, center.x + r * 0.68f, bodyTop + r * 0.05f)
            close()
        }
        drawPath(
            cabin,
            brush = Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFE53935))),
        )
        // Windshield & side window
        val window = Path().apply {
            moveTo(center.x - r * 0.50f, bodyTop - r * 0.02f)
            quadraticTo(center.x - r * 0.34f, center.y - r * 0.50f, center.x - r * 0.02f, center.y - r * 0.48f)
            lineTo(center.x + r * 0.31f, center.y - r * 0.42f)
            lineTo(center.x + r * 0.52f, bodyTop - r * 0.02f)
            close()
        }
        drawPath(
            window,
            brush = Brush.linearGradient(listOf(Color(0xFFB3E5FC), Color(0xFF0288D1))),
        )
        drawLine(Color(0xFFE53935), Offset(center.x + r * 0.03f, center.y - r * 0.49f), Offset(center.x + r * 0.03f, bodyTop), strokeWidth = r * 0.06f)
        // Glossy window glint
        drawLine(Color.White.copy(alpha = 0.6f), Offset(center.x - r * 0.34f, center.y - r * 0.14f), Offset(center.x - r * 0.12f, center.y - r * 0.41f), strokeWidth = r * 0.055f, cap = StrokeCap.Round)

        // Main chassis
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFF5252), Color(0xFFD32F2F), Color(0xFF9A0007))),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(r * 0.28f),
        )
        // Racing stripe
        drawRoundRect(
            color = Color(0xFFFFD54F),
            topLeft = Offset(bodyLeft + r * 0.14f, bodyTop + bodyH * 0.36f),
            size = Size(bodyW - r * 0.28f, r * 0.14f),
            cornerRadius = CornerRadius(r * 0.06f),
        )
        // Headlight & taillight
        drawOval(
            color = Color(0xFFFFF59D),
            topLeft = Offset(bodyLeft + bodyW - r * 0.22f, bodyTop + r * 0.14f),
            size = Size(r * 0.20f, r * 0.22f),
        )
        drawOval(
            color = Color(0xFFFF8A65),
            topLeft = Offset(bodyLeft + r * 0.04f, bodyTop + r * 0.16f),
            size = Size(r * 0.12f, r * 0.18f),
        )
        // Wheels
        listOf(center.x - r * 0.56f, center.x + r * 0.58f).forEach { wx ->
            val wc = Offset(wx, bodyTop + bodyH - r * 0.06f)
            drawCircle(Color(0xFF263238), r * 0.30f, wc)
            drawCircle(Color(0xFF455A64), r * 0.24f, wc, style = Stroke(r * 0.04f))
            drawCircle(Color(0xFFECEFF1), r * 0.15f, wc)
            drawCircle(Color(0xFFFFCA28), r * 0.07f, wc)
        }
    }

    private fun DrawScope.drawBunnyDoll(center: Offset, r: Float) {
        // Ears
        listOf(-0.34f, 0.34f).forEach { dx ->
            val ex = center.x + r * dx
            val ey = center.y - r * 0.72f
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF3F7), Color(0xFFF8BBD0))),
                topLeft = Offset(ex - r * 0.18f, ey - r * 0.38f),
                size = Size(r * 0.36f, r * 0.82f),
            )
            drawOval(
                color = Color(0xFFF48FB1),
                topLeft = Offset(ex - r * 0.10f, ey - r * 0.25f),
                size = Size(r * 0.20f, r * 0.56f),
            )
        }
        // Body
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFFCE4EC), Color(0xFFF48FB1)),
                center = Offset(center.x - r * 0.15f, center.y + r * 0.25f),
                radius = r * 0.9f,
            ),
            topLeft = Offset(center.x - r * 0.56f, center.y + r * 0.02f),
            size = Size(r * 1.12f, r * 0.94f),
        )
        // Soft mint scarf/bow
        drawRoundRect(
            color = Color(0xFF4DD0E1),
            topLeft = Offset(center.x - r * 0.34f, center.y + r * 0.02f),
            size = Size(r * 0.68f, r * 0.16f),
            cornerRadius = CornerRadius(r * 0.08f),
        )
        // Belly patch
        drawOval(
            color = Color(0xFFFFFBFE),
            topLeft = Offset(center.x - r * 0.30f, center.y + r * 0.26f),
            size = Size(r * 0.60f, r * 0.54f),
        )
        // Arms & feet
        listOf(-0.58f, 0.58f).forEach { dx ->
            drawOval(
                color = Color(0xFFF8BBD0),
                topLeft = Offset(center.x + r * dx - r * 0.16f, center.y + r * 0.18f),
                size = Size(r * 0.32f, r * 0.42f),
            )
        }
        listOf(-0.32f, 0.32f).forEach { dx ->
            drawOval(
                color = Color(0xFFF8BBD0),
                topLeft = Offset(center.x + r * dx - r * 0.20f, center.y + r * 0.68f),
                size = Size(r * 0.40f, r * 0.26f),
            )
        }
        // Head
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFFCE4EC), Color(0xFFF48FB1)),
                center = Offset(center.x - r * 0.15f, center.y - r * 0.28f),
                radius = r * 0.8f,
            ),
            topLeft = Offset(center.x - r * 0.58f, center.y - r * 0.60f),
            size = Size(r * 1.16f, r * 0.86f),
        )
        // Eyes
        listOf(-0.22f, 0.22f).forEach { dx ->
            val eye = Offset(center.x + r * dx, center.y - r * 0.20f)
            drawCircle(Color(0xFF3E2723), r * 0.085f, eye)
            drawCircle(Color.White, r * 0.032f, Offset(eye.x - r * 0.025f, eye.y - r * 0.028f))
        }
        // Cheeks
        listOf(-0.36f, 0.36f).forEach { dx ->
            drawOval(
                color = Color(0xFFFF8A80).copy(alpha = 0.45f),
                topLeft = Offset(center.x + r * dx - r * 0.10f, center.y - r * 0.08f),
                size = Size(r * 0.20f, r * 0.11f),
            )
        }
        // Cute nose & smile
        drawOval(
            color = Color(0xFFEC407A),
            topLeft = Offset(center.x - r * 0.075f, center.y - r * 0.12f),
            size = Size(r * 0.15f, r * 0.10f),
        )
        val smile = Path().apply {
            moveTo(center.x - r * 0.12f, center.y + r * 0.01f)
            quadraticTo(center.x - r * 0.05f, center.y + r * 0.07f, center.x, center.y - r * 0.01f)
            quadraticTo(center.x + r * 0.05f, center.y + r * 0.07f, center.x + r * 0.12f, center.y + r * 0.01f)
        }
        drawPath(smile, Color(0xFF6D4C41), style = Stroke(r * 0.028f, cap = StrokeCap.Round))
    }

    private fun DrawScope.drawSmartphone(center: Offset, r: Float) {
        val w = r * 1.12f
        val h = r * 1.94f
        val left = center.x - w / 2f
        val top = center.y - h / 2f

        // Outer metallic frame
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF546E7A), Color(0xFF263238))),
            topLeft = Offset(left - r * 0.05f, top - r * 0.05f),
            size = Size(w + r * 0.10f, h + r * 0.10f),
            cornerRadius = CornerRadius(r * 0.22f),
        )
        // Bright screen gradient
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFF4FC3F7), Color(0xFF7E57C2), Color(0xFF26C6DA)),
                start = Offset(left, top),
                end = Offset(left + w, top + h),
            ),
            topLeft = Offset(left + r * 0.04f, top + r * 0.04f),
            size = Size(w - r * 0.08f, h - r * 0.08f),
            cornerRadius = CornerRadius(r * 0.17f),
        )
        // Dynamic notch
        drawRoundRect(
            color = Color(0xFF1A252F),
            topLeft = Offset(center.x - r * 0.20f, top + r * 0.09f),
            size = Size(r * 0.40f, r * 0.11f),
            cornerRadius = CornerRadius(r * 0.06f),
        )
        // Original colorful app tiles
        val tileColors = listOf(
            Color(0xFFFFCA28), Color(0xFFFF7043), Color(0xFF66BB6A),
            Color(0xFFEC407A), Color(0xFF29B6F6), Color(0xFFAB47BC),
            Color(0xFFFFA726), Color(0xFF26A69A), Color(0xFFEF5350),
        )
        val tileSize = r * 0.21f
        val gap = r * 0.09f
        val gridW = tileSize * 3 + gap * 2
        val startX = center.x - gridW / 2f
        val startY = center.y - r * 0.36f
        tileColors.forEachIndexed { idx, col ->
            val row = idx / 3
            val colIdx = idx % 3
            drawRoundRect(
                color = col,
                topLeft = Offset(startX + colIdx * (tileSize + gap), startY + row * (tileSize + gap)),
                size = Size(tileSize, tileSize),
                cornerRadius = CornerRadius(r * 0.055f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.6f),
                radius = tileSize * 0.18f,
                center = Offset(
                    startX + colIdx * (tileSize + gap) + tileSize * 0.5f,
                    startY + row * (tileSize + gap) + tileSize * 0.5f,
                ),
            )
        }
        // Bottom home pill
        drawRoundRect(
            color = Color.White.copy(alpha = 0.75f),
            topLeft = Offset(center.x - r * 0.22f, top + h - r * 0.14f),
            size = Size(r * 0.44f, r * 0.045f),
            cornerRadius = CornerRadius(r * 0.03f),
        )
        // Screen diagonal glass sheen
        val sheen = Path().apply {
            moveTo(left + r * 0.08f, top + r * 0.35f)
            lineTo(left + r * 0.52f, top + r * 0.08f)
            lineTo(left + r * 0.78f, top + r * 0.08f)
            lineTo(left + r * 0.08f, top + r * 0.75f)
            close()
        }
        drawPath(sheen, Color.White.copy(alpha = 0.18f))
    }

    private fun DrawScope.drawRubberDuck(center: Offset, r: Float) {
        // Tail & body
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFEE58), Color(0xFFFFCA28), Color(0xFFF57F17)),
                center = Offset(center.x - r * 0.15f, center.y + r * 0.15f),
                radius = r * 1.1f,
            ),
            topLeft = Offset(center.x - r * 0.78f, center.y - r * 0.12f),
            size = Size(r * 1.56f, r * 0.96f),
        )
        // Tail tip
        val tail = Path().apply {
            moveTo(center.x - r * 0.58f, center.y + r * 0.08f)
            lineTo(center.x - r * 0.92f, center.y - r * 0.16f)
            lineTo(center.x - r * 0.68f, center.y + r * 0.38f)
            close()
        }
        drawPath(tail, Color(0xFFFFCA28))
        // Head
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFF9A825)),
                center = Offset(center.x + r * 0.18f, center.y - r * 0.45f),
                radius = r * 0.62f,
            ),
            radius = r * 0.48f,
            center = Offset(center.x + r * 0.28f, center.y - r * 0.34f),
        )
        // Cute top feather tuft
        drawOval(
            color = Color(0xFFFFD54F),
            topLeft = Offset(center.x + r * 0.18f, center.y - r * 0.92f),
            size = Size(r * 0.18f, r * 0.22f),
        )
        // Beak
        drawOval(
            brush = Brush.verticalGradient(listOf(Color(0xFFFF8A65), Color(0xFFEF6C00))),
            topLeft = Offset(center.x + r * 0.56f, center.y - r * 0.32f),
            size = Size(r * 0.44f, r * 0.26f),
        )
        // Eye
        val eye = Offset(center.x + r * 0.42f, center.y - r * 0.42f)
        drawCircle(Color(0xFF263238), r * 0.09f, eye)
        drawCircle(Color.White, r * 0.032f, Offset(eye.x - r * 0.028f, eye.y - r * 0.028f))
        // Wing
        drawOval(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFF9A825))),
            topLeft = Offset(center.x - r * 0.38f, center.y + r * 0.12f),
            size = Size(r * 0.72f, r * 0.42f),
        )
        drawOval(
            color = Color(0xFFE65100).copy(alpha = 0.25f),
            topLeft = Offset(center.x - r * 0.38f, center.y + r * 0.12f),
            size = Size(r * 0.72f, r * 0.42f),
            style = Stroke(r * 0.025f),
        )
    }

    private fun DrawScope.drawRetroRobot(center: Offset, r: Float) {
        // Antenna
        drawLine(Color(0xFF455A64), Offset(center.x, center.y - r * 0.76f), Offset(center.x, center.y - r * 1.02f), strokeWidth = r * 0.07f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFF5252), r * 0.11f, Offset(center.x, center.y - r * 1.04f))
        // Arms
        listOf(-0.78f, 0.56f).forEach { dx ->
            drawRoundRect(
                color = Color(0xFF78909C),
                topLeft = Offset(center.x + r * dx, center.y - r * 0.04f),
                size = Size(r * 0.22f, r * 0.60f),
                cornerRadius = CornerRadius(r * 0.10f),
            )
        }
        // Legs
        listOf(-0.34f, 0.12f).forEach { dx ->
            drawRoundRect(
                color = Color(0xFF546E7A),
                topLeft = Offset(center.x + r * dx, center.y + r * 0.60f),
                size = Size(r * 0.22f, r * 0.36f),
                cornerRadius = CornerRadius(r * 0.08f),
            )
        }
        // Body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF80CBC4), Color(0xFF26A69A))),
            topLeft = Offset(center.x - r * 0.54f, center.y - r * 0.08f),
            size = Size(r * 1.08f, r * 0.74f),
            cornerRadius = CornerRadius(r * 0.18f),
        )
        // Chest gauge screen
        drawRoundRect(
            color = Color(0xFF1A252F),
            topLeft = Offset(center.x - r * 0.34f, center.y + r * 0.10f),
            size = Size(r * 0.68f, r * 0.34f),
            cornerRadius = CornerRadius(r * 0.08f),
        )
        listOf(Color(0xFFFFCA28), Color(0xFF4FC3F7), Color(0xFFFF7043)).forEachIndexed { idx, col ->
            drawCircle(col, r * 0.07f, Offset(center.x - r * 0.18f + idx * r * 0.18f, center.y + r * 0.27f))
        }
        // Head
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFB2DFDB), Color(0xFF4DB6AC))),
            topLeft = Offset(center.x - r * 0.56f, center.y - r * 0.78f),
            size = Size(r * 1.12f, r * 0.66f),
            cornerRadius = CornerRadius(r * 0.20f),
        )
        // Glowing visor eyes
        drawRoundRect(
            color = Color(0xFF263238),
            topLeft = Offset(center.x - r * 0.40f, center.y - r * 0.62f),
            size = Size(r * 0.80f, r * 0.28f),
            cornerRadius = CornerRadius(r * 0.12f),
        )
        listOf(-0.18f, 0.18f).forEach { dx ->
            drawCircle(Color(0xFF64FFDA), r * 0.08f, Offset(center.x + r * dx, center.y - r * 0.48f))
        }
    }

    private fun DrawScope.drawRocketShip(center: Offset, r: Float) {
        // Side fins
        val leftFin = Path().apply {
            moveTo(center.x - r * 0.36f, center.y + r * 0.10f)
            lineTo(center.x - r * 0.78f, center.y + r * 0.68f)
            lineTo(center.x - r * 0.28f, center.y + r * 0.56f)
            close()
        }
        val rightFin = Path().apply {
            moveTo(center.x + r * 0.36f, center.y + r * 0.10f)
            lineTo(center.x + r * 0.78f, center.y + r * 0.68f)
            lineTo(center.x + r * 0.28f, center.y + r * 0.56f)
            close()
        }
        drawPath(leftFin, Color(0xFFFF7043))
        drawPath(rightFin, Color(0xFFFF7043))
        // Flame
        val flame = Path().apply {
            moveTo(center.x - r * 0.22f, center.y + r * 0.58f)
            quadraticTo(center.x, center.y + r * 1.12f, center.x + r * 0.22f, center.y + r * 0.58f)
            close()
        }
        drawPath(flame, Brush.verticalGradient(listOf(Color(0xFFFFEE58), Color(0xFFFF5722))))
        // Rocket body
        val body = Path().apply {
            moveTo(center.x, center.y - r * 0.98f)
            quadraticTo(center.x + r * 0.52f, center.y - r * 0.35f, center.x + r * 0.38f, center.y + r * 0.60f)
            lineTo(center.x - r * 0.38f, center.y + r * 0.60f)
            quadraticTo(center.x - r * 0.52f, center.y - r * 0.35f, center.x, center.y - r * 0.98f)
            close()
        }
        drawPath(body, Brush.horizontalGradient(listOf(Color(0xFFEDE7F6), Color(0xFFFFFFFF), Color(0xFFD1C4E9))))
        // Nose cone cap
        val nose = Path().apply {
            moveTo(center.x, center.y - r * 0.98f)
            quadraticTo(center.x + r * 0.24f, center.y - r * 0.66f, center.x + r * 0.28f, center.y - r * 0.46f)
            lineTo(center.x - r * 0.28f, center.y - r * 0.46f)
            quadraticTo(center.x - r * 0.24f, center.y - r * 0.66f, center.x, center.y - r * 0.98f)
            close()
        }
        drawPath(nose, Color(0xFF7E57C2))
        // Porthole window
        drawCircle(Color(0xFF9575CD), r * 0.26f, Offset(center.x, center.y - r * 0.08f))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFB3E5FC), Color(0xFF0288D1))),
            radius = r * 0.19f,
            center = Offset(center.x, center.y - r * 0.08f),
        )
        drawCircle(Color.White.copy(alpha = 0.6f), r * 0.055f, Offset(center.x - r * 0.06f, center.y - r * 0.14f))
        // Lower stripe
        drawRoundRect(
            color = Color(0xFF7E57C2),
            topLeft = Offset(center.x - r * 0.34f, center.y + r * 0.34f),
            size = Size(r * 0.68f, r * 0.12f),
            cornerRadius = CornerRadius(r * 0.05f),
        )
    }

    private fun DrawScope.drawGamepad(center: Offset, r: Float) {
        // Handles
        listOf(-0.62f, 0.62f).forEach { dx ->
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF4DD0E1), Color(0xFF00838F))),
                topLeft = Offset(center.x + r * dx - r * 0.28f, center.y - r * 0.12f),
                size = Size(r * 0.56f, r * 0.86f),
            )
        }
        // Main center shell
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF80DEEA), Color(0xFF00ACC1))),
            topLeft = Offset(center.x - r * 0.78f, center.y - r * 0.42f),
            size = Size(r * 1.56f, r * 0.82f),
            cornerRadius = CornerRadius(r * 0.36f),
        )
        // D-pad
        drawRoundRect(Color(0xFF263238), Offset(center.x - r * 0.52f, center.y - r * 0.08f), Size(r * 0.36f, r * 0.13f), CornerRadius(r * 0.04f))
        drawRoundRect(Color(0xFF263238), Offset(center.x - r * 0.405f, center.y - r * 0.195f), Size(r * 0.13f, r * 0.36f), CornerRadius(r * 0.04f))
        // Action buttons
        drawCircle(Color(0xFFFFCA28), r * 0.08f, Offset(center.x + r * 0.38f, center.y - r * 0.18f))
        drawCircle(Color(0xFFFF5252), r * 0.08f, Offset(center.x + r * 0.52f, center.y - r * 0.03f))
        drawCircle(Color(0xFF66BB6A), r * 0.08f, Offset(center.x + r * 0.38f, center.y + r * 0.12f))
        drawCircle(Color(0xFF7E57C2), r * 0.08f, Offset(center.x + r * 0.24f, center.y - r * 0.03f))
        // Center indicator pill
        drawRoundRect(Color(0xFFECEFF1), Offset(center.x - r * 0.12f, center.y - r * 0.04f), Size(r * 0.24f, r * 0.09f), CornerRadius(r * 0.04f))
    }

    /**
     * Draws the active handheld tool (folded microfiber cloth, brush, soap sponge, nozzle, pump, wrench, polisher)
     * in the chosen skin palette.
     */
    fun DrawScope.drawToolGraphic(
        skin: ToolSkin,
        center: Offset,
        sizePx: Float,
        tiltDeg: Float = -18f,
    ) {
        rotate(degrees = tiltDeg, pivot = center) {
            val s = sizePx
            when (skin.toolKind) {
                ToolKind.DRY -> {
                    val cloth = Path().apply {
                        moveTo(center.x - s * 0.46f, center.y - s * 0.10f)
                        lineTo(center.x + s * 0.06f, center.y - s * 0.44f)
                        lineTo(center.x + s * 0.48f, center.y - s * 0.06f)
                        lineTo(center.x - s * 0.02f, center.y + s * 0.42f)
                        close()
                    }
                    drawPath(cloth, brush = Brush.linearGradient(listOf(skin.primaryColor, skin.secondaryColor)))
                    drawLine(Color.White.copy(alpha = 0.25f), Offset(center.x - s * 0.20f, center.y - s * 0.14f), Offset(center.x + s * 0.20f, center.y + s * 0.14f), strokeWidth = s * 0.05f, cap = StrokeCap.Round)
                    drawPath(cloth, Color.Black.copy(alpha = 0.14f), style = Stroke(s * 0.03f, join = StrokeJoin.Round))
                }
                ToolKind.SCRUB -> {
                    // Wooden brush handle + bristles
                    drawRoundRect(
                        color = Color(0xFF8D6E63),
                        topLeft = Offset(center.x - s * 0.42f, center.y - s * 0.22f),
                        size = Size(s * 0.84f, s * 0.22f),
                        cornerRadius = CornerRadius(s * 0.10f),
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(skin.primaryColor, skin.secondaryColor)),
                        topLeft = Offset(center.x - s * 0.36f, center.y - s * 0.02f),
                        size = Size(s * 0.72f, s * 0.30f),
                        cornerRadius = CornerRadius(s * 0.08f),
                    )
                    for (i in -3..3) {
                        drawLine(Color.Black.copy(alpha = 0.15f), Offset(center.x + i * s * 0.09f, center.y + s * 0.04f), Offset(center.x + i * s * 0.09f, center.y + s * 0.26f), strokeWidth = s * 0.025f)
                    }
                }
                ToolKind.FOAM -> {
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(skin.primaryColor, skin.secondaryColor)),
                        topLeft = Offset(center.x - s * 0.40f, center.y - s * 0.24f),
                        size = Size(s * 0.80f, s * 0.48f),
                        cornerRadius = CornerRadius(s * 0.14f),
                    )
                    listOf(
                        Offset(-0.18f, -0.06f), Offset(0.16f, 0.08f), Offset(0.02f, -0.10f), Offset(-0.22f, 0.12f),
                    ).forEach { o ->
                        drawCircle(Color.Black.copy(alpha = 0.12f), s * 0.055f, Offset(center.x + o.x * s, center.y + o.y * s))
                    }
                    // Soap bubble highlights
                    drawCircle(Color.White.copy(alpha = 0.85f), s * 0.12f, Offset(center.x + s * 0.28f, center.y - s * 0.28f))
                    drawCircle(Color.White.copy(alpha = 0.75f), s * 0.08f, Offset(center.x + s * 0.08f, center.y - s * 0.36f))
                }
                ToolKind.RINSE -> {
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(skin.primaryColor, skin.secondaryColor)),
                        topLeft = Offset(center.x - s * 0.38f, center.y - s * 0.16f),
                        size = Size(s * 0.54f, s * 0.28f),
                        cornerRadius = CornerRadius(s * 0.10f),
                    )
                    drawRoundRect(
                        color = Color(0xFFECEFF1),
                        topLeft = Offset(center.x + s * 0.14f, center.y - s * 0.24f),
                        size = Size(s * 0.16f, s * 0.44f),
                        cornerRadius = CornerRadius(s * 0.05f),
                    )
                    listOf(Offset(0.38f, -0.14f), Offset(0.44f, 0.02f), Offset(0.36f, 0.16f)).forEach { o ->
                        drawCircle(Color(0xFF4FC3F7), s * 0.06f, Offset(center.x + o.x * s, center.y + o.y * s))
                    }
                }
                ToolKind.PUMP -> {
                    drawRoundRect(
                        color = skin.primaryColor,
                        topLeft = Offset(center.x - s * 0.12f, center.y - s * 0.34f),
                        size = Size(s * 0.24f, s * 0.68f),
                        cornerRadius = CornerRadius(s * 0.08f),
                    )
                    drawRoundRect(
                        color = skin.secondaryColor,
                        topLeft = Offset(center.x - s * 0.32f, center.y - s * 0.42f),
                        size = Size(s * 0.64f, s * 0.12f),
                        cornerRadius = CornerRadius(s * 0.06f),
                    )
                    drawLine(Color(0xFFCFD8DC), Offset(center.x, center.y + s * 0.34f), Offset(center.x, center.y + s * 0.50f), strokeWidth = s * 0.05f, cap = StrokeCap.Round)
                }
                ToolKind.WRENCH -> {
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(skin.primaryColor, skin.secondaryColor)),
                        topLeft = Offset(center.x - s * 0.10f, center.y - s * 0.40f),
                        size = Size(s * 0.20f, s * 0.80f),
                        cornerRadius = CornerRadius(s * 0.08f),
                    )
                    drawCircle(skin.primaryColor, s * 0.20f, Offset(center.x, center.y - s * 0.36f))
                    drawCircle(skin.cardBg, s * 0.09f, Offset(center.x, center.y - s * 0.43f))
                }
                ToolKind.POLISH -> {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color.White, skin.primaryColor, skin.secondaryColor)),
                        radius = s * 0.36f,
                        center = center,
                    )
                    drawLine(Color.White, Offset(center.x - s * 0.20f, center.y - s * 0.20f), Offset(center.x + s * 0.20f, center.y - s * 0.20f), strokeWidth = s * 0.03f)
                    drawCircle(Color(0xFFFFF59D), s * 0.09f, Offset(center.x + s * 0.26f, center.y - s * 0.28f))
                }
            }
        }
    }
}
