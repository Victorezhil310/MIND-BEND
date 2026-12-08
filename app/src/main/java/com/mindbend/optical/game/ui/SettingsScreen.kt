package com.mindbend.optical.game.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindbend.optical.game.model.ColorPalette
import com.mindbend.optical.game.model.MindBendUiState
import com.mindbend.optical.game.services.CloudScoreEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: MindBendUiState,
    isPlayGamesAuthed: Boolean,
    playGamesName: String?,
    cloudSyncStatus: String,
    cloudScores: List<CloudScoreEntry>,
    onToggleMute: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleReducedMotion: () -> Unit,
    onSelectPalette: (ColorPalette) -> Unit,
    onOpenPlayGames: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cfg = uiState.stageConfig
    val primary = if (uiState.useCustomPalette) uiState.colorPalette.primary else cfg.primary
    val accent = if (uiState.useCustomPalette) uiState.colorPalette.accent else cfg.accent

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "SETTINGS & SYNC ∞",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 1.4.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1B))
            )
        },
        containerColor = Color(0xFF070A14),
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingToggleCard(
                title = "SYNTH AUDIO & CHIMES",
                subtitle = "Pentatonic chimes, harmonic bells & sub-bass pulse",
                checked = !uiState.isToneMuted,
                accent = primary,
                onCheckedChange = { onToggleMute() }
            )

            SettingToggleCard(
                title = "TACTILE HAPTICS",
                subtitle = "Vibrate on Phase Gate lock and Stage Warp transitions",
                checked = uiState.hapticsEnabled,
                accent = accent,
                onCheckedChange = { onToggleHaptics() }
            )

            SettingToggleCard(
                title = "REDUCED MOTION / COMFORT",
                subtitle = "Softens strobe flashes, chroma splits, and camera shake",
                checked = uiState.reducedMotion,
                accent = Color(0xFFFFAB00),
                onCheckedChange = { onToggleReducedMotion() }
            )

            // Palette Selector
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101526)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("COLOR THEME", fontSize = 12.sp, fontWeight = FontWeight.Black, color = primary, letterSpacing = 1.2.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ColorPalette.values().forEach { palette ->
                            val selected = uiState.useCustomPalette && uiState.colorPalette == palette
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.background)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) palette.primary else Color.White.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectPalette(palette) },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(palette.primary)
                                )
                            }
                        }
                    }
                }
            }

            // Play Games & Cloud Sync Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101526)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, tint = accent)
                            Column {
                                Text("REAL CLOUD & PLAY GAMES", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                                Text(
                                    text = if (isPlayGamesAuthed) "Connected: ${playGamesName ?: "Player"} • $cloudSyncStatus" else cloudSyncStatus,
                                    fontSize = 11.sp,
                                    color = Color(0xFF9FB0C9)
                                )
                            }
                        }
                        Button(
                            onClick = onOpenPlayGames,
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPlayGamesAuthed) "RANKS" else "SIGN IN", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    if (cloudScores.isNotEmpty()) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                        Text("GLOBAL LIVE TOP SCORES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = primary, letterSpacing = 1.2.sp)
                        cloudScores.forEachIndexed { idx, entry ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("#${idx + 1} ${entry.playerName}", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("${entry.score} (STG ${entry.stage})", fontSize = 12.sp, color = accent, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            // Policy Links & Version
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101526)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://mind-bend-five.vercel.app/privacy")))
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Privacy Policy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = primary, modifier = Modifier.size(16.dp))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://mind-bend-five.vercel.app/terms")))
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Terms of Service", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = primary, modifier = Modifier.size(16.dp))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    Text("MIND BEND ∞ • VERSION 3.0", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E9AAF))
                }
            }
        }
    }
}

@Composable
private fun SettingToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101526)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text(subtitle, fontSize = 11.sp, color = Color(0xFF8E9AAF))
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent)
            )
        }
    }
}
