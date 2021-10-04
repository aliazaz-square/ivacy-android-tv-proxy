package com.ivacy.core.model

import com.squareup.moshi.Json

class UserModel{
    @Json(name = "sEmail")
    private val email: String? = null

    @Json(name = "iClientId")
    private val clientId: String? = null

    @Json(name = "sUuid")
    private val uuid: String? = null

    @Json(name = "sFirstName")
    private val sFirstName: String? = null

    @Json(name = "sLastName")
    private val sLastName: String? = null

    @Json(name = "sUserName")
    private val username: String? = null

    @Json(name = "sPlan")
    private val plan: String? = null

    @Json(name = "sExpiry")
    private val expiry: String? = null

    @Json(name = "iIsPremium")
    private val iIsPremium = 0

    @Json(name = "sVPNUserName")
    private val sVPNUserName: String? = null

    @Json(name = "sVPNPassword")
    private val sVPNPassword: String? = null

    @Json(name = "sGUID")
    private val sGUID: String? = null

    @Json(name = "sSKU")
    private val sSKU: String? = null

    @Json(name = "sAccessToken")
    private val sAccessToken: String? = null

    @Json(name = "sRefreshToken")
    private val sRefreshToken: String? = null

    @Json(name = "iSubscriberId")
    private val iSubscriberId = 0
}
