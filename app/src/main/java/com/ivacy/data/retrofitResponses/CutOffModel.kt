package com.ivacy.data.retrofitResponses

import android.os.Parcelable
import com.datalayermodule.common.Constants
import com.datalayermodule.models.Header
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.squareup.moshi.Json
import kotlinx.parcelize.Parcelize

@Parcelize
data class CutOffResultantModel(
    val isShowBanner: Boolean,
    val connectionCount: Int,
    val memberAreaUrl: String?,
    val type: Constants.CUTOFF_ANNOUNCEMENT_TYPE
) : Parcelable