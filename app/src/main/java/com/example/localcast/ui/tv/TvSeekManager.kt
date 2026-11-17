package com.example.localcast.ui.tv

/**
 * TV Video Player Smart Seek Manager (VLC on Android TV behavior):
 * 1. When video player UI is NOT visible:
 *    - Always skips by 10 seconds per press while keeping the controls HUD hidden.
 *    - Accumulates consecutive same-direction presses in the overlay badge
 *      (+10s -> +20s -> +30s -> +40s -> ... -> +1 min -> +1m 10s) and chains
 *      target positions smoothly from the pending target instead of stale player position.
 * 2. When video player UI IS visible:
 *    - Progressive fast skip speeds (10s -> 30s -> 50s -> 2 min -> 5 min)
 *    - Rapid consecutive presses escalate the skip speed, making long movie seeks effortless.
 *    - Automatically resets after 2.5s of inactivity.
 */
object TvSeekManager {
    private const val SEEK_SESSION_WINDOW_MS = 2500L
    private const val HIDDEN_UI_STEP_MS = 10_000L

    private var lastSeekTimestamp: Long = 0L
    private var lastSeekDirection: Int = 0 // +1 for forward, -1 for rewind
    private var progressiveStepIndex: Int = 0
    private var accumulatedDeltaMs: Long = 0L
    private var pendingTargetPosMs: Long = -1L

    private val STEP_MS = longArrayOf(10_000L, 30_000L, 50_000L, 120_000L, 300_000L)
    private val STEP_LABELS = arrayOf("10s", "30s", "50s", "2 min", "5 min")

    class SeekResult(
        @JvmField val targetPositionMs: Long,
        @JvmField val badgeText: String
    )

    @JvmStatic
    @JvmOverloads
    fun calculateSeek(
        forward: Boolean,
        isUiVisible: Boolean,
        currentPos: Long,
        duration: Long,
        now: Long = System.currentTimeMillis()
    ): SeekResult {
        val dir = if (forward) 1 else -1
        val withinWindow = (lastSeekTimestamp > 0L) && (now - lastSeekTimestamp < SEEK_SESSION_WINDOW_MS)
        val isConsecutive = (dir == lastSeekDirection) && withinWindow
        val basePos = if (withinWindow && pendingTargetPosMs >= 0L) pendingTargetPosMs else currentPos.coerceAtLeast(0L)
        val effectiveDuration = if (duration > 0L) duration else Long.MAX_VALUE

        val deltaMs: Long
        val label: String

        if (!isUiVisible) {
            // UI NOT visible: 10s step per press, accumulate total skipped in badge (+10s, +20s, +30s...)
            deltaMs = HIDDEN_UI_STEP_MS
            accumulatedDeltaMs = if (isConsecutive) {
                accumulatedDeltaMs + HIDDEN_UI_STEP_MS
            } else {
                HIDDEN_UI_STEP_MS
            }
            progressiveStepIndex = 0
            label = formatDurationLabel(accumulatedDeltaMs)
        } else {
            // UI IS visible: Progressive speeds (10s -> 30s -> 50s -> 2 min -> 5 min)
            if (isConsecutive) {
                if (progressiveStepIndex < STEP_MS.size - 1) {
                    progressiveStepIndex++
                }
            } else {
                progressiveStepIndex = 0
            }
            deltaMs = STEP_MS[progressiveStepIndex]
            accumulatedDeltaMs = deltaMs
            label = STEP_LABELS[progressiveStepIndex]
        }

        lastSeekDirection = dir
        lastSeekTimestamp = now

        val targetPos = if (forward) {
            (basePos + deltaMs).coerceAtMost(effectiveDuration)
        } else {
            (basePos - deltaMs).coerceAtLeast(0L)
        }
        pendingTargetPosMs = targetPos

        val badge = if (forward) "+$label  »»»" else "«««  -$label"
        return SeekResult(targetPos, badge)
    }

    @JvmStatic
    fun formatDurationLabel(deltaMs: Long): String {
        val totalSec = (deltaMs / 1000L).coerceAtLeast(0L)
        if (totalSec < 60L) {
            return "${totalSec}s"
        }
        val mins = totalSec / 60L
        val remSec = totalSec % 60L
        return if (remSec == 0L) {
            "$mins min"
        } else {
            "${mins}m ${remSec}s"
        }
    }

    @JvmStatic
    fun reset() {
        progressiveStepIndex = 0
        lastSeekDirection = 0
        lastSeekTimestamp = 0L
        accumulatedDeltaMs = 0L
        pendingTargetPosMs = -1L
    }
}
