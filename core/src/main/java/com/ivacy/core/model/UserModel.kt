package com.ivacy.core.model

import com.squareup.moshi.Json


class UserModel {
    @field:Json(name = "sEmail")
    var email: String? = null

    @field:Json(name = "iClientId")
    var clientId: String? = null

    @field:Json(name = "sUuid")
    var uuid: String? = null

    @field:Json(name = "sFirstName")
    var sFirstName: String? = null

    @field:Json(name = "sLastName")
    var sLastName: String? = null

    @field:Json(name = "sUserName")
    var username: String? = null

    @field:Json(name = "sPlan")
    var plan: String? = null

    @field:Json(name = "sExpiry")
    var expiry: String? = null

    @field:Json(name = "iIsPremium")
    val iIsPremium: Int = 0

    @field:Json(name = "sVPNUserName")
    var sVPNUserName: String? = null

    @field:Json(name = "sVPNPassword")
    var sVPNPassword: String? = null

    @field:Json(name = "sGUID")
    var sGUID: String? = null

    @field:Json(name = "sSKU")
    var sSKU: String? = null

    @field:Json(name = "sAccessToken")
    var sAccessToken: String? = null

    @field:Json(name = "sRefreshToken")
    var sRefreshToken: String? = null

    @field:Json(name = "iSubscriberId")
    var iSubscriberId = 0

    @field:Json(name = "iVerificationStatus")
    var iVerificationStatus: Int = 0
}
