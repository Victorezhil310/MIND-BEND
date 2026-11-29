package com.mindbend.optical.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.mindbend.optical.game.model.GameEngine
import com.mindbend.optical.game.model.GameState
import com.mindbend.optical.game.services.PlatformServices
import com.mindbend.optical.game.ui.*

class MainActivity : ComponentActivity() {

    private lateinit var gameEngine: GameEngine
    private lateinit var platformServices: PlatformServices

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        gameEngine = GameEngine(applicationContext)
        platformServices = PlatformServices(applicationContext).also {
            it.initializeAll(this)
        }

        setContent {
            MindBendTheme {
                val uiState by gameEngine.uiState.collectAsState()
                val isPlayGamesAuthed by platformServices.isPlayGamesAuthenticated.collectAsState()
                val playGamesName by platformServices.playGamesPlayerName.collectAsState()
                var showGallery by remember { mutableStateOf(false) }

                // Log Firebase Analytics on Game Over transition
                LaunchedEffect(uiState.gameState) {
                    if (uiState.gameState == GameState.GAME_OVER) {
                        platformServices.logRunEnd(
                            score = uiState.score,
                            stage = uiState.stage,
                            taps = uiState.tapCount,
                            perfectTaps = uiState.perfectCount
                        )
                    }
                }

                // Frame loop for smooth 60fps canvas animation & perceptual physics
                LaunchedEffect(Unit) {
                    var lastTime = System.nanoTime()
                    while (true) {
                        val now = System.nanoTime()
                        val deltaSec = ((now - lastTime) / 1_000_000_000f).coerceAtMost(0.05f)
                        lastTime = now

                        gameEngine.updateFrame(deltaSec)
                        withFrameNanos { }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(uiState.colorPalette.background)
                        .then(
                            if (uiState.gameState == GameState.PLAYING && !showGallery) {
                                Modifier.pointerInput(Unit) {
                                    detectTapGestures(
                                        onTap = { gameEngine.handleScreenTap() }
                                    )
                                }
                            } else Modifier
                        )
                ) {
                    OpticalIllusionCanvas(
                        uiState = uiState,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (showGallery) {
                        IllusionGalleryScreen(
                            uiState = uiState,
                            onSelectIllusion = { gameEngine.selectIllusion(it) },
                            onSelectPalette = { gameEngine.selectPalette(it) },
                            onBack = { showGallery = false }
                        )
                    } else {
                        when (uiState.gameState) {
                            GameState.START -> {
                                StartScreen(
                                    uiState = uiState,
                                    isPlayGamesAuthed = isPlayGamesAuthed,
                                    playGamesName = playGamesName,
                                    onStartGame = {
                                        platformServices.logRunStart(
                                            mode = uiState.gameMode.name,
                                            startStage = uiState.selectedStartStage
                                        )
                                        gameEngine.startGame()
                                    },
                                    onSelectMode = { gameEngine.setGameMode(it) },
                                    onSelectStartStage = { gameEngine.selectStartingStage(it) },
                                    onSelectPalette = { gameEngine.selectPalette(it) },
                                    onToggleMute = { gameEngine.toggleToneMute() },
                                    onOpenPlayGames = { platformServices.openPlayGamesLeaderboards(this@MainActivity) }
                                )
                            }
                            GameState.PLAYING -> {
                                GameScreen(
                                    uiState = uiState,
                                    onToggleMute = { gameEngine.toggleToneMute() }
                                )
                            }
                            GameState.GAME_OVER -> {
                                GameOverScreen(
                                    uiState = uiState,
                                    onPlayAgain = {
                                        platformServices.logRunStart(
                                            mode = uiState.gameMode.name,
                                            startStage = uiState.selectedStartStage
                                        )
                                        gameEngine.startGame()
                                    },
                                    onOpenGallery = { showGallery = true },
                                    onOpenPlayGames = { platformServices.openPlayGamesLeaderboards(this@MainActivity) },
                                    onBackHome = { gameEngine.returnToStart() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
