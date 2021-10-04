package com.ivacy.core.helper

import com.ivacy.core.INetwork.INetworkApi
import com.ivacy.core.model.Resource
import okhttp3.ResponseBody
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import retrofit2.Response
import kotlin.collections.HashMap

class WebRequestHelper : KoinComponent {

    private val networkApi: INetworkApi by inject()

    suspend fun get(
        baseUrl: String,
        endpoint: String,
        header: HashMap<String, String>,
        params: HashMap<String, String>
    ): Resource<Response<ResponseBody>> {
        return try {
            val url = baseUrl + endpoint
            val await = networkApi.callGetAsync(url, header, params).await()
            Resource.Success(await)
        } catch (ex: Exception) {
            val exception = java.lang.Exception(ex)
            Resource.Error(exception)
        }
    }

    suspend fun post(
        baseUrl: String,
        endpoint: String,
        header: HashMap<String, String>,
        body: String
    ): Resource<Response<ResponseBody>> {
        return try {
            val url = baseUrl + endpoint
            val await = networkApi.callPostAsync(url, header, body).await()
            Resource.Success(await)
        } catch (ex: Exception) {
            val exception = java.lang.Exception(ex)
            Resource.Error(exception)
        }
    }
}