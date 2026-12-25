package com.example.game

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.game.ToyArtRenderer.drawToolGraphic
import com.example.game.ToyArtRenderer.drawToy
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class Spot(
    val id: Int,
    val nx: Float, // normalized offset relative to toy radius (-0.8..0.8)
    val ny: Float,
    val sizeRatio: Float,
    var amount: Float = 1f,
)

private data class BoltTarget(
    val id: Int,
    val nx: Float,
    val ny: Float,
    var tightened: Float = 0f, // 0..1
)

/**
 * Interactive tactile cleaning/repair stage.
 * Supports scrubbing mud, applying soap foam, rinsing water drops, wiping dry,
 * pumping air into the football, tightening loose bolts, and polishing to a shine.
 */
@Composable
fun InteractiveCleaningStage(
    toy: ToyItem,
    activeTool: ToolKind,
    activeSkin: ToolSkin,
    stepKey: String,
    hapticsEnabled: Boolean,
    soundEngine: SoundEngine,
    onProgressChanged: (Float) -> Unit,
    onStepCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val mudSpots = remember(stepKey) { mutableStateListOf<Spot>() }
    val foamSpots = remember(stepKey) { mutableStateListOf<Spot>() }
    val waterDrops = remember(stepKey) { mutableStateListOf<Spot>() }
    val shineSpots = remember(stepKey) { mutableStateListOf<Spot>() }
    val bolts = remember(stepKey) { mutableStateListOf<BoltTarget>() }

    var pumpFill by remember(stepKey) { mutableFloatStateOf(0.15f) }
    var pointerNormPos by remember(stepKey) { mutableStateOf<Offset?>(null) }
    var isDragging by remember(stepKey) { mutableStateOf(false) }
    var stepDone by remember(stepKey) { mutableStateOf(false) }
    var bounceTrigger by remember(stepKey) { mutableFloatStateOf(1f) }

    val animatedInflation by animateFloatAsState(
        targetValue = if (activeTool == ToolKind.PUMP) pumpFill else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow),
        label = "inflation",
    )
    val animatedBounce by animateFloatAsState(
        targetValue = bounceTrigger,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "bounce",
    )

    // Initialize interactive layer spots whenever the active step changes
    LaunchedEffect(stepKey) {
        val rng = Random(toy.id.ordinal * 97 + activeTool.ordinal * 31)
        fun generateSpots(count: Int, minR: Float, maxR: Float): List<Spot> {
            return List(count) { idx ->
                val angle = rng.nextFloat() * 2f * PI.toFloat()
                val dist = 0.08f + rng.nextFloat() * 0.66f
                Spot(
                    id = idx,
                    nx = cos(angle) * dist,
                    ny = sin(angle) * dist * 0.85f,
                    sizeRatio = minR + rng.nextFloat() * (maxR - minR),
                    amount = if (activeTool == ToolKind.FOAM || activeTool == ToolKind.POLISH) 0f else 1f,
                )
            }
        }
        when (activeTool) {
            ToolKind.SCRUB -> mudSpots.addAll(generateSpots(26, 0.14f, 0.25f))
            ToolKind.FOAM -> foamSpots.addAll(generateSpots(28, 0.15f, 0.26f))
            ToolKind.RINSE -> {
                foamSpots.addAll(generateSpots(28, 0.15f, 0.26f).map { it.copy(amount = 1f) })
                waterDrops.addAll(generateSpots(20, 0.05f, 0.10f).map { it.copy(amount = 0.35f) })
            }
            ToolKind.DRY -> waterDrops.addAll(generateSpots(32, 0.06f, 0.13f))
            ToolKind.POLISH -> shineSpots.addAll(generateSpots(20, 0.10f, 0.18f))
            ToolKind.WRENCH -> {
                bolts.addAll(
                    listOf(
                        BoltTarget(0, -0.45f, -0.22f, 0f),
                        BoltTarget(1, 0.45f, -0.18f, 0f),
                        BoltTarget(2, -0.36f, 0.36f, 0f),
                        BoltTarget(3, 0.38f, 0.34f, 0f),
                    )
                )
            }
            ToolKind.PUMP -> pumpFill = 0.15f
        }
        onProgressChanged(0f)
    }

    fun finishStep() {
        if (!stepDone) {
            stepDone = true
            onProgressChanged(1f)
            soundEngine.playStepComplete()
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onStepCompleted()
        }
    }

    fun applyInteractionAt(point: Offset, center: Offset, radius: Float) {
        if (stepDone) return
        val nx = (point.x - center.x) / radius
        val ny = (point.y - center.y) / radius
        if (hypot(nx, ny) > 1.25f) return
        pointerNormPos = Offset(nx, ny)

        val brushRadius = 0.34f
        when (activeTool) {
            ToolKind.SCRUB -> {
                var hit = false
                for (i in mudSpots.indices) {
                    val s = mudSpots[i]
                    if (s.amount > 0f && hypot(s.nx - nx, s.ny - ny) < brushRadius) {
                        mudSpots[i] = s.copy(amount = (s.amount - 0.34f).coerceAtLeast(0f))
                        hit = true
                    }
                }
                if (hit) soundEngine.playScrub()
                val cleared = mudSpots.count { it.amount <= 0.12f }.toFloat() / mudSpots.size.coerceAtLeast(1)
                val p = (cleared / 0.88f).coerceIn(0f, 1f)
                onProgressChanged(p)
                if (p >= 0.99f) {
                    mudSpots.clear()
                    finishStep()
                }
            }
            ToolKind.FOAM -> {
                var hit = false
                for (i in foamSpots.indices) {
                    val s = foamSpots[i]
                    if (s.amount < 1f && hypot(s.nx - nx, s.ny - ny) < brushRadius) {
                        foamSpots[i] = s.copy(amount = (s.amount + 0.42f).coerceAtMost(1f))
                        hit = true
                    }
                }
                if (hit) soundEngine.playBubble()
                val covered = foamSpots.count { it.amount >= 0.8f }.toFloat() / foamSpots.size.coerceAtLeast(1)
                val p = (covered / 0.86f).coerceIn(0f, 1f)
                onProgressChanged(p)
                if (p >= 0.99f) finishStep()
            }
            ToolKind.RINSE -> {
                var hit = false
                for (i in foamSpots.indices) {
                    val s = foamSpots[i]
                    if (s.amount > 0f && hypot(s.nx - nx, s.ny - ny) < brushRadius * 1.15f) {
                        foamSpots[i] = s.copy(amount = (s.amount - 0.45f).coerceAtLeast(0f))
                        hit = true
                    }
                }
                for (i in waterDrops.indices) {
                    val d = waterDrops[i]
                    if (d.amount < 1f && hypot(d.nx - nx, d.ny - ny) < brushRadius * 1.1f) {
                        waterDrops[i] = d.copy(amount = (d.amount + 0.35f).coerceAtMost(1f))
                    }
                }
                if (hit) soundEngine.playSpray()
                val rinsed = foamSpots.count { it.amount <= 0.12f }.toFloat() / foamSpots.size.coerceAtLeast(1)
                val p = (rinsed / 0.86f).coerceIn(0f, 1f)
                onProgressChanged(p)
                if (p >= 0.99f) finishStep()
            }
            ToolKind.DRY -> {
                var hit = false
                for (i in waterDrops.indices) {
                    val d = waterDrops[i]
                    if (d.amount > 0f && hypot(d.nx - nx, d.ny - ny) < brushRadius * 1.1f) {
                        waterDrops[i] = d.copy(amount = (d.amount - 0.48f).coerceAtLeast(0f))
                        hit = true
                    }
                }
                if (hit) soundEngine.playScrub()
                val dried = waterDrops.count { it.amount <= 0.1f }.toFloat() / waterDrops.size.coerceAtLeast(1)
                val p = (dried / 0.88f).coerceIn(0f, 1f)
                onProgressChanged(p)
                if (p >= 0.99f) {
                    waterDrops.clear()
                    finishStep()
                }
            }
            ToolKind.POLISH -> {
                var hit = false
                for (i in shineSpots.indices) {
                    val s = shineSpots[i]
                    if (s.amount < 1f && hypot(s.nx - nx, s.ny - ny) < brushRadius * 1.1f) {
                        shineSpots[i] = s.copy(amount = (s.amount + 0.48f).coerceAtMost(1f))
                        hit = true
                    }
                }
                if (hit) soundEngine.playSparkle()
                val polished = shineSpots.count { it.amount >= 0.8f }.toFloat() / shineSpots.size.coerceAtLeast(1)
                val p = (polished / 0.85f).coerceIn(0f, 1f)
                onProgressChanged(p)
                if (p >= 0.99f) finishStep()
            }
            else -> Unit
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(stepKey) {
                detectTapGestures { offset ->
                    val center = Offset(size.width / 2f, size.height * 0.52f)
                    val radius = minOf(size.width, size.height) * 0.36f
                    when (activeTool) {
                        ToolKind.PUMP -> {
                            if (!stepDone) {
                                pumpFill = (pumpFill + 0.22f).coerceAtMost(1f)
                                bounceTrigger = if (bounceTrigger > 1.02f) 0.94f else 1.07f
                                soundEngine.playPump()
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val p = ((pumpFill - 0.15f) / 0.85f).coerceIn(0f, 1f)
                                onProgressChanged(p)
                                if (pumpFill >= 0.99f) {
                                    bounceTrigger = 1f
                                    finishStep()
                                }
                            }
                        }
                        ToolKind.WRENCH -> {
                            if (!stepDone) {
                                val nx = (offset.x - center.x) / radius
                                val ny = (offset.y - center.y) / radius
                                var closestIdx = -1
                                var minDist = 0.48f
                                bolts.forEachIndexed { idx, b ->
                                    if (b.tightened < 1f) {
                                        val d = hypot(b.nx - nx, b.ny - ny)
                                        if (d < minDist) {
                                            minDist = d
                                            closestIdx = idx
                                        }
                                    }
                                }
                                if (closestIdx >= 0) {
                                    val b = bolts[closestIdx]
                                    bolts[closestIdx] = b.copy(tightened = (b.tightened + 0.5f).coerceAtMost(1f))
                                    pointerNormPos = Offset(b.nx, b.ny)
                                    bounceTrigger = if (bounceTrigger > 1.01f) 0.96f else 1.05f
                                    soundEngine.playWrench()
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val p = bolts.sumOf { it.tightened.toDouble() }.toFloat() / bolts.size.coerceAtLeast(1)
                                    onProgressChanged(p)
                                    if (p >= 0.99f) {
                                        bounceTrigger = 1f
                                        finishStep()
                                    }
                                }
                            }
                        }
                        else -> applyInteractionAt(offset, center, radius)
                    }
                }
            }
            .pointerInput(stepKey) {
                detectDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val center = Offset(size.width / 2f, size.height * 0.52f)
                        val radius = minOf(size.width, size.height) * 0.36f
                        applyInteractionAt(offset, center, radius)
                    },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height * 0.52f)
                        val radius = minOf(size.width, size.height) * 0.36f
                        applyInteractionAt(change.position, center, radius)
                    },
                )
            },
    ) {
        val center = Offset(size.width / 2f, size.height * 0.52f)
        val radius = minOf(size.width, size.height) * 0.36f * animatedBounce

        // 1. Base glossy toy
        drawToy(
            toyId = toy.id,
            center = center,
            radius = radius,
            inflationFactor = animatedInflation,
        )

        // 2. Active task overlays
        mudSpots.forEach { s ->
            if (s.amount > 0.02f) {
                val p = Offset(center.x + s.nx * radius, center.y + s.ny * radius)
                val sr = s.sizeRatio * radius * (0.65f + 0.35f * s.amount)
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF6D4C41).copy(alpha = 0.92f * s.amount), Color(0xFF4E342E).copy(alpha = 0.72f * s.amount)),
                        center = p,
                        radius = sr,
                    ),
                    topLeft = Offset(p.x - sr * 1.1f, p.y - sr * 0.85f),
                    size = Size(sr * 2.2f, sr * 1.7f),
                )
            }
        }

        foamSpots.forEach { s ->
            if (s.amount > 0.05f) {
                val p = Offset(center.x + s.nx * radius, center.y + s.ny * radius)
                val sr = s.sizeRatio * radius * (0.55f + 0.45f * s.amount)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.95f * s.amount), Color(0xFFE1F5FE).copy(alpha = 0.75f * s.amount)),
                        center = Offset(p.x - sr * 0.2f, p.y - sr * 0.2f),
                        radius = sr,
                    ),
                    radius = sr,
                    center = p,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f * s.amount),
                    radius = sr * 0.25f,
                    center = Offset(p.x - sr * 0.28f, p.y - sr * 0.28f),
                )
            }
        }

        waterDrops.forEach { d ->
            if (d.amount > 0.05f) {
                val p = Offset(center.x + d.nx * radius, center.y + d.ny * radius)
                val sr = d.sizeRatio * radius * (0.6f + 0.4f * d.amount)
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFE1F5FE).copy(alpha = 0.85f * d.amount), Color(0xFF0288D1).copy(alpha = 0.42f * d.amount)),
                        center = Offset(p.x - sr * 0.25f, p.y - sr * 0.25f),
                        radius = sr * 1.2f,
                    ),
                    topLeft = Offset(p.x - sr * 0.85f, p.y - sr),
                    size = Size(sr * 1.7f, sr * 2.0f),
                )
                drawOval(
                    color = Color(0xFF01579B).copy(alpha = 0.28f * d.amount),
                    topLeft = Offset(p.x - sr * 0.85f, p.y - sr),
                    size = Size(sr * 1.7f, sr * 2.0f),
                    style = Stroke(width = 1.5f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f * d.amount),
                    radius = sr * 0.24f,
                    center = Offset(p.x - sr * 0.24f, p.y - sr * 0.30f),
                )
            }
        }

        shineSpots.forEach { s ->
            if (s.amount > 0.1f) {
                val p = Offset(center.x + s.nx * radius, center.y + s.ny * radius)
                val sr = s.sizeRatio * radius * s.amount
                // 4-point sparkle star
                drawLine(Color(0xFFFFF59D).copy(alpha = s.amount), Offset(p.x - sr, p.y), Offset(p.x + sr, p.y), strokeWidth = sr * 0.24f)
                drawLine(Color(0xFFFFF59D).copy(alpha = s.amount), Offset(p.x, p.y - sr), Offset(p.x, p.y + sr), strokeWidth = sr * 0.24f)
                drawCircle(Color.White.copy(alpha = s.amount), sr * 0.26f, p)
            }
        }

        bolts.forEach { b ->
            val p = Offset(center.x + b.nx * radius, center.y + b.ny * radius)
            val br = radius * 0.15f
            val ringColor = if (b.tightened >= 0.99f) Color(0xFF43D695) else Color(0xFFFF7043)
            // Pulse ring around untightened bolts
            if (b.tightened < 0.99f) {
                drawCircle(ringColor.copy(alpha = 0.35f), br * 1.48f, p)
            }
            drawCircle(Color(0xFF455A64), br, p)
            drawCircle(ringColor, br * 0.95f, p, style = Stroke(br * 0.22f))
            val slotAngle = b.tightened * PI.toFloat() * 0.7f
            drawLine(
                color = Color(0xFFECEFF1),
                start = Offset(p.x - cos(slotAngle) * br * 0.55f, p.y - sin(slotAngle) * br * 0.55f),
                end = Offset(p.x + cos(slotAngle) * br * 0.55f, p.y + sin(slotAngle) * br * 0.55f),
                strokeWidth = br * 0.22f,
            )
        }

        // 3. Hovering active tool graphic (hovers above toy initially, follows drag)
        val toolOffset = if (pointerNormPos != null) {
            Offset(center.x + pointerNormPos!!.x * radius, center.y + pointerNormPos!!.y * radius - radius * 0.22f)
        } else {
            Offset(center.x + radius * 0.28f, center.y - radius * 1.24f)
        }
        drawToolGraphic(
            skin = activeSkin,
            center = toolOffset,
            sizePx = radius * if (isDragging) 0.72f else 0.66f,
            tiltDeg = if (isDragging) -8f else -20f,
        )
    }
}
