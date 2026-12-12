package com.kiosk.control

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class MyAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            // ফোনের সেটিংস, systemui বা আমাদের অ্যাপ হলে কিছু করবে না
            if (packageName != this.packageName && 
                !packageName.contains("settings") && 
                !packageName.contains("systemui") &&
                !packageName.contains("launcher")) {

                // অ্যাপ থেকে বের হলে আবার মেইন অ্যাক্টিভিটি চালু করবে
                val intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                startActivity(intent)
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
                    return true // কনজিউম করে ফেলবে
                }
            }
        }
        return super.onKeyEvent(event)
    }
}
