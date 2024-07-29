package com.ivacy.data.source;

import androidx.annotation.Keep;

import com.datalayermodule.models.ChannelsBean;
import com.datalayermodule.models.CountriesBean;
import com.datalayermodule.models.EventsBean;
import com.ivacy.data.retrofitResponses.CheckUpdateResponse;
import com.ivacy.data.retrofitResponses.CutOffModelResponse;
import com.ivacy.data.retrofitResponses.GuidResponse;
import com.ivacy.data.retrofitResponses.HelpContentResponse;
import com.ivacy.data.retrofitResponses.MessageResponse;
import com.ivacy.data.retrofitResponses.PSKResponse;
import com.ivacy.data.retrofitResponses.ProductPlanResponse;
import com.ivacy.data.retrofitResponses.QRCodeVerificationStatusResponse;
import com.ivacy.data.retrofitResponses.ServerResponse;
import com.ivacy.data.retrofitResponses.SmartConnectResponse;
import com.ivacy.data.retrofitResponses.UserResponse;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.QueryMap;
import retrofit2.http.Url;

/**
 * A Simple interface contains all the webservice endpoints
 */

public interface IvacyApi {

    @Keep
    @GET
    Call<ChannelsBean> getAllChannels(@Url String url, @QueryMap Map<String, String> params);

    @Keep
    @GET
    Call<CountriesBean> getAllCountries(@Url String url, @QueryMap Map<String, String> params);

    @Keep
    @FormUrlEncoded
    @POST
    Call<EventsBean> getAllEvents(@Url String url, @FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<UserResponse> login(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<UserResponse> signUp(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<MessageResponse> appFeedBack(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<UserResponse> getProfile(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<MessageResponse> registerDevice(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<MessageResponse> createTicketInZendesk(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<ProductPlanResponse> getProductPlans(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<PSKResponse> generatePSK(@Url String url,@FieldMap Map<String,String> params);

    @Keep
    @GET
    Call<ServerResponse> getServer(@Url String url,
                                  @Header("X-AccessToken") String accessToken,
                                  @QueryMap Map<String, String> params);

    @Keep
    @GET
    Call<ServerResponse> getChannelServer(@Url String url,
                                   @Header("X-AccessToken") String accessToken,
                                   @QueryMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<MessageResponse> forgotPassword(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<HelpContentResponse> getHelpContent(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<MessageResponse> addPayLoader(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<SmartConnectResponse> getSmartConnect(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<UserResponse> addPayment(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<GuidResponse> verifyGuid(@Url String url,@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<CheckUpdateResponse> checkForUpdate(@Url String url,@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST
    Call<MessageResponse> captureQRCode(@Url String url, @FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<QRCodeVerificationStatusResponse> getQRCodeVerificationStatus(@Url String url, @FieldMap Map<String, String> params);

    @Keep
    @GET
    Call<CutOffModelResponse> getCutOffAnnouncement(@Url String url, @QueryMap Map<String, String> params);

}
