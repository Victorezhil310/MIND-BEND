package com.mindbend.optical.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindbend.optical.game.model.GameMode
import com.mindbend.optical.game.model.MindBendUiState
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    uiState: MindBendUiState,
    onToggleMute: () -> Unit,
    onBackToStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = uiState.stageConfig
    val primary = if (uiState.useCustomPalette) uiState.colorPalette.primary else cfg.primary
    val secondary = if (uiState.useCustomPalette) uiState.colorPalette.secondary else cfg.secondary
    val accent = if (uiState.useCustomPalette) uiState.colorPalette.accent else cfg.accent

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val screenW = constraints.maxWidth
        val screenH = constraints.maxHeight

        // Floating judgment popups
        for (pop in uiState.popups) {
            val alpha = (pop.lifeSec / pop.maxLifeSec).coerceIn(0f, 1f)
            Text(
                text = pop.text,
                color = pop.color.copy(alpha = alpha),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.offset {
                    IntOffset(
                        x = (pop.nx * screenW - 110f).roundToInt(),
                        y = (pop.ny * screenH).roundToInt()
                    )
                }
            )
        }

        // Top Glass HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, start = 14.dp, end = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFF0C1020).copy(alpha = 0.82f))
                    .border(1.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatColumn("SCORE", "${uiState.score}", primary)
                StatColumn("STAGE", "${uiState.stage}", secondary)
                StatColumn("COMBO", "${uiState.multiplier}x", accent)

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SHIELDS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF8E9AAF),
                        letterSpacing = 1.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        for (i in 0 until uiState.maxShields) {
                            val active = uiState.gameMode == GameMode.PURE_ZEN || i < uiState.shields
                            val pipColor = when {
                                uiState.gameMode == GameMode.PURE_ZEN -> Color(0xFF76FF03)
                                active -> primary
                                else -> Color.White.copy(alpha = 0.15f)
                            }
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .rotate(45f)
                                    .background(pipColor, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = if (uiState.isToneMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Mute Tones",
                            tint = primary,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Top-Right Back Arrow to return to Start Screen
                    IconButton(
                        onClick = onBackToStart,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, secondary.copy(alpha = 0.55f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Start",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            // Stage & Level Pill + Progress Bar
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0C1020).copy(alpha = 0.8f))
                    .border(1.dp, primary.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "STAGE ${uiState.stage} • LV.${uiState.levelInStage} • ${cfg.name}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            val pct = (uiState.hitsInLevel.toFloat() / uiState.hitsNeeded.coerceAtLeast(1)).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .width(210.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(pct)
                        .background(Brush.horizontalGradient(listOf(primary, secondary, accent)))
                )
            }

            if (cfg.twists.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF9D00FF).copy(alpha = 0.28f))
                        .border(1.dp, Color(0xFF9D00FF).copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "⚡ ${cfg.twists.joinToString(" + ") { it.label }}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFE9C7FF),
                        letterSpacing = 1.sp
                    )
                }
            }

            if (uiState.gameMode == GameMode.VS_CPU_AI) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFFFAB00).copy(alpha = 0.22f))
                        .border(1.dp, Color(0xFFFFAB00).copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    val status = if (uiState.score >= uiState.cpuScore) "LEADING" else "TRAILING"
                    Text(
                        text = "CPU AI: ${uiState.cpuScore} • $status",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFFE082),
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // Bottom Illusion, Texture & Track Badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0C1020).copy(alpha = 0.8f))
                .border(1.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = "${cfg.illusion.title.uppercase()} • ${cfg.texture.label} • ${cfg.track.label}",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = primary,
                letterSpacing = 1.2.sp
            )
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF8E9AAF),
            letterSpacing = 1.sp
        )
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = color
        )
    }
}
