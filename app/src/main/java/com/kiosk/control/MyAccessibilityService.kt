package com.kiosk.control

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class MyAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // সিস্টেম UI বা অন্য অ্যাপ ওপেন হলে আমাদের অ্যাপ আবার ফ্রন্টে আনবে
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            
            // যদি অন্য কোনো অ্যাপ ওপেন হয় (হোম বা রিসেন্ট), তবে আমাদের অ্যাপ চালু করব
            if (packageName != this.packageName && !packageName.contains("systemui")) {
                val intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }
    }

    override fun onInterrupt() {}

    // ভলিউম বাটন ব্লক করা
    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event?.keyCode == KeyEvent.KEYCODE_VOLUME_UP || 
            event?.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || 
            event?.keyCode == KeyEvent.KEYCODE_VOLUME_MUTE) {
            return true // ইভেন্ট কনজিউম করে ফেলবে, তাই সিস্টেম ভলিউম UI দেখাবে না
        }
        return super.onKeyEvent(event)
    }
}
