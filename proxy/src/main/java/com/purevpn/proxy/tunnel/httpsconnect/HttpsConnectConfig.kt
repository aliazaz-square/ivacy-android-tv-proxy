package com.purevpn.proxy.tunnel.httpsconnect

import android.net.Uri

import com.purevpn.proxy.tunnel.Config

import java.net.InetSocketAddress

class HttpsConnectConfig : Config() {

    override fun equals(o: Any?): Boolean {
        return if (o == null) false else this.toString() == o.toString()
    }

    companion object {

        fun parse(proxyInfo: String): HttpsConnectConfig {
            val config = HttpsConnectConfig()
            val uri = Uri.parse(proxyInfo)
            config.ServerAddress = InetSocketAddress(uri.host, uri.port)
            return config
        }
    }


}