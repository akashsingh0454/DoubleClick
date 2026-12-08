package io.github.doubleclick

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.PixelFormat
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

/**
 * Accessibility service that locks the screen.
 *
 * Two ways in:
 *  - Opening the app (e.g. with Quick Tap) calls [lock].
 *  - Double-tapping anywhere while the home screen is in front.
 *
 * For the home-screen double tap it keeps a 1×1 px invisible window that asks Android to be told
 * when a touch lands *outside* it (FLAG_WATCH_OUTSIDE_TOUCH). Android only says "a touch started
 * somewhere", never where or what was touched. The service also listens for "window changed"
 * events, which name the app in front, so it only reacts while that app is the home screen.
 * It cannot read screen content (canRetrieveWindowContent="false").
 *
 * Locking through GLOBAL_ACTION_LOCK_SCREEN behaves like pressing the power button, so
 * fingerprint and face unlock keep working (unlike DevicePolicyManager.lockNow()).
 */
class LockService : AccessibilityService() {

    private var tapWatcher: View? = null
    private var homeInFront = false
    private var lastTapAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        addTapWatcher()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        cleanUp()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        cleanUp()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        homeInFront = pkg == defaultHomePackage()
        lastTapAt = 0L
    }

    override fun onInterrupt() = Unit

    fun lock(): Boolean = performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)

    private fun onTouchStarted() {
        if (!homeInFront) return
        val now = SystemClock.uptimeMillis()
        val gap = now - lastTapAt
        if (gap in MIN_GAP_MS..ViewConfiguration.getDoubleTapTimeout().toLong()) {
            lastTapAt = 0L
            lock()
        } else {
            lastTapAt = now
        }
    }

    private fun defaultHomePackage(): String? {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName
    }

    private fun addTapWatcher() {
        if (tapWatcher != null) return
        val params = WindowManager.LayoutParams(
            1, 1,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.TOP or Gravity.START }

        val view = View(this)
        view.setOnTouchListener { _, e ->
            if (e.actionMasked == MotionEvent.ACTION_OUTSIDE) onTouchStarted()
            false
        }
        getSystemService(WindowManager::class.java).addView(view, params)
        tapWatcher = view
    }

    private fun cleanUp() {
        instance = null
        tapWatcher?.let { runCatching { getSystemService(WindowManager::class.java).removeView(it) } }
        tapWatcher = null
    }

    companion object {
        /** Ignore two touches closer than this; they're one tap, not two. */
        private const val MIN_GAP_MS = 40L

        @Volatile
        var instance: LockService? = null
            private set
    }
}
