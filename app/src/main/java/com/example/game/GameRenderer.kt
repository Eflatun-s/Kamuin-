package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.data.BoosterType
import com.example.data.GameMode
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.MetroCyan
import com.example.ui.theme.ModeCreativeColor
import com.example.ui.theme.StreetAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private val popupTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textAlign = Paint.Align.CENTER
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
}

fun DrawScope.renderGameWorld(engine: GameEngine) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.255f
    val bottomY = h * 1.03f
    val vanishX = w * 0.5f

    // Subtle screen shake
    val shakeAmp = engine.screenShake * 18f
    val shakeX = if (shakeAmp > 0.2f) sin(engine.runTime * 55f) * shakeAmp else 0f
    val shakeY = if (shakeAmp > 0.2f) cos(engine.runTime * 48f) * shakeAmp else 0f

    drawContext.canvas.save()
    drawContext.canvas.translate(shakeX, shakeY)

    // 1. Sky backdrop tailored by GameMode
    drawSky(w, horizonY, engine.mode, engine.runTime)

    // 2. Parallax futuristic skyline silhouette
    drawSkyline(w, horizonY, engine.worldScroll, engine.mode)

    // 3. Track bed & perspective walls
    drawTrackAndWalls(w, h, horizonY, bottomY, vanishX, engine)

    // Helper: convert normalized (lane 0..2, z 0..1) into screen coords
    fun projectScale(z: Float): Float {
        val clamped = z.coerceIn(-0.18f, 1.15f)
        return (1f - clamped).coerceAtLeast(0.02f).pow(1.95f)
    }

    fun projectY(z: Float): Float {
        val s = projectScale(z)
        return horizonY + (bottomY - horizonY) * s * 0.87f
    }

    fun trackHalfWidthAt(z: Float): Float {
        val s = projectScale(z)
        return w * (0.042f + s * 0.44f)
    }

    fun projectX(laneFloat: Float, z: Float): Float {
        val half = trackHalfWidthAt(z)
        val laneOffset = (laneFloat - 1f) * 0.66f // -0.66, 0, +0.66
        return vanishX + half * laneOffset
    }

    // 4. Draw world entities sorted far-to-near
    val renderItems = mutableListOf<Pair<Float, () -> Unit>>()

    for (obs in engine.obstacles) {
        renderItems.add(obs.z to {
            drawObstacle(
                obs = obs,
                projectX = ::projectX,
                projectY = ::projectY,
                projectScale = ::projectScale,
                trackHalfWidthAt = ::trackHalfWidthAt,
                runTime = engine.runTime
            )
        })
    }

    for (coin in engine.coinsList) {
        renderItems.add(coin.z to {
            val s = projectScale(coin.z)
            val cx = projectX(coin.visualLane, coin.z)
            val groundY = projectY(coin.z)
            val bob = sin(engine.runTime * 6f + coin.id * 0.8f) * 7f * s
            val y = groundY - (coin.heightLevel * h * 0.24f * s) - 24f * s + bob
            drawCoin(cx, y, groundY, (18f + 16f * s).coerceAtLeast(5f), engine.runTime + coin.id * 0.2f, s)
        })
    }

    for (pu in engine.powerUps) {
        renderItems.add(pu.z to {
            val s = projectScale(pu.z)
            val cx = projectX(pu.lane.toFloat(), pu.z)
            val groundY = projectY(pu.z)
            val bob = sin(engine.runTime * 5f + pu.id) * 12f * s
            val y = groundY - 46f * s + bob
            drawPowerUpToken(cx, y, groundY, (24f + 22f * s).coerceAtLeast(8f), pu.type, engine.runTime)
        })
    }

    renderItems.sortByDescending { it.first }
    renderItems.forEach { it.second.invoke() }

    // 5. Speed lines during high speed / jetpack
    if (engine.speed > 0.95f || engine.jetpackTimer > 0f) {
        val lineAlpha = if (engine.jetpackTimer > 0f) 0.4f else ((engine.speed - 0.95f) * 0.6f).coerceIn(0f, 0.35f)
        for (i in 0 until 8) {
            val phase = ((engine.worldScroll * 1.9f + i * 0.19f) % 1f)
            val side = if (i % 2 == 0) -1f else 1f
            val x1 = vanishX + side * (w * 0.12f + phase * w * 0.42f)
            val y1 = horizonY + phase * (h * 0.6f)
            val len = 36f + phase * 68f
            drawLine(
                color = if (engine.mode.isCreative) ModeCreativeColor.copy(alpha = lineAlpha) else Color.White.copy(alpha = lineAlpha),
                start = Offset(x1, y1),
                end = Offset(x1 + side * len * 0.35f, y1 + len),
                strokeWidth = 2.5f + phase * 2f
            )
        }
    }

    // 6. Player character
    val playerGroundY = projectY(0f)
    val playerX = projectX(engine.lanePos, 0f)
    val playerLift = engine.playerY * h * 0.25f
    drawPlayerRunner(
        cx = playerX,
        groundY = playerGroundY,
        liftPx = playerLift,
        engine = engine,
        w = w
    )

    // 7. Particles
    for (p in engine.particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        val px = vanishX + p.x * w
        val py = playerGroundY - p.y * h * 0.26f - 42f
        drawCircle(
            color = p.color.copy(alpha = alpha),
            radius = p.size * (0.4f + alpha * 0.6f),
            center = Offset(px, py)
        )
    }

    // 8. Floating popup labels
    for (pop in engine.popups) {
        val alpha = ((pop.life / pop.maxLife).coerceIn(0f, 1f) * 255).toInt()
        popupTextPaint.textSize = (w * 0.055f).coerceIn(28f, 52f)
        popupTextPaint.color = pop.color.copy(alpha = alpha / 255f).toArgb()
        val px = vanishX + pop.normX * w
        val py = playerGroundY - pop.normY * h * 0.38f - 80f
        // Outline shadow
        val shadowPaint = Paint(popupTextPaint).apply {
            color = android.graphics.Color.argb((alpha * 0.8f).toInt(), 8, 12, 24)
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        drawContext.canvas.nativeCanvas.drawText(pop.text, px, py, shadowPaint)
        drawContext.canvas.nativeCanvas.drawText(pop.text, px, py, popupTextPaint)
    }

    // 9. Crash flash overlay
    if (engine.crashFlash > 0.01f) {
        drawRect(
            color = Color(0xFFEF4444).copy(alpha = engine.crashFlash * 0.42f),
            size = size
        )
    }

    drawContext.canvas.restore()
}

private fun DrawScope.drawSky(w: Float, horizonY: Float, mode: GameMode, time: Float) {
    val colors = when (mode) {
        GameMode.EASY -> listOf(Color(0xFF0A2438), Color(0xFF0E4D64), Color(0xFF38BDF8))
        GameMode.NORMAL -> listOf(Color(0xFF0E1430), Color(0xFF2B2150), Color(0xFFFF8C3A))
        GameMode.HARD -> listOf(Color(0xFF1A0918), Color(0xFF59142B), Color(0xFFEF4444))
        GameMode.CREATIVE -> listOf(Color(0xFF160B35), Color(0xFF4C1D95), Color(0xFFD946EF))
    }
    drawRect(
        brush = Brush.verticalGradient(colors, startY = 0f, endY = horizonY + 40f),
        size = Size(w, horizonY + 40f)
    )

    // Glowing sunset / energy orb at horizon
    val orbColor = when (mode) {
        GameMode.EASY -> Color(0xFFBAE6FD)
        GameMode.NORMAL -> Color(0xFFFFD54F)
        GameMode.HARD -> Color(0xFFFF7A1A)
        GameMode.CREATIVE -> Color(0xFF00E5FF)
    }
    val orbRadius = w * 0.14f + sin(time * 2f) * 3f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(orbColor.copy(alpha = 0.85f), orbColor.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(w * 0.5f, horizonY - 8f),
            radius = orbRadius * 2.2f
        ),
        radius = orbRadius * 2.2f,
        center = Offset(w * 0.5f, horizonY - 8f)
    )
    drawCircle(
        color = orbColor.copy(alpha = 0.9f),
        radius = orbRadius * 0.6f,
        center = Offset(w * 0.5f, horizonY - 4f)
    )
}

private fun DrawScope.drawSkyline(w: Float, horizonY: Float, scroll: Float, mode: GameMode) {
    val towerColor = when (mode) {
        GameMode.EASY -> Color(0xFF0C2233)
        GameMode.NORMAL -> Color(0xFF161B38)
        GameMode.HARD -> Color(0xFF210E1F)
        GameMode.CREATIVE -> Color(0xFF1E1145)
    }
    val windowColor = if (mode.isCreative) MetroCyan.copy(alpha = 0.55f) else Color(0xFFFFD54F).copy(alpha = 0.48f)

    // Three sleek curved towers reminiscent of Baku's skyline silhouette + flanking skyscrapers
    val heights = listOf(0.32f, 0.52f, 0.40f, 0.72f, 0.92f, 0.68f, 0.46f, 0.60f, 0.36f)
    val slotW = w / heights.size
    heights.forEachIndexed { i, hf ->
        val bh = horizonY * hf * 0.78f
        val bx = i * slotW + 2f
        val bw = slotW - 4f
        drawRoundRect(
            color = towerColor,
            topLeft = Offset(bx, horizonY - bh + 8f),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(if (i in 3..5) bw * 0.45f else 6f, if (i in 3..5) bw * 0.45f else 6f)
        )
        // Lit windows
        val cols = 2
        val rows = (bh / 18f).toInt().coerceIn(2, 7)
        for (r in 1 until rows) {
            for (c in 0 until cols) {
                if ((i * 7 + r * 3 + c + (scroll * 0.2f).toInt()) % 3 != 0) {
                    drawRect(
                        color = windowColor,
                        topLeft = Offset(bx + bw * (0.22f + c * 0.38f), horizonY - bh + 18f + r * 14f),
                        size = Size(bw * 0.16f, 5f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawTrackAndWalls(
    w: Float,
    h: Float,
    horizonY: Float,
    bottomY: Float,
    vanishX: Float,
    engine: GameEngine
) {
    val topHalf = w * 0.042f
    val botHalf = w * 0.49f

    // Ground side embankments (dark concrete + subtle colored bounce)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1A223A), Color(0xFF0E1424)),
            startY = horizonY,
            endY = h
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )

    // Gravel / Asphalt trackbed trapezoid
    val bedPath = Path().apply {
        moveTo(vanishX - topHalf * 1.15f, horizonY)
        lineTo(vanishX + topHalf * 1.15f, horizonY)
        lineTo(vanishX + botHalf * 1.12f, bottomY)
        lineTo(vanishX - botHalf * 1.12f, bottomY)
        close()
    }
    drawPath(
        path = bedPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1E2640), Color(0xFF283252), Color(0xFF161D31)),
            startY = horizonY,
            endY = bottomY
        )
    )

    // Moving sleepers / railway ties
    val numSleepers = 16
    val scrollFrac = engine.worldScroll % 1f
    for (i in 0 until numSleepers) {
        val z = ((i.toFloat() - scrollFrac) / numSleepers).coerceIn(0f, 1f)
        val s = (1f - z).pow(1.95f)
        val y = horizonY + (bottomY - horizonY) * s * 0.87f
        val hw = w * (0.042f + s * 0.44f) * 1.04f
        val thickness = (2f + s * 10f)
        drawLine(
            color = Color(0xFF3A435E).copy(alpha = 0.72f),
            start = Offset(vanishX - hw, y),
            end = Offset(vanishX + hw, y),
            strokeWidth = thickness
        )
    }

    // 3 lane metallic rails (2 rails per lane)
    val railOffsets = listOf(-0.88f, -0.44f, -0.22f, 0.22f, 0.44f, 0.88f)
    for (ro in railOffsets) {
        drawLine(
            color = if (engine.mode.isCreative) MetroCyan.copy(alpha = 0.8f) else Color(0xFFCBD5E1),
            start = Offset(vanishX + topHalf * ro, horizonY),
            end = Offset(vanishX + botHalf * ro, bottomY),
            strokeWidth = 3.2f
        )
    }

    // Outer glowing curb stripes
    val curbColor = engine.mode.accent
    drawLine(
        color = curbColor.copy(alpha = 0.85f),
        start = Offset(vanishX - topHalf * 1.12f, horizonY),
        end = Offset(vanishX - botHalf * 1.10f, bottomY),
        strokeWidth = 7f
    )
    drawLine(
        color = curbColor.copy(alpha = 0.85f),
        start = Offset(vanishX + topHalf * 1.12f, horizonY),
        end = Offset(vanishX + botHalf * 1.10f, bottomY),
        strokeWidth = 7f
    )

    // Moving side overhead light poles
    val numPoles = 6
    val poleScroll = (engine.worldScroll * 0.4f) % 1f
    for (i in 0 until numPoles) {
        val z = ((i.toFloat() - poleScroll) / numPoles).coerceIn(0.02f, 0.99f)
        val s = (1f - z).pow(1.95f)
        val yBase = horizonY + (bottomY - horizonY) * s * 0.87f
        val hw = w * (0.042f + s * 0.44f) * 1.18f
        val poleH = (16f + s * h * 0.22f)
        val strokeW = 2f + s * 7f
        // Left pole
        drawLine(Color(0xFF0F172A), Offset(vanishX - hw, yBase), Offset(vanishX - hw, yBase - poleH), strokeW)
        drawCircle(curbColor.copy(alpha = 0.9f), 3f + s * 6f, Offset(vanishX - hw + 6f * s, yBase - poleH))
        // Right pole
        drawLine(Color(0xFF0F172A), Offset(vanishX + hw, yBase), Offset(vanishX + hw, yBase - poleH), strokeW)
        drawCircle(curbColor.copy(alpha = 0.9f), 3f + s * 6f, Offset(vanishX + hw - 6f * s, yBase - poleH))
    }
}

private fun DrawScope.drawObstacle(
    obs: WorldObstacle,
    projectX: (Float, Float) -> Float,
    projectY: (Float) -> Float,
    projectScale: (Float) -> Float,
    trackHalfWidthAt: (Float) -> Float,
    runTime: Float
) {
    val sFront = projectScale(obs.z)
    val sBack = projectScale(obs.z + obs.lengthZ)
    val fx = projectX(obs.lane.toFloat(), obs.z)
    val fy = projectY(obs.z)
    val bx = projectX(obs.lane.toFloat(), obs.z + obs.lengthZ)
    val by = projectY(obs.z + obs.lengthZ)

    val fw = trackHalfWidthAt(obs.z) * 0.52f
    val bw = trackHalfWidthAt(obs.z + obs.lengthZ) * 0.52f

    when (obs.kind) {
        ObstacleKind.TRAIN_STATIONARY, ObstacleKind.TRAIN_MOVING -> {
            val isMoving = obs.kind == ObstacleKind.TRAIN_MOVING
            val trainHFront = fw * 1.48f
            val trainHBack = bw * 1.48f

            val bodyColor = when {
                isMoving -> Color(0xFFE11D48)
                obs.colorVariant == 0 -> Color(0xFF0284C7)
                obs.colorVariant == 1 -> Color(0xFFEA580C)
                else -> Color(0xFF4F46E5)
            }
            val stripeColor = when {
                isMoving -> CoinGold
                obs.colorVariant == 0 -> MetroCyan
                obs.colorVariant == 1 -> Color(0xFFFFD54F)
                else -> Color(0xFF00E5FF)
            }

            // Ground shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.42f),
                topLeft = Offset(fx - fw * 0.62f, fy - 4f * sFront),
                size = Size(fw * 1.24f, 16f * sFront)
            )

            // Roof top trapezoid (3D depth!)
            val roofPath = Path().apply {
                moveTo(fx - fw * 0.5f, fy - trainHFront)
                lineTo(fx + fw * 0.5f, fy - trainHFront)
                lineTo(bx + bw * 0.5f, by - trainHBack)
                lineTo(bx - bw * 0.5f, by - trainHBack)
                close()
            }
            drawPath(roofPath, color = bodyColor.copy(alpha = 0.72f))

            // Side face if off-center
            if (obs.lane != 1) {
                val sidePath = Path().apply {
                    if (obs.lane == 0) {
                        moveTo(fx + fw * 0.5f, fy)
                        lineTo(fx + fw * 0.5f, fy - trainHFront)
                        lineTo(bx + bw * 0.5f, by - trainHBack)
                        lineTo(bx + bw * 0.5f, by)
                    } else {
                        moveTo(fx - fw * 0.5f, fy)
                        lineTo(fx - fw * 0.5f, fy - trainHFront)
                        lineTo(bx - bw * 0.5f, by - trainHBack)
                        lineTo(bx - bw * 0.5f, by)
                    }
                    close()
                }
                drawPath(sidePath, color = bodyColor.copy(alpha = 0.85f))
            }

            // Front face
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(bodyColor, bodyColor.copy(red = bodyColor.red * 0.7f, green = bodyColor.green * 0.7f, blue = bodyColor.blue * 0.7f))),
                topLeft = Offset(fx - fw * 0.5f, fy - trainHFront),
                size = Size(fw, trainHFront),
                cornerRadius = CornerRadius(14f * sFront, 14f * sFront)
            )

            // Accent stripe across front
            drawRect(
                color = stripeColor,
                topLeft = Offset(fx - fw * 0.48f, fy - trainHFront * 0.42f),
                size = Size(fw * 0.96f, trainHFront * 0.12f)
            )

            // Windshield
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A5F))),
                topLeft = Offset(fx - fw * 0.39f, fy - trainHFront * 0.88f),
                size = Size(fw * 0.78f, trainHFront * 0.38f),
                cornerRadius = CornerRadius(10f * sFront, 10f * sFront)
            )
            // Windshield reflection
            drawLine(
                color = Color.White.copy(alpha = 0.35f),
                start = Offset(fx - fw * 0.28f, fy - trainHFront * 0.82f),
                end = Offset(fx - fw * 0.08f, fy - trainHFront * 0.56f),
                strokeWidth = (4f * sFront).coerceAtLeast(1.5f)
            )

            // Headlights
            val lightColor = if (isMoving) {
                if ((runTime * 10f).toInt() % 2 == 0) Color(0xFFFFF59D) else Color(0xFFFFFFFF)
            } else {
                Color(0xFFBAE6FD)
            }
            val lightR = (fw * 0.085f).coerceAtLeast(2.5f)
            if (isMoving) {
                drawCircle(CoinGold.copy(alpha = 0.35f), lightR * 2.4f, Offset(fx - fw * 0.30f, fy - trainHFront * 0.18f))
                drawCircle(CoinGold.copy(alpha = 0.35f), lightR * 2.4f, Offset(fx + fw * 0.30f, fy - trainHFront * 0.18f))
            }
            drawCircle(lightColor, lightR, Offset(fx - fw * 0.30f, fy - trainHFront * 0.18f))
            drawCircle(lightColor, lightR, Offset(fx + fw * 0.30f, fy - trainHFront * 0.18f))

            // Warning chevron on moving express train
            if (isMoving) {
                drawRoundRect(
                    color = CoinGold,
                    topLeft = Offset(fx - fw * 0.22f, fy - trainHFront * 0.99f),
                    size = Size(fw * 0.44f, trainHFront * 0.09f),
                    cornerRadius = CornerRadius(4f * sFront, 4f * sFront)
                )
            }
        }

        ObstacleKind.BARRIER_LOW -> {
            val bh = fw * 0.52f
            val legW = (fw * 0.09f).coerceAtLeast(2f)
            // Legs
            drawRect(Color(0xFFCBD5E1), Offset(fx - fw * 0.44f, fy - bh), Size(legW, bh))
            drawRect(Color(0xFFCBD5E1), Offset(fx + fw * 0.44f - legW, fy - bh), Size(legW, bh))
            // Crossbar
            drawRoundRect(
                color = Color(0xFFEA580C),
                topLeft = Offset(fx - fw * 0.52f, fy - bh),
                size = Size(fw * 1.04f, bh * 0.46f),
                cornerRadius = CornerRadius(6f * sFront, 6f * sFront)
            )
            // White caution stripes
            for (k in 0..2) {
                drawRect(
                    color = Color.White,
                    topLeft = Offset(fx - fw * 0.38f + k * fw * 0.30f, fy - bh + 2f),
                    size = Size(fw * 0.14f, bh * 0.40f)
                )
            }
        }

        ObstacleKind.BARRIER_HIGH -> {
            val totalH = fw * 1.25f
            val panelH = fw * 0.46f
            val legW = (fw * 0.085f).coerceAtLeast(2f)
            // Tall side posts
            drawRect(Color(0xFF94A3B8), Offset(fx - fw * 0.49f, fy - totalH), Size(legW, totalH))
            drawRect(Color(0xFF94A3B8), Offset(fx + fw * 0.49f - legW, fy - totalH), Size(legW, totalH))
            // Elevated overhead board (roll under!)
            drawRoundRect(
                color = Color(0xFFEF4444),
                topLeft = Offset(fx - fw * 0.54f, fy - totalH),
                size = Size(fw * 1.08f, panelH),
                cornerRadius = CornerRadius(8f * sFront, 8f * sFront)
            )
            // Yellow arrow bar pointing down
            drawRect(
                color = CoinGold,
                topLeft = Offset(fx - fw * 0.44f, fy - totalH + panelH * 0.68f),
                size = Size(fw * 0.88f, panelH * 0.22f)
            )
            // Downward triangle hint
            val tri = Path().apply {
                moveTo(fx - fw * 0.16f, fy - totalH + panelH * 0.22f)
                lineTo(fx + fw * 0.16f, fy - totalH + panelH * 0.22f)
                lineTo(fx, fy - totalH + panelH * 0.58f)
                close()
            }
            drawPath(tri, Color.White)
        }
    }
}

private fun DrawScope.drawCoin(
    cx: Float,
    cy: Float,
    groundY: Float,
    radius: Float,
    spinPhase: Float,
    scale: Float
) {
    val spinX = (cos(spinPhase * 4.5f).let { if (kotlin.math.abs(it) < 0.25f) 0.25f else kotlin.math.abs(it) })
    // Subtle ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(cx - radius * 0.6f, groundY - radius * 0.16f),
        size = Size(radius * 1.2f, radius * 0.34f)
    )
    // Outer glow
    drawCircle(
        color = CoinGold.copy(alpha = 0.28f),
        radius = radius * 1.25f,
        center = Offset(cx, cy)
    )
    // Coin body
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), CoinGold, CoinGoldDeep)),
        topLeft = Offset(cx - radius * spinX, cy - radius),
        size = Size(radius * 2f * spinX, radius * 2f)
    )
    // Inner rim
    if (scale > 0.22f) {
        drawOval(
            color = Color(0xFFB45309).copy(alpha = 0.6f),
            topLeft = Offset(cx - radius * spinX * 0.68f, cy - radius * 0.68f),
            size = Size(radius * 1.36f * spinX, radius * 1.36f),
            style = Stroke(width = 2.2f * scale)
        )
    }
}

private fun DrawScope.drawPowerUpToken(
    cx: Float,
    cy: Float,
    groundY: Float,
    radius: Float,
    type: BoosterType,
    time: Float
) {
    // Shadow
    drawOval(
        color = type.accent.copy(alpha = 0.35f),
        topLeft = Offset(cx - radius * 0.7f, groundY - radius * 0.2f),
        size = Size(radius * 1.4f, radius * 0.4f)
    )
    // Outer pulsing halo
    val pulse = 1.2f + sin(time * 7f) * 0.15f
    drawCircle(
        color = type.accent.copy(alpha = 0.32f),
        radius = radius * pulse,
        center = Offset(cx, cy)
    )
    // Badge orb
    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, type.accent)),
        radius = radius,
        center = Offset(cx, cy)
    )
    // White ring
    drawCircle(
        color = Color.White,
        radius = radius * 0.88f,
        center = Offset(cx, cy),
        style = Stroke(width = 3f)
    )
    // Distinct center symbol glyph
    val sym = when (type) {
        BoosterType.MAGNET -> "U"
        BoosterType.JETPACK -> "▲"
        BoosterType.MULTIPLIER -> "2X"
        BoosterType.SUPER_SHOES -> "⚡"
        BoosterType.SHIELD -> "◆"
    }
    popupTextPaint.textSize = (radius * 0.95f).coerceAtLeast(14f)
    popupTextPaint.color = android.graphics.Color.rgb(15, 23, 42)
    drawContext.canvas.nativeCanvas.drawText(sym, cx, cy + radius * 0.32f, popupTextPaint)
}

private fun DrawScope.drawPlayerRunner(
    cx: Float,
    groundY: Float,
    liftPx: Float,
    engine: GameEngine,
    w: Float
) {
    val c = engine.character
    val s = (w / 1080f).coerceIn(0.65f, 1.35f) * 1.25f
    val py = groundY - liftPx
    val runCycle = engine.runTime * 15f
    val isInAir = engine.playerY > 0.05f
    val isRolling = engine.isRolling
    val laneTilt = ((engine.targetLane - engine.lanePos) * 16f).coerceIn(-18f, 18f)

    // Blink softly during post-save invincibility
    if (engine.invincibleTimer > 0f && (engine.runTime * 18f).toInt() % 2 == 0) {
        return
    }

    // Ground shadow
    val shadowScale = (1f - engine.playerY * 0.45f).coerceIn(0.35f, 1f)
    drawOval(
        color = Color.Black.copy(alpha = 0.45f * shadowScale),
        topLeft = Offset(cx - 42f * s * shadowScale, groundY - 10f * s),
        size = Size(84f * s * shadowScale, 20f * s * shadowScale)
    )

    // Shield bubble
    if (engine.shieldTimer > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.Transparent, Color(0xFF7C4DFF).copy(alpha = 0.42f)),
                center = Offset(cx, py - 68f * s),
                radius = 96f * s
            ),
            radius = 96f * s,
            center = Offset(cx, py - 68f * s)
        )
        drawCircle(
            color = Color(0xFFA78BFA).copy(alpha = 0.85f),
            radius = 94f * s,
            center = Offset(cx, py - 68f * s),
            style = Stroke(width = 4f * s)
        )
    }

    // Magnet aura rings
    if (engine.magnetTimer > 0f) {
        val r = 60f * s + (engine.runTime * 90f % 60f) * s
        val a = (1f - ((engine.runTime * 90f % 60f) / 60f)).coerceIn(0f, 0.7f)
        drawCircle(
            color = Color(0xFFFF5252).copy(alpha = a),
            radius = r,
            center = Offset(cx, py - 70f * s),
            style = Stroke(width = 3.5f * s)
        )
    }

    rotate(degrees = laneTilt, pivot = Offset(cx, py - 45f * s)) {
        // Active hoverboard underneath feet
        if (engine.hoverboardTimer > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(ModeCreativeColor, MetroCyan)),
                topLeft = Offset(cx - 46f * s, py - 14f * s),
                size = Size(92f * s, 18f * s),
                cornerRadius = CornerRadius(10f * s, 10f * s)
            )
            drawCircle(MetroCyan.copy(alpha = 0.75f), 14f * s, Offset(cx - 32f * s, py + 4f * s))
            drawCircle(ModeCreativeColor.copy(alpha = 0.75f), 14f * s, Offset(cx + 32f * s, py + 4f * s))
        }

        // Jetpack flames
        if (engine.jetpackTimer > 0f) {
            val flameH = (32f + sin(engine.runTime * 38f) * 14f) * s
            drawOval(StreetAmber, Offset(cx - 30f * s, py - 34f * s), Size(18f * s, flameH))
            drawOval(StreetAmber, Offset(cx + 12f * s, py - 34f * s), Size(18f * s, flameH))
            drawOval(CoinGold, Offset(cx - 26f * s, py - 34f * s), Size(10f * s, flameH * 0.65f))
            drawOval(CoinGold, Offset(cx + 16f * s, py - 34f * s), Size(10f * s, flameH * 0.65f))
        }

        if (isRolling) {
            // Compact tucked rolling pose
            drawCircle(c.jacketColor, 34f * s, Offset(cx, py - 36f * s))
            drawCircle(c.accentColor, 20f * s, Offset(cx, py - 36f * s))
            drawCircle(c.shoeColor, 12f * s, Offset(cx - 22f * s, py - 18f * s))
            drawCircle(c.shoeColor, 12f * s, Offset(cx + 22f * s, py - 18f * s))
        } else {
            val legSwing = if (isInAir) 16f * s else sin(runCycle) * 18f * s
            val bob = if (isInAir) 0f else kotlin.math.abs(cos(runCycle)) * 6f * s

            // Left leg & sneaker
            drawRoundRect(
                color = c.pantsColor,
                topLeft = Offset(cx - 24f * s, py - 52f * s - bob + legSwing * 0.4f),
                size = Size(19f * s, 44f * s),
                cornerRadius = CornerRadius(9f * s, 9f * s)
            )
            drawRoundRect(
                color = if (engine.superShoesTimer > 0f) MetroCyan else c.shoeColor,
                topLeft = Offset(cx - 28f * s, py - 16f * s - bob + legSwing * 0.55f),
                size = Size(25f * s, 16f * s),
                cornerRadius = CornerRadius(7f * s, 7f * s)
            )

            // Right leg & sneaker
            drawRoundRect(
                color = c.pantsColor,
                topLeft = Offset(cx + 5f * s, py - 52f * s - bob - legSwing * 0.4f),
                size = Size(19f * s, 44f * s),
                cornerRadius = CornerRadius(9f * s, 9f * s)
            )
            drawRoundRect(
                color = if (engine.superShoesTimer > 0f) MetroCyan else c.shoeColor,
                topLeft = Offset(cx + 3f * s, py - 16f * s - bob - legSwing * 0.55f),
                size = Size(25f * s, 16f * s),
                cornerRadius = CornerRadius(7f * s, 7f * s)
            )

            // Jetpack pack on back
            if (engine.jetpackTimer > 0f) {
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(cx - 32f * s, py - 96f * s - bob),
                    size = Size(64f * s, 54f * s),
                    cornerRadius = CornerRadius(12f * s, 12f * s)
                )
            }

            // Torso jacket (facing away down the track!)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(c.bodyColor, c.jacketColor)),
                topLeft = Offset(cx - 29f * s, py - 102f * s - bob),
                size = Size(58f * s, 56f * s),
                cornerRadius = CornerRadius(14f * s, 14f * s)
            )
            // Center back racing stripe
            drawRoundRect(
                color = c.accentColor,
                topLeft = Offset(cx - 7f * s, py - 98f * s - bob),
                size = Size(14f * s, 48f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s)
            )

            // Arms swinging
            val armSwing = if (isInAir) -24f * s else sin(runCycle + PI.toFloat()) * 16f * s
            drawRoundRect(
                color = c.jacketColor,
                topLeft = Offset(cx - 44f * s, py - 96f * s - bob + armSwing * 0.4f),
                size = Size(15f * s, 42f * s),
                cornerRadius = CornerRadius(7f * s, 7f * s)
            )
            drawRoundRect(
                color = c.jacketColor,
                topLeft = Offset(cx + 29f * s, py - 96f * s - bob - armSwing * 0.4f),
                size = Size(15f * s, 42f * s),
                cornerRadius = CornerRadius(7f * s, 7f * s)
            )

            // Head & stylish cap seen from behind
            drawCircle(c.skinColor, 22f * s, Offset(cx, py - 122f * s - bob))
            drawCircle(c.hairColor, 23f * s, Offset(cx, py - 127f * s - bob))
            drawRoundRect(
                color = c.accentColor,
                topLeft = Offset(cx - 23f * s, py - 128f * s - bob),
                size = Size(46f * s, 10f * s),
                cornerRadius = CornerRadius(5f * s, 5f * s)
            )
        }
    }
}
