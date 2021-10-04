package com.ivacy.core.model

import com.squareup.moshi.Json

class AccessTokenBody {
    @Json(name = "access_token")
    var access_token: String? = null

    @Json(name = "refresh_token")
    var refresh_token: String? = null

    @Json(name = "expires_in")
    var expires_in = 0

    @Json(name = "token_type")
    var token_type: String? = null

    @Json(name = "scope")
    var scope: String? = null
}