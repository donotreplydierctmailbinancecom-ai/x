package com.kiosk.control

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class MyAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var isAppOpen = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            // যদি ইউজার আমাদের অ্যাপে থাকে, তবে কিছু করবে না
            if (packageName == this.packageName) {
                isAppOpen = true
                return
            }

            // যদি অন্য কোনো অ্যাপে যায় (হোম বা রিসেন্ট), তবে ১ সেকেন্ড পর অ্যাপ ফিরিয়ে আনবে
            if (!isAppOpen && packageName != "com.android.systemui" && !packageName.contains("settings")) {
                handler.removeCallbacksAndMessages(null)
                handler.postDelayed({
                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    startActivity(intent)
                }, 1000) // ১ সেকেন্ড delay
            }
        }
    }

    override fun onInterrupt() {}

    // ভলিউম এবং রিসেন্ট বাটন ব্লক
    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event?.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP,
                KeyEvent.KEYCODE_VOLUME_DOWN,
                KeyEvent.KEYCODE_VOLUME_MUTE,
                KeyEvent.KEYCODE_APP_SWITCH -> {
                    return true
                }
            }
        }
        return super.onKeyEvent(event)
    }
}
