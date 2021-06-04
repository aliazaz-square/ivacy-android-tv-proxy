package com.ivacy.data.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.squareup.moshi.Json

class AccessToken private constructor() {
    @SerializedName("access_token")
    @Json(name = "access_token")
    @Expose
    val accessToken: String? = null

    @SerializedName("refresh_token")
    @Json(name = "refresh_token")
    @Expose
    val refreshToken: String? = null

    @SerializedName("expires_in")
    @Json(name = "expires_in")
    @Expose
    val expiry = 0

    @SerializedName("token_type")
    @Json(name = "token_type")
    @Expose
    val tokenType: String? = null

    @Json(name = "scope")
    @Expose
    val scope: String? = null

    companion object {
        var instance: com.ivacy.data.models.AccessToken?
            get() = instance
            set(instance) {
                Companion.instance = instance
            }
    }
}