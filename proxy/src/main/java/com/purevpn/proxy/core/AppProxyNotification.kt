package com.purevpn.proxy.core


import android.os.Parcelable
import com.purevpn.proxy.R
import kotlinx.parcelize.Parcelize

@Parcelize
data class AppProxyNotification(
    var notificationId: Int,
    var channelId: String,
    var notificationTitle: String,
    var notificationConnectedMessage: String,
    var notificationConnectingMessage: String,
    var notificationPacketMessage: String,
    var notificationDisconnectedMessage: String,
    var themeColor: Int,
    var notificationIcon: Int,
    var notificationDisconnectIcon: Int,
    var notificationDisconnectText: String,
    var notificationDisconnectClass: String
) : Parcelable