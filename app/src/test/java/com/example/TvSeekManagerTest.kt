package com.example

import com.example.localcast.ui.tv.TvSeekManager
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TvSeekManagerTest {

    @Before
    fun setUp() {
        TvSeekManager.reset()
    }

    @Test
    fun hiddenUiSkip_accumulatesConsecutiveForwardPresses() {
        val duration = 3_600_000L
        val r1 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1000L)
        assertEquals(110_000L, r1.targetPositionMs)
        assertEquals("+10s  »»»", r1.badgeText)

        // Even if player.currentPosition hasn't updated yet (still 100_000L), consecutive press chains from 110_000L
        val r2 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1250L)
        assertEquals(120_000L, r2.targetPositionMs)
        assertEquals("+20s  »»»", r2.badgeText)

        val r3 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1500L)
        assertEquals(130_000L, r3.targetPositionMs)
        assertEquals("+30s  »»»", r3.badgeText)

        val r4 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1750L)
        assertEquals(140_000L, r4.targetPositionMs)
        assertEquals("+40s  »»»", r4.badgeText)

        val r5 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 2000L)
        assertEquals(150_000L, r5.targetPositionMs)
        assertEquals("+50s  »»»", r5.badgeText)

        val r6 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 2250L)
        assertEquals(160_000L, r6.targetPositionMs)
        assertEquals("+1 min  »»»", r6.badgeText)

        val r7 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 2500L)
        assertEquals(170_000L, r7.targetPositionMs)
        assertEquals("+1m 10s  »»»", r7.badgeText)
    }

    @Test
    fun hiddenUiSkip_accumulatesConsecutiveRewindAndHandlesDirectionFlip() {
        val duration = 3_600_000L
        val f1 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1000L)
        assertEquals(110_000L, f1.targetPositionMs)
        assertEquals("+10s  »»»", f1.badgeText)

        val f2 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1300L)
        assertEquals(120_000L, f2.targetPositionMs)
        assertEquals("+20s  »»»", f2.badgeText)

        // Flip direction immediately within burst -> steps back from pending 120_000L to 110_000L and resets badge to -10s
        val b1 = TvSeekManager.calculateSeek(forward = false, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1600L)
        assertEquals(110_000L, b1.targetPositionMs)
        assertEquals("«««  -10s", b1.badgeText)

        val b2 = TvSeekManager.calculateSeek(forward = false, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1900L)
        assertEquals(100_000L, b2.targetPositionMs)
        assertEquals("«««  -20s", b2.badgeText)
    }

    @Test
    fun hiddenUiSkip_resetsAfterInactivityWindow() {
        val duration = 3_600_000L
        TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1000L)
        val r2 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1300L)
        assertEquals("+20s  »»»", r2.badgeText)

        // After > 2500ms inactivity, resets back to +10s from currentPos
        val rAfterWait = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 125_000L, duration = duration, now = 4000L)
        assertEquals(135_000L, rAfterWait.targetPositionMs)
        assertEquals("+10s  »»»", rAfterWait.badgeText)
    }

    @Test
    fun hiddenUiSkip_continuesAccumulatingWithin2500msWindow() {
        val duration = 3_600_000L
        val r1 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 1000L)
        assertEquals("+10s  »»»", r1.badgeText)

        // 2.0s pause between skips still accumulates (+20s -> +30s) smoothly
        val r2 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 3000L)
        assertEquals(120_000L, r2.targetPositionMs)
        assertEquals("+20s  »»»", r2.badgeText)

        val r3 = TvSeekManager.calculateSeek(forward = true, isUiVisible = false, currentPos = 100_000L, duration = duration, now = 5100L)
        assertEquals(130_000L, r3.targetPositionMs)
        assertEquals("+30s  »»»", r3.badgeText)
    }
}
