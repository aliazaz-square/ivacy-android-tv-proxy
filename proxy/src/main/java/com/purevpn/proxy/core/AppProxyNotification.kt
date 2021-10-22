package com.purevpn.proxy.core


import android.os.Parcelable
import com.purevpn.proxy.R
import kotlinx.parcelize.Parcelize

@Parcelize
data class AppProxyNotification (
    var notificationId: Int = 17850,
    var channelId: String = "proxy-channel-id",
    var notificationTitle: String = "Ivacy",
    var notificationConnectedMessage: String = "VPN is connected",
    var notificationConnectingMessage: String = "Connecting...",
    var notificationPacketMessage: String = "Packets",
    var notificationDisconnectedMessage: String= "Disconnected",
    var themeColor: Int = R.color.colorPrimary,
    var notificationIcon: Int = android.R.drawable.btn_dropdown,
    var notificationDisconnectIcon: Int = android.R.drawable.btn_dropdown,
    var notificationDisconnectText: String = "Disconnected",
    var notificationDisconnectClass: String = "MainTVActivity"
) : Parcelable