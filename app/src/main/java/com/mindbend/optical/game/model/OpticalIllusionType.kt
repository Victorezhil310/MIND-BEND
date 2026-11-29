package com.mindbend.optical.game.model

import androidx.compose.ui.graphics.Color
import kotlin.math.exp

enum class GameMode(val title: String, val subtitle: String) {
    INFINITY_ODYSSEY("INFINITY ODYSSEY", "3 Shields • Escalating Twists"),
    PURE_ZEN("PURE ZEN ∞", "No Game Over • Endless Flow")
}

enum class TrackGeometry(val label: String) {
    ORBIT("ORBITAL RING"),
    PENROSE("PENROSE LOOP"),
    TESSERACT("TESSERACT SQUARE"),
    MOBIUS("MÖBIUS ∞ LOOP"),
    DUAL_RING("DUAL REALITY"),
    HEXAPRISM("HEXAPRISM"),
    STAR_WAVE("STAR WAVE"),
    SPIRAL("VORTEX SPIRAL")
}

enum class MindBendTwist(val label: String) {
    REVERSE("REVERSE SPIN"),
    TIME_SHEAR("TIME SHEAR"),
    RING_SWAP("RING SWAP"),
    PHANTOM("PHANTOM DECOYS"),
    TROXLER("TROXLER GHOST"),
    KALEIDOSCOPE("KALEIDOSCOPE"),
    CHROMA_PULSE("CHROMA INVERT")
}

enum class OpticalIllusionType(
    val title: String,
    val subtitle: String,
    val description: String,
    val difficulty: String
) {
    PENROSE_TRIANGLE(
        title = "Penrose Loop",
        subtitle = "Impossible Geometric Path",
        description = "Impossible 3D triangular geometry that bends depth perception as you tap.",
        difficulty = "NORMAL"
    ),
    FRASER_SPIRAL(
        title = "Fraser Vortex",
        subtitle = "Concentric False Spiral",
        description = "Tilted concentric arcs that trick your eyes into seeing an infinite spinning vortex.",
        difficulty = "HARD"
    ),
    CAFE_WALL(
        title = "Café Wall",
        subtitle = "Slanting Horizon Matrix",
        description = "Offset alternating blocks that make straight parallel horizons visibly tilt.",
        difficulty = "EXPERT"
    ),
    MOIRE_SPEEDWAY(
        title = "Moiré Matrix",
        subtitle = "Kinetic Interference Waves",
        description = "Counter-rotating radial grids generating shimmering interference shockwaves.",
        difficulty = "INSANE"
    ),
    HERMANN_GRID(
        title = "Hermann Phantom",
        subtitle = "Scintillating Node Grid",
        description = "High-contrast matrix intersections pulsing with phantom optical flashes.",
        difficulty = "HARD"
    ),
    AMES_ROOM(
        title = "Ames Paradox",
        subtitle = "Distorted Room Depth",
        description = "Skewed trapezoid depth frames expanding in continuous 3D parallax.",
        difficulty = "EXPERT"
    ),
    INFINITY_TUBE(
        title = "Infinity Tube",
        subtitle = "Hyperspace Warp Tunnel",
        description = "Octagonal hyperspace rings accelerating endlessly toward the singularity.",
        difficulty = "INSANE"
    ),
    OUCHI_DRIFT(
        title = "Ouchi Drift",
        subtitle = "Orthogonal Motion Illusion",
        description = "Perpendicular optical tiles that appear to float independently on every shift.",
        difficulty = "EXPERT"
    ),
    KALEIDOSCOPE_VOID(
        title = "Kaleido Nexus",
        subtitle = "Symmetry Mirror Field",
        description = "12-fold radial symmetry warping trajectories across mirrored planes.",
        difficulty = "INSANE"
    ),
    PRISM_VOID(
        title = "Quantum Prism",
        subtitle = "Chromatic Arc Singularity",
        description = "Full-spectrum rotating phase arcs pulsing with high-velocity color shifts.",
        difficulty = "GODLIKE"
    )
}

enum class ColorPalette(
    val title: String,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val background: Color,
    val trackColor: Color
) {
    NEON_CYBER(
        title = "Neon Cyber",
        primary = Color(0xFF00E5FF),
        secondary = Color(0xFFFF007A),
        accent = Color(0xFF76FF03),
        background = Color(0xFF03050F),
        trackColor = Color(0xFF1E2640)
    ),
    MONOCHROME_HYPNOSIS(
        title = "Monochrome",
        primary = Color(0xFFFFFFFF),
        secondary = Color(0xFF9E9E9E),
        accent = Color(0xFFFFD700),
        background = Color(0xFF000000),
        trackColor = Color(0xFF2B2B2B)
    ),
    PASTEL_TWILIGHT(
        title = "Pastel Twilight",
        primary = Color(0xFFFF9EAA),
        secondary = Color(0xFFA3E4D7),
        accent = Color(0xFFF9E79F),
        background = Color(0xFF140F24),
        trackColor = Color(0xFF32284C)
    ),
    SOLARIZED_FLASH(
        title = "Solarized Flash",
        primary = Color(0xFFFFAB00),
        secondary = Color(0xFFFF3D00),
        accent = Color(0xFF00E676),
        background = Color(0xFF100020),
        trackColor = Color(0xFF3D005E)
    ),
    VAPORWAVE_LOOPS(
        title = "Vaporwave",
        primary = Color(0xFFFF71CE),
        secondary = Color(0xFF01CDFE),
        accent = Color(0xFF05FFA1),
        background = Color(0xFF0E0622),
        trackColor = Color(0xFF2B1B4D)
    )
}

data class StageConfig(
    val stageNumber: Int,
    val name: String,
    val track: TrackGeometry,
    val illusion: OpticalIllusionType,
    val twists: List<MindBendTwist>,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val baseSpeed: Float
)

object StageGenerator {
    val signatureStages: List<StageConfig> = listOf(
        StageConfig(1, "PENROSE AWAKENING", TrackGeometry.ORBIT, OpticalIllusionType.PENROSE_TRIANGLE, emptyList(), Color(0xFF00E5FF), Color(0xFFFF007A), Color(0xFF76FF03), 0.25f),
        StageConfig(2, "FRASER VORTEX", TrackGeometry.PENROSE, OpticalIllusionType.FRASER_SPIRAL, listOf(MindBendTwist.REVERSE), Color(0xFF76FF03), Color(0xFF00E5FF), Color(0xFFFFAB00), 0.27f),
        StageConfig(3, "CAFÉ WALL HORIZON", TrackGeometry.TESSERACT, OpticalIllusionType.CAFE_WALL, listOf(MindBendTwist.TIME_SHEAR), Color(0xFFFF007A), Color(0xFFFFAB00), Color(0xFF00E5FF), 0.29f),
        StageConfig(4, "MÖBIUS INFINITY ∞", TrackGeometry.MOBIUS, OpticalIllusionType.INFINITY_TUBE, listOf(MindBendTwist.REVERSE), Color(0xFF9D00FF), Color(0xFF00E5FF), Color(0xFF76FF03), 0.30f),
        StageConfig(5, "MOIRÉ DUALITY", TrackGeometry.DUAL_RING, OpticalIllusionType.MOIRE_SPEEDWAY, listOf(MindBendTwist.RING_SWAP), Color(0xFF00E5FF), Color(0xFFFF007A), Color(0xFFFFFFFF), 0.31f),
        StageConfig(6, "HERMANN PHANTOM", TrackGeometry.HEXAPRISM, OpticalIllusionType.HERMANN_GRID, listOf(MindBendTwist.PHANTOM), Color(0xFFFFAB00), Color(0xFFFF007A), Color(0xFF76FF03), 0.33f),
        StageConfig(7, "AMES PARADOX", TrackGeometry.STAR_WAVE, OpticalIllusionType.AMES_ROOM, listOf(MindBendTwist.REVERSE, MindBendTwist.TIME_SHEAR), Color(0xFF00E676), Color(0xFFE040FB), Color(0xFF00E5FF), 0.34f),
        StageConfig(8, "TROXLER ECLIPSE", TrackGeometry.SPIRAL, OpticalIllusionType.OUCHI_DRIFT, listOf(MindBendTwist.TROXLER, MindBendTwist.REVERSE), Color(0xFFFF3D00), Color(0xFF00E5FF), Color(0xFFFFD700), 0.36f),
        StageConfig(9, "KALEIDO NEXUS", TrackGeometry.MOBIUS, OpticalIllusionType.KALEIDOSCOPE_VOID, listOf(MindBendTwist.KALEIDOSCOPE, MindBendTwist.PHANTOM), Color(0xFFFF71CE), Color(0xFF01CDFE), Color(0xFF05FFA1), 0.37f),
        StageConfig(10, "QUANTUM SINGULARITY", TrackGeometry.DUAL_RING, OpticalIllusionType.PRISM_VOID, listOf(MindBendTwist.RING_SWAP, MindBendTwist.REVERSE, MindBendTwist.CHROMA_PULSE), Color(0xFF00E5FF), Color(0xFFFF007A), Color(0xFF76FF03), 0.39f)
    )

    private val prefixes = listOf("HYPER", "QUANTUM", "ASTRAL", "OMEGA", "CHRONO", "PARADOX", "NEURAL", "VOID", "PRISM", "ZENITH", "ETHER", "SOLARIS")
    private val nouns = listOf("NEXUS", "MÖBIUS", "SINGULARITY", "TESSERACT", "VORTEX", "HORIZON", "MATRIX", "LABYRINTH", "ECLIPSE", "CONTINUUM")

    fun getStageConfig(stageNum: Int): StageConfig {
        if (stageNum <= signatureStages.size) {
            return signatureStages[(stageNum - 1).coerceAtLeast(0)]
        }

        val tracks = TrackGeometry.values()
        val illusions = OpticalIllusionType.values()
        val allTwists = MindBendTwist.values()

        val seed = (stageNum.toLong() * 2654435761L) and 0xFFFFFFFFL
        val track = tracks[((stageNum + (seed % 7).toInt()) % tracks.size)]
        val illusion = illusions[((stageNum * 3 + ((seed shr 4) % illusions.size).toInt()) % illusions.size)]
        val prefix = prefixes[((stageNum + (seed % prefixes.size).toInt()) % prefixes.size)]
        val noun = nouns[((stageNum * 2 + ((seed shr 8) % nouns.size).toInt()) % nouns.size)]

        val twistCount = if (stageNum >= 20) 3 else 2
        val twists = mutableListOf<MindBendTwist>()
        for (i in 0 until twistCount) {
            val tw = allTwists[((stageNum * 5 + i * 3 + ((seed shr (i * 4)) % allTwists.size).toInt()) % allTwists.size)]
            if (!twists.contains(tw)) twists.add(tw)
        }
        if (track == TrackGeometry.DUAL_RING && !twists.contains(MindBendTwist.RING_SWAP)) {
            twists[0] = MindBendTwist.RING_SWAP
        }

        val hue = ((stageNum * 47) % 360).toFloat()
        val primary = Color.hsl(hue, 1f, 0.56f)
        val secondary = Color.hsl((hue + 140f) % 360f, 1f, 0.58f)
        val accent = Color.hsl((hue + 240f) % 360f, 1f, 0.58f)
        val baseSpeed = 0.40f + 0.24f * (1f - exp(-(stageNum - 10) * 0.08).toFloat())

        return StageConfig(
            stageNumber = stageNum,
            name = "$prefix $noun ∞",
            track = track,
            illusion = illusion,
            twists = twists,
            primary = primary,
            secondary = secondary,
            accent = accent,
            baseSpeed = baseSpeed
        )
    }
}
