package com.example.localcast.ui.tv

/**
 * TV Video Player Smart Seek Manager (VLC on Android TV behavior):
 * 1. When video player UI is NOT visible:
 *    - Always skips by exactly 10 seconds.
 *    - Controls HUD remains hidden so full movie playback is undisturbed.
 * 2. When video player UI IS visible:
 *    - Progressive fast skip speeds (10s -> 30s -> 50s -> 2 min -> 5 min)
 *    - Rapid consecutive presses escalate the skip speed, making long movie seeks effortless.
 *    - Automatically resets to 10s after 1.5s of inactivity.
 */
object TvSeekManager {
    private var lastSeekTimestamp: Long = 0L
    private var lastSeekDirection: Int = 0 // +1 for forward, -1 for rewind
    private var progressiveStepIndex: Int = 0

    private val STEP_MS = longArrayOf(10_000L, 30_000L, 50_000L, 120_000L, 300_000L)
    private val STEP_LABELS = arrayOf("10s", "30s", "50s", "2 min", "5 min")

    class SeekResult(
        @JvmField val targetPositionMs: Long,
        @JvmField val badgeText: String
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
        val deltaMs: Long
        val label: String

        if (!isUiVisible) {
            // UI NOT visible: Strictly 10s skip, no progressive jump
            deltaMs = 10_000L
            label = "10s"
            progressiveStepIndex = 0
        } else {
            // UI IS visible: Progressive speeds (10s -> 30s -> 50s -> 2 min -> 5 min)
            val isConsecutive = (dir == lastSeekDirection) && (now - lastSeekTimestamp < 1500L)
            if (isConsecutive) {
                if (progressiveStepIndex < STEP_MS.size - 1) {
                    progressiveStepIndex++
                }
            } else {
                progressiveStepIndex = 0
            }
            deltaMs = STEP_MS[progressiveStepIndex]
            label = STEP_LABELS[progressiveStepIndex]
        }

        lastSeekDirection = dir
        lastSeekTimestamp = now

        val targetPos = if (forward) {
            (currentPos + deltaMs).coerceAtMost(duration)
        } else {
            (currentPos - deltaMs).coerceAtLeast(0L)
        }

        val badge = if (forward) "+$label  »»»" else "«««  -$label"
        return SeekResult(targetPos, badge)
    }

    @JvmStatic
    fun reset() {
        progressiveStepIndex = 0
        lastSeekDirection = 0
        lastSeekTimestamp = 0L
    }
}
