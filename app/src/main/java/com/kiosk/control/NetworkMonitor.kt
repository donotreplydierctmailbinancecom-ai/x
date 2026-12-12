package com.kiosk.control

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Handler
import android.os.Looper
import android.widget.Toast

class NetworkMonitor(private val context: Context) {

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false

    private val runnable = object : Runnable {
        override fun run() {
            checkAndEnableNetwork()
            if (isRunning) {
                handler.postDelayed(this, 2000) // প্রতি ২ সেকেন্ড পর চেক করবে
            }
        }
    }

    fun start() {
        if (!isRunning) {
            isRunning = true
            handler.post(runnable)
        }
    }

    fun stop() {
        isRunning = false
        handler.removeCallbacks(runnable)
    }

    private fun checkAndEnableNetwork() {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // ওয়াই-ফাই চেক
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        if (!wifiManager.isWifiEnabled) {
            wifiManager.isWifiEnabled = true
            Toast.makeText(context, "Wi-Fi turned ON by Security System", Toast.LENGTH_SHORT).show()
        }

        // মোবাইল ডেটা চেক (শুধু চেক করবে, চালু করতে পারবে না)
        val network = cm.activeNetwork
        val capabilities = cm.getNetworkCapabilities(network)
        val hasInternet = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        if (!hasInternet) {
            // ইন্টারনেট না থাকলে ডেটা চালু করার জন্য সেটিংসে পাঠানোর চেষ্টা
            // (মোবাইল ডেটা সরাসরি চালু করার পারমিশন নেই)
        }
    }
}
