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

            // যদি ইউজার সেটিংস বা প্যাকেজ ইনস্টলারে যায় (আনইনস্টল করতে চায়)
            if (packageName.contains("settings") || packageName.contains("packageinstaller")) {
                // সাথে সাথে অ্যাপ ফিরিয়ে আনবে
                handler.removeCallbacksAndMessages(null)
                handler.postDelayed({
                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    startActivity(intent)
                }, 500) // ০.৫ সেকেন্ডের মধ্যে ফিরিয়ে আনবে
            }
            
            // যদি ইউজার হোম বা রিসেন্টে যায়
            if (!isAppOpen && !packageName.contains("systemui") && !packageName.contains("launcher")) {
                handler.removeCallbacksAndMessages(null)
                handler.postDelayed({
                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    startActivity(intent)
                }, 1000)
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
