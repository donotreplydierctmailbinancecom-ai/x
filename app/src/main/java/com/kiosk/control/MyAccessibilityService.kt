package com.kiosk.control

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class MyAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            // যদি অ্যাপটি ইতিমধ্যেই আনলক হয়ে থাকে, তবে আর ফ্রন্টে আনবে না
            // (এটি সঠিকভাবে কাজ করার জন্য MainActivity-তে একটি স্ট্যাটিক ভেরিয়েবল ব্যবহার করা যেতে পারে, তবে আপাতত সরল রাখা হলো)

            if (packageName != this.packageName && !packageName.contains("systemui")) {
                
                handler.removeCallbacksAndMessages(null)
                handler.postDelayed({
                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    startActivity(intent)
                }, 200)
            }
        }
    }

    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event?.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP,
                KeyEvent.KEYCODE_VOLUME_DOWN,
                KeyEvent.KEYCODE_VOLUME_MUTE,
                KeyEvent.KEYCODE_APP_SWITCH,
                KeyEvent.KEYCODE_HOME -> {
                    return true
                }
            }
        }
        return super.onKeyEvent(event)
    }
}
