package com.purevpn.proxy.core

import android.app.Activity
import android.content.Intent
import android.net.VpnService
//import com.purevpn.common.Utilities
import com.purevpn.proxy.ProxyManager
import java.lang.Exception

class GrantPermissionsActivity : Activity() {

    override fun onStart() {
        super.onStart()
        try {
            val i = VpnService.prepare(this)
            if (i == null)
                onActivityResult(VPN_PREPARE, Activity.RESULT_OK, null)
            else
                startActivityForResult(i, VPN_PREPARE)
        } catch (ex: Exception) {
            //Utilities.toast(getActivity(), "Your device is not supported!")
        }

    }

    private fun getActivity(): Activity {
        return this
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == VPN_PREPARE) {
            if (resultCode == Activity.RESULT_OK) run {
                ProxyManager.initiateConnect(this)

            } else {
                LocalVpnService.IsRunning = false
                LocalVpnService.onStatusChanged(ProxyManager.PROXY_PERMISSION_CANCELED, false)
            }
            finish()
        }

    }

    companion object {
        private const val VPN_PREPARE = 0
    }

}
