package com.ivacy.core.INetwork

import kotlinx.coroutines.Deferred
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*


interface INetworkApi {

    @GET
    fun callGetAsync(
        @Url url: String,
        @QueryMap params: Map<String, String>,
        @HeaderMap headers: HashMap<String, String>
    ): Deferred<Response<ResponseBody>>

    @POST
    fun callPostAsync(
        @Url url: String,
        @HeaderMap headers: HashMap<String, String>,
        @Body body: String
    ): Deferred<Response<ResponseBody>>

}