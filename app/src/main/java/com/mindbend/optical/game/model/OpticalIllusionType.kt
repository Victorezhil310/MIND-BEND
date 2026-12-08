package com.mindbend.optical.game.model

import androidx.compose.ui.graphics.Color
import kotlin.math.exp

enum class GameMode(val title: String, val subtitle: String) {
    INFINITY_ODYSSEY("INFINITY", "3 Shields • Escalating Twists"),
    VS_CPU_AI("VS CPU AI", "Race Rival AI • Neural Duel"),
    PURE_ZEN("ZEN ∞", "No Game Over • Endless Flow")
}

enum class TrackGeometry(val label: String) {
    ORBIT("ORBITAL RING"),
    PENROSE("PENROSE LOOP"),
    TESSERACT("TESSERACT SQUARE"),
    MOBIUS("MÖBIUS ∞ LOOP"),
    DUAL_RING("DUAL REALITY"),
    HEXAPRISM("HEXAPRISM"),
    STAR_WAVE("STAR WAVE"),
    SPIRAL("VORTEX SPIRAL"),
    TREFOIL_KNOT("INFINITY KNOT ∞"),
    BUTTERFLY_INFINITY("HYPER BUTTERFLY ∞"),
    HYPER_CUBE_PATH("3D HYPER-LOOP"),
    ROSE_PETAL("COSMIC ROSE ∞"),
    DOUBLE_HELIX("HELIX INFINITY"),
    QUANTUM_STAR("HYPER-STAR 8")
}

enum class OpticalTexture(val label: String) {
    RADIAL_MANDALA("MANDALA"),
    SCANLINE_LATTICE("SCANLINE"),
    INTERFERENCE_GRID("MOIRÉ MESH"),
    HEX_MESH("HEX LATTICE"),
    VORONOI_SHARD("PRISM SHARDS")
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
    ),
    ZOLLNER_WARP(
        title = "Zöllner Warp",
        subtitle = "Diagonal Crossing Distortion",
        description = "Intersecting diagonal hatch lines that bend parallel planes in your peripheral vision.",
        difficulty = "EXPERT"
    ),
    EBBINGHAUS_PULSE(
        title = "Ebbinghaus Pulse",
        subtitle = "Relative Size Illusion",
        description = "Breathing satellite rings that warp your perception of target gate size.",
        difficulty = "INSANE"
    ),
    SACRED_TORUS(
        title = "Sacred Torus ∞",
        subtitle = "3D Toroidal Infinity Field",
        description = "Rotating multi-ring torus geometry looping endlessly in 3D space.",
        difficulty = "GODLIKE"
    ),
    NEON_MANDALA(
        title = "Neon Mandala ∞",
        subtitle = "Sacred Lotus Kaleidoscope",
        description = "Counter-spinning geometric lotus petals generating hypnotic radial depth.",
        difficulty = "GODLIKE"
    ),
    CHROMA_CHECKER(
        title = "Chroma Checker",
        subtitle = "Op-Art Bulging Matrix",
        description = "Warping checkerboard perspective fields that ripple dynamically on every tap.",
        difficulty = "INSANE"
    ),
    GRAVITY_WELL(
        title = "Gravity Well ∞",
        subtitle = "Black Hole Accretion Rings",
        description = "Elliptical relativistic accretion rings orbiting a glowing singularity core.",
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
    val texture: OpticalTexture,
    val twists: List<MindBendTwist>,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val baseSpeed: Float
)

object StageGenerator {
    val signatureStages: List<StageConfig> = listOf(
        StageConfig(1, "PENROSE AWAKENING", TrackGeometry.ORBIT, OpticalIllusionType.PENROSE_TRIANGLE, OpticalTexture.RADIAL_MANDALA, emptyList(), Color(0xFF00E5FF), Color(0xFFFF007A), Color(0xFF76FF03), 0.25f),
        StageConfig(2, "FRASER VORTEX", TrackGeometry.PENROSE, OpticalIllusionType.FRASER_SPIRAL, OpticalTexture.SCANLINE_LATTICE, listOf(MindBendTwist.REVERSE), Color(0xFF76FF03), Color(0xFF00E5FF), Color(0xFFFFAB00), 0.27f),
        StageConfig(3, "CAFÉ WALL HORIZON", TrackGeometry.TESSERACT, OpticalIllusionType.CAFE_WALL, OpticalTexture.INTERFERENCE_GRID, listOf(MindBendTwist.TIME_SHEAR), Color(0xFFFF007A), Color(0xFFFFAB00), Color(0xFF00E5FF), 0.29f),
        StageConfig(4, "MÖBIUS INFINITY ∞", TrackGeometry.MOBIUS, OpticalIllusionType.INFINITY_TUBE, OpticalTexture.HEX_MESH, listOf(MindBendTwist.REVERSE), Color(0xFF9D00FF), Color(0xFF00E5FF), Color(0xFF76FF03), 0.30f),
        StageConfig(5, "MOIRÉ DUALITY", TrackGeometry.DUAL_RING, OpticalIllusionType.MOIRE_SPEEDWAY, OpticalTexture.INTERFERENCE_GRID, listOf(MindBendTwist.RING_SWAP), Color(0xFF00E5FF), Color(0xFFFF007A), Color(0xFFFFFFFF), 0.31f),
        StageConfig(6, "HERMANN PHANTOM", TrackGeometry.HEXAPRISM, OpticalIllusionType.HERMANN_GRID, OpticalTexture.HEX_MESH, listOf(MindBendTwist.PHANTOM), Color(0xFFFFAB00), Color(0xFFFF007A), Color(0xFF76FF03), 0.33f),
        StageConfig(7, "AMES PARADOX", TrackGeometry.STAR_WAVE, OpticalIllusionType.AMES_ROOM, OpticalTexture.VORONOI_SHARD, listOf(MindBendTwist.REVERSE, MindBendTwist.TIME_SHEAR), Color(0xFF00E676), Color(0xFFE040FB), Color(0xFF00E5FF), 0.34f),
        StageConfig(8, "TROXLER ECLIPSE", TrackGeometry.SPIRAL, OpticalIllusionType.OUCHI_DRIFT, OpticalTexture.SCANLINE_LATTICE, listOf(MindBendTwist.TROXLER, MindBendTwist.REVERSE), Color(0xFFFF3D00), Color(0xFF00E5FF), Color(0xFFFFD700), 0.36f),
        StageConfig(9, "KALEIDO NEXUS", TrackGeometry.MOBIUS, OpticalIllusionType.KALEIDOSCOPE_VOID, OpticalTexture.RADIAL_MANDALA, listOf(MindBendTwist.KALEIDOSCOPE, MindBendTwist.PHANTOM), Color(0xFFFF71CE), Color(0xFF01CDFE), Color(0xFF05FFA1), 0.37f),
        StageConfig(10, "QUANTUM SINGULARITY", TrackGeometry.DUAL_RING, OpticalIllusionType.PRISM_VOID, OpticalTexture.VORONOI_SHARD, listOf(MindBendTwist.RING_SWAP, MindBendTwist.REVERSE, MindBendTwist.CHROMA_PULSE), Color(0xFF00E5FF), Color(0xFFFF007A), Color(0xFF76FF03), 0.39f),
        StageConfig(11, "NEURAL TESSERACT", TrackGeometry.TESSERACT, OpticalIllusionType.PRISM_VOID, OpticalTexture.HEX_MESH, listOf(MindBendTwist.PHANTOM, MindBendTwist.TIME_SHEAR), Color(0xFF00FFA3), Color(0xFF7B2CBF), Color(0xFFFFD60A), 0.40f),
        StageConfig(12, "CHROMATIC LABYRINTH", TrackGeometry.STAR_WAVE, OpticalIllusionType.CAFE_WALL, OpticalTexture.SCANLINE_LATTICE, listOf(MindBendTwist.CHROMA_PULSE, MindBendTwist.KALEIDOSCOPE), Color(0xFFFF2A85), Color(0xFF00E5FF), Color(0xFFB5FF00), 0.41f),
        StageConfig(13, "GRAVITY PARADOX", TrackGeometry.SPIRAL, OpticalIllusionType.OUCHI_DRIFT, OpticalTexture.VORONOI_SHARD, listOf(MindBendTwist.REVERSE, MindBendTwist.TROXLER), Color(0xFFFF9E00), Color(0xFF3A86FF), Color(0xFFFF006E), 0.42f),
        StageConfig(14, "ETHER SINGULARITY ∞", TrackGeometry.MOBIUS, OpticalIllusionType.KALEIDOSCOPE_VOID, OpticalTexture.RADIAL_MANDALA, listOf(MindBendTwist.KALEIDOSCOPE, MindBendTwist.REVERSE, MindBendTwist.TIME_SHEAR), Color(0xFF72EFDD), Color(0xFFF72585), Color(0xFFB5179E), 0.43f),
        StageConfig(15, "INFINITY LOOP NEXUS ∞", TrackGeometry.TREFOIL_KNOT, OpticalIllusionType.ZOLLNER_WARP, OpticalTexture.INTERFERENCE_GRID, listOf(MindBendTwist.REVERSE, MindBendTwist.PHANTOM), Color(0xFF00F5D4), Color(0xFFF15BB5), Color(0xFFFEE440), 0.44f),
        StageConfig(16, "BUTTERFLY PARADOX ∞", TrackGeometry.BUTTERFLY_INFINITY, OpticalIllusionType.EBBINGHAUS_PULSE, OpticalTexture.HEX_MESH, listOf(MindBendTwist.TIME_SHEAR, MindBendTwist.CHROMA_PULSE), Color(0xFF9B5DE5), Color(0xFF00BBF9), Color(0xFF00F5D4), 0.45f),
        StageConfig(17, "HYPER-TORUS MATRIX ∞", TrackGeometry.HYPER_CUBE_PATH, OpticalIllusionType.SACRED_TORUS, OpticalTexture.VORONOI_SHARD, listOf(MindBendTwist.KALEIDOSCOPE, MindBendTwist.PHANTOM), Color(0xFFFF006E), Color(0xFF00F5D4), Color(0xFFFFBE0B), 0.46f),
        StageConfig(18, "OMEGA INFINITY ∞", TrackGeometry.TREFOIL_KNOT, OpticalIllusionType.SACRED_TORUS, OpticalTexture.RADIAL_MANDALA, listOf(MindBendTwist.REVERSE, MindBendTwist.TIME_SHEAR, MindBendTwist.KALEIDOSCOPE), Color(0xFF00E5FF), Color(0xFFFF007A), Color(0xFF76FF03), 0.47f),
        StageConfig(19, "COSMIC LOTUS ∞", TrackGeometry.ROSE_PETAL, OpticalIllusionType.NEON_MANDALA, OpticalTexture.RADIAL_MANDALA, listOf(MindBendTwist.KALEIDOSCOPE, MindBendTwist.PHANTOM), Color(0xFFFF6EC7), Color(0xFF00F5D4), Color(0xFFFFE600), 0.48f),
        StageConfig(20, "HELIX INFINITY ∞", TrackGeometry.DOUBLE_HELIX, OpticalIllusionType.GRAVITY_WELL, OpticalTexture.SCANLINE_LATTICE, listOf(MindBendTwist.REVERSE, MindBendTwist.TIME_SHEAR), Color(0xFF00BBF9), Color(0xFF9B5DE5), Color(0xFF00F5D4), 0.49f),
        StageConfig(21, "SINGULARITY STAR ∞", TrackGeometry.QUANTUM_STAR, OpticalIllusionType.CHROMA_CHECKER, OpticalTexture.HEX_MESH, listOf(MindBendTwist.CHROMA_PULSE, MindBendTwist.REVERSE), Color(0xFFFFBE0B), Color(0xFFFF006E), Color(0xFF3A86FF), 0.50f),
        StageConfig(22, "CHROMA WARP VOID ∞", TrackGeometry.BUTTERFLY_INFINITY, OpticalIllusionType.CHROMA_CHECKER, OpticalTexture.INTERFERENCE_GRID, listOf(MindBendTwist.TROXLER, MindBendTwist.CHROMA_PULSE), Color(0xFF8338EC), Color(0xFFFF006E), Color(0xFF00F5D4), 0.51f),
        StageConfig(23, "BLACK HOLE HORIZON ∞", TrackGeometry.SPIRAL, OpticalIllusionType.GRAVITY_WELL, OpticalTexture.VORONOI_SHARD, listOf(MindBendTwist.TIME_SHEAR, MindBendTwist.PHANTOM, MindBendTwist.REVERSE), Color(0xFFFF5400), Color(0xFF00E5FF), Color(0xFFFFD60A), 0.52f),
        StageConfig(24, "TRANSCENDENCE ∞", TrackGeometry.ROSE_PETAL, OpticalIllusionType.NEON_MANDALA, OpticalTexture.RADIAL_MANDALA, listOf(MindBendTwist.KALEIDOSCOPE, MindBendTwist.REVERSE, MindBendTwist.CHROMA_PULSE), Color(0xFF76FF03), Color(0xFF00E5FF), Color(0xFFFF007A), 0.53f)
    )

    fun getAscensionTier(stageNum: Int): String = when {
        stageNum <= 5 -> "TIER I • AWAKENING"
        stageNum <= 10 -> "TIER II • PARADOX"
        stageNum <= 18 -> "TIER III • HYPER-WARP"
        stageNum <= 24 -> "TIER IV • SINGULARITY"
        else -> "TIER ∞ • TRANSCENDENCE"
    }

    private val prefixes = listOf("HYPER", "QUANTUM", "ASTRAL", "OMEGA", "CHRONO", "PARADOX", "NEURAL", "VOID", "PRISM", "ZENITH", "ETHER", "SOLARIS")
    private val nouns = listOf("NEXUS", "MÖBIUS", "SINGULARITY", "TESSERACT", "VORTEX", "HORIZON", "MATRIX", "LABYRINTH", "ECLIPSE", "CONTINUUM")

    fun getStageConfig(stageNum: Int): StageConfig {
        if (stageNum <= signatureStages.size) {
            return signatureStages[(stageNum - 1).coerceAtLeast(0)]
        }

        val tracks = TrackGeometry.values()
        val illusions = OpticalIllusionType.values()
        val textures = OpticalTexture.values()
        val allTwists = MindBendTwist.values()

        val seed = (stageNum.toLong() * 2654435761L) and 0xFFFFFFFFL
        val track = tracks[((stageNum + (seed % 7).toInt()) % tracks.size)]
        val illusion = illusions[((stageNum * 3 + ((seed shr 4) % illusions.size).toInt()) % illusions.size)]
        val texture = textures[((stageNum * 2 + ((seed shr 6) % textures.size).toInt()) % textures.size)]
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
        val baseSpeed = 0.43f + 0.22f * (1f - exp(-(stageNum - 14) * 0.08).toFloat())

        return StageConfig(
            stageNumber = stageNum,
            name = "$prefix $noun ∞",
            track = track,
            illusion = illusion,
            texture = texture,
            twists = twists,
            primary = primary,
            secondary = secondary,
            accent = accent,
            baseSpeed = baseSpeed
        )
    }
}
