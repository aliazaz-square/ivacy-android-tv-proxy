package com.purevpn.proxy

import android.content.Context
import android.content.Intent
import com.purevpn.proxy.core.GrantPermissionsActivity
import com.purevpn.proxy.core.LocalVpnService
import com.purevpn.proxy.core.OnStatusChangedListener
import com.purevpn.proxy.core.ProxyConfig
import com.purevpn.proxy.properties.Credentials
import com.purevpn.proxy.properties.ConnectionProperties

class ProxyManager {


    companion object {
        private var serviceIntent: Intent? = null
        private var proxyProperties: ConnectionProperties? = null
        private var credentials: Credentials? = null
        const val PROXY_PERMISSION_CANCELED = "proxy_permission_canceled"

        internal fun initiateConnect(context: Context) {
            if (credentials != null) {

                val username = credentials!!.username
                val password = credentials!!.password

                ProxyConfig.Instance.setAuth(username, password)
            }
            serviceIntent = Intent(context, LocalVpnService::class.java)
            if (proxyProperties != null) {
                val host = proxyProperties!!.host
                val port = proxyProperties!!.port
                serviceIntent!!.putExtra("hostPort", "http://$host:$port")
            }
            context.startService(serviceIntent)
        }

        fun connect(context: Context, proxyProperties: ConnectionProperties, credentials: Credentials) {
            this.proxyProperties = proxyProperties
            this.credentials = credentials
            context.startActivity(Intent(context, GrantPermissionsActivity::class.java))

        }


        fun isConnected(): Boolean {
            return LocalVpnService.IsRunning
        }


        fun disconnect(context: Context) {
            if (serviceIntent != null)
                context.stopService(serviceIntent)
            LocalVpnService.IsRunning = false
        }

        fun addOnStatusChangedListener(onStatusChangedListener: OnStatusChangedListener) {
            LocalVpnService.addOnStatusChangedListener(onStatusChangedListener)
        }

        fun removeOnStatusChangedListener(onStatusChangedListener: OnStatusChangedListener) {
            LocalVpnService.removeOnStatusChangedListener(onStatusChangedListener)
        }

    }


}
