package com.ivacy.data.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.squareup.moshi.Json

class AccessTokenBody {
    @SerializedName("data")
    @Json(name = "data")
    @Expose
    var data: String? = null
}