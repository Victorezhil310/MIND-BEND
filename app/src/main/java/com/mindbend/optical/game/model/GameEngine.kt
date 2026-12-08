package com.mindbend.optical.game.model

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.mindbend.optical.game.audio.ToneSynthesizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class GameState {
    START,
    PLAYING,
    GAME_OVER
}

enum class TapFeedback {
    NONE,
    PERFECT,
    GOOD,
    MISS
}

data class Particle(
    var nx: Float, // normalized screen coordinates (0..1)
    var ny: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    val color: Color,
    var alpha: Float = 1.0f,
    var lifeSec: Float = 0.6f,
    val maxLifeSec: Float = 0.6f
)

data class Shockwave(
    val nx: Float,
    val ny: Float,
    var radius: Float = 10f,
    val maxRadius: Float = 180f,
    var alpha: Float = 1.0f,
    val strokeWidth: Float = 5f,
    val color: Color
)

data class FloatingPopup(
    var nx: Float,
    var ny: Float,
    val text: String,
    val color: Color,
    var lifeSec: Float = 0.85f,
    val maxLifeSec: Float = 0.85f
)

data class PhaseGate(
    val t: Float,
    val ring: Int,
    val isDecoy: Boolean,
    val isPolarityFlip: Boolean,
    val width: Float,
    var entered: Boolean = false
)

data class CpuGate(
    val t: Float,
    val ring: Int,
    val width: Float,
    val targetOffset: Float
)

data class WarpStar(
    val angle: Float,
    var dist: Float,
    val speed: Float,
    val size: Float
)

data class TrailPoint(
    val t: Float,
    val ring: Int,
    var life: Float = 1f
)

data class MindBendUiState(
    val gameState: GameState = GameState.START,
    val gameMode: GameMode = GameMode.INFINITY_ODYSSEY,
    val selectedStartStage: Int = 1,
    val stage: Int = 1,
    val levelInStage: Int = 1,
    val levelsPerStage: Int = 3,
    val hitsInLevel: Int = 0,
    val hitsNeeded: Int = 4,
    val stageConfig: StageConfig = StageGenerator.getStageConfig(1),
    val score: Int = 0,
    val tapCount: Int = 0,
    val perfectCount: Int = 0,
    val highestTapCount: Int = 0,
    val highScore: Int = 0,
    val highestStage: Int = 1,
    val comboStreak: Int = 0,
    val multiplier: Int = 1,
    val shields: Int = 3,
    val maxShields: Int = 3,
    val orbT: Float = 0f,
    val orbDir: Int = 1,
    val orbRing: Int = 0,
    val trail: List<TrailPoint> = emptyList(),
    val gates: List<PhaseGate> = emptyList(),
    val cpuT: Float = 0.5f,
    val cpuDir: Int = -1,
    val cpuRing: Int = 0,
    val cpuTrail: List<TrailPoint> = emptyList(),
    val cpuScore: Int = 0,
    val cpuCombo: Int = 0,
    val colorPalette: ColorPalette = ColorPalette.NEON_CYBER,
    val useCustomPalette: Boolean = false,
    val customIllusionOverride: OpticalIllusionType? = null,
    val isToneMuted: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val tapFeedback: TapFeedback = TapFeedback.NONE,
    val timeSec: Float = 0f,
    val cameraAngleDeg: Float = 0f,
    val cameraScale: Float = 1.0f,
    val chromaFlash: Float = 0f,
    val portalFlash: Float = 0f,
    val invertFlash: Float = 0f,
    val beatPulse: Float = 0f,
    val screenShake: Float = 0f,
    val particles: List<Particle> = emptyList(),
    val shockwaves: List<Shockwave> = emptyList(),
    val popups: List<FloatingPopup> = emptyList(),
    val stars: List<WarpStar> = emptyList(),
    val isNewRecord: Boolean = false
)

class GameEngine(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("MIND_BEND_PREFS", Context.MODE_PRIVATE)

    private val activeParticles = mutableListOf<Particle>()
    private val activeShockwaves = mutableListOf<Shockwave>()
    private val activePopups = mutableListOf<FloatingPopup>()
    private val activeTrail = mutableListOf<TrailPoint>()
    private val activeCpuTrail = mutableListOf<TrailPoint>()
    private var cpuGate: CpuGate? = null
    private var cpuCooldownSec = 0f
    private val activeStars = List(75) {
        WarpStar(
            angle = Random.nextFloat() * 2f * PI.toFloat(),
            dist = Random.nextFloat(),
            speed = 0.18f + Random.nextFloat() * 0.45f,
            size = 1.5f + Random.nextFloat() * 3f
        )
    }

    private val _uiState = MutableStateFlow(
        MindBendUiState(
            highestTapCount = prefs.getInt(KEY_HIGHEST_TAPS, 0),
            highScore = prefs.getInt(KEY_HIGH_SCORE, 0),
            highestStage = prefs.getInt(KEY_HIGHEST_STAGE, 1),
            isToneMuted = prefs.getBoolean(KEY_MUTED, false),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            reducedMotion = prefs.getBoolean(KEY_REDUCED_MOTION, false),
            stars = activeStars
        )
    )
    val uiState: StateFlow<MindBendUiState> = _uiState.asStateFlow()

    val toneSynthesizer = ToneSynthesizer().apply {
        setMuted(prefs.getBoolean(KEY_MUTED, false))
    }

    var onTapHaptic: ((Boolean) -> Unit)? = null

    private var targetCameraAngle = 0f
    private var targetCameraScale = 1.0f
    private var hitStopSec = 0f
    private var feedbackTimerSec = 0f

    fun setGameMode(mode: GameMode) {
        _uiState.value = _uiState.value.copy(gameMode = mode)
    }

    fun selectStartingStage(stageNum: Int) {
        val cfg = StageGenerator.getStageConfig(stageNum)
        _uiState.value = _uiState.value.copy(
            selectedStartStage = stageNum,
            stage = stageNum,
            stageConfig = cfg,
            customIllusionOverride = null
        )
    }

    fun selectIllusion(illusionType: OpticalIllusionType) {
        val cur = _uiState.value
        _uiState.value = cur.copy(
            customIllusionOverride = illusionType,
            stageConfig = cur.stageConfig.copy(illusion = illusionType)
        )
    }

    fun selectPalette(palette: ColorPalette) {
        _uiState.value = _uiState.value.copy(
            colorPalette = palette,
            useCustomPalette = true
        )
    }

    fun toggleToneMute(): Boolean {
        val isMuted = toneSynthesizer.toggleMute()
        prefs.edit().putBoolean(KEY_MUTED, isMuted).apply()
        _uiState.value = _uiState.value.copy(isToneMuted = isMuted)
        return isMuted
    }

    fun toggleHaptics(): Boolean {
        val next = !_uiState.value.hapticsEnabled
        prefs.edit().putBoolean(KEY_HAPTICS, next).apply()
        _uiState.value = _uiState.value.copy(hapticsEnabled = next)
        return next
    }

    fun toggleReducedMotion(): Boolean {
        val next = !_uiState.value.reducedMotion
        prefs.edit().putBoolean(KEY_REDUCED_MOTION, next).apply()
        _uiState.value = _uiState.value.copy(reducedMotion = next)
        return next
    }

    fun release() {
        toneSynthesizer.release()
    }

    fun returnToStart() {
        val cur = _uiState.value
        val cfg = StageGenerator.getStageConfig(cur.selectedStartStage)
        _uiState.value = cur.copy(
            gameState = GameState.START,
            stage = cur.selectedStartStage,
            stageConfig = cfg
        )
    }

    fun startGame() {
        val cur = _uiState.value
        activeParticles.clear()
        activeShockwaves.clear()
        activePopups.clear()
        activeTrail.clear()
        activeCpuTrail.clear()
        cpuCooldownSec = 0f

        val startStage = cur.selectedStartStage
        var cfg = StageGenerator.getStageConfig(startStage)
        if (cur.customIllusionOverride != null) {
            cfg = cfg.copy(illusion = cur.customIllusionOverride)
        }

        targetCameraAngle = 0f
        targetCameraScale = 1.0f
        hitStopSec = 0f
        feedbackTimerSec = 0f

        val initOrbT = 0f
        val initGates = spawnNextGates(startStage, initOrbT, 1, 0, cfg)
        cpuGate = if (cur.gameMode == GameMode.VS_CPU_AI) spawnCpuGate(startStage, 0.5f, -1, 0, cfg) else null

        _uiState.value = cur.copy(
            gameState = GameState.PLAYING,
            stage = startStage,
            levelInStage = 1,
            hitsInLevel = 0,
            hitsNeeded = 4 + min(4, startStage / 3),
            stageConfig = cfg,
            score = 0,
            tapCount = 0,
            perfectCount = 0,
            comboStreak = 0,
            multiplier = 1,
            shields = cur.maxShields,
            orbT = initOrbT,
            orbDir = 1,
            orbRing = 0,
            trail = emptyList(),
            gates = initGates,
            cpuT = 0.5f,
            cpuDir = -1,
            cpuRing = 0,
            cpuTrail = emptyList(),
            cpuScore = 0,
            cpuCombo = 0,
            tapFeedback = TapFeedback.NONE,
            cameraAngleDeg = 0f,
            cameraScale = 1.1f,
            chromaFlash = 0.6f,
            portalFlash = 0.85f,
            invertFlash = 0f,
            screenShake = 0f,
            particles = emptyList(),
            shockwaves = emptyList(),
            popups = emptyList(),
            isNewRecord = false
        )
        toneSynthesizer.playStageWarpTone()
    }

    fun updateFrame(deltaTimeSec: Float) {
        val state = _uiState.value

        if (hitStopSec > 0f) {
            hitStopSec -= deltaTimeSec
            return
        }

        val dt = deltaTimeSec.coerceAtMost(0.05f)
        val newTime = state.timeSec + dt

        if (feedbackTimerSec > 0f) {
            feedbackTimerSec -= dt
        }

        // Update particles
        val pIter = activeParticles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.lifeSec -= dt
            if (p.lifeSec <= 0f) {
                pIter.remove()
            } else {
                p.nx += p.vx * dt
                p.ny += p.vy * dt
                p.vx *= 0.95f
                p.vy *= 0.95f
                p.alpha = (p.lifeSec / p.maxLifeSec).coerceIn(0f, 1f)
            }
        }

        // Update shockwaves
        val sIter = activeShockwaves.iterator()
        while (sIter.hasNext()) {
            val s = sIter.next()
            s.radius += dt * 440f
            s.alpha = (1f - s.radius / s.maxRadius).coerceIn(0f, 1f)
            if (s.radius >= s.maxRadius) {
                sIter.remove()
            }
        }

        // Update popups
        val popIter = activePopups.iterator()
        while (popIter.hasNext()) {
            val pop = popIter.next()
            pop.lifeSec -= dt
            pop.ny -= dt * 0.06f
            if (pop.lifeSec <= 0f) popIter.remove()
        }

        // Update starfield warp
        val warpMul = 1f + state.multiplier * 0.2f
        for (st in activeStars) {
            st.dist += dt * st.speed * warpMul * 0.35f
            if (st.dist > 1.25f) st.dist = 0.04f
        }

        val camAngle = state.cameraAngleDeg + (targetCameraAngle - state.cameraAngleDeg) * (dt * 7.5f).coerceAtMost(1f)
        val camScale = state.cameraScale + (targetCameraScale - state.cameraScale) * (dt * 8.5f).coerceAtMost(1f)
        targetCameraScale += (1f - targetCameraScale) * (dt * 5f).coerceAtMost(1f)

        val newChroma = (state.chromaFlash - dt * 2.8f).coerceAtLeast(0f)
        val newPortal = (state.portalFlash - dt * 1.9f).coerceAtLeast(0f)
        val newInvert = (state.invertFlash - dt * 2.4f).coerceAtLeast(0f)
        val newBeatPulse = (state.beatPulse - dt * 2.6f).coerceAtLeast(0f)
        val newShake = (state.screenShake - dt * 36f).coerceAtLeast(0f)

        if (state.gameState != GameState.PLAYING) {
            val idleOrbT = wrapT(state.orbT + 0.16f * dt)
            activeTrail.add(TrailPoint(idleOrbT, state.orbRing, 1f))
            if (activeTrail.size > 24) activeTrail.removeAt(0)
            activeTrail.forEach { it.life = (it.life - dt * 2.6f).coerceAtLeast(0f) }

            var idleCpuT = state.cpuT
            if (state.gameMode == GameMode.VS_CPU_AI) {
                idleCpuT = wrapT(state.cpuT - 0.14f * dt)
                activeCpuTrail.add(TrailPoint(idleCpuT, state.cpuRing, 1f))
                if (activeCpuTrail.size > 20) activeCpuTrail.removeAt(0)
                activeCpuTrail.forEach { it.life = (it.life - dt * 2.6f).coerceAtLeast(0f) }
            }

            _uiState.value = state.copy(
                timeSec = newTime,
                orbT = idleOrbT,
                trail = activeTrail.toList(),
                cpuT = idleCpuT,
                cpuTrail = activeCpuTrail.toList(),
                cameraAngleDeg = camAngle,
                cameraScale = camScale,
                chromaFlash = newChroma,
                portalFlash = newPortal,
                invertFlash = newInvert,
                beatPulse = newBeatPulse,
                screenShake = newShake,
                particles = activeParticles.toList(),
                shockwaves = activeShockwaves.toList(),
                popups = activePopups.toList()
            )
            return
        }

        val cfg = state.stageConfig
        var speed = cfg.baseSpeed * (1f + state.levelInStage * 0.045f)
        if (cfg.twists.contains(MindBendTwist.TIME_SHEAR)) {
            speed *= (1f + 0.36f * sin((newTime * 3.1f).toDouble()).toFloat())
        }

        val newOrbT = wrapT(state.orbT + state.orbDir * speed * dt)
        activeTrail.add(TrailPoint(newOrbT, state.orbRing, 1f))
        if (activeTrail.size > 24) activeTrail.removeAt(0)
        activeTrail.forEach { it.life = (it.life - dt * 2.8f).coerceAtLeast(0f) }

        // Check gate pass-through miss
        val realGate = state.gates.firstOrNull { !it.isDecoy }
        if (realGate != null) {
            val dist = angularDist(newOrbT, realGate.t)
            if (dist <= realGate.width) {
                realGate.entered = true
            } else if (realGate.entered && dist > realGate.width * 1.18f) {
                handleFailure(state.copy(timeSec = newTime, orbT = newOrbT), "MISSED GATE!")
                return
            }
        }

        // CPU AI Rival logic
        var newCpuT = state.cpuT
        var newCpuDir = state.cpuDir
        var newCpuRing = state.cpuRing
        var newCpuScore = state.cpuScore
        var newCpuCombo = state.cpuCombo
        if (state.gameMode == GameMode.VS_CPU_AI) {
            val cpuSpeed = speed * (0.94f + min(0.14f, state.stage * 0.008f))
            newCpuT = wrapT(state.cpuT + state.cpuDir * cpuSpeed * dt)
            cpuCooldownSec = (cpuCooldownSec - dt).coerceAtLeast(0f)

            val cg = cpuGate ?: spawnCpuGate(state.stage, newCpuT, newCpuDir, newCpuRing, cfg).also { cpuGate = it }
            val cDist = angularDist(newCpuT, wrapT(cg.t + cg.targetOffset))
            if (cDist <= cg.width * 0.45f && cpuCooldownSec <= 0f) {
                val aiSkill = min(0.95f, 0.72f + state.stage * 0.018f)
                val hit = Random.nextFloat() < aiSkill
                val cpuNorm = evaluateNormalizedOrbScreenOffset(cfg.track, newCpuT, newCpuRing, newTime, camAngle, camScale)
                if (hit) {
                    newCpuCombo++
                    val cpuMult = (1 + newCpuCombo / 3).coerceAtMost(12)
                    val pts = 85 * cpuMult
                    newCpuScore += pts
                    if (cfg.twists.contains(MindBendTwist.REVERSE) && Random.nextFloat() < 0.45f) {
                        newCpuDir *= -1
                    }
                    if (cfg.track == TrackGeometry.DUAL_RING) {
                        newCpuRing = cg.ring
                    }
                    spawnBurst(cpuNorm.x, cpuNorm.y, Color(0xFFFFAB00), 14)
                    activeShockwaves.add(Shockwave(cpuNorm.x, cpuNorm.y, 8f, 120f, strokeWidth = 3.5f, color = Color(0xFFFFAB00)))
                    activePopups.add(FloatingPopup(cpuNorm.x, cpuNorm.y - 0.03f, "CPU +$pts", Color(0xFFFFAB00)))
                } else {
                    newCpuCombo = 0
                    activePopups.add(FloatingPopup(cpuNorm.x, cpuNorm.y - 0.03f, "CPU MISS!", Color(0xFFFF5252)))
                }
                cpuCooldownSec = 0.25f
                cpuGate = spawnCpuGate(state.stage, newCpuT, newCpuDir, newCpuRing, cfg)
            }

            activeCpuTrail.add(TrailPoint(newCpuT, newCpuRing, 1f))
            if (activeCpuTrail.size > 22) activeCpuTrail.removeAt(0)
            activeCpuTrail.forEach { it.life = (it.life - dt * 2.8f).coerceAtLeast(0f) }
        }

        _uiState.value = state.copy(
            timeSec = newTime,
            orbT = newOrbT,
            trail = activeTrail.toList(),
            cpuT = newCpuT,
            cpuDir = newCpuDir,
            cpuRing = newCpuRing,
            cpuTrail = activeCpuTrail.toList(),
            cpuScore = newCpuScore,
            cpuCombo = newCpuCombo,
            cameraAngleDeg = camAngle,
            cameraScale = camScale,
            chromaFlash = newChroma,
            portalFlash = newPortal,
            invertFlash = newInvert,
            beatPulse = newBeatPulse,
            screenShake = newShake,
            tapFeedback = if (feedbackTimerSec <= 0f) TapFeedback.NONE else state.tapFeedback,
            particles = activeParticles.toList(),
            shockwaves = activeShockwaves.toList(),
            popups = activePopups.toList()
        )
    }

    fun handleScreenTap() {
        val state = _uiState.value
        if (state.gameState != GameState.PLAYING) return

        val cfg = state.stageConfig
        val realGate = state.gates.firstOrNull { !it.isDecoy } ?: return
        val decoyGate = state.gates.firstOrNull { it.isDecoy }

        if (decoyGate != null && angularDist(state.orbT, decoyGate.t) <= decoyGate.width * 0.95f) {
            handleFailure(state, "PHANTOM DECOY!")
            return
        }

        val dist = angularDist(state.orbT, realGate.t)
        if (dist <= realGate.width) {
            val isPerfect = dist <= realGate.width * 0.44f
            val newTaps = state.tapCount + 1
            val newPerfect = state.perfectCount + if (isPerfect) 1 else 0
            val newStreak = state.comboStreak + 1
            val newMult = (1 + newStreak / 3).coerceAtMost(16)
            val points = (if (isPerfect) 120 else 60) * newMult
            val newScore = state.score + points

            val newOrbDir = if (realGate.isPolarityFlip) -state.orbDir else state.orbDir
            val newOrbRing = if (cfg.track == TrackGeometry.DUAL_RING || cfg.twists.contains(MindBendTwist.RING_SWAP)) {
                realGate.ring
            } else state.orbRing

            targetCameraAngle += (if (newOrbDir > 0) 1f else -1f) * (if (state.reducedMotion) 8f else if (isPerfect) 36f else 22f)
            targetCameraScale = if (state.reducedMotion) 1.0f else if (isPerfect) 1.085f else 1.045f
            if (isPerfect && !state.reducedMotion) hitStopSec = 0.02f
            feedbackTimerSec = 0.45f
            if (state.hapticsEnabled) {
                onTapHaptic?.invoke(isPerfect)
            }

            val paletteAccent = if (state.useCustomPalette) state.colorPalette.accent else cfg.accent
            val palettePrimary = if (state.useCustomPalette) state.colorPalette.primary else cfg.primary
            val paletteSecondary = if (state.useCustomPalette) state.colorPalette.secondary else cfg.secondary
            val fxColor = if (isPerfect) paletteAccent else palettePrimary

            val orbNorm = evaluateNormalizedOrbScreenOffset(cfg.track, state.orbT, state.orbRing, state.timeSec, state.cameraAngleDeg, state.cameraScale)
            spawnBurst(orbNorm.x, orbNorm.y, fxColor, if (isPerfect) 28 else 16)
            activeShockwaves.add(
                Shockwave(
                    nx = orbNorm.x,
                    ny = orbNorm.y,
                    radius = 12f,
                    maxRadius = if (isPerfect) 230f else 145f,
                    strokeWidth = if (isPerfect) 6f else 4f,
                    color = fxColor
                )
            )
            val popupText = when {
                realGate.isPolarityFlip -> "FLIP! +$points"
                isPerfect -> "MIND BENT! +$points"
                else -> "LOCK +$points"
            }
            activePopups.add(FloatingPopup(orbNorm.x, orbNorm.y - 0.04f, popupText, fxColor))

            toneSynthesizer.playTapTone(newTaps, toneMultiplier = 1f + (newStreak % 7) * 0.05f, isPerfect = isPerfect)

            // Progression: hits -> level -> stage
            var nextHits = state.hitsInLevel + 1
            var nextLevel = state.levelInStage
            var nextStage = state.stage
            var nextHitsNeeded = state.hitsNeeded
            var nextCfg = cfg
            var nextShields = state.shields
            var portalFlash = state.portalFlash
            var chromaFlash = if (isPerfect) 0.95f else 0.45f
            val invertFlash = if (cfg.twists.contains(MindBendTwist.CHROMA_PULSE) && isPerfect) 0.55f else state.invertFlash

            if (nextHits >= state.hitsNeeded) {
                nextHits = 0
                nextLevel++
                if (nextLevel > state.levelsPerStage) {
                    nextLevel = 1
                    nextStage++
                    nextHitsNeeded = 4 + min(6, nextStage / 2)
                    nextCfg = StageGenerator.getStageConfig(nextStage)
                    if (state.customIllusionOverride != null) {
                        nextCfg = nextCfg.copy(illusion = state.customIllusionOverride)
                    }
                    if (state.gameMode == GameMode.INFINITY_ODYSSEY && nextShields < state.maxShields) {
                        nextShields++
                    }
                    portalFlash = 1.0f
                    chromaFlash = 1.0f
                    targetCameraAngle += 90f
                    targetCameraScale = 1.14f
                    toneSynthesizer.playStageWarpTone()

                    activeShockwaves.add(
                        Shockwave(
                            nx = 0.5f,
                            ny = 0.5f,
                            radius = 24f,
                            maxRadius = 600f,
                            strokeWidth = 8f,
                            color = paletteSecondary
                        )
                    )
                    activePopups.add(FloatingPopup(0.5f, 0.42f, "STAGE $nextStage: ${nextCfg.name}", paletteAccent, 1.25f, 1.25f))
                } else {
                    portalFlash = 0.45f
                    activePopups.add(FloatingPopup(0.5f, 0.44f, "LEVEL $nextLevel!", paletteAccent, 0.9f, 0.9f))
                }
            }

            val nextGates = spawnNextGates(nextStage, state.orbT, newOrbDir, newOrbRing, nextCfg)

            _uiState.value = state.copy(
                stage = nextStage,
                levelInStage = nextLevel,
                hitsInLevel = nextHits,
                hitsNeeded = nextHitsNeeded,
                stageConfig = nextCfg,
                score = newScore,
                tapCount = newTaps,
                perfectCount = newPerfect,
                comboStreak = newStreak,
                multiplier = newMult,
                shields = nextShields,
                orbDir = newOrbDir,
                orbRing = newOrbRing,
                gates = nextGates,
                tapFeedback = if (isPerfect) TapFeedback.PERFECT else TapFeedback.GOOD,
                cameraScale = targetCameraScale,
                chromaFlash = if (state.reducedMotion) 0f else chromaFlash,
                portalFlash = if (state.reducedMotion) portalFlash * 0.3f else portalFlash,
                invertFlash = if (state.reducedMotion) 0f else invertFlash,
                beatPulse = 1.0f,
                screenShake = if (state.reducedMotion) 0f else if (isPerfect) 10f else 4f,
                particles = activeParticles.toList(),
                shockwaves = activeShockwaves.toList(),
                popups = activePopups.toList()
            )
        } else {
            handleFailure(state, "OFF PHASE!")
        }
    }

    private fun handleFailure(state: MindBendUiState, reason: String) {
        toneSynthesizer.playGameOverTone()
        feedbackTimerSec = 0.5f

        val orbNorm = evaluateNormalizedOrbScreenOffset(
            state.stageConfig.track,
            state.orbT,
            state.orbRing,
            state.timeSec,
            state.cameraAngleDeg,
            state.cameraScale
        )
        activePopups.add(FloatingPopup(orbNorm.x, orbNorm.y - 0.04f, reason, Color(0xFFFF3D5A)))

        if (state.gameMode == GameMode.PURE_ZEN) {
            val nextGates = spawnNextGates(state.stage, state.orbT, state.orbDir, state.orbRing, state.stageConfig)
            _uiState.value = state.copy(
                comboStreak = 0,
                multiplier = 1,
                gates = nextGates,
                screenShake = 14f,
                chromaFlash = 0.9f,
                tapFeedback = TapFeedback.MISS,
                popups = activePopups.toList()
            )
            return
        }

        val remainingShields = state.shields - 1
        if (remainingShields <= 0) {
            var newHighTap = state.highestTapCount
            var newHighScore = state.highScore
            var newHighStage = state.highestStage
            var isNewRecord = false

            if (state.tapCount > state.highestTapCount) {
                newHighTap = state.tapCount
                prefs.edit().putInt(KEY_HIGHEST_TAPS, newHighTap).apply()
            }
            if (state.score > state.highScore) {
                newHighScore = state.score
                prefs.edit().putInt(KEY_HIGH_SCORE, newHighScore).apply()
                isNewRecord = true
            }
            if (state.stage > state.highestStage) {
                newHighStage = state.stage
                prefs.edit().putInt(KEY_HIGHEST_STAGE, newHighStage).apply()
                isNewRecord = true
            }

            _uiState.value = state.copy(
                gameState = GameState.GAME_OVER,
                shields = 0,
                comboStreak = 0,
                multiplier = 1,
                highestTapCount = newHighTap,
                highScore = newHighScore,
                highestStage = newHighStage,
                isNewRecord = isNewRecord,
                screenShake = 20f,
                chromaFlash = 1.0f,
                tapFeedback = TapFeedback.MISS,
                popups = activePopups.toList()
            )
        } else {
            val nextGates = spawnNextGates(state.stage, state.orbT, state.orbDir, state.orbRing, state.stageConfig)
            _uiState.value = state.copy(
                shields = remainingShields,
                comboStreak = 0,
                multiplier = 1,
                gates = nextGates,
                screenShake = 16f,
                chromaFlash = 0.9f,
                tapFeedback = TapFeedback.MISS,
                popups = activePopups.toList()
            )
        }
    }

    private fun spawnNextGates(
        stage: Int,
        orbT: Float,
        orbDir: Int,
        orbRing: Int,
        cfg: StageConfig
    ): List<PhaseGate> {
        val list = mutableListOf<PhaseGate>()
        val offset = 0.28f + Random.nextFloat() * 0.28f
        val mainT = wrapT(orbT + orbDir * offset)
        val width = (0.095f - stage * 0.002f).coerceAtLeast(0.058f)
        val nextRing = if (cfg.track == TrackGeometry.DUAL_RING) (if (orbRing == 0) 1 else 0) else 0

        list.add(
            PhaseGate(
                t = mainT,
                ring = nextRing,
                isDecoy = false,
                isPolarityFlip = cfg.twists.contains(MindBendTwist.REVERSE) && Random.nextFloat() < 0.65f,
                width = width
            )
        )

        if (cfg.twists.contains(MindBendTwist.PHANTOM)) {
            val decoyT = wrapT(mainT + 0.34f + Random.nextFloat() * 0.22f)
            list.add(
                PhaseGate(
                    t = decoyT,
                    ring = nextRing,
                    isDecoy = true,
                    isPolarityFlip = false,
                    width = width
                )
            )
        }
        return list
    }

    private fun spawnCpuGate(
        stage: Int,
        cpuT: Float,
        cpuDir: Int,
        cpuRing: Int,
        cfg: StageConfig
    ): CpuGate {
        val offset = 0.25f + Random.nextFloat() * 0.30f
        val t = wrapT(cpuT + cpuDir * offset)
        val width = (0.095f - stage * 0.002f).coerceAtLeast(0.058f)
        val nextRing = if (cfg.track == TrackGeometry.DUAL_RING) (if (cpuRing == 0) 1 else 0) else 0
        return CpuGate(t = t, ring = nextRing, width = width, targetOffset = (Random.nextFloat() - 0.5f) * 0.04f)
    }

    private fun spawnBurst(nx: Float, ny: Float, color: Color, count: Int) {
        for (i in 0 until count) {
            val a = (2.0 * PI * i / count) + (Random.nextFloat() - 0.5f) * 0.4f
            val spd = 0.18f + Random.nextFloat() * 0.42f
            activeParticles.add(
                Particle(
                    nx = nx,
                    ny = ny,
                    vx = cos(a).toFloat() * spd,
                    vy = sin(a).toFloat() * spd,
                    radius = 4f + Random.nextFloat() * 6f,
                    color = color,
                    lifeSec = 0.45f + Random.nextFloat() * 0.3f,
                    maxLifeSec = 0.75f
                )
            )
        }
    }

    private fun evaluateNormalizedOrbScreenOffset(
        track: TrackGeometry,
        orbT: Float,
        orbRing: Int,
        timeSec: Float,
        camAngleDeg: Float,
        camScale: Float
    ): Offset {
        val local = evaluateTrackPoint(track, orbT, 0.27f, orbRing, timeSec)
        val rad = Math.toRadians(camAngleDeg.toDouble())
        val c = cos(rad).toFloat()
        val s = sin(rad).toFloat()
        val rx = (local.x * c - local.y * s) * camScale
        val ry = (local.x * s + local.y * c) * camScale
        return Offset(0.5f + rx, 0.5f + ry * 0.55f)
    }

    companion object {
        private const val KEY_HIGHEST_TAPS = "highest_tap_count"
        private const val KEY_HIGH_SCORE = "high_score_val"
        private const val KEY_HIGHEST_STAGE = "highest_stage_val"
        private const val KEY_MUTED = "sound_muted"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_REDUCED_MOTION = "reduced_motion"

        fun wrapT(t: Float): Float = ((t % 1f) + 1f) % 1f

        fun angularDist(a: Float, b: Float): Float {
            val d = abs(wrapT(a) - wrapT(b))
            return min(d, 1f - d)
        }

        fun evaluateTrackPoint(
            track: TrackGeometry,
            tNorm: Float,
            radius: Float,
            ringIndex: Int = 0,
            timeSec: Float = 0f
        ): Offset {
            val a = tNorm * 2.0 * PI
            return when (track) {
                TrackGeometry.ORBIT -> Offset(
                    (cos(a) * radius).toFloat(),
                    (sin(a) * radius).toFloat()
                )
                TrackGeometry.DUAL_RING -> {
                    val r = if (ringIndex == 0) radius * 1.05f else radius * 0.62f
                    Offset((cos(a) * r).toFloat(), (sin(a) * r).toFloat())
                }
                TrackGeometry.PENROSE -> {
                    val sides = 3
                    val seg = (wrapT(tNorm) * sides)
                    val idx = seg.toInt() % sides
                    val frac = seg - seg.toInt()
                    val a1 = (idx * 2.0 * PI) / sides - PI / 2.0
                    val a2 = ((idx + 1) * 2.0 * PI) / sides - PI / 2.0
                    val r = radius * 1.12f
                    val p1x = cos(a1).toFloat() * r
                    val p1y = sin(a1).toFloat() * r
                    val p2x = cos(a2).toFloat() * r
                    val p2y = sin(a2).toFloat() * r
                    val bulge = sin(frac * PI).toFloat() * radius * 0.14f
                    val midA = (a1 + a2) / 2.0
                    Offset(
                        p1x + (p2x - p1x) * frac + cos(midA).toFloat() * bulge,
                        p1y + (p2y - p1y) * frac + sin(midA).toFloat() * bulge
                    )
                }
                TrackGeometry.TESSERACT -> {
                    val sides = 4
                    val seg = (wrapT(tNorm) * sides)
                    val idx = seg.toInt() % sides
                    val frac = seg - seg.toInt()
                    val rot = sin((timeSec * 0.7f).toDouble()) * 0.18
                    val a1 = (idx * 2.0 * PI) / sides + PI / 4.0 + rot
                    val a2 = ((idx + 1) * 2.0 * PI) / sides + PI / 4.0 + rot
                    val r = radius * 1.08f
                    Offset(
                        ((cos(a1) + (cos(a2) - cos(a1)) * frac) * r).toFloat(),
                        ((sin(a1) + (sin(a2) - sin(a1)) * frac) * r).toFloat()
                    )
                }
                TrackGeometry.HEXAPRISM -> {
                    val sides = 6
                    val seg = (wrapT(tNorm) * sides)
                    val idx = seg.toInt() % sides
                    val frac = seg - seg.toInt()
                    val a1 = (idx * 2.0 * PI) / sides
                    val a2 = ((idx + 1) * 2.0 * PI) / sides
                    val r = radius * 1.02f
                    Offset(
                        ((cos(a1) + (cos(a2) - cos(a1)) * frac) * r).toFloat(),
                        ((sin(a1) + (sin(a2) - sin(a1)) * frac) * r).toFloat()
                    )
                }
                TrackGeometry.MOBIUS -> Offset(
                    (sin(a) * radius * 1.18f).toFloat(),
                    (sin(a) * cos(a) * radius * 1.15f).toFloat()
                )
                TrackGeometry.STAR_WAVE -> {
                    val wave = 1.0 + 0.24 * cos(a * 5.0)
                    Offset(
                        (cos(a) * radius * wave).toFloat(),
                        (sin(a) * radius * wave).toFloat()
                    )
                }
                TrackGeometry.SPIRAL -> {
                    val r = radius * (0.76f + 0.26f * sin(a * 2.0 + timeSec * 1.3).toFloat())
                    Offset((cos(a) * r).toFloat(), (sin(a) * r).toFloat())
                }
                TrackGeometry.TREFOIL_KNOT -> {
                    val r = radius * (0.72f + 0.38f * cos(3.0 * a).toFloat())
                    Offset((cos(a) * r).toFloat(), (sin(a) * r).toFloat())
                }
                TrackGeometry.BUTTERFLY_INFINITY -> {
                    val px = sin(a) * (1.0 + 0.38 * cos(2.0 * a))
                    val py = sin(2.0 * a) * 0.68
                    Offset((px * radius).toFloat(), (py * radius).toFloat())
                }
                TrackGeometry.HYPER_CUBE_PATH -> {
                    val tilt = sin((timeSec * 0.85f).toDouble()) * 0.25
                    val x = cos(a) * radius * 1.05
                    val y = sin(a) * radius * (0.85 + 0.22 * cos(2.0 * a + tilt))
                    Offset(x.toFloat(), y.toFloat())
                }
                TrackGeometry.ROSE_PETAL -> {
                    val r = radius * (0.68f + 0.42f * cos(5.0 * a).toFloat())
                    Offset((cos(a) * r).toFloat(), (sin(a) * r).toFloat())
                }
                TrackGeometry.DOUBLE_HELIX -> {
                    val x = cos(a) * radius * 1.12
                    val y = (sin(a) * 0.65 + 0.28 * sin(3.0 * a + timeSec * 1.2)) * radius
                    Offset(x.toFloat(), y.toFloat())
                }
                TrackGeometry.QUANTUM_STAR -> {
                    val r = radius * (0.82f + 0.26f * cos(8.0 * a).toFloat())
                    Offset((cos(a) * r).toFloat(), (sin(a) * r).toFloat())
                }
            }
        }
    }
}
