package io.github.doubleclick

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DoubleTapDetectorTest {

    /**
     * Plays touches at the given times through the detector the way LockService does: after a
     * candidate double tap, check again quietAfterMs later unless another touch came first.
     * Returns how many times the phone would lock.
     */
    private fun locks(vararg times: Long): Int {
        val detector = DoubleTapDetector(doubleTapMs = 300)
        // (time, isTouch): touches plus scheduled confirmation checks, in time order.
        val timeline = times.sorted().map { it to true }.toMutableList()
        var pendingCheck: Long? = null
        var count = 0
        var i = 0
        while (i < timeline.size) {
            val (t, isTouch) = timeline[i]
            if (isTouch) {
                pendingCheck = null // a touch cancels the pending check
                if (detector.onTouch(t)) {
                    val checkAt = t + detector.quietAfterMs
                    pendingCheck = checkAt
                    timeline += checkAt to false
                    timeline.sortBy { it.first }
                }
            } else if (t == pendingCheck) {
                pendingCheck = null
                if (detector.confirm(t)) count++
            }
            i++
        }
        return count
    }

    @Test
    fun isolatedDoubleTapLocks() {
        assertEquals(1, locks(1_000, 1_200))
    }

    @Test
    fun slowTapsDoNotLock() {
        assertEquals(0, locks(1_000, 1_400))
    }

    @Test
    fun tripleTapDoesNotLock() {
        assertEquals(0, locks(1_000, 1_150, 1_300))
    }

    @Test
    fun fastTypingDoesNotLock() {
        // ~8 keys a second with uneven gaps, the pattern that used to lock the phone.
        val keys = longArrayOf(1_000, 1_120, 1_260, 1_370, 1_520, 1_610, 1_780, 1_900, 2_050, 2_140, 2_330, 2_420)
        assertEquals(0, locks(*keys))
    }

    @Test
    fun typingWithShortPausesDoesNotLock() {
        // Short words with ~350 ms pauses between them.
        val keys = longArrayOf(1_000, 1_150, 1_500, 1_640, 1_780, 2_130, 2_260, 2_610, 2_720, 2_850, 2_990)
        assertEquals(0, locks(*keys))
    }

    @Test
    fun doubleTapRightAfterTypingNeedsAPause() {
        // Typing, then a double tap without a pause: ignored.
        assertEquals(0, locks(1_000, 1_150, 1_300, 1_450, 1_600))
        // Typing, a pause, then a double tap: locks.
        assertEquals(1, locks(1_000, 1_150, 1_300, 2_000, 2_200))
    }

    @Test
    fun twoLetterWordAfterPausesIsTheKnownLimit() {
        // Pause, "ok" typed fast, then a long pause: indistinguishable from a double tap.
        assertEquals(1, locks(1_000, 1_150, 1_650))
        // Same word, but the next key comes within 0.4 s: no lock.
        assertEquals(0, locks(1_000, 1_150, 1_530))
    }

    @Test
    fun echoOfOneTapIsIgnored() {
        // A touch reported twice 10 ms apart is still one tap.
        assertEquals(1, locks(1_000, 1_010, 1_200))
    }

    @Test
    fun resetForgetsFirstTap() {
        val d = DoubleTapDetector(doubleTapMs = 300)
        assertFalse(d.onTouch(1_000))
        d.reset()
        assertFalse(d.onTouch(1_200))
    }

    @Test
    fun confirmFailsIfAnotherTouchCame() {
        val d = DoubleTapDetector(doubleTapMs = 300)
        d.onTouch(1_000)
        assertTrue(d.onTouch(1_200))
        d.onTouch(1_350)
        assertFalse(d.confirm(1_500))
    }
}
