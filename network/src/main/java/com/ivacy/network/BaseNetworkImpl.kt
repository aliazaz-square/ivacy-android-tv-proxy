package com.ivacy.network

import com.ivacy.core.INetwork.IBaseNetwork
import com.ivacy.core.helper.Utilities
import com.ivacy.core.helper.WebRequestHelper
import com.ivacy.core.model.Resource
import okhttp3.ResponseBody
import org.koin.standalone.KoinComponent
import org.koin.standalone.inject
import retrofit2.Response
import java.lang.reflect.ParameterizedType
import java.net.URI


open class BaseNetworkImpl : IBaseNetwork, KoinComponent {

    private val webRequestHelper: WebRequestHelper by inject()

    override suspend fun <T> get(
        url: String,
        params: HashMap<String, String>,
        headers: HashMap<String, String>,
        type: T,
        parameterizedType: ParameterizedType
    ): Resource<T> {
        setProperties(url, params, headers)
        when (val httpResponse = webRequestHelper.get(apiUrl, apiParams, apiHttpHeaders)) {
            is Resource.Success -> {
                httpResponse.data.apply {
                    setHttpApiProperties(this)
                    when (code()) {
                        200 -> {
                            val response = body()?.string()
                            response?.let {
                                return when (val mapObject =
                                    Utilities.mapModel(type, it, parameterizedType)) {
                                    is Resource.Success -> {
                                        Resource.Success(mapObject.data)
                                    }
                                    is Resource.Error -> {
                                        Resource.Error(mapObject.exception)
                                    }
                                    is Resource.Loading -> Resource.Loading
                                }
                            }
                            Resource.Error(java.lang.Exception("Something went wrong"))
                        }
                        else -> {
                            Resource.Error(java.lang.Exception("Something went wrong"))
                        }
                    }
                }
            }
            is Resource.Error -> {
                return Resource.Error(httpResponse.exception)
            }
            is Resource.Loading -> {
                return Resource.Loading
            }

        }

        return Resource.Error(java.lang.Exception("Something went wrong"))
    }


    override val apiEndPoint: String get() = URI(this.apiUrl).path
    override var apiHttpResponseCode: Int = 0
    override val apiSuccessCode: Int = 0
    override lateinit var apiUrl: String
    override lateinit var apiErrorMessage: String
    override lateinit var apiParams: HashMap<String, String>
    override lateinit var apiHttpHeaders: HashMap<String, String>
    override lateinit var apiHttpResponse: String
    override lateinit var apiMethod: String


    private fun setHttpApiProperties(httpResponse: Response<ResponseBody>?) {
        httpResponse?.apply {
            apiHttpResponse = body()?.toString().orEmpty()
            apiHttpResponseCode = code()
            apiErrorMessage = errorBody()?.string().orEmpty()
        }
    }


    private fun setProperties(
        url: String,
        params: HashMap<String, String>,
        headers: HashMap<String, String>
    ) {
        apiUrl = url
        apiParams = params
        apiHttpHeaders = headers

    }
}