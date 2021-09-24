package com.ivacy.core.helper

import com.ivacy.core.INetwork.INetworkApi
import com.ivacy.core.model.Resource
import okhttp3.ResponseBody
import org.koin.standalone.KoinComponent
import org.koin.standalone.inject
import retrofit2.Response

class WebRequestHelper : KoinComponent {

    private val networkApi: INetworkApi by inject()

    suspend fun get(
        url: String,
        params: HashMap<String, String>,
        header: HashMap<String, String>

    ): Resource<Response<ResponseBody>> {
        return try {
            val await = networkApi.callGetRequestWithAuthAsync(url, params, header).await()
            Resource.Success(await)
        } catch (ex: Exception) {
            val exception = java.lang.Exception(ex)
            Resource.Error(exception)
        }
    }
}