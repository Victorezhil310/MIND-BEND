package com.mindbend.optical.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import com.mindbend.optical.game.model.GameEngine
import com.mindbend.optical.game.model.GameMode
import com.mindbend.optical.game.model.GameState
import com.mindbend.optical.game.model.MindBendTwist
import com.mindbend.optical.game.model.MindBendUiState
import com.mindbend.optical.game.model.OpticalIllusionType
import com.mindbend.optical.game.model.OpticalTexture
import com.mindbend.optical.game.model.TrackGeometry
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

@Composable
fun OpticalIllusionCanvas(
    uiState: MindBendUiState,
    onTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (onTap != null && uiState.gameState == GameState.PLAYING) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(onTap = { onTap() })
                    }
                } else Modifier
            )
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val cfg = uiState.stageConfig
        val primary = if (uiState.useCustomPalette) uiState.colorPalette.primary else cfg.primary
        val secondary = if (uiState.useCustomPalette) uiState.colorPalette.secondary else cfg.secondary
        val accent = if (uiState.useCustomPalette) uiState.colorPalette.accent else cfg.accent
        val bgColor = if (uiState.invertFlash > 0.25f) Color(0xFFF2F6FF) else uiState.colorPalette.background

        val shakeX = if (uiState.screenShake > 0f) (Random.nextFloat() - 0.5f) * uiState.screenShake * 2f else 0f
        val shakeY = if (uiState.screenShake > 0f) (Random.nextFloat() - 0.5f) * uiState.screenShake * 2f else 0f

        withTransform({
            translate(left = shakeX, top = shakeY)
        }) {
            drawRect(color = bgColor, topLeft = Offset(-30f, -30f), size = Size(size.width + 60f, size.height + 60f))

            // 1. Hyperspace Starfield Warp
            val maxSpan = max(size.width, size.height) * 0.72f
            for (st in uiState.stars) {
                val d = st.dist * maxSpan
                val sx = center.x + cos(st.angle.toDouble()).toFloat() * d
                val sy = center.y + sin(st.angle.toDouble()).toFloat() * d
                drawCircle(
                    color = primary.copy(alpha = (st.dist * 0.8f).coerceAtMost(0.75f)),
                    radius = st.size * (0.5f + st.dist),
                    center = Offset(sx, sy)
                )
            }

            // 2. Optical Illusion Field
            withTransform({
                rotate(degrees = uiState.cameraAngleDeg * 0.55f, pivot = center)
            }) {
                when (cfg.illusion) {
                    OpticalIllusionType.PENROSE_TRIANGLE -> drawPenroseIllusion(center, uiState, primary, secondary)
                    OpticalIllusionType.FRASER_SPIRAL -> drawFraserIllusion(center, uiState, primary, secondary)
                    OpticalIllusionType.CAFE_WALL -> drawCafeWallIllusion(center, uiState, primary, secondary)
                    OpticalIllusionType.MOIRE_SPEEDWAY -> drawMoireIllusion(center, uiState, primary, secondary)
                    OpticalIllusionType.HERMANN_GRID -> drawHermannIllusion(center, uiState, primary, secondary, accent)
                    OpticalIllusionType.AMES_ROOM -> drawAmesIllusion(center, uiState, primary, secondary, accent)
                    OpticalIllusionType.INFINITY_TUBE -> drawInfinityTubeIllusion(center, uiState, primary, secondary)
                    OpticalIllusionType.OUCHI_DRIFT -> drawOuchiIllusion(center, uiState, primary, secondary)
                    OpticalIllusionType.KALEIDOSCOPE_VOID -> drawKaleidoscopeIllusion(center, uiState, primary, secondary)
                    OpticalIllusionType.PRISM_VOID -> drawPrismVoidIllusion(center, uiState)
                    OpticalIllusionType.ZOLLNER_WARP -> drawZollnerIllusion(center, uiState, primary, secondary)
                    OpticalIllusionType.EBBINGHAUS_PULSE -> drawEbbinghausIllusion(center, uiState, primary, secondary, accent)
                    OpticalIllusionType.SACRED_TORUS -> drawSacredTorusIllusion(center, uiState, primary, secondary, accent)
                    OpticalIllusionType.NEON_MANDALA -> drawNeonMandalaIllusion(center, uiState, primary, secondary, accent)
                    OpticalIllusionType.CHROMA_CHECKER -> drawChromaCheckerIllusion(center, uiState, primary, secondary)
                    OpticalIllusionType.GRAVITY_WELL -> drawGravityWellIllusion(center, uiState, primary, secondary, accent)
                }
            }

            val trackRadius = size.minDimension * 0.30f

            // 2b. Procedural Optical Texture Overlay
            drawOpticalTexture(center, trackRadius, uiState, primary, secondary, accent)

            // 2b2. Center 3D Wireframe Tesseract Core + Beat Resonance Pulse
            drawCenterTesseractCore(center, trackRadius, uiState, primary, secondary, accent)

            // 2c. Hyperspace Speed Streaks at high combo
            if (uiState.multiplier >= 4) {
                val count = min(26, uiState.multiplier * 2)
                for (i in 0 until count) {
                    val a = (2.0 * PI * i / count) + uiState.timeSec * 0.5
                    val inner = trackRadius * 1.25f
                    val outer = trackRadius * (1.55f + 0.3f * sin((uiState.timeSec * 8f + i).toDouble()).toFloat())
                    drawLine(
                        color = (if (i % 2 == 0) primary else accent).copy(alpha = 0.22f),
                        start = Offset(center.x + cos(a).toFloat() * inner, center.y + sin(a).toFloat() * inner),
                        end = Offset(center.x + cos(a).toFloat() * outer, center.y + sin(a).toFloat() * outer),
                        strokeWidth = 2.5f
                    )
                }
            }

            // 3. Chromatic RGB Split Pass on Track
            if (uiState.chromaFlash > 0.04f) {
                val split = uiState.chromaFlash * 14f
                drawTrackAndGates(center, trackRadius, uiState, Color(0xFF00E5FF), Color(0xFF00E5FF), Color(0xFF00E5FF), offsetX = -split, alphaMul = uiState.chromaFlash * 0.65f, isGhostPass = true)
                drawTrackAndGates(center, trackRadius, uiState, Color(0xFFFF007A), Color(0xFFFF007A), Color(0xFFFF007A), offsetX = split, alphaMul = uiState.chromaFlash * 0.65f, isGhostPass = true)
            }

            // 4. Main Track, Phase Gates, Trail & Prism Orb
            drawTrackAndGates(center, trackRadius, uiState, primary, secondary, accent, offsetX = 0f, alphaMul = 1f, isGhostPass = false)

            // 5. Shockwaves & Particles
            drawEffects(uiState)

            // 6. Stage Warp Portal Flash
            if (uiState.portalFlash > 0.02f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = uiState.portalFlash * 0.65f),
                            primary.copy(alpha = uiState.portalFlash * 0.3f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = max(size.width, size.height) * 0.65f
                    ),
                    radius = max(size.width, size.height) * 0.65f,
                    center = center
                )
            }
        }
    }
}

private fun DrawScope.drawTrackAndGates(
    center: Offset,
    trackRadius: Float,
    uiState: MindBendUiState,
    primary: Color,
    secondary: Color,
    accent: Color,
    offsetX: Float,
    alphaMul: Float,
    isGhostPass: Boolean
) {
    val cfg = uiState.stageConfig
    val isTroxler = cfg.twists.contains(MindBendTwist.TROXLER)
    val troxlerAlpha = if (isTroxler) {
        0.18f + 0.52f * (0.5f + 0.5f * sin((uiState.timeSec * 2.2f).toDouble()).toFloat())
    } else 0.78f

    withTransform({
        translate(left = center.x + offsetX, top = center.y)
        rotate(degrees = uiState.cameraAngleDeg, pivot = Offset.Zero)
        scale(scaleX = uiState.cameraScale, scaleY = uiState.cameraScale, pivot = Offset.Zero)
    }) {
        val rings = if (cfg.track == TrackGeometry.DUAL_RING) listOf(0, 1) else listOf(0)
        for (ringIdx in rings) {
            val path = Path()
            val steps = 100
            for (i in 0..steps) {
                val pt = GameEngine.evaluateTrackPoint(cfg.track, i.toFloat() / steps, trackRadius, ringIdx, uiState.timeSec)
                if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }
            path.close()

            val ringColor = if (ringIdx == 0) primary else secondary
            drawPath(
                path = path,
                color = ringColor.copy(alpha = (troxlerAlpha * 0.25f * alphaMul).coerceIn(0f, 1f)),
                style = Stroke(width = 22f)
            )
            drawPath(
                path = path,
                color = ringColor.copy(alpha = (troxlerAlpha * alphaMul).coerceIn(0f, 1f)),
                style = Stroke(width = 5f)
            )
        }

        if (!isGhostPass) {
            // Phase Gates (plus preview gates on START so live game is visible immediately)
            val gatesToDraw = if (uiState.gameState == GameState.PLAYING) {
                uiState.gates
            } else if (uiState.gameState == GameState.START) {
                listOf(
                    com.mindbend.optical.game.model.PhaseGate(0.25f, 0, isDecoy = false, isPolarityFlip = false, width = 0.085f),
                    com.mindbend.optical.game.model.PhaseGate(
                        0.75f,
                        if (cfg.track == TrackGeometry.DUAL_RING) 1 else 0,
                        isDecoy = false,
                        isPolarityFlip = cfg.twists.contains(MindBendTwist.REVERSE),
                        width = 0.085f
                    )
                )
            } else emptyList()

            if (gatesToDraw.isNotEmpty()) {
                for (g in gatesToDraw) {
                    val gatePath = Path()
                    val samples = 14
                    for (i in 0..samples) {
                        val gt = g.t - g.width + (2f * g.width * i) / samples
                        val pt = GameEngine.evaluateTrackPoint(cfg.track, gt, trackRadius, g.ring, uiState.timeSec)
                        if (i == 0) gatePath.moveTo(pt.x, pt.y) else gatePath.lineTo(pt.x, pt.y)
                    }

                    if (g.isDecoy) {
                        drawPath(
                            path = gatePath,
                            color = Color(0xFFFF3C6E).copy(alpha = 0.75f),
                            style = Stroke(
                                width = 8f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                            )
                        )
                    } else {
                        val gateColor = if (g.isPolarityFlip) secondary else accent
                        drawPath(
                            path = gatePath,
                            color = gateColor.copy(alpha = 0.35f),
                            style = Stroke(width = 26f, cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = gatePath,
                            color = gateColor,
                            style = Stroke(width = 13f, cap = StrokeCap.Round)
                        )

                        val centerPt = GameEngine.evaluateTrackPoint(cfg.track, g.t, trackRadius, g.ring, uiState.timeSec)
                        val pulseR = 12f + sin((uiState.timeSec * 10f).toDouble()).toFloat() * 4f
                        drawCircle(color = Color.White, radius = 6f, center = centerPt)
                        drawCircle(color = gateColor, radius = pulseR, center = centerPt, style = Stroke(width = 3.5f))
                    }
                }
            }

            // Kaleidoscope mirror echoes
            if (uiState.gameState == GameState.PLAYING && cfg.twists.contains(MindBendTwist.KALEIDOSCOPE)) {
                val orbLocal = GameEngine.evaluateTrackPoint(cfg.track, uiState.orbT, trackRadius, uiState.orbRing, uiState.timeSec)
                for (m in 1 until 4) {
                    rotate(degrees = 90f * m, pivot = Offset.Zero) {
                        drawCircle(color = secondary.copy(alpha = 0.28f), radius = 14f, center = orbLocal)
                    }
                }
            }

            // Plasma Ribbon Trail
            val trailPts = uiState.trail
            if (trailPts.size > 1) {
                for (i in 1 until trailPts.size) {
                    val prev = trailPts[i - 1]
                    val curr = trailPts[i]
                    if (curr.life <= 0f) continue
                    val p1 = GameEngine.evaluateTrackPoint(cfg.track, prev.t, trackRadius, prev.ring, uiState.timeSec)
                    val p2 = GameEngine.evaluateTrackPoint(cfg.track, curr.t, trackRadius, curr.ring, uiState.timeSec)
                    if (hypot((p2.x - p1.x).toDouble(), (p2.y - p1.y).toDouble()) < trackRadius * 0.8f) {
                        drawLine(
                            color = accent.copy(alpha = (curr.life * 0.65f).coerceIn(0f, 1f)),
                            start = p1,
                            end = p2,
                            strokeWidth = 16f * (i.toFloat() / trailPts.size),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Prism Orb
            val orbPos = GameEngine.evaluateTrackPoint(cfg.track, uiState.orbT, trackRadius, uiState.orbRing, uiState.timeSec)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent, secondary.copy(alpha = 0.7f), Color.Transparent),
                    center = orbPos,
                    radius = 52f
                ),
                radius = 52f,
                center = orbPos
            )
            drawCircle(color = Color.White, radius = 14f, center = orbPos)

            // Orbiting Combo Micro-Satellites (unlocks at 3x+ combo)
            if (uiState.gameState == GameState.PLAYING && uiState.multiplier >= 3) {
                val satCount = min(4, uiState.multiplier / 3)
                for (s in 0 until satCount) {
                    val sa = uiState.timeSec * 5.2f + (2f * PI.toFloat() * s) / satCount
                    val sx = orbPos.x + cos(sa.toDouble()).toFloat() * 28f
                    val sy = orbPos.y + sin(sa.toDouble()).toFloat() * 28f
                    drawCircle(color = accent, radius = 4.5f, center = Offset(sx, sy))
                }
            }

            // CPU AI Rival Orb, Plasma Trail & Quantum Energy Tether
            if (uiState.gameMode == GameMode.VS_CPU_AI) {
                val cpuTrailPts = uiState.cpuTrail
                if (cpuTrailPts.size > 1) {
                    for (i in 1 until cpuTrailPts.size) {
                        val prev = cpuTrailPts[i - 1]
                        val curr = cpuTrailPts[i]
                        if (curr.life <= 0f) continue
                        val p1 = GameEngine.evaluateTrackPoint(cfg.track, prev.t, trackRadius, prev.ring, uiState.timeSec)
                        val p2 = GameEngine.evaluateTrackPoint(cfg.track, curr.t, trackRadius, curr.ring, uiState.timeSec)
                        if (hypot((p2.x - p1.x).toDouble(), (p2.y - p1.y).toDouble()) < trackRadius * 0.8f) {
                            drawLine(
                                color = Color(0xFFFFAB00).copy(alpha = (curr.life * 0.55f).coerceIn(0f, 1f)),
                                start = p1,
                                end = p2,
                                strokeWidth = 12f * (i.toFloat() / cpuTrailPts.size),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                val cpuPos = GameEngine.evaluateTrackPoint(cfg.track, uiState.cpuT, trackRadius, uiState.cpuRing, uiState.timeSec)
                val gap = hypot((cpuPos.x - orbPos.x).toDouble(), (cpuPos.y - orbPos.y).toDouble()).toFloat()
                if (gap < trackRadius * 1.15f) {
                    drawLine(
                        color = Color(0xFFFFAB00).copy(alpha = ((1f - gap / (trackRadius * 1.15f)) * 0.6f).coerceIn(0f, 1f)),
                        start = orbPos,
                        end = cpuPos,
                        strokeWidth = 3.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFD54F), Color(0xFFFF3D00).copy(alpha = 0.7f), Color.Transparent),
                        center = cpuPos,
                        radius = 44f
                    ),
                    radius = 44f,
                    center = cpuPos
                )
                drawCircle(color = Color(0xFFFFF3E0), radius = 12f, center = cpuPos)
            }
        }
    }
}

private fun DrawScope.drawOpticalTexture(
    center: Offset,
    trackRadius: Float,
    uiState: MindBendUiState,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val t = uiState.timeSec
    when (uiState.stageConfig.texture) {
        OpticalTexture.SCANLINE_LATTICE -> {
            val offset = (t * 36f) % 14f
            var y = offset
            while (y < size.height) {
                drawLine(primary.copy(alpha = 0.055f), Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                y += 14f
            }
        }
        OpticalTexture.HEX_MESH -> {
            val hexR = 38f
            val h = hexR * sqrt(3f)
            val shift = sin((t * 0.6f).toDouble()).toFloat() * 18f
            var col = -1
            var x = -hexR
            while (x < size.width + hexR) {
                var y = if (col % 2 == 0) 0f else h * 0.5f
                while (y < size.height + h) {
                    val path = Path()
                    for (k in 0 until 6) {
                        val a = (PI / 3.0) * k
                        val px = x + shift + cos(a).toFloat() * (hexR * 0.6f)
                        val py = y + sin(a).toFloat() * (hexR * 0.6f)
                        if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    drawPath(path, primary.copy(alpha = 0.08f), style = Stroke(width = 1.5f))
                    y += h
                }
                x += hexR * 1.5f
                col++
            }
        }
        OpticalTexture.VORONOI_SHARD -> {
            rotate(degrees = (t * 6f) % 360f, pivot = center) {
                val maxR = max(size.width, size.height) * 0.78f
                for (i in 0 until 18) {
                    val a = (2.0 * PI * i) / 18.0
                    val r1 = trackRadius * (0.35f + 0.25f * sin((t + i).toDouble()).toFloat())
                    drawLine(
                        color = accent.copy(alpha = 0.09f),
                        start = Offset(center.x + cos(a).toFloat() * r1, center.y + sin(a).toFloat() * r1),
                        end = Offset(center.x + cos(a + 0.28).toFloat() * maxR, center.y + sin(a + 0.28).toFloat() * maxR),
                        strokeWidth = 2f
                    )
                }
            }
        }
        OpticalTexture.INTERFERENCE_GRID -> {
            rotate(degrees = sin((t * 0.7f).toDouble()).toFloat() * 10f, pivot = center) {
                val span = max(size.width, size.height) * 0.85f
                var x = -span
                while (x <= span) {
                    val wave = sin((t + x * 0.01f).toDouble()).toFloat() * 22f
                    drawLine(
                        color = secondary.copy(alpha = 0.07f),
                        start = Offset(center.x + x, center.y - span),
                        end = Offset(center.x + x + wave, center.y + span),
                        strokeWidth = 1.5f
                    )
                    x += 52f
                }
            }
        }
        OpticalTexture.RADIAL_MANDALA -> {
            for (ring in 1..6) {
                val rad = trackRadius * (0.45f + ring * 0.32f)
                drawCircle(primary.copy(alpha = 0.08f), radius = rad, center = center, style = Stroke(width = 1.5f))
            }
        }
    }
}

private fun DrawScope.drawEffects(uiState: MindBendUiState) {
    for (s in uiState.shockwaves) {
        val pt = Offset(s.nx * size.width, s.ny * size.height)
        drawCircle(
            color = s.color.copy(alpha = s.alpha),
            radius = s.radius,
            center = pt,
            style = Stroke(width = s.strokeWidth)
        )
    }
    for (p in uiState.particles) {
        val pt = Offset(p.nx * size.width, p.ny * size.height)
        drawCircle(
            color = p.color.copy(alpha = p.alpha),
            radius = p.radius,
            center = pt
        )
    }
}

private fun DrawScope.drawPenroseIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color) {
    val speedBoost = 1f + uiState.multiplier * 0.06f
    rotate(degrees = (uiState.timeSec * 20f * speedBoost) % 360f, pivot = center) {
        for (layer in 0 until 6) {
            val s = size.minDimension * (0.46f - layer * 0.065f)
            val path = Path()
            for (k in 0 until 3) {
                val a = (k * 2.0 * PI) / 3.0 - PI / 2.0
                val px = center.x + cos(a).toFloat() * s
                val py = center.y + sin(a).toFloat() * s
                if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(
                path = path,
                color = (if (layer % 2 == 0) primary else secondary).copy(alpha = 0.25f),
                style = Stroke(width = max(3f, 14f - layer * 2f))
            )
        }
    }
}

private fun DrawScope.drawFraserIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color) {
    val speedBoost = 1f + uiState.multiplier * 0.06f
    rotate(degrees = (-uiState.timeSec * 22f * speedBoost) % 360f, pivot = center) {
        val maxR = size.minDimension * 0.52f
        for (ring in 2..10) {
            val rad = maxR * (ring / 10f)
            val segs = ring * 6
            val col = (if (ring % 2 == 0) primary else secondary).copy(alpha = 0.32f)
            for (s in 0 until segs) {
                val a1 = (2.0 * PI * s) / segs
                val a2 = a1 + 0.38
                drawLine(
                    color = col,
                    start = Offset(center.x + cos(a1).toFloat() * (rad - 14f), center.y + sin(a1).toFloat() * (rad - 14f)),
                    end = Offset(center.x + cos(a2).toFloat() * (rad + 14f), center.y + sin(a2).toFloat() * (rad + 14f)),
                    strokeWidth = 3f
                )
            }
        }
    }
}

private fun DrawScope.drawCafeWallIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color) {
    val rows = 12
    val span = max(size.width, size.height) * 1.4f
    val rowH = span / rows
    val tileW = 86f
    val startY = center.y - span * 0.5f
    for (r in 0 until rows) {
        val y = startY + r * rowH
        val shift = sin((uiState.timeSec * 1.4f + r * 0.75f).toDouble()).toFloat() * 45f + (r % 2) * (tileW * 0.5f)
        drawLine(primary.copy(alpha = 0.25f), Offset(-size.width, y), Offset(size.width * 2f, y), strokeWidth = 3f)
        var x = -size.width + (shift % tileW)
        while (x < size.width * 2f) {
            drawRect(
                color = (if (r % 2 == 0) secondary else primary).copy(alpha = 0.11f),
                topLeft = Offset(x, y + 3f),
                size = Size(tileW - 4f, rowH - 6f)
            )
            x += tileW * 2f
        }
    }
}

private fun DrawScope.drawMoireIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color) {
    val rays = 40
    val len = max(size.width, size.height)
    rotate(degrees = (uiState.timeSec * 18f) % 360f, pivot = center) {
        for (i in 0 until rays) {
            val a = (2.0 * PI * i) / rays
            drawLine(primary.copy(alpha = 0.22f), center, Offset(center.x + cos(a).toFloat() * len, center.y + sin(a).toFloat() * len), strokeWidth = 2.5f)
        }
    }
    rotate(degrees = (-uiState.timeSec * 25f) % 360f, pivot = center) {
        for (i in 0 until rays) {
            val a = (2.0 * PI * i) / rays
            drawLine(secondary.copy(alpha = 0.24f), center, Offset(center.x + cos(a).toFloat() * len, center.y + sin(a).toFloat() * len), strokeWidth = 2.5f)
        }
    }
}

private fun DrawScope.drawHermannIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color, accent: Color) {
    val step = 110f
    val span = max(size.width, size.height) * 0.85f
    var x = -span
    while (x <= span) {
        drawRect(primary.copy(alpha = 0.09f), Offset(center.x + x - 12f, center.y - span), Size(24f, span * 2f))
        x += step
    }
    var y = -span
    while (y <= span) {
        drawRect(secondary.copy(alpha = 0.09f), Offset(center.x - span, center.y + y - 12f), Size(span * 2f, 24f))
        y += step
    }
    var ix = -span
    while (ix <= span) {
        var iy = -span
        while (iy <= span) {
            val pulse = 0.5f + 0.5f * sin((uiState.timeSec * 4f + (ix + iy) * 0.02f).toDouble()).toFloat()
            drawCircle(accent.copy(alpha = 0.28f * pulse), radius = 6f + 5f * pulse, center = Offset(center.x + ix, center.y + iy))
            iy += step
        }
        ix += step
    }
}

private fun DrawScope.drawAmesIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color, accent: Color) {
    val diag = max(size.width, size.height)
    val corners = listOf(Offset(-diag, -diag), Offset(diag, -diag), Offset(diag, diag), Offset(-diag, diag))
    for (c in corners) {
        drawLine(secondary.copy(alpha = 0.22f), center, Offset(center.x + c.x, center.y + c.y), strokeWidth = 2.5f)
    }
    for (d in 1..8) {
        val z = ((d / 8f + uiState.timeSec * 0.22f) % 1f)
        val w = size.width * 0.45f * z
        val h = size.height * 0.42f * z
        val skew = sin((uiState.timeSec * 1.5f + d).toDouble()).toFloat() * 0.25f
        val path = Path().apply {
            moveTo(center.x - w, center.y - h * (1f + skew))
            lineTo(center.x + w, center.y - h * (1f - skew))
            lineTo(center.x + w, center.y + h * (1f - skew))
            lineTo(center.x - w, center.y + h * (1f + skew))
            close()
        }
        drawPath(path, (if (d % 2 == 0) primary else accent).copy(alpha = z * 0.35f), style = Stroke(width = 4f))
    }
}

private fun DrawScope.drawInfinityTubeIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color) {
    rotate(degrees = (uiState.timeSec * 28f) % 360f, pivot = center) {
        for (i in 1..10) {
            val z = ((i / 10f + uiState.timeSec * 0.32f) % 1f)
            val rad = size.minDimension * 0.55f * z
            val path = Path()
            for (s in 0 until 8) {
                val a = (2.0 * PI * s) / 8.0 + z * 0.6
                val px = center.x + cos(a).toFloat() * rad
                val py = center.y + sin(a).toFloat() * rad
                if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, (if (i % 2 == 0) primary else secondary).copy(alpha = z * 0.42f), style = Stroke(width = 3f + z * 3f))
        }
    }
}

private fun DrawScope.drawOuchiIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color) {
    val tile = 44f
    for (gx in -5..5) {
        for (gy in -5..5) {
            val dist = hypot(gx.toDouble(), gy.toDouble())
            if (dist > 5.4) continue
            val inCenter = dist < 2.4
            val shift = if (inCenter) sin((uiState.timeSec * 2.2f).toDouble()).toFloat() * 10f else cos((uiState.timeSec * 1.8f).toDouble()).toFloat() * 10f
            val col = (if ((gx + gy) % 2 == 0) primary else secondary).copy(alpha = 0.14f)
            if (inCenter) {
                drawRect(col, Offset(center.x + gx * tile + shift, center.y + gy * tile), Size(tile * 0.72f, tile * 0.35f))
            } else {
                drawRect(col, Offset(center.x + gx * tile, center.y + gy * tile + shift), Size(tile * 0.35f, tile * 0.72f))
            }
        }
    }
}

private fun DrawScope.drawKaleidoscopeIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color) {
    val petals = 12
    val r = size.minDimension * 0.5f
    rotate(degrees = (uiState.timeSec * 22f) % 360f, pivot = center) {
        for (p in 0 until petals) {
            rotate(degrees = (360f / petals) * p, pivot = center) {
                val sway = sin((uiState.timeSec * 2f + p).toDouble()).toFloat() * 75f
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    quadraticBezierTo(center.x + r * 0.5f, center.y + sway, center.x + r * 1.4f, center.y)
                }
                drawPath(path, (if (p % 2 == 0) primary else secondary).copy(alpha = 0.28f), style = Stroke(width = 3f))
            }
        }
    }
}

private fun DrawScope.drawPrismVoidIllusion(center: Offset, uiState: MindBendUiState) {
    rotate(degrees = (uiState.timeSec * 36f) % 360f, pivot = center) {
        for (i in 1..12) {
            val hue = ((uiState.timeSec * 90f + i * 28f) % 360f)
            val rad = i * 34f + sin((uiState.timeSec * 3f + i).toDouble()).toFloat() * 12f
            drawArc(
                color = Color.hsl(hue, 1f, 0.55f).copy(alpha = 0.25f),
                startAngle = i * 18f,
                sweepAngle = 255f,
                useCenter = false,
                topLeft = Offset(center.x - rad, center.y - rad),
                size = Size(rad * 2f, rad * 2f),
                style = Stroke(width = 4f)
            )
        }
    }
}

private fun DrawScope.drawZollnerIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color) {
    val span = max(size.width, size.height) * 0.8f
    val spacing = 92f
    val tickLen = 22f
    val shift = (uiState.timeSec * 32f) % spacing
    var idx = -6
    while (idx <= 6) {
        val x = center.x + idx * spacing
        val col = if (idx % 2 == 0) primary else secondary
        drawLine(col.copy(alpha = 0.28f), Offset(x, center.y - span), Offset(x, center.y + span), strokeWidth = 3f)
        val sign = if (idx % 2 == 0) 1f else -1f
        var y = -span + shift
        while (y < span) {
            drawLine(
                col.copy(alpha = 0.34f),
                Offset(x - tickLen, center.y + y - tickLen * sign),
                Offset(x + tickLen, center.y + y + tickLen * sign),
                strokeWidth = 2.5f
            )
            y += 48f
        }
        idx++
    }
}

private fun DrawScope.drawEbbinghausIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color, accent: Color) {
    val t = uiState.timeSec
    val orbitR = size.minDimension * 0.28f
    for (cluster in 0 until 2) {
        val cx = center.x + (if (cluster == 0) -1f else 1f) * orbitR * 0.72f
        val cy = center.y + sin((t * 1.4f + cluster * 3.14f).toDouble()).toFloat() * 36f
        val surroundR = if (cluster == 0) 36f + sin((t * 2f).toDouble()).toFloat() * 10f else 14f + cos((t * 2f).toDouble()).toFloat() * 5f
        val ringDist = if (cluster == 0) 92f else 54f
        drawCircle(accent.copy(alpha = 0.35f), radius = 20f, center = Offset(cx, cy), style = Stroke(width = 4f))
        val count = if (cluster == 0) 6 else 8
        for (i in 0 until count) {
            val a = (2.0 * PI * i) / count + t * (if (cluster == 0) 0.4f else -0.5f)
            drawCircle(
                color = (if (cluster == 0) primary else secondary).copy(alpha = 0.28f),
                radius = surroundR,
                center = Offset(cx + cos(a).toFloat() * ringDist, cy + sin(a).toFloat() * ringDist),
                style = Stroke(width = 3f)
            )
        }
    }
}

private fun DrawScope.drawSacredTorusIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color, accent: Color) {
    val t = uiState.timeSec
    val rings = 18
    val majorR = size.minDimension * 0.24f
    val minorR = size.minDimension * 0.14f
    rotate(degrees = (t * 18f) % 360f, pivot = center) {
        for (i in 0 until rings) {
            val a = (2.0 * PI * i) / rings + t * 0.25
            val rx = center.x + cos(a).toFloat() * majorR
            val ry = center.y + sin(a).toFloat() * majorR
            val col = when {
                i % 3 == 0 -> accent
                i % 2 == 0 -> primary
                else -> secondary
            }
            drawCircle(col.copy(alpha = 0.24f), radius = minorR, center = Offset(rx, ry), style = Stroke(width = 2.5f))
        }
    }
}

private fun DrawScope.drawNeonMandalaIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color, accent: Color) {
    val t = uiState.timeSec
    val layers = 4
    for (layer in 1..layers) {
        val petals = 6 + layer * 2
        val rad = size.minDimension * (0.14f + layer * 0.09f)
        val dir = if (layer % 2 == 0) 1f else -1f
        rotate(degrees = (t * 20f * dir) % 360f, pivot = center) {
            val col = when {
                layer % 3 == 0 -> accent
                layer % 2 == 0 -> primary
                else -> secondary
            }
            for (p in 0 until petals) {
                val a = (2.0 * PI * p) / petals
                val px = center.x + cos(a).toFloat() * rad
                val py = center.y + sin(a).toFloat() * rad
                drawCircle(col.copy(alpha = 0.22f), radius = rad * 0.38f, center = Offset(px, py), style = Stroke(width = 2.2f))
            }
        }
    }
}

private fun DrawScope.drawChromaCheckerIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color) {
    val t = uiState.timeSec
    val grid = 5
    val baseSize = size.minDimension * 0.11f
    for (gx in -grid..grid) {
        for (gy in -grid..grid) {
            val dist = hypot(gx.toDouble(), gy.toDouble()).toFloat()
            val warp = 1f + 0.35f * sin((t * 2.4f - dist * 0.7f).toDouble()).toFloat()
            val cx = center.x + gx * baseSize * warp
            val cy = center.y + gy * baseSize * warp
            val col = (if ((gx + gy) % 2 == 0) primary else secondary).copy(alpha = 0.12f)
            val s = baseSize * 0.72f * warp
            drawRect(col, Offset(cx - s * 0.5f, cy - s * 0.5f), Size(s, s))
        }
    }
}

private fun DrawScope.drawGravityWellIllusion(center: Offset, uiState: MindBendUiState, primary: Color, secondary: Color, accent: Color) {
    val t = uiState.timeSec
    for (i in 1..9) {
        val z = ((i / 9f + t * 0.22f) % 1f)
        val rx = size.minDimension * 0.52f * z
        val ry = rx * (0.52f + 0.18f * sin((t + i).toDouble()).toFloat())
        rotate(degrees = (t * 16f + i * 22f) % 360f, pivot = center) {
            drawOval(
                color = (if (i % 3 == 0) accent else if (i % 2 == 0) primary else secondary).copy(alpha = z * 0.34f),
                topLeft = Offset(center.x - rx, center.y - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 3f)
            )
        }
    }
}

private fun DrawScope.drawCenterTesseractCore(
    center: Offset,
    trackRadius: Float,
    uiState: MindBendUiState,
    primary: Color,
    secondary: Color,
    accent: Color
) {
    val t = uiState.timeSec
    val pulseScale = 1f + uiState.beatPulse * 0.28f
    val coreR = trackRadius * 0.24f * pulseScale

    if (uiState.beatPulse > 0.02f) {
        drawCircle(
            color = accent.copy(alpha = uiState.beatPulse * 0.42f),
            radius = trackRadius * (0.28f + (1f - uiState.beatPulse) * 0.65f),
            center = center,
            style = Stroke(width = 4f * uiState.beatPulse)
        )
    }

    for (box in 0 until 2) {
        val r = if (box == 0) coreR else coreR * 0.58f
        val rot = (t * (if (box == 0) 32f else -48f)) % 360f
        rotate(degrees = rot, pivot = center) {
            drawRect(
                color = (if (box == 0) primary else secondary).copy(alpha = 0.45f),
                topLeft = Offset(center.x - r, center.y - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = 2.8f)
            )
        }
    }
}
