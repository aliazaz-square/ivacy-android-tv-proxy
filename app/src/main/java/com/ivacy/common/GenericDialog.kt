package com.ivacy.common

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.datalayermodule.common.Constants
import com.ivacy.R
import com.ivacy.databinding.DialogCutoffAnnouncementBinding
import com.ivacy.databinding.DialogCutoffAnnouncementQrScanBinding
import com.ivacy.databinding.DialogExitBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class GenericDialog {
    INSTANCE;

    private var mDialog: Dialog? = null
    private val mDialogLocation: Dialog? = null
    private val progress = 0
    private val timer: CountDownTimer? = null
    var counter = 0
    var totalTime = 0

    fun dismissDialog() {
        try {
            if (null != mDialog && isShowing) mDialog!!.dismiss()
            timer?.cancel()
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun showDialog() {
        try {
            if (null != mDialog) {
                mDialog!!.show()
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    val isShowing: Boolean
        get() = null != mDialog && mDialog!!.isShowing

    /*
    * Announcement Alert Dialog
    * */
    fun showAnnouncementAlertDialog(
        context: Context,
        cutoffAnnouncementType: Constants.CUTOFF_ANNOUNCEMENT_TYPE,
        onSelectedItem: () -> Unit
    ) {
        if (null != mDialog && mDialog!!.isShowing)
            dismissDialog()

        mDialog = Dialog(context, R.style.MaterialAlertDialog_Theme_MyApp)
        val bi: DialogCutoffAnnouncementBinding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_cutoff_announcement,
            null,
            false
        )
        mDialog?.setContentView(bi.root)

        bi.tvTitle.text =
            context.getString(if (cutoffAnnouncementType == Constants.CUTOFF_ANNOUNCEMENT_TYPE.PRE_CUTOFF) R.string.pre_announcement_title else R.string.post_announcement_title)

        bi.tvDescription.text =
            context.getString(if (cutoffAnnouncementType == Constants.CUTOFF_ANNOUNCEMENT_TYPE.PRE_CUTOFF) R.string.pre_announcement_body else R.string.post_announcement_body)

        bi.imgAnnouncement.setImageDrawable(
            ContextCompat.getDrawable(
                context,
                if (cutoffAnnouncementType == Constants.CUTOFF_ANNOUNCEMENT_TYPE.PRE_CUTOFF) R.drawable.ic_pre_cutoff else R.drawable.ic_post_cutoff_warning
            )
        )

        bi.btnPositive.text =
            context.getString(if (cutoffAnnouncementType == Constants.CUTOFF_ANNOUNCEMENT_TYPE.PRE_CUTOFF) R.string.pre_announcement_btn_txt else R.string.post_announcement_btn_txt)

        bi.btnNegative.visibility =
            if (cutoffAnnouncementType == Constants.CUTOFF_ANNOUNCEMENT_TYPE.PRE_CUTOFF) View.VISIBLE else View.INVISIBLE

        bi.btnPositive.setOnClickListener {
            if (cutoffAnnouncementType == Constants.CUTOFF_ANNOUNCEMENT_TYPE.PRE_CUTOFF)
                dismissDialog()
            onSelectedItem()
        }
        bi.btnNegative.setOnClickListener {
            dismissDialog()
        }

        mDialog?.setCancelable(false)
        showDialog()
    }

    fun showCutOffAnnouncementAlertDialog(
        context: Context,
        cutoffAnnouncementType: Constants.CUTOFF_ANNOUNCEMENT_TYPE,
        qrUrl: String
    ) {
        if (null != mDialog && mDialog!!.isShowing)
            dismissDialog()

        mDialog = Dialog(context, R.style.MaterialAlertDialog_Theme_MyApp)
        val bi: DialogCutoffAnnouncementQrScanBinding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_cutoff_announcement_qr_scan,
            null,
            false
        )
        mDialog?.setContentView(bi.root)

        bi.pbQrCode.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val bitmap = Utilities.TextToImageEncode(context, 500, qrUrl)
                withContext(Dispatchers.Main) {
                    bi.pbQrCode.visibility = View.GONE
                    bi.ivQrCode.visibility = View.VISIBLE
                    bi.ivQrCode.setImageBitmap(bitmap)
                }
            } catch (ex: Exception) {
                bi.pbQrCode.visibility = View.GONE
                bi.ivQrCode.visibility = View.VISIBLE
                bi.ivQrCode.setImageResource(R.drawable.blur_qrcode)
            }
        }

        bi.btnNegative.setOnClickListener {
            if (cutoffAnnouncementType == Constants.CUTOFF_ANNOUNCEMENT_TYPE.PRE_CUTOFF)
                dismissDialog()
            else showExitDialog(context, cutoffAnnouncementType, qrUrl)
        }

        mDialog?.setCancelable(false)
        showDialog()
    }

    private fun showExitDialog(
        context: Context,
        cutoffAnnouncementType: Constants.CUTOFF_ANNOUNCEMENT_TYPE,
        qrUrl: String
    ) {
        if (null != mDialog && mDialog!!.isShowing)
            dismissDialog()

        mDialog = Dialog(context, R.style.MaterialAlertDialog_Theme_MyApp)
        val bi: DialogExitBinding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_exit,
            null,
            false
        )
        mDialog?.setContentView(bi.root)

        bi.btnPositive.setOnClickListener {
            (context as Activity).finish()
            dismissDialog()
        }
        bi.btnNegative.setOnClickListener {
            showCutOffAnnouncementAlertDialog(context, cutoffAnnouncementType, qrUrl)
        }

        mDialog?.setCancelable(false)
        showDialog()
    }
}