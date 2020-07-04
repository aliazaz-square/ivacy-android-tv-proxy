package com.purevpn.common

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Created by ammarali on 08/09/2017.
 */

class NetworkChangeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val status = NetworkUtil.getConnectivityStatusString(context)
        if ("android.net.conn.CONNECTIVITY_CHANGE" != intent.action) {
            if (status == NetworkUtil.NETWORK_STATUS_NOT_CONNECTED) {
                //  isConnected = false;
            }

        }
    }
}
