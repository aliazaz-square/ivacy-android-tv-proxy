package com.purevpn.common

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkInfo

class ConnectionDetector(private val _context: Context) {
    private val TAG = "ConnectionDetector"

    /**
     * Checking for all possible internet providers
     */
    val isConnectingToInternet: Boolean
        get() {
            val connectivity = _context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            if (connectivity != null) {
                val info = connectivity.allNetworkInfo

                if (info != null) {
                    for (i in info.indices) {
                        val networkInfo = info[i]
                        val type = networkInfo.type
                        if (type == ConnectivityManager.TYPE_WIFI || type == ConnectivityManager.TYPE_MOBILE) {
                            if (networkInfo.state == NetworkInfo.State.CONNECTED) {
                                return true
                            }
                        } else
                            return false
                    }

                }
            }
            return false
        }
}
