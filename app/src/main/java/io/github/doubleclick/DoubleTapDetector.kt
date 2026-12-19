package io.github.doubleclick

/**
 * Tells a deliberate double tap apart from fast typing, using only *when* touches start
 * (Android doesn't tell the service where they land).
 *
 * A double tap counts only if it's isolated:
 *  1. the first tap comes after at least [quietBeforeMs] with no touches,
 *  2. the second tap follows within [doubleTapMs],
 *  3. and no third touch follows within [quietAfterMs] (the caller waits that long, then calls
 *     [confirm]; any touch in between cancels it).
 *
 * Typing is a stream of taps, so it almost never satisfies all three. The one pattern it can't
 * tell apart: a pause, a two-letter word typed quickly, then another pause.
 * Times are in milliseconds from any monotonic clock (e.g. SystemClock.uptimeMillis()).
 */
class DoubleTapDetector(
    private val doubleTapMs: Long,
    private val quietBeforeMs: Long = 500,
    val quietAfterMs: Long = 400,
    private val minGapMs: Long = 40,
) {
    private var lastTouchAt = Long.MIN_VALUE / 4
    private var firstTapAt: Long? = null
    private var candidateAt: Long? = null

    /**
     * Report a touch. Returns true when it's the second tap of a possible double tap: wait
     * [quietAfterMs], then call [confirm] to find out whether it stood alone.
     */
    fun onTouch(now: Long): Boolean {
        val sinceLast = now - lastTouchAt
        if (sinceLast < minGapMs) return false // One tap reported twice: ignore the echo.
        lastTouchAt = now
        candidateAt = null // A new touch spoils any pending double tap.

        val first = firstTapAt
        if (first != null && sinceLast <= doubleTapMs) {
            firstTapAt = null
            candidateAt = now
            return true
        }
        // Only a touch after a quiet spell can start a double tap.
        firstTapAt = if (sinceLast >= quietBeforeMs) now else null
        return false
    }

    /** True if the double tap reported by [onTouch] is still alone [quietAfterMs] later. */
    fun confirm(now: Long): Boolean {
        val at = candidateAt ?: return false
        candidateAt = null
        return now - at >= quietAfterMs && lastTouchAt == at
    }

    /** Forget everything, e.g. when the app in front changes. */
    fun reset() {
        firstTapAt = null
        candidateAt = null
    }
}
