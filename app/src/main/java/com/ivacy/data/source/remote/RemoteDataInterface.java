package com.ivacy.data.source.remote;

import android.app.ProgressDialog;

import androidx.annotation.NonNull;

import com.datalayermodule.models.ChannelsBean;
import com.datalayermodule.models.CountriesBean;
import com.datalayermodule.models.failovers.FailoverModel;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.retrofitResponses.CheckUpdateResponse;
import com.ivacy.data.retrofitResponses.GuidResponse;
import com.ivacy.data.retrofitResponses.HelpContentResponse;
import com.ivacy.data.retrofitResponses.IpToLocationResponse;
import com.ivacy.data.retrofitResponses.MessageResponse;
import com.ivacy.data.retrofitResponses.ProductPlanResponse;
import com.ivacy.data.retrofitResponses.PskModel;
import com.ivacy.data.retrofitResponses.QRCodeVerificationStatusResponse;
import com.ivacy.data.retrofitResponses.SmartConnectResponse;
import com.ivacy.data.retrofitResponses.UserResponse;
import com.ivacy.data.source.callbacks.GeneralCallback;

import java.util.HashMap;

/**
 * Created by anas on 1/20/17.
 */

public interface RemoteDataInterface {

    void signUp(String email, String password, ProgressDialog progress, @NonNull GeneralCallback<UserModel> callback);

    void login(String userName, String password, ProgressDialog progressDialog, @NonNull GeneralCallback<UserModel> callback);

    void getAllChannels(@NonNull GeneralCallback<ChannelsBean> callback);

    void getAllCountries(@NonNull GeneralCallback<CountriesBean> callback);

    void appFeedBack(int iRating, String feedback, String clientId, ProgressDialog progress, @NonNull GeneralCallback<Header> callback);

    void registerDevice(String deviceToken, String clientId, ProgressDialog progress, @NonNull GeneralCallback<Header> callback);

    void requestChannel(String channelName, String clientId, String location, String ip, ProgressDialog progress, @NonNull GeneralCallback<Header> callback);

    void getProfile(String clientId, ProgressDialog progress, @NonNull GeneralCallback<UserModel> callback);

    void forgotPassword(String email, ProgressDialog progress, @NonNull GeneralCallback<Header> callback);

    void createTicketInZendesk(String clientId, String message, ProgressDialog progress, @NonNull GeneralCallback<MessageResponse> callback);

    void getProductPlans(String clientId, String currency, ProgressDialog progress, @NonNull GeneralCallback<ProductPlanResponse> callback);

    void generatePSK(HashMap<String, String> params, @NonNull GeneralCallback<PskModel> callback);

    //void checkForUpdate(ProgressDialog progress, @NonNull GeneralCallback<CheckUpdateResponse> callback);

    void checkForUpdate(@NonNull GeneralCallback<CheckUpdateResponse> callback);

    void getLocationFromIP(String ip, @NonNull GeneralCallback<IpToLocationResponse> callback);

    void getHelpContent(@NonNull GeneralCallback<HelpContentResponse> callback);

    void addPayLoader(String iClientId, int iPackagePeriod,int iProductId,String sPayloaderHash, String sVersion,String sDeviceId,String sDeviceToken ,final ProgressDialog progress, HashMap<String, String> params, @NonNull GeneralCallback<MessageResponse> callback);

    void getSmartConnect(ProgressDialog progress, @NonNull GeneralCallback<SmartConnectResponse> callback);

    void addPayment(String iClientId, int iPackagePeriod,double dPackagePrice, int iProductId, String sPackageCurrency, String sTransactionId, double dTransactionPrice , String sTransactionCurrency, String sPaymentSignature, String sPayloaderHash, String sDumpData, String sVersion,String sSKU,ProgressDialog progress, @NonNull GeneralCallback<UserResponse> callback);

    void verifyGuid(String guid, ProgressDialog progress, @NonNull GeneralCallback<GuidResponse> callback);

    void getFailOvers(@NonNull GeneralCallback<FailoverModel> callback);

    void captureQRCode(String sQRCode, String sAppVersion, String sDeviceToken, ProgressDialog progress, @NonNull GeneralCallback<Header> callback);

    void getQRCodeVerificationStatus(String sQRCode, @NonNull GeneralCallback<QRCodeVerificationStatusResponse> callback);

}
