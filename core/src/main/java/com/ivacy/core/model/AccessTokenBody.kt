package com.ivacy.core.model

import com.squareup.moshi.Json

class AccessTokenBody {
    @field:Json(name = "access_token")
    var accessToken: String? = null

    @field:Json(name = "refresh_token")
    var refreshToken: String? = null

    @field:Json(name = "expires_in")
    var expiresIn = 0

    @field:Json(name = "token_type")
    var tokenType: String? = null

    @field:Json(name = "scope")
    var scope: String? = null
}