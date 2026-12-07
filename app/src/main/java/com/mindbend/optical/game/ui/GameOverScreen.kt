package com.mindbend.optical.game.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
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
import com.google.android.gms.ads.nativead.NativeAd
import com.mindbend.optical.game.model.GameMode
import com.mindbend.optical.game.model.MindBendUiState
import com.mindbend.optical.game.services.AdMobBannerBar
import com.mindbend.optical.game.services.AdMobNativeCard

@Composable
fun GameOverScreen(
    uiState: MindBendUiState,
    nativeAd: NativeAd?,
    onPlayAgain: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenPlayGames: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = uiState.stageConfig
    val primary = if (uiState.useCustomPalette) uiState.colorPalette.primary else cfg.primary
    val secondary = if (uiState.useCustomPalette) uiState.colorPalette.secondary else cfg.secondary
    val accent = if (uiState.useCustomPalette) uiState.colorPalette.accent else cfg.accent

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.82f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101426)),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .border(2.dp, secondary, RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "REALITY SHATTERED",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = secondary,
                        letterSpacing = 2.sp
                    )

                    Text(
                        text = "STAGE ${uiState.stage} • LV.${uiState.levelInStage} • ${cfg.name}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    if (uiState.isNewRecord) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = accent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = "★ NEW INFINITY RECORD! ★",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF0A0D1A))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryRow(
                            label = if (uiState.gameMode == GameMode.VS_CPU_AI) "SCORE (YOU vs CPU)" else "FINAL SCORE",
                            value = if (uiState.gameMode == GameMode.VS_CPU_AI) "${uiState.score} vs ${uiState.cpuScore}" else "${uiState.score}",
                            valueColor = Color.White
                        )
                        SummaryRow(
                            label = "STAGE REACHED",
                            value = if (uiState.gameMode == GameMode.VS_CPU_AI) {
                                val verdict = if (uiState.score >= uiState.cpuScore) "YOU WIN!" else "CPU WINS"
                                "STG ${uiState.stage} • $verdict"
                            } else "STAGE ${uiState.stage} (BEST: ${uiState.highestStage})",
                            valueColor = secondary
                        )
                        SummaryRow("PERFECT / TAPS", "${uiState.perfectCount} / ${uiState.tapCount}", accent)
                        SummaryRow("BEST SCORE", "${uiState.highScore}", primary)
                    }

                    if (nativeAd != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AdMobNativeCard(nativeAd = nativeAd, accentColor = primary)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onPlayAgain,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .scale(pulseScale)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(primary, accent)), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Replay, contentDescription = "Warp Again", tint = Color.Black)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("WARP AGAIN ∞", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.Black, letterSpacing = 1.2.sp)
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenGallery,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.2.dp, primary.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f).height(44.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.GridView, contentDescription = "Gallery", tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ILLUSIONS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = onOpenPlayGames,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
                            modifier = Modifier.weight(1f).height(44.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = "Leaderboard", tint = accent, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("RANK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = onBackHome,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.2.dp, secondary.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f).height(44.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.Home, contentDescription = "Home", tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("MENU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            AdMobBannerBar()
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFF8E9AAF), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.Black, fontSize = 15.sp)
    }
}
