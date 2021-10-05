package com.ivacy.core.model

import com.squareup.moshi.Json

class QRCodeVerificationStatusModel {

    @field:Json(name = "iVerificationStatus")
    val iVerificationStatus: Int? = null

    @field:Json(name = "iClientId")

    val iClientId: Int? = null

    @field:Json(name = "sUuid")

    val sUuid: String? = null

    @field:Json(name = "sUserName")

    val sUserName: String? = null

    @field:Json(name = "sEmail")

    val sEmail: String? = null

    @field:Json(name = "sFirstName")

    val sFirstName: String? = null

    @field:Json(name = "sLastName")

    val sLastName: String? = null

    @field:Json(name = "sExpiry")

    val sExpiry: String? = null

    @field:Json(name = "sPlan")

    val sPlan: String? = null

    @field:Json(name = "iIsPremium")

    val iIsPremium: Int? = null

    @field:Json(name = "sVPNUserName")

    val sVPNUserName: String? = null

    @field:Json(name = "sVPNPassword")

    val sVPNPassword: String? = null

    @field:Json(name = "sGUID")

    val sGUID: String? = null

    @field:Json(name = "sSKU")

    val sSKU: String? = null
}