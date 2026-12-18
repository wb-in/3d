package com.example.game.perf

import android.app.ActivityManager
import android.content.Context
import com.example.game.model.FpsTarget
import com.example.game.model.GameSettings
import com.example.game.model.PerformanceStats
import com.example.game.model.QualityPreset
import kotlin.math.roundToInt

/**
 * Adaptive Dynamic FPS & Dynamic Resolution Governor.
 * Monitors rolling frame durations and device RAM (specifically tuned for Android 10+ 4-6 GB RAM devices)
 * to keep frame pacing fluid with zero thermal/GPU stalls.
 */
class PerformanceGovernor(context: Context? = null) {

    private val activityManager = context?.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    private val totalRamMb: Int = queryTotalRamMb()

    private val frameWindowMs = FloatArray(45) { 16.67f }
    private var frameIndex = 0
    private var sampleCount = 0

    private var adaptiveResScale = initialScaleForDevice()
    private var adaptiveTargetFps = initialFpsForDevice()
    private var shadowsEnabled = totalRamMb >= 4600
    private var antiAliasingEnabled = totalRamMb >= 4600
    private var timeSinceAdjustSec = 0f

    var stats: PerformanceStats = buildStats()
        private set

    private fun queryTotalRamMb(): Int {
        val am = activityManager ?: return 4096
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return (info.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(2048)
    }

    private fun queryAppUsedRamMb(): Int {
        val rt = Runtime.getRuntime()
        val usedJavaMb = ((rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L)).toInt()
        val nativeHeapMb = runCatching {
            (android.os.Debug.getNativeHeapAllocatedSize() / (1024L * 1024L)).toInt()
        }.getOrDefault(0)
        return (usedJavaMb + nativeHeapMb).coerceAtLeast(32)
    }

    private fun initialScaleForDevice(): Float = when {
        totalRamMb <= 4200 -> 0.80f
        totalRamMb <= 6200 -> 0.90f
        else -> 1.0f
    }

    private fun initialFpsForDevice(): Int = when {
        totalRamMb <= 3500 -> 45
        else -> 60
    }

    fun applySettings(settings: GameSettings) {
        when (settings.qualityPreset) {
            QualityPreset.PERFORMANCE -> {
                adaptiveResScale = 0.72f
                shadowsEnabled = false
                antiAliasingEnabled = false
            }
            QualityPreset.BALANCED -> {
                adaptiveResScale = 0.88f
                shadowsEnabled = true
                antiAliasingEnabled = false
            }
            QualityPreset.HIGH -> {
                adaptiveResScale = 1.0f
                shadowsEnabled = true
                antiAliasingEnabled = true
            }
            QualityPreset.AUTO -> {
                adaptiveResScale = initialScaleForDevice()
                shadowsEnabled = totalRamMb >= 4600
                antiAliasingEnabled = totalRamMb >= 4600
            }
        }
        adaptiveTargetFps = when (settings.fpsTarget) {
            FpsTarget.AUTO -> initialFpsForDevice()
            else -> settings.fpsTarget.fps
        }
        stats = buildStats()
    }

    /**
     * Records one rendered frame duration and returns true if render parameters changed.
     */
    fun recordFrame(frameDurationMs: Float, dtSec: Float, settings: GameSettings): Boolean {
        val clampedMs = frameDurationMs.coerceIn(1f, 200f)
        frameWindowMs[frameIndex] = clampedMs
        frameIndex = (frameIndex + 1) % frameWindowMs.size
        if (sampleCount < frameWindowMs.size) sampleCount++

        timeSinceAdjustSec += dtSec
        if (timeSinceAdjustSec < 1.25f) {
            return false
        }
        timeSinceAdjustSec = 0f

        val avgMs = currentAvgFrameMs()
        val effectiveTargetFps = if (settings.fpsTarget == FpsTarget.AUTO && settings.dynamicFpsEnabled) {
            adaptiveTargetFps
        } else {
            settings.fpsTarget.fps
        }
        val budgetMs = 1000f / effectiveTargetFps.toFloat()

        var changed = false

        if (settings.qualityPreset == QualityPreset.AUTO || settings.dynamicResolutionEnabled) {
            if (avgMs > budgetMs * 1.18f) {
                // Step down resolution smoothly first
                if (settings.dynamicResolutionEnabled && adaptiveResScale > 0.56f) {
                    adaptiveResScale = (adaptiveResScale - 0.08f).coerceAtLeast(0.55f)
                    changed = true
                } else if (settings.qualityPreset == QualityPreset.AUTO && shadowsEnabled) {
                    shadowsEnabled = false
                    antiAliasingEnabled = false
                    changed = true
                } else if (settings.fpsTarget == FpsTarget.AUTO && settings.dynamicFpsEnabled && adaptiveTargetFps > 30) {
                    adaptiveTargetFps = if (adaptiveTargetFps > 45) 45 else 30
                    changed = true
                }
            } else if (avgMs < budgetMs * 0.72f) {
                // Headroom available: carefully recover fidelity
                if (settings.fpsTarget == FpsTarget.AUTO && settings.dynamicFpsEnabled && adaptiveTargetFps < 60) {
                    adaptiveTargetFps = if (adaptiveTargetFps < 45) 45 else 60
                    changed = true
                } else if (settings.dynamicResolutionEnabled && adaptiveResScale < maxScaleForPreset(settings.qualityPreset)) {
                    adaptiveResScale = (adaptiveResScale + 0.05f).coerceAtMost(maxScaleForPreset(settings.qualityPreset))
                    changed = true
                } else if (settings.qualityPreset == QualityPreset.AUTO && !shadowsEnabled && totalRamMb >= 4200 && adaptiveResScale >= 0.90f) {
                    shadowsEnabled = true
                    changed = true
                }
            }
        }

        stats = buildStats(settings)
        return changed
    }

    private fun maxScaleForPreset(preset: QualityPreset): Float = when (preset) {
        QualityPreset.PERFORMANCE -> 0.78f
        QualityPreset.BALANCED -> 0.92f
        QualityPreset.HIGH -> 1.0f
        QualityPreset.AUTO -> 1.0f
    }

    private fun currentAvgFrameMs(): Float {
        if (sampleCount == 0) return 16.67f
        var sum = 0f
        for (i in 0 until sampleCount) sum += frameWindowMs[i]
        return sum / sampleCount
    }

    private fun buildStats(settings: GameSettings = GameSettings()): PerformanceStats {
        val avgMs = currentAvgFrameMs()
        val targetFps = if (settings.fpsTarget == FpsTarget.AUTO) adaptiveTargetFps else settings.fpsTarget.fps
        val measuredFps = (1000f / avgMs).roundToInt().coerceIn(1, targetFps)
        val maxMonsters = when {
            totalRamMb <= 4200 || adaptiveResScale < 0.70f -> 8
            settings.qualityPreset == QualityPreset.PERFORMANCE -> 8
            else -> 12
        }
        val tier = when {
            adaptiveResScale <= 0.72f -> "Turbo (Eco)"
            adaptiveResScale <= 0.88f -> "Smooth"
            else -> "Crisp"
        }
        return PerformanceStats(
            currentFps = measuredFps,
            avgFrameTimeMs = avgMs,
            resolutionScale = if (settings.dynamicResolutionEnabled) adaptiveResScale else maxScaleForPreset(settings.qualityPreset),
            targetFps = targetFps,
            shadowsEnabled = shadowsEnabled,
            antiAliasingEnabled = antiAliasingEnabled,
            maxActiveMonsters = maxMonsters,
            ramUsedMb = queryAppUsedRamMb(),
            deviceTotalRamMb = totalRamMb,
            tierLabel = tier,
        )
    }

    fun shouldRenderFrame(nowNs: Long, lastRenderNs: Long, targetFps: Int): Boolean {
        val minFrameNs = (1_000_000_000L / targetFps.coerceIn(24, 120)) - 1_500_000L
        return (nowNs - lastRenderNs) >= minFrameNs
    }
}
