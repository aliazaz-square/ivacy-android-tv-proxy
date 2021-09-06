package com.ivacy.data.retrofitResponses

import com.google.gson.annotations.Expose
import com.ivacy.data.models.AccessTokenBody
import com.ivacy.data.models.Header
import com.squareup.moshi.Json

class AccessTokenResponse {
    @Json(name = "header")
    @Expose
    var header: Header? = null

    @Json(name = "body")
    @Expose
    var body: AccessTokenBody? = null
}