package com.mindbend.optical.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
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
        gameEngine.onTapHaptic = { isPerfect ->
            platformServices.triggerHaptic(isPerfect)
        }

        setContent {
            MindBendTheme {
                val uiState by gameEngine.uiState.collectAsState()
                val isPlayGamesAuthed by platformServices.isPlayGamesAuthenticated.collectAsState()
                val playGamesName by platformServices.playGamesPlayerName.collectAsState()
                val cloudSyncStatus by platformServices.cloudSyncStatus.collectAsState()
                val cloudScores by platformServices.cloudScores.collectAsState()

                var showGallery by remember { mutableStateOf(false) }
                var showSettings by remember { mutableStateOf(false) }
                val focusRequester = remember { FocusRequester() }

                LaunchedEffect(Unit) {
                    focusRequester.requestFocus()
                }

                // Log Firebase Analytics & sync cloud score on Game Over
                LaunchedEffect(uiState.gameState) {
                    if (uiState.gameState == GameState.GAME_OVER) {
                        platformServices.logRunEnd(
                            score = uiState.score,
                            stage = uiState.stage,
                            taps = uiState.tapCount,
                            perfectTaps = uiState.perfectCount
                        )
                        platformServices.syncScoreToCloud(
                            score = uiState.score,
                            stage = uiState.stage,
                            taps = uiState.tapCount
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
                        .focusRequester(focusRequester)
                        .focusable()
                        .onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown) {
                                when (event.key) {
                                    Key.Spacebar, Key.Enter, Key.DirectionCenter -> {
                                        if (!showGallery && !showSettings) {
                                            when (uiState.gameState) {
                                                GameState.PLAYING -> gameEngine.handleScreenTap()
                                                GameState.START, GameState.GAME_OVER -> {
                                                    platformServices.logRunStart(uiState.gameMode.name, uiState.selectedStartStage)
                                                    gameEngine.startGame()
                                                }
                                            }
                                            true
                                        } else false
                                    }
                                    Key.Escape -> {
                                        when {
                                            showSettings -> { showSettings = false; true }
                                            showGallery -> { showGallery = false; true }
                                            uiState.gameState == GameState.PLAYING -> { gameEngine.returnToStart(); true }
                                            else -> false
                                        }
                                    }
                                    Key.M -> {
                                        gameEngine.toggleToneMute()
                                        true
                                    }
                                    else -> false
                                }
                            } else false
                        }
                        .then(
                            if (uiState.gameState == GameState.PLAYING && !showGallery && !showSettings) {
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

                    when {
                        showSettings -> {
                            SettingsScreen(
                                uiState = uiState,
                                isPlayGamesAuthed = isPlayGamesAuthed,
                                playGamesName = playGamesName,
                                cloudSyncStatus = cloudSyncStatus,
                                cloudScores = cloudScores,
                                onToggleMute = { gameEngine.toggleToneMute() },
                                onToggleHaptics = { gameEngine.toggleHaptics() },
                                onToggleReducedMotion = { gameEngine.toggleReducedMotion() },
                                onSelectPalette = { gameEngine.selectPalette(it) },
                                onOpenPlayGames = { platformServices.openPlayGamesLeaderboards(this@MainActivity) },
                                onBack = { showSettings = false }
                            )
                        }
                        showGallery -> {
                            IllusionGalleryScreen(
                                uiState = uiState,
                                onSelectIllusion = { gameEngine.selectIllusion(it) },
                                onSelectPalette = { gameEngine.selectPalette(it) },
                                onBack = { showGallery = false }
                            )
                        }
                        else -> {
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
                                        onOpenSettings = { showSettings = true },
                                        onOpenPlayGames = { platformServices.openPlayGamesLeaderboards(this@MainActivity) }
                                    )
                                }
                                GameState.PLAYING -> {
                                    GameScreen(
                                        uiState = uiState,
                                        onToggleMute = { gameEngine.toggleToneMute() },
                                        onBackToStart = { gameEngine.returnToStart() }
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

    override fun onDestroy() {
        gameEngine.release()
        super.onDestroy()
    }
}
