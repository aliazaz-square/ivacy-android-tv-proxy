package com.ivacy.network

import com.ivacy.core.INetwork.IAccessTokenNetwork
import com.ivacy.core.helper.ApiUrls
import com.ivacy.core.model.AccessTokenModel
import com.ivacy.core.model.ApiEnvelope
import com.ivacy.core.model.Resource
import com.squareup.moshi.Types

class AccessTokenNetwork : BaseNetworkImpl(), IAccessTokenNetwork {

    override suspend fun getAccessToken(encryptedText:String): Resource<AccessTokenModel> {

        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, AccessTokenModel::class.java)

        val response =
            post(
                baseUrl = ApiUrls.base_url,
                endPoint = ApiUrls.auth_accessToken,
                headers = getIvacyHeaders(""),
                body = encryptedText,
                type = ApiEnvelope<AccessTokenModel>(),
                parameterizedType = parameterizedType
            )

        return when(response){
            is Resource.Success-> Resource.Success(response.data.body?: error("Couldn't receive data"))
            is Resource.Error -> Resource.Error(response.exception)
        }
    }
}