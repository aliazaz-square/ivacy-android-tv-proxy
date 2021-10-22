package com.purevpn.proxy.properties

import android.os.Parcelable
import com.purevpn.proxy.core.AppProxyNotification
import kotlinx.parcelize.Parcelize


@Parcelize
data class ConnectionProperties(
    val host: String,
    val ipAddress: String,
    val port: String,
    val httpProtocol: String,
    var notification: AppProxyNotification? = null
) : Parcelable