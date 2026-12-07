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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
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
import com.mindbend.optical.game.services.AdMobBannerBar

@Composable
fun StartScreen(
    uiState: MindBendUiState,
    isPlayGamesAuthed: Boolean,
    playGamesName: String?,
    onStartGame: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectStartStage: (Int) -> Unit,
    onSelectPalette: (ColorPalette) -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPlayGames: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHowToPlay by remember { mutableStateOf(false) }
    var showStagePicker by remember { mutableStateOf(false) }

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

    val stageList = remember { (1..18).toList() + listOf(25, 40) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onStartGame)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar + Compact Title & Best Stats (center stays 100% open for live game)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF101426).copy(alpha = 0.85f))
                    ) {
                        Icon(
                            imageVector = if (uiState.isToneMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Toggle Audio Tones",
                            tint = primary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF101426).copy(alpha = 0.85f))
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                            .clickable { onOpenPlayGames() }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Play Games",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isPlayGamesAuthed) (playGamesName ?: "PLAY GAMES") else "PLAY GAMES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF101426).copy(alpha = 0.85f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = primary
                            )
                        }
                        IconButton(
                            onClick = { showHowToPlay = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF101426).copy(alpha = 0.85f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = "How to Play",
                                tint = accent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "MIND BEND ∞",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "v2.0 • BEST STG ${uiState.highestStage} • SCORE ${uiState.highScore} • ${cfg.name}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = primary,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Bottom Compact Game-First Dock + Banner Ad
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (showStagePicker) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        items(stageList) { stNum ->
                            val stCfg = StageGenerator.getStageConfig(stNum)
                            val isSelected = uiState.selectedStartStage == stNum
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) secondary.copy(alpha = 0.25f) else Color(0xFF101426).copy(alpha = 0.88f))
                                    .border(if (isSelected) 2.dp else 1.dp, if (isSelected) secondary else Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                                    .clickable { onSelectStartStage(stNum) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("STAGE $stNum", fontSize = 10.sp, fontWeight = FontWeight.Black, color = stCfg.primary)
                                Text(stCfg.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        ColorPalette.values().forEach { palette ->
                            val isSelected = uiState.useCustomPalette && uiState.colorPalette == palette
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary)
                                    .border(width = if (isSelected) 2.5.dp else 0.dp, color = Color.White, shape = CircleShape)
                                    .clickable { onSelectPalette(palette) }
                            )
                        }
                    }
                }

                // Mode & Stage Pill Bar
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    GameMode.values().forEach { mode ->
                        val selected = uiState.gameMode == mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (selected) primary.copy(alpha = 0.22f) else Color(0xFF101426).copy(alpha = 0.85f))
                                .border(1.dp, if (selected) primary else Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                                .clickable { onSelectMode(mode) }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(mode.title, fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (showStagePicker) secondary.copy(alpha = 0.25f) else Color(0xFF101426).copy(alpha = 0.85f))
                            .border(1.dp, if (showStagePicker) secondary else Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                            .clickable { showStagePicker = !showStagePicker }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text("STG ${uiState.selectedStartStage}→∞ ▾", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }

                Button(
                    onClick = onStartGame,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(32.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .height(54.dp)
                        .scale(scalePulse)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(primary, accent)), RoundedCornerShape(32.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Start", tint = Color.Black, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("TAP TO PLAY ∞", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.Black, letterSpacing = 1.6.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                AdMobBannerBar()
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
                        Text("1. Phase Lock: Tap when your Prism Orb glides inside the glowing Phase Gate.", color = Color.White, fontSize = 13.sp)
                        Text("2. Reality Twists: Each Stage introduces perceptual twists — Reverse Spin, Ring Swap, Phantom Decoys, Time Shear, Troxler Ghost, and Kaleidoscope.", color = Color.White, fontSize = 13.sp)
                        Text("3. VS CPU AI: Race against the neural CPU orb across morphing Infinity Loops.", color = Color.White, fontSize = 13.sp)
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
