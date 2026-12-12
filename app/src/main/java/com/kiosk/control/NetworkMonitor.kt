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
                handler.postDelayed(this, 2000)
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
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

        // ওয়াই-ফাই বন্ধ থাকলে চালু করার চেষ্টা
        if (!wifiManager.isWifiEnabled) {
            wifiManager.isWifiEnabled = true
            Toast.makeText(context, "Wi-Fi turned ON", Toast.LENGTH_SHORT).show()
        }

        // ইন্টারনেট চেক
        val network = cm.activeNetwork
        val capabilities = cm.getNetworkCapabilities(network)
        val hasInternet = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        // মোবাইল ডেটা চালু করার সরাসরি পারমিশন নেই, তবে ইন্টারনেট না থাকলে কিছুই করবে না
    }
}
