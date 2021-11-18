package com.purevpn.proxy

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.purevpn.proxy.core.*
import com.purevpn.proxy.properties.ConnectionProperties
import com.purevpn.proxy.properties.Credentials

object ProxyManager {

    private lateinit var proxyProperties: ConnectionProperties
    private lateinit var credentials: Credentials

    private var serviceIntent: Intent? = null
    const val PROXY_PERMISSION_CANCELED = "proxy_permission_canceled"
    const val ACTION_STOP_SERVICE = "ACTION_PROXY_STOP_SERVICE";
    
    internal fun initiateConnect(context: Context) {
        serviceIntent = Intent(context, LocalVpnService::class.java)

        credentials.apply {
            val username = username
            val password = password
            ProxyConfig.Instance.setAuth(username, password)
        }
        proxyProperties.apply {
            serviceIntent?.putExtra("hostPort", "$httpProtocol://$host:$port")
            serviceIntent?.putExtra("host", ipAddress)
            serviceIntent?.putExtra("notificationConfigs", notification )
        }
        context.startService(serviceIntent)
    }

    fun connect(
        context: Context,
        proxyProperties: ConnectionProperties,
        credentials: Credentials
    ) {
        this.proxyProperties = proxyProperties
        this.credentials = credentials
        Intent(context, GrantPermissionsActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(this)
        }
    }

    fun isConnected(): Boolean {
        return LocalVpnService.IsRunning
    }

    fun disconnect(context: Context) {
        val intent = Intent(context, LocalVpnService::class.java)
        intent.action = ACTION_STOP_SERVICE
        context.startService(intent)
    }

    fun addOnStatusChangedListener(onStatusChangedListener: OnStatusChangedListener) {
        LocalVpnService.addOnStatusChangedListener(onStatusChangedListener)
    }

    fun removeOnStatusChangedListener(onStatusChangedListener: OnStatusChangedListener) {
        LocalVpnService.removeOnStatusChangedListener(onStatusChangedListener)
    }

    fun onTrafficUpdate(
        context: Context,
        sessionDownloadString: String,
        sessionUploadString: String,
        downloadSpeedString: String,
        uploadSpeedString: String,
        proxyNotification: AppProxyNotification? = null
    ) = Intent(context, LocalVpnService::class.java).apply {
        val bundle = Bundle()
        action = LocalVpnService.TRANSFER_BYTES
        bundle.putString(LocalVpnService.TRANSFER_SESSION_DOWNLOAD, sessionDownloadString)
        bundle.putString(LocalVpnService.TRANSFER_SESSION_UPLOAD, sessionUploadString)
        bundle.putString(LocalVpnService.TRANSFER_SPEED_DOWNLOAD, downloadSpeedString)
        bundle.putString(LocalVpnService.TRANSFER_SPEED_UPLOAD, uploadSpeedString)
        bundle.putParcelable(LocalVpnService.TRANSFER_NOTIFICATION_CONFIGS, proxyNotification)
        putExtras(bundle)
        context.startService(this)
    }

}