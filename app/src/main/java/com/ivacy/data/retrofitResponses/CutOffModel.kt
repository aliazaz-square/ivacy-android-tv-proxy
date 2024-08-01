package com.ivacy.data.retrofitResponses

import android.os.Parcelable
import com.datalayermodule.common.Constants
import kotlinx.parcelize.Parcelize

@Parcelize
data class CutOffResultantModel(
    val isShowBanner: Boolean,
    val connectionCount: Int,
    val memberAreaUrl: String,
    val type: Constants.CUTOFF_ANNOUNCEMENT_TYPE? = null
) : Parcelable