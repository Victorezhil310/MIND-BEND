package com.mindbend.optical.game.services

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.PlayGamesSdk
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CloudScoreEntry(
    val playerName: String,
    val score: Int,
    val stage: Int
)

/**
 * Coordinates Google Play Games Services v2, AdMob SDK initialization,
 * Firebase Analytics telemetry, Firebase Firestore cloud leaderboard sync,
 * and Android hardware haptics safely with zero memory leaks.
 */
class PlatformServices(private val context: Context) {

    private val appContext = context.applicationContext

    private val _isPlayGamesAuthenticated = MutableStateFlow(false)
    val isPlayGamesAuthenticated: StateFlow<Boolean> = _isPlayGamesAuthenticated.asStateFlow()

    private val _playGamesPlayerName = MutableStateFlow<String?>(null)
    val playGamesPlayerName: StateFlow<String?> = _playGamesPlayerName.asStateFlow()

    private val _cloudScores = MutableStateFlow<List<CloudScoreEntry>>(emptyList())
    val cloudScores: StateFlow<List<CloudScoreEntry>> = _cloudScores.asStateFlow()

    private val _cloudSyncStatus = MutableStateFlow("ONLINE SYNC READY")
    val cloudSyncStatus: StateFlow<String> = _cloudSyncStatus.asStateFlow()

    private var analytics: FirebaseAnalytics? = null
    private var firestore: FirebaseFirestore? = null

    fun initializeAll(activity: Activity) {
        try {
            PlayGamesSdk.initialize(appContext)
        } catch (_: Throwable) {
        }

        try {
            MobileAds.initialize(appContext) { }
        } catch (_: Throwable) {
        }

        try {
            analytics = FirebaseAnalytics.getInstance(appContext)
        } catch (_: Throwable) {
        }

        try {
            firestore = FirebaseFirestore.getInstance()
            fetchGlobalTopScores()
        } catch (_: Throwable) {
            _cloudSyncStatus.value = "OFFLINE LOCAL MODE"
        }

        checkPlayGamesAuth(activity)
    }

    fun checkPlayGamesAuth(activity: Activity) {
        try {
            val signInClient = PlayGames.getGamesSignInClient(activity)
            signInClient.isAuthenticated.addOnCompleteListener { task ->
                val authed = task.isSuccessful && (task.result?.isAuthenticated == true)
                _isPlayGamesAuthenticated.value = authed
                if (authed) {
                    loadPlayerProfile(activity)
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun signInPlayGames(activity: Activity) {
        try {
            PlayGames.getGamesSignInClient(activity).signIn().addOnCompleteListener { task ->
                val authed = task.isSuccessful && (task.result?.isAuthenticated == true)
                _isPlayGamesAuthenticated.value = authed
                if (authed) {
                    loadPlayerProfile(activity)
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun loadPlayerProfile(activity: Activity) {
        try {
            PlayGames.getPlayersClient(activity).currentPlayer.addOnSuccessListener { player ->
                _playGamesPlayerName.value = player.displayName
            }
        } catch (_: Throwable) {
        }
    }

    fun openPlayGamesLeaderboards(activity: Activity) {
        try {
            if (!_isPlayGamesAuthenticated.value) {
                signInPlayGames(activity)
                return
            }
            PlayGames.getLeaderboardsClient(activity).allLeaderboardsIntent
                .addOnSuccessListener { intent ->
                    activity.startActivityForResult(intent, RC_LEADERBOARD_UI)
                }
        } catch (_: Throwable) {
        }
    }

    fun syncScoreToCloud(score: Int, stage: Int, taps: Int) {
        if (score <= 0) return
        val db = firestore ?: return
        val player = _playGamesPlayerName.value?.takeIf { it.isNotBlank() } ?: "INFINITE RUNNER"
        val payload = hashMapOf(
            "playerName" to player,
            "score" to score,
            "stage" to stage,
            "taps" to taps,
            "updatedAt" to System.currentTimeMillis()
        )
        try {
            db.collection("mindbend_leaderboard")
                .add(payload)
                .addOnSuccessListener {
                    _cloudSyncStatus.value = "CLOUD SYNCED"
                    fetchGlobalTopScores()
                }
                .addOnFailureListener {
                    _cloudSyncStatus.value = "LOCAL SAVED"
                }
        } catch (_: Throwable) {
        }
    }

    fun fetchGlobalTopScores() {
        val db = firestore ?: return
        try {
            db.collection("mindbend_leaderboard")
                .orderBy("score", Query.Direction.DESCENDING)
                .limit(5)
                .get()
                .addOnSuccessListener { snap ->
                    val list = snap.documents.mapNotNull { doc ->
                        val name = doc.getString("playerName") ?: return@mapNotNull null
                        val sc = doc.getLong("score")?.toInt() ?: 0
                        val st = doc.getLong("stage")?.toInt() ?: 1
                        CloudScoreEntry(name, sc, st)
                    }
                    _cloudScores.value = list
                    _cloudSyncStatus.value = "CLOUD LIVE"
                }
                .addOnFailureListener {
                    _cloudSyncStatus.value = "LOCAL MODE"
                }
        } catch (_: Throwable) {
        }
    }

    fun triggerHaptic(isPerfect: Boolean) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return
            val ms = if (isPerfect) 24L else 12L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = if (isPerfect) 180 else 100
                vibrator.vibrate(VibrationEffect.createOneShot(ms, amp))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(ms)
            }
        } catch (_: Throwable) {
        }
    }

    fun logRunStart(mode: String, startStage: Int) {
        try {
            val bundle = Bundle().apply {
                putString("game_mode", mode)
                putInt("start_stage", startStage)
            }
            analytics?.logEvent("mindbend_run_start", bundle)
        } catch (_: Throwable) {
        }
    }

    fun logRunEnd(score: Int, stage: Int, taps: Int, perfectTaps: Int) {
        try {
            val bundle = Bundle().apply {
                putInt(FirebaseAnalytics.Param.SCORE, score)
                putInt(FirebaseAnalytics.Param.LEVEL, stage)
                putInt("taps", taps)
                putInt("perfect_taps", perfectTaps)
            }
            analytics?.logEvent(FirebaseAnalytics.Event.POST_SCORE, bundle)
        } catch (_: Throwable) {
        }
    }

    companion object {
        private const val RC_LEADERBOARD_UI = 9004
    }
}
