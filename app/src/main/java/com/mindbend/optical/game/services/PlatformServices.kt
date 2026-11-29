package com.mindbend.optical.game.services

import android.app.Activity
import android.content.Context
import android.os.Bundle
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.PlayGamesSdk
import com.google.firebase.analytics.FirebaseAnalytics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Coordinates Google Play Games Services v2, AdMob SDK initialization,
 * and Firebase Analytics event telemetry safely offline/online.
 */
class PlatformServices(private val context: Context) {

    private val _isPlayGamesAuthenticated = MutableStateFlow(false)
    val isPlayGamesAuthenticated: StateFlow<Boolean> = _isPlayGamesAuthenticated.asStateFlow()

    private val _playGamesPlayerName = MutableStateFlow<String?>(null)
    val playGamesPlayerName: StateFlow<String?> = _playGamesPlayerName.asStateFlow()

    private var analytics: FirebaseAnalytics? = null

    fun initializeAll(activity: Activity) {
        try {
            PlayGamesSdk.initialize(context)
        } catch (_: Throwable) {
        }

        try {
            MobileAds.initialize(context) { }
        } catch (_: Throwable) {
        }

        try {
            analytics = FirebaseAnalytics.getInstance(context)
        } catch (_: Throwable) {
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

    fun openPlayGamesAchievements(activity: Activity) {
        try {
            if (!_isPlayGamesAuthenticated.value) {
                signInPlayGames(activity)
                return
            }
            PlayGames.getAchievementsClient(activity).achievementsIntent
                .addOnSuccessListener { intent ->
                    activity.startActivityForResult(intent, RC_ACHIEVEMENT_UI)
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
        private const val RC_ACHIEVEMENT_UI = 9005
    }
}
