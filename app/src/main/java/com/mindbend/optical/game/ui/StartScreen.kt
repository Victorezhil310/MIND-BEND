package com.mindbend.optical.game.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindbend.optical.game.model.ColorPalette
import com.mindbend.optical.game.model.GameMode
import com.mindbend.optical.game.model.MindBendUiState
import com.mindbend.optical.game.model.StageGenerator

@Composable
fun StartScreen(
    uiState: MindBendUiState,
    onStartGame: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectStartStage: (Int) -> Unit,
    onSelectPalette: (ColorPalette) -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHowToPlay by remember { mutableStateOf(false) }

    val cfg = uiState.stageConfig
    val primary = if (uiState.useCustomPalette) uiState.colorPalette.primary else cfg.primary
    val secondary = if (uiState.useCustomPalette) uiState.colorPalette.secondary else cfg.secondary
    val accent = if (uiState.useCustomPalette) uiState.colorPalette.accent else cfg.accent

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scalePulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val stageList = remember { (1..10).toList() + listOf(15, 25) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF15192B))
                ) {
                    Icon(
                        imageVector = if (uiState.isToneMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Toggle Audio Tones",
                        tint = primary
                    )
                }

                IconButton(
                    onClick = { showHowToPlay = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF15192B))
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "How to Play",
                        tint = accent
                    )
                }
            }

            // Title & Stats Card
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "MIND BEND ∞",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "PERCEPTUAL TAP ODYSSEY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = primary,
                    letterSpacing = 2.5.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101426).copy(alpha = 0.88f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .padding(top = 18.dp)
                        .border(1.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("BEST STAGE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text("STG ${uiState.highestStage}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = secondary)
                        }
                        HorizontalDivider(modifier = Modifier.height(32.dp).width(1.dp), color = Color.White.copy(alpha = 0.15f))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("BEST SCORE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text("${uiState.highScore}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = primary)
                        }
                        HorizontalDivider(modifier = Modifier.height(32.dp).width(1.dp), color = Color.White.copy(alpha = 0.15f))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("BEST TAPS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text("${uiState.highestTapCount}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = accent)
                        }
                    }
                }
            }

            // Mode Switcher & Starting Stage Selector
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    GameMode.values().forEach { mode ->
                        val selected = uiState.gameMode == mode
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) primary.copy(alpha = 0.18f) else Color(0xFF14182B).copy(alpha = 0.85f))
                                .border(1.5.dp, if (selected) primary else Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                                .clickable { onSelectMode(mode) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(mode.title, fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text(mode.subtitle, fontSize = 9.sp, color = Color(0xFF9FB0C9), modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }

                Text(
                    text = "STARTING DIMENSION (1 → ∞)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.72f),
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(stageList) { stNum ->
                        val stCfg = StageGenerator.getStageConfig(stNum)
                        val isSelected = uiState.selectedStartStage == stNum
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) secondary.copy(alpha = 0.22f) else Color(0xFF14182B).copy(alpha = 0.85f))
                                .border(if (isSelected) 2.dp else 1.dp, if (isSelected) secondary else Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                .clickable { onSelectStartStage(stNum) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text("STAGE $stNum", fontSize = 10.sp, fontWeight = FontWeight.Black, color = stCfg.primary)
                            Text(stCfg.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                text = if (stCfg.twists.isEmpty()) stCfg.track.label else stCfg.twists.joinToString(" • ") { it.label },
                                fontSize = 9.sp,
                                color = Color(0xFFB6C2D9)
                            )
                        }
                    }
                }

                // Color Palette Switcher
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 14.dp)
                ) {
                    ColorPalette.values().forEach { palette ->
                        val isSelected = uiState.useCustomPalette && uiState.colorPalette == palette
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                                .border(width = if (isSelected) 3.dp else 0.dp, color = Color.White, shape = CircleShape)
                                .clickable { onSelectPalette(palette) }
                        )
                    }
                }
            }

            // Start CTA
            Button(
                onClick = onStartGame,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(62.dp)
                    .scale(scalePulse)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(primary, accent)), RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Start", tint = Color.Black, modifier = Modifier.size(30.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("TAP TO BEND REALITY", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.Black, letterSpacing = 1.5.sp)
                    }
                }
            }
        }

        if (showHowToPlay) {
            AlertDialog(
                onDismissRequest = { showHowToPlay = false },
                containerColor = Color(0xFF13172B),
                title = {
                    Text("HOW TO BEND REALITY", color = primary, fontWeight = FontWeight.Black)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("1. Phase Lock: Tap the screen the instant your Prism Orb glides inside the glowing Phase Gate.", color = Color.White, fontSize = 13.sp)
                        Text("2. Reality Twists: Each Stage introduces perceptual twists — Reverse Spin, Ring Swap, Phantom Decoys, Time Shear, Troxler Ghost, and Kaleidoscope.", color = Color.White, fontSize = 13.sp)
                        Text("3. Avoid Decoys: Dashed red/pink gates are mirages! Only lock solid neon gates.", color = Color.White, fontSize = 13.sp)
                        Text("4. Infinite Stages (1 → ∞): Clear 3 Levels to trigger a Portal Warp into procedurally generated dimensions forever.", color = Color.White, fontSize = 13.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showHowToPlay = false }) {
                        Text("ENTER THE VOID", color = accent, fontWeight = FontWeight.Black)
                    }
                }
            )
        }
    }
}
