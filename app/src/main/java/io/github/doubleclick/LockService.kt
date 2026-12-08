package io.github.doubleclick

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * Accessibility service whose only job is to lock the screen.
 *
 * It subscribes to no events and cannot read window content (see res/xml/lock_service.xml).
 * Locking through GLOBAL_ACTION_LOCK_SCREEN behaves like pressing the power button, so
 * fingerprint and face unlock keep working (unlike DevicePolicyManager.lockNow()).
 */
class LockService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    fun lock(): Boolean = performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)

    companion object {
        @Volatile
        var instance: LockService? = null
            private set
    }
}
