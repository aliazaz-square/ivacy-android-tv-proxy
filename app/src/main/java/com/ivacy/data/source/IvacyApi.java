package com.ivacy.data.source;

import androidx.annotation.Keep;

import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.HeaderMap;
import retrofit2.http.POST;
import retrofit2.http.QueryMap;
import retrofit2.http.Url;

/**
 * A Simple interface contains all the webservice endpoints
 */

public interface IvacyApi {

    @Keep
    @POST
    Call<ResponseBody> postApiCall(@Url String url,
                                   @HeaderMap Map<String, String> headers,
                                   @Body String params);

    @Keep
    @GET
    Call<ResponseBody> getApiCall(@Url String url,
                                  @HeaderMap Map<String, String> headers,
                                  @QueryMap Map<String, String> options);

}