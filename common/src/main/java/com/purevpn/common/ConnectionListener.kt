package com.purevpn.common

/**
 * Created by ammarali on 07/09/2017.
 */

interface ConnectionListener {

    /**
     * Called when the asynchronous dial operation has completed.
     */
    fun onConnected()

    /**
     * Called when the connection is connecting
     */
    fun onConnecting()

    /**
     * Called when the Vpn connection is terminated.
     */
    fun onDisconnected(isCanceled: Boolean)

    /**
     * Called when the SDK is unable to connect to the VPN server.
     *
     * @param errorMessage
     * @param errorCode
     */
    fun onDialError(errorMessage: String, errorCode: Int)

    /**
     * Called when the connection state changes.
     *
     * @param state
     */
    fun onStateChange(state: String)
}
