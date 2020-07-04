package com.purevpn.common.async


import android.app.ProgressDialog
import android.content.Context
import android.view.Gravity
import android.view.WindowManager
import com.purevpn.common.R

/**
 * Created by Anas on 1/26/2015.
 */
class TransparentProgressDialog : ProgressDialog {


    constructor(context: Context) : super(context, R.style.TransparentProgressDialog) {
        val windowAttrs = window!!.attributes
        windowAttrs.gravity = Gravity.CENTER
        window!!.attributes = windowAttrs
        setTitle(null)
        setCancelable(false)

    }

    constructor(context: Context, style: Int) : super(context, style) {
        val windowAttrs = window!!.attributes
        windowAttrs.gravity = Gravity.CENTER
        window!!.attributes = windowAttrs
        setTitle(null)
        setCancelable(false)

    }
}
