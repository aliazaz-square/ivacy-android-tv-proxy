package com.ivacy.data.source;

import android.app.ProgressDialog;

import androidx.annotation.NonNull;

import com.datalayermodule.db.dataLayer.LocalDataSource;
import com.datalayermodule.models.ChannelsBean;
import com.datalayermodule.models.CountriesBean;
import com.datalayermodule.models.EventsBean;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.Server;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.retrofitResponses.CheckUpdateResponse;
import com.ivacy.data.retrofitResponses.CutOffModel;
import com.ivacy.data.retrofitResponses.GuidResponse;
import com.ivacy.data.retrofitResponses.HelpContentResponse;
import com.ivacy.data.retrofitResponses.IpToLocationResponse;
import com.ivacy.data.retrofitResponses.MessageResponse;
import com.ivacy.data.retrofitResponses.ProductPlanResponse;
import com.ivacy.data.retrofitResponses.PskModel;
import com.ivacy.data.retrofitResponses.QRCodeVerificationStatusResponse;
import com.ivacy.data.retrofitResponses.UserResponse;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataInterface;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.ui.Constants;

import java.util.HashMap;

import javax.inject.Inject;


public class IvacyRepository implements RemoteDataInterface {

    private final RemoteDataSource mRemoteDataSource;
    private final LocalDataSource mLocalDataSource;

    /**
     * Marks the cache as invalid, to force an update the next time data is requested. This variable
     * has package local visibility so it can be accessed from tests.
     */

    @Inject
    public IvacyRepository(@Remote RemoteDataSource mRemoteDataSource, @Local LocalDataSource mLocalDataSource) {
        this.mRemoteDataSource = mRemoteDataSource;
        this.mLocalDataSource = mLocalDataSource;
    }

    public void refreshLocalDataSource(String fileName, String content) {
        try {
            mLocalDataSource.saveJson(fileName,content);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void signUp(String email, String password, ProgressDialog progress, @NonNull GeneralCallback<UserModel> callback) {
        mRemoteDataSource.signUp(email, password, progress, callback);
    }

    @Override
    public void login(String userName, String password,ProgressDialog progress, @NonNull GeneralCallback<UserModel> callback) {
        mRemoteDataSource.login(userName, password,progress, callback);
    }

    @Override
    public void getAllChannels(@NonNull GeneralCallback<ChannelsBean> callback) {
        mRemoteDataSource.getAllChannels(callback);
    }

    @Override
    public void getAllEvents(@NonNull GeneralCallback<EventsBean> callback) {
        mRemoteDataSource.getAllEvents(callback);
    }

    @Override
    public void getAllCountries(@NonNull GeneralCallback<CountriesBean> callback) {
        mRemoteDataSource.getAllCountries(callback);
    }

    @Override
    public void appFeedBack(int iRating, String feedback, String clientId, ProgressDialog progress, @NonNull GeneralCallback<Header> callback) {
        mRemoteDataSource.appFeedBack(iRating, feedback, clientId, progress, callback);
    }

    @Override
    public void registerDevice(String deviceToken, String clientId, ProgressDialog progress, @NonNull GeneralCallback<Header> callback) {
        mRemoteDataSource.registerDevice(deviceToken, clientId, progress, callback);
    }

    @Override
    public void getProfile(String clientId, ProgressDialog progress, @NonNull GeneralCallback<UserModel> callback) {
        mRemoteDataSource.getProfile(clientId, progress, callback);
    }

    @Override
    public void forgotPassword(String email, ProgressDialog progress, @NonNull GeneralCallback<Header> callback) {
        mRemoteDataSource.forgotPassword(email, progress, callback);
    }

    @Override
    public void createTicketInZendesk(String clientId, String message, ProgressDialog progress, @NonNull GeneralCallback<MessageResponse> callback) {
        mRemoteDataSource.createTicketInZendesk(clientId, message, progress, callback);
    }

    @Override
    public void getProductPlans(String clientId, String currency, ProgressDialog progress, @NonNull GeneralCallback<ProductPlanResponse> callback) {
        mRemoteDataSource.getProductPlans(clientId, currency, progress, callback);
    }

    @Override
    public void generatePSK(HashMap<String, String> params, @NonNull GeneralCallback<PskModel> callback) {
        mRemoteDataSource.generatePSK(params, callback);
    }

    @Override
    public void getServer(String type,HashMap<String, String> params, @NonNull GeneralCallback<Server> callback) {
        if(type.equalsIgnoreCase(Constants.CHANNEL_TYPE)) {
            mRemoteDataSource.getChannelServer(params,callback);
        }else{
            mRemoteDataSource.getServer(type,params,callback);
        }

    }

    @Override
    public void getChannelServer(HashMap<String, String> params, @NonNull GeneralCallback<Server> callback) {
    }

    @Override
    public void checkForUpdate(@NonNull GeneralCallback<CheckUpdateResponse> callback) {
        mRemoteDataSource.checkForUpdate(callback);
    }

    @Override
    public void getHelpContent(@NonNull GeneralCallback<HelpContentResponse> callback) {
        mRemoteDataSource.getHelpContent(callback);
    }

    @Override
    public void addPayLoader(String iClientId, int iPackagePeriod, int iProductId, String sPayloaderHash, String sVersion, String sDeviceId, String sDeviceToken, ProgressDialog progress, HashMap<String, String> params, @NonNull GeneralCallback<MessageResponse> callback) {
        mRemoteDataSource.addPayLoader( iClientId,  iPackagePeriod,  iProductId,  sPayloaderHash,  sVersion,  sDeviceId,  sDeviceToken,  progress, params, callback);
    }

    @Override
    public void addPayment(String iClientId, int iPackagePeriod, double dPackagePrice, int iProductId, String sPackageCurrency, String sTransactionId, double dTransactionPrice, String sTransactionCurrency, String sPaymentSignature, String sPayloaderHash, String sDumpData, String sVersion, String sSKU, ProgressDialog progress, @NonNull GeneralCallback<UserResponse> callback) {
        mRemoteDataSource.addPayment(iClientId,  iPackagePeriod, dPackagePrice,  iProductId,  sPackageCurrency,  sTransactionId,  dTransactionPrice ,  sTransactionCurrency,  sPaymentSignature,  sPayloaderHash,  sDumpData,  sVersion, sSKU, progress, callback);
    }

    @Override
    public void verifyGuid(String guid, ProgressDialog progress, @NonNull GeneralCallback<GuidResponse> callback) {
        mRemoteDataSource.verifyGuid(guid,progress,callback);
    }

    @Override
    public void captureQRCode(String sQRCode, String sAppVersion, String sDeviceToken, ProgressDialog progress, @NonNull GeneralCallback<Header> callback) {
        mRemoteDataSource.captureQRCode(sQRCode, sAppVersion, sDeviceToken, progress, callback);
    }

    @Override
    public void getQRCodeVerificationStatus(String sQRCode, @NonNull GeneralCallback<QRCodeVerificationStatusResponse> callback) {
        mRemoteDataSource.getQRCodeVerificationStatus(sQRCode, callback);
    }

    @Override
    public void getCutOffAnnouncement(String clientId, String suuid, ProgressDialog progress, @NonNull GeneralCallback<CutOffModel> callback) {
        mRemoteDataSource.getCutOffAnnouncement(clientId, suuid, progress, callback);
    }

    @Override
    public void getLocationFromIP(String ip,@NonNull GeneralCallback<IpToLocationResponse> callback) {
        mRemoteDataSource.getLocationFromIP(ip,callback);
    }
}
