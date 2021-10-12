package com.ivacy.network

import com.ivacy.core.INetwork.IApiUrlsNetwork
import com.ivacy.core.helper.ApiUrls
import com.ivacy.core.model.*
import com.squareup.moshi.Types

class ApiUrlsNetwork : BaseNetworkImpl(),IApiUrlsNetwork {

    override suspend fun getAllApiUrls(): Resource<ApiUrlsModel> {
        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, ApiUrlsModel::class.java)

        val domainUrl = "https://s3.amazonaws.com/apps-ivacy/android/tv/proxy/2.0/api_urls.json"


        val response = get(
            baseUrl = domainUrl,
            endPoint = "",
            params = HashMap(),
            headers = HashMap(),
            type = ApiUrlsModel(),
            parameterizedType = parameterizedType,
            retry = false
        )

        return when(response){
            is Resource.Success -> Resource.Success(response.data)
            is Resource.Error -> Resource.Error(response.exception)
        }

    }
}