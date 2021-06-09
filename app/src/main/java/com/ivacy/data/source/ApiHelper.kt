package com.ivacy.data.source

import androidx.annotation.Keep
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

open interface ApiHelper {
    @Keep
    @POST
    fun postApiCall(
        @Url url: String?,
        @HeaderMap headers: Map<String?, String?>?,
        @Body params: String?
    ): Call<Response<ResponseBody?>>?

    @Keep
    @GET
    fun getApiCall(
        @Url url: String?,
        @HeaderMap headers: Map<String?, String?>?,
        @QueryMap options: Map<String?, String?>?
    ): Call<Response<ResponseBody?>>?
}