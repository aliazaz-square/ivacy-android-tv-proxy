package com.ivacy.core.INetwork

import com.ivacy.core.model.AccessTokenModel
import com.ivacy.core.model.Resource

interface IAccessTokenNetwork {
    suspend fun getAccessToken(encryptedText:String): Resource<AccessTokenModel>

}