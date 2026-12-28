package com.noted.app.perf

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.metrics.performance.JankStats
import androidx.metrics.performance.PerformanceMetricsState

/**
 * Frame timing, so "is it smooth?" is a number instead of an argument.
 *
 * The rules say motion must never drop a frame; nobody can see a dropped frame in
 * a screenshot, and the person building this has no device attached. So the app
 * measures itself: every frame's duration is bucketed, and each screen change logs
 * a one-line summary.
 *
 * Read it with:
 *
 *     adb logcat -s NotedJank
 *
 * A janky frame is one the platform says missed its deadline (16.7 ms at 60 Hz,
 * 8.3 ms at 120 Hz). The p95 is the more honest number than the average: it is
 * what a hitch actually feels like.
 */
object Smoothness {

    private const val TAG = "NotedJank"
    private const val REPORT_EVERY = 120

    private var stats: JankStats? = null
    private var screen = "app"
    private val durations = LongArray(256)
    private var count = 0
    private var janky = 0

    fun isDebug(context: Context): Boolean =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    /** Call once, from the Activity. Release builds skip it entirely. */
    fun install(app: Application, window: Window) {
        if (stats != null || !isDebug(app)) return
        stats = JankStats.createAndTrack(window) { frame ->
            durations[count % durations.size] = frame.frameDurationUiNanos / 1_000_000
            count++
            if (frame.isJank) janky++
            if (count % REPORT_EVERY == 0) report()
        }.also {
            it.isTrackingEnabled = true
            it.setState(PerformanceMetricsState.Holder("screen", screen))
        }
    }

    /** Tag the frames from here on with the screen they happened on. */
    fun screen(name: String) {
        if (screen == name) return
        if (count > 0) report()
        screen = name
        count = 0; janky = 0
        stats?.setState(PerformanceMetricsState.Holder("screen", name))
    }

    fun stop() {
        stats?.isTrackingEnabled = false
        stats = null
    }

    private fun report() {
        val n = minOf(count, durations.size)
        if (n == 0) return
        val samples = durations.copyOf(n).apply { sort() }
        val p50 = samples[(n * 0.50).toInt().coerceAtMost(n - 1)]
        val p95 = samples[(n * 0.95).toInt().coerceAtMost(n - 1)]
        val worst = samples[n - 1]
        val pct = if (n > 0) janky * 100f / count.coerceAtLeast(1) else 0f
        Log.i(
            TAG,
            "screen=$screen frames=$count janky=$janky (${"%.1f".format(pct)}%) " +
                "p50=${p50}ms p95=${p95}ms worst=${worst}ms"
        )
    }
}

/** Walks ContextWrapper chains: a compose view's context is not always the Activity. */
private fun Context.findActivity(): android.app.Activity? {
    var c: Context? = this
    while (c is android.content.ContextWrapper) {
        if (c is android.app.Activity) return c
        c = c.baseContext
    }
    return null
}

/**
 * Attaches the window to [Smoothness] and reports which screen is on top. Debug
 * builds only, and it never throws if the platform refuses to track.
 */
@Composable
fun TrackSmoothness(screen: String) {
    val view = LocalView.current
    DisposableEffect(screen) {
        val window = view.context.findActivity()?.window
        val app = view.context.applicationContext as? Application
        if (window != null && app != null) Smoothness.install(app, window)
        Smoothness.screen(screen)
        onDispose { }
    }
}
