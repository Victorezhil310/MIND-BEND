package com.mindbend.optical.game.services

import android.app.Activity
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.mindbend.optical.game.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

/**
 * Lifecycle-safe AdMob manager for App Open, Banner, Interstitial, and Native Advanced ads.
 * Uses BuildConfig IDs injected from gitignored admob.properties and releases all native
 * references on destroy to prevent memory leaks or frame lag.
 */
class AdManager {

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAppOpen = false
    private var isShowingAppOpen = false
    private var appOpenLoadTimeMs = 0L
    private var hasShownInitialAppOpen = false

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false
    private var gameOverCounter = 0

    private val _nativeAd = MutableStateFlow<NativeAd?>(null)
    val nativeAd: StateFlow<NativeAd?> = _nativeAd.asStateFlow()
    private var isLoadingNative = false

    fun preloadAll(context: Context) {
        val appCtx = context.applicationContext
        loadAppOpenAd(appCtx)
        loadInterstitialAd(appCtx)
        loadNativeAd(appCtx)
    }

    fun loadAppOpenAd(context: Context) {
        if (isLoadingAppOpen || isAppOpenAvailable()) return
        isLoadingAppOpen = true
        val request = AdRequest.Builder().build()
        AppOpenAd.load(
            context.applicationContext,
            BuildConfig.ADMOB_APP_OPEN_ID,
            request,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    appOpenLoadTimeMs = Date().time
                    isLoadingAppOpen = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingAppOpen = false
                }
            }
        )
    }

    private fun isAppOpenAvailable(): Boolean {
        if (appOpenAd == null) return false
        val elapsedHours = (Date().time - appOpenLoadTimeMs) / (1000L * 60L * 60L)
        return elapsedHours < 4L
    }

    fun showAppOpenOnStartIfReady(activity: Activity) {
        if (hasShownInitialAppOpen || isShowingAppOpen || !isAppOpenAvailable()) {
            loadAppOpenAd(activity.applicationContext)
            return
        }
        val ad = appOpenAd ?: return
        hasShownInitialAppOpen = true
        isShowingAppOpen = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingAppOpen = false
                loadAppOpenAd(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                appOpenAd = null
                isShowingAppOpen = false
                loadAppOpenAd(activity.applicationContext)
            }
        }
        ad.show(activity)
    }

    fun loadInterstitialAd(context: Context) {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        val request = AdRequest.Builder().build()
        InterstitialAd.load(
            context.applicationContext,
            BuildConfig.ADMOB_INTERSTITIAL_ID,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoadingInterstitial = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    isLoadingInterstitial = false
                }
            }
        )
    }

    fun onGameOverMaybeShowInterstitial(activity: Activity) {
        gameOverCounter++
        if (gameOverCounter % 2 != 0) {
            loadInterstitialAd(activity.applicationContext)
            return
        }
        val ad = interstitialAd
        if (ad == null) {
            loadInterstitialAd(activity.applicationContext)
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitialAd(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                loadInterstitialAd(activity.applicationContext)
            }
        }
        ad.show(activity)
    }

    fun loadNativeAd(context: Context) {
        if (isLoadingNative) return
        isLoadingNative = true
        val appCtx = context.applicationContext
        val loader = AdLoader.Builder(appCtx, BuildConfig.ADMOB_NATIVE_ID)
            .forNativeAd { ad ->
                _nativeAd.value?.destroy()
                _nativeAd.value = ad
                isLoadingNative = false
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingNative = false
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .build()
            )
            .build()
        loader.loadAd(AdRequest.Builder().build())
    }

    fun destroy() {
        appOpenAd = null
        interstitialAd = null
        _nativeAd.value?.destroy()
        _nativeAd.value = null
    }
}

@Composable
fun AdMobBannerBar(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val adView = remember(context) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = BuildConfig.ADMOB_BANNER_ID
            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(adView) {
        onDispose {
            adView.destroy()
        }
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { adView },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AdMobNativeCard(
    nativeAd: NativeAd?,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    if (nativeAd == null) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0C1020))
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        AndroidView(
            factory = { ctx ->
                val adView = NativeAdView(ctx)
                val root = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                val iconView = ImageView(ctx).apply {
                    val sizePx = TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP, 44f, ctx.resources.displayMetrics
                    ).toInt()
                    layoutParams = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                        marginEnd = 20
                    }
                    scaleType = ImageView.ScaleType.CENTER_CROP
                }

                val textCol = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }

                val badgeAndTitle = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }

                val adBadge = TextView(ctx).apply {
                    text = "AD"
                    textSize = 9f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(android.graphics.Color.BLACK)
                    setPadding(10, 2, 10, 2)
                    background = GradientDrawable().apply {
                        setColor(android.graphics.Color.parseColor("#76FF03"))
                        cornerRadius = 8f
                    }
                }

                val headlineView = TextView(ctx).apply {
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(android.graphics.Color.WHITE)
                    maxLines = 1
                    setPadding(12, 0, 8, 0)
                }

                val bodyView = TextView(ctx).apply {
                    textSize = 11f
                    setTextColor(android.graphics.Color.parseColor("#9FB0C9"))
                    maxLines = 2
                }

                val ctaView = Button(ctx).apply {
                    textSize = 11f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(android.graphics.Color.BLACK)
                    isAllCaps = true
                    setPadding(22, 8, 22, 8)
                    background = GradientDrawable().apply {
                        setColor(android.graphics.Color.parseColor("#00E5FF"))
                        cornerRadius = 24f
                    }
                }

                badgeAndTitle.addView(adBadge)
                badgeAndTitle.addView(headlineView)
                textCol.addView(badgeAndTitle)
                textCol.addView(bodyView)
                root.addView(iconView)
                root.addView(textCol)
                root.addView(ctaView)

                adView.addView(root)
                adView.iconView = iconView
                adView.headlineView = headlineView
                adView.bodyView = bodyView
                adView.callToActionView = ctaView
                adView
            },
            update = { adView ->
                (adView.headlineView as? TextView)?.text = nativeAd.headline ?: ""
                val body = nativeAd.body
                (adView.bodyView as? TextView)?.apply {
                    text = body ?: ""
                    visibility = if (body.isNullOrBlank()) View.GONE else View.VISIBLE
                }
                val icon = nativeAd.icon?.drawable
                (adView.iconView as? ImageView)?.apply {
                    setImageDrawable(icon)
                    visibility = if (icon == null) View.GONE else View.VISIBLE
                }
                val cta = nativeAd.callToAction
                (adView.callToActionView as? Button)?.apply {
                    text = cta ?: "OPEN"
                    visibility = if (cta.isNullOrBlank()) View.GONE else View.VISIBLE
                }
                adView.setNativeAd(nativeAd)
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
