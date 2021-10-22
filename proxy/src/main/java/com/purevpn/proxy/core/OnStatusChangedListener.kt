package com.purevpn.proxy.core

interface OnStatusChangedListener {
    fun onStatusChanged(status: String, isRunning: Boolean?)
    fun onLogReceived(logString: String)
    fun onPacketReceived(overallReceived: String, overallSent: String, bytesReceived: String, bytesSent: String)
}