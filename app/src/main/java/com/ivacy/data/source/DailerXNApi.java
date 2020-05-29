package com.ivacy.data.source;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
import com.ivacy.data.retrofitResponses.IpToLocationResponse;

public interface DailerXNApi {

    @GET("ip_location.php")
    Call<IpToLocationResponse> getLocationFromIP(@Query("method") String methodName, @Query("ip") String ip);

}
