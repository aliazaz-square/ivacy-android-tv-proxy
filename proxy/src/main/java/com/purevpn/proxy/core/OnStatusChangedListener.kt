package com.purevpn.proxy.core

interface OnStatusChangedListener {
    fun onStatusChanged(status: String, isRunning: Boolean?)
    fun onLogReceived(logString: String)
}
