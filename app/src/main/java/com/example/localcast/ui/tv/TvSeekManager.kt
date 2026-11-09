package com.example.localcast.ui.tv

/**
 * TV Video Player Smart Seek Manager:
 * Supports smooth, accumulating multi-skip (10s, 20s, 30s, 40s...)
 * whether the video player controls UI is visible or hidden.
 *
 * Each consecutive press in the same direction adds 10 seconds to the accumulated skip,
 * showing the exact accumulated time (e.g. +10s, +20s, +30s, +40s...).
 * Automatically resets after 1.2s of inactivity or when changing direction.
 */
object TvSeekManager {
    private var lastSeekTimestamp: Long = 0L
    private var lastSeekDirection: Int = 0 // +1 for forward, -1 for rewind
    private var accumulatedSeconds: Int = 0
    private var streakBasePositionMs: Long = 0L

    class SeekResult(
        @JvmField val targetPositionMs: Long,
        @JvmField val badgeText: String,
        @JvmField val accumulatedSeconds: Int = 10,
        @JvmField val isConsecutive: Boolean = false
    )

    @JvmStatic
    fun calculateSeek(
        forward: Boolean,
        isUiVisible: Boolean,
        currentPos: Long,
        duration: Long
    ): SeekResult {
        val now = System.currentTimeMillis()
        val dir = if (forward) 1 else -1
        val isConsecutive = (dir == lastSeekDirection) && (now - lastSeekTimestamp < 1200L)

        if (isConsecutive) {
            accumulatedSeconds += 10
        } else {
            // New streak starts
            accumulatedSeconds = 10
            streakBasePositionMs = currentPos
            lastSeekDirection = dir
        }
        lastSeekTimestamp = now

        val totalDeltaMs = accumulatedSeconds * 1000L
        val targetPos = if (forward) {
            (streakBasePositionMs + totalDeltaMs).coerceAtMost(duration)
        } else {
            (streakBasePositionMs - totalDeltaMs).coerceAtLeast(0L)
        }

        val formatted = formatSeconds(accumulatedSeconds)
        val badge = if (forward) "+$formatted  »»»" else "«««  -$formatted"

        return SeekResult(
            targetPositionMs = targetPos,
            badgeText = badge,
            accumulatedSeconds = accumulatedSeconds,
            isConsecutive = isConsecutive
        )
    }

    private fun formatSeconds(sec: Int): String {
        return if (sec < 60) {
            "${sec}s"
        } else {
            val m = sec / 60
            val s = sec % 60
            if (s == 0) "${sec}s (${m}m)" else "${sec}s (${m}m ${s}s)"
        }
    }

    @JvmStatic
    fun reset() {
        accumulatedSeconds = 0
        lastSeekDirection = 0
        lastSeekTimestamp = 0L
        streakBasePositionMs = 0L
    }
}
