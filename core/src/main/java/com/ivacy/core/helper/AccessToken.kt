package com.ivacy.core.helper

import com.ivacy.core.model.AccessTokenBody
import com.ivacy.core.model.AccessTokenModel

object AccessToken {
    var accessTokenModel: AccessTokenBody? = null

    fun initToken(accessTokenModel: AccessTokenBody) {
        this.accessTokenModel = accessTokenModel
    }
}