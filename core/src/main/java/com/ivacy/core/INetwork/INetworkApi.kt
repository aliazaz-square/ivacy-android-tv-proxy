package com.ivacy.core.INetwork

import kotlinx.coroutines.Deferred
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*


interface INetworkApi {

    @GET
    fun callGetRequestWithAuthAsync(
        @Url url: String,
        @QueryMap params: Map<String, String>,
        @HeaderMap headers: HashMap<String, String>
    ): Deferred<Response<ResponseBody>>

    @POST
    fun callPostRequestWithAsync(
        @Url url: String,
        @HeaderMap headers: HashMap<String, String>,
        @Body body: Body
    ): Deferred<Response<ResponseBody>>

    @GET
    fun callGetRequestWithoutAuthAsync(
        @Url url: String,
        @QueryMap params: Map<String, String>
    ): Deferred<Response<ResponseBody>>

    @POST
    fun callPostRequestWithoutAuthAsync(
        @Url url: String,
        @HeaderMap headers: HashMap<String, String>,
        @Body body: Body
    ): Deferred<Response<ResponseBody>>

}