package com.ivacy.data.source;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.datalayermodule.db.dataLayer.LocalDataSource;
import com.datalayermodule.models.AllJsonModel;
import com.datalayermodule.models.ChannelsBean;
import com.datalayermodule.models.CountriesBean;
import com.datalayermodule.models.EventsBean;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.StringsValues;
import com.ivacy.common.GcmCryptoHelper;
import com.ivacy.common.Utilities;
import com.ivacy.data.models.AccessToken;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.Server;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.models.daynamicUrls.ApiUrls;
import com.ivacy.data.retrofitResponses.CheckUpdateResponse;
import com.ivacy.data.retrofitResponses.GuidResponse;
import com.ivacy.data.retrofitResponses.HelpContentResponse;
import com.ivacy.data.retrofitResponses.MessageResponse;
import com.ivacy.data.retrofitResponses.ProductPlanResponse;
import com.ivacy.data.retrofitResponses.QRCodeVerificationStatusResponse;
import com.ivacy.data.retrofitResponses.ServerResponse;
import com.ivacy.data.retrofitResponses.UserResponse;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.ui.Constants;

import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import javax.inject.Inject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.ivacy.common.Utilities.isNetworkConnected;


public class IvacyRepository {

    public static final String PRM_USERNAME = "sUsername";
    public static final String PRM_PURPOSE_CODE = "sPurposeCode";
    public static final String PRM_COUNTRY_CODE = "countryCode";
    public static final String PRM_CLIENT_ID = "iClientId";
    public static final String PRM_DEVICE_TYPE = "sDeviceType";
    public static final String PRM_LOCALE = "sLocale";
    public static final String PRM_SIGNATURE = "sSignature";
    public static final String PRM_DATETIME = "sDateTime";
    public static final String PRM_TIME_STAMP = "sTimeStamp";
    public static final String PRM_PROTOCOL_NUMBER_1 = "iProtocolNumber1";
    public static final String PRM_PROTOCOL_NUMBER_2 = "iProtocolNumber2";
    public static final String PRM_PROTOCOL_NUMBER_3 = "iProtocolNumber3";
    public static final String PRM_PROTOCOL_SLUG_1 = "sProtocolSlug1";
    public static final String PRM_PROTOCOL_SLUG_2 = "sProtocolSlug2";
    public static final String PRM_PROTOCOL_SLUG_3 = "sProtocolSlug3";
    public static final String PRM_UUID = "uuid";
    public static final String PRM_EMAIL = "sEmail";
    public static final String PRM_DEVICE_ID = "sDeviceId";
    public static final String PRM_TOKEN = "sToken";
    public static final String PRM_GUID = "sGUID";
    public static final String PRM_CITY_ID = "iCityId";
    public static final String PRM_PROXY_CHANNEL_ID = "iProxyChannelId";
    public static final String PRM_QRCODE = "sQRCode";
    public static final String PRM_APP_TYPE = "sAppType";
    private static final String PRM_PASSWORD = "sPassword";
    private static final String PRM_RATING = "iRating";
    private static final String PRM_MESSAGE = "sMessage";
    private static final String PRM_BODY = "sBody";
    private static final String PRM_DEVICE_TOKEN = "sDeviceToken";
    public static final String PRM_APP_VERSION = "sVersion";
    public static final String PRM_OLD_APP_VERSION = "sAppVersion";
    private static final String PRM_PE = "sPE";
    private static final String PRM_PEnt = "sPEnt";
    private static final String PRM_GET_BODY = "body";
    private static final String PRM_GDPR_CATEGORY_NAME = "sCategoryName";
    private static final String PRM_GDPR_SUPPORTED_ID = "iGDPRDeviceSupportId";
    private static final String PRM_GDPR_STATUS = "iGDPRStatus";
    private static final String PRM_REGEX_VERSION = "iRegexVersion";
    private static final String PRM_FTTP_UUID = "sFttpUuID";
    private static final String PRM_EXTRA_DATA = "sExtraData";
    private static final String AF_CONVERSION_DATA = "appsflyer";
    public static final String PRM_CURRENCY = "sCurrency";

    public static String deviceId;


    private final RemoteDataSource mRemoteDataSource;
    private final LocalDataSource mLocalDataSource;

    public Context context;
    private ApiUrls mApiUrls;

    private final String productPlansUrl = "https://apps-ivacy.s3.amazonaws.com/android/premium/products/product-plans.json";

    private final String getAllDataUrl = "https://apps-ivacy.s3.amazonaws.com/premium/android/5.12.0/data.json";

    private final String getGlobalConfigUrl = "https://apps-ivacy.s3.amazonaws.com/premium/android/global-policy-config.json";

    @Inject
    public IvacyRepository(@Remote RemoteDataSource mRemoteDataSource, @Local LocalDataSource mLocalDataSource, Context context) {
        this.mRemoteDataSource = mRemoteDataSource;
        this.mLocalDataSource = mLocalDataSource;
        this.context = context;

        mApiUrls = ApiUrls.getInstance(context);
        ApiUrls.setInstance(context, mApiUrls);
    }

    public void refreshLocalDataSource(String fileName, String content) {
        try {
            mLocalDataSource.saveJson(fileName, content);
        } catch (Exception e) {
            //e.printStackTrace();
        }
    }

    private String getAppsFlyerExtras() {
        String appsFlyerCDJson = "";
        try{
            //HashMap<String, String> appsFlyerCD = new HashMap<>();
            JSONObject appsFlyerCD = new JSONObject(Utilities.getSaveData(AppController.getInstance(), Constants.AppsFlyerCD));
            //Log.e("appsFlyerCD", appsFlyerCD.toString());

            JSONObject extraDataAF = new JSONObject();
            extraDataAF.put(AF_CONVERSION_DATA, appsFlyerCD);

            appsFlyerCDJson = extraDataAF.toString();
            //Log.e("appsFlyerCDJson", appsFlyerCDJson);
        } catch (Exception ex){}

        return appsFlyerCDJson;
    }

    public void signUp(String email, String password, ProgressDialog progress, @NonNull GeneralCallback<UserModel> callback) {

        if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }

            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));

            return;
        }

        HashMap<String, String> params = new HashMap<>();

        params.put(PRM_EMAIL, email);
        params.put(PRM_PASSWORD, password);
        params.put(PRM_GDPR_STATUS, "1");
        params.put(PRM_REGEX_VERSION, "1");
        params.put(PRM_FTTP_UUID, md5(Utilities.getDeviceId(AppController.getInstance())));

        params.put(PRM_EXTRA_DATA, getAppsFlyerExtras());

        if (Utilities.getSaveData(context, Constants.DEVICE_TOKEN) == null) {
            params.put(PRM_DEVICE_TOKEN, "");
        } else {
            params.put(PRM_DEVICE_TOKEN, Utilities.getSaveData(context, Constants.DEVICE_TOKEN));
        }

        mRemoteDataSource.postApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getUserSignup(), getGeneralParamsRaw(params, false, true), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }

                UserResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), UserResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getUserModel() != null && response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0)
                                callback.onSuccess(response.getUserModel());
                            else callback.onError(response.getHeader().getMessage());
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onError(int code, String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onNetworkError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(context.getString(R.string.something_went_wrong));
            }
        }, true);

    }

    public void login(String userName, String password, ProgressDialog progress, @NonNull GeneralCallback<UserModel> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));

            return;
        }

        try {
            HashMap<String, String> params = new HashMap<>();
            params.put(PRM_EMAIL, userName);
            params.put(PRM_PASSWORD, password);


            if (Utilities.getSaveData(context, Constants.DEVICE_TOKEN) == null) {
                params.put(PRM_DEVICE_TOKEN, "");
            } else {
                params.put(PRM_DEVICE_TOKEN, Utilities.getSaveData(context, Constants.DEVICE_TOKEN));
            }

            String domainUrl = getDomainUrl(context);

            mRemoteDataSource.postApiWebRequestWithAuth(domainUrl, mApiUrls.getUserLogin(), getGeneralParamsRaw(params, true, false), new GeneralCallback<Response<ResponseBody>>() {

                @Override
                public void onSuccess(Response<ResponseBody> responseObject) {

                    String responseStr = getStringFromResponse(responseObject);

                    UserResponse response = Utilities.getObjectFromMoshi(responseStr, UserResponse.class);

                    if (response != null) {

                        if (responseObject.isSuccessful()) {
                            if (response.getHeader() != null) {
                                if (response.getHeader().getCode() == 0) {
                                    callback.onSuccess(response.getUserModel());
                                } else {

                                    try {

//                                        sendLoginFailedEvent(response.getHeader().getMessage()
//                                                , response.getHeader().getCode()
//                                                , responseStr
//                                                , password
//                                                , userName
//                                                , responseObject);

                                    } catch (Exception e) {
                                    }

                                    callback.onError(response.getHeader().getMessage());

                                }
                            } else {
                                try {
//                                    sendLoginFailedEvent("Header is null"
//                                            , -9
//                                            , responseStr
//                                            , password
//                                            , userName
//                                            , responseObject);

                                } catch (Exception e) {
                                }

                                callback.onError(context.getString(R.string.something_went_wrong));
                            }
                        } else {
                            try {
//                                sendLoginFailedEvent("Response is not successful"
//                                        , -9
//                                        , responseStr
//                                        , password
//                                        , userName
//                                        , responseObject);

                            } catch (Exception e) {
                            }

                            callback.onError(context.getString(R.string.something_went_wrong));
                        }

                    } else {

                        try {

//                            sendLoginFailedEvent("Response is null"
//                                    , -9
//                                    , responseStr
//                                    , password
//                                    , userName
//                                    , responseObject);

                        } catch (Exception ex) {
                        }

                        callback.onError(context.getString(R.string.something_went_wrong));

                    }

                }

                @Override
                public void onError(String message) {
                    try {
//                        sendLoginFailedEvent("Json Parsing Error"
//                                , -9
//                                , 200
//                                , message
//                                , "OK"
//                                , password
//                                , domainUrl + mApiUrls.getUser_login()
//                                , domainUrl
//                                , userName);
                    } catch (Exception e) {
                    }

                    callback.onError(context.getString(R.string.something_went_wrong));

                }

                @Override
                public void onError(int code, String message) {
                    try {
//                        sendLoginFailedEvent("Response code is not 200"
//                                , -9
//                                , code
//                                , message
//                                , message
//                                , password
//                                , domainUrl + mApiUrls.getUser_login()
//                                , domainUrl
//                                , userName);
                    } catch (Exception e) {
                    }

                    callback.onError(context.getString(R.string.something_went_wrong));
                }

                @Override
                public void onNetworkError(String message) {

                    try {
//                        sendLoginFailedEvent("Network Error"
//                                , -9
//                                , -1
//                                ,  message
//                                , message
//                                , password
//                                , domainUrl + mApiUrls.getUserLogin()
//                                , domainUrl
//                                , userName);
                    } catch (Exception e) {
                    }

                    callback.onNetworkError(context.getString(R.string.something_went_wrong));

                }

            }, true);
        } catch (Exception e) {

        }
    }

    @NotNull
    private String getStringFromResponse(Response<ResponseBody> responseObject) {
        String strResponse = "";
        try {
            if (responseObject.body() != null) {
                strResponse = responseObject.body().string();
            }
        } catch (Exception e) {
            //e.printStackTrace();
        }
        return strResponse;
    }

    public void appFeedBack(int iRating, String feedback, String clientId, ProgressDialog progress, @NonNull GeneralCallback<Header> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        params.put(PRM_CLIENT_ID, clientId);
        params.put(PRM_RATING, String.valueOf(iRating));
        params.put(PRM_MESSAGE, feedback);
        mRemoteDataSource.postApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getAppFeedback(), getGeneralParamsRaw(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }

                MessageResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), MessageResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0)
                                callback.onSuccess(response.getHeader());
                            else callback.onError(response.getHeader().getMessage());
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onError(int code, String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onNetworkError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(context.getString(R.string.something_went_wrong));
            }

        }, true);
    }

    public void registerDevice(String deviceToken, String clientId, ProgressDialog progress, @NonNull GeneralCallback<Header> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        params.put(PRM_DEVICE_TOKEN, deviceToken);
        params.put(PRM_CLIENT_ID, clientId);
        mRemoteDataSource.postApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getUserRegisterDevice(), getGeneralParamsRaw(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }

                MessageResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), MessageResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0)
                                callback.onSuccess(response.getHeader());
                            else callback.onError(response.getHeader().getMessage());
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onError(int code, String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onNetworkError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(context.getString(R.string.something_went_wrong));
            }

        }, false);
    }

    public void getProfile(String clientId, ProgressDialog progress, @NonNull GeneralCallback<UserModel> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        String urlEndpoint = mApiUrls.getUserProfile().replace(ApiUrls.UrlTokens.ID, clientId);

        mRemoteDataSource.getApiWebRequestWithAuth(getDomainUrl(context), urlEndpoint, getGeneralParams(params, true, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }

                UserResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), UserResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getUserModel() != null && response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0)
                                callback.onSuccess(response.getUserModel());
                            else callback.onError(response.getHeader().getMessage());
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onError(int code, String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onNetworkError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(context.getString(R.string.something_went_wrong));
            }

        }, false);
    }

    public void forgotPassword(String email, ProgressDialog progress, @NonNull GeneralCallback<Header> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();
        params.put(PRM_EMAIL, email);
        mRemoteDataSource.postApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getForgotPassword(), getGeneralParamsRaw(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }

                MessageResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), MessageResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0)
                                callback.onSuccess(response.getHeader());
                            else callback.onError(response.getHeader().getMessage());
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onError(int code, String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onNetworkError(String message) {
                if (progress != null) {
                    progress.dismiss();
                }
                callback.onNetworkError(context.getString(R.string.something_went_wrong));
            }

        }, true);
    }

    public void createTicketInZendesk(String clientId, String message, ProgressDialog progress, @NonNull GeneralCallback<MessageResponse> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        params.put(PRM_CLIENT_ID, clientId);
        //params.put(PRM_EMAIL, Utilities.getSaveData(context, Constants.EMAIL_ID));
        //params.put("sSubject", "adas");
        //params.put("sFirstName", "wqew");
        params.put(PRM_BODY, message);
        mRemoteDataSource.postApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getCreateTicketInZendesk(), getGeneralParamsRaw(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                if (progress != null) {
                    progress.dismiss();
                }

                MessageResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), MessageResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0)
                                callback.onSuccess(response);
                            else callback.onError(response.getHeader().getMessage());
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onError(int code, String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onNetworkError(String message) {
                if (progress != null) {
                    progress.dismiss();
                }
                callback.onNetworkError(context.getString(R.string.something_went_wrong));
            }

        }, true);
    }

    private void loadProductsFromS3(ProgressDialog progress, @NonNull GeneralCallback<ProductPlanResponse> callback) {
        if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        mRemoteDataSource.getApiWebRequest(productPlansUrl, "", new HashMap<>(), new HashMap<>(), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }

                ProductPlanResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), ProductPlanResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getBody() != null && response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0)
                                callback.onSuccess(response);
                            else callback.onError(response.getHeader().getMessage());
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onError(int code, String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onNetworkError(String message) {
                if (progress != null) {
                    progress.dismiss();
                }
                callback.onNetworkError(context.getString(R.string.something_went_wrong));
            }

        }, false);
    }

    public void getProductPlans(String clientId, String currency, String trial, ProgressDialog progress, @NonNull GeneralCallback<ProductPlanResponse> callback) {
        if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();
        if (!TextUtils.isEmpty(clientId)) {
            params.put(PRM_CLIENT_ID, clientId);
        }
        params.put(PRM_CURRENCY, currency);
        params.put(PRM_FTTP_UUID, md5(Utilities.getDeviceId(AppController.getInstance())));
        //params.put(PRM_TRIAL, ConnectionProfile.getConnectingProfile().getIsTrialAvailable()+"");

        mRemoteDataSource.getApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getProductPlans(), getGeneralParams(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {

                ProductPlanResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), ProductPlanResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getBody() != null && response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0){
                                try {
                                    if (progress != null) {
                                        progress.dismiss();
                                    }
                                } catch (Exception e) {

                                }
                                callback.onSuccess(response);
                            } else { loadProductsFromS3(progress, callback); }
                        } else {
                            loadProductsFromS3(progress, callback);
                        }
                    } else {
                        loadProductsFromS3(progress, callback);
                    }
                } else {
                    loadProductsFromS3(progress, callback);
                }
            }

            @Override
            public void onError(String message) {
                loadProductsFromS3(progress, callback);
            }

            @Override
            public void onError(int code, String message) {
                loadProductsFromS3(progress, callback);
            }

            @Override
            public void onNetworkError(String message) {
                loadProductsFromS3(progress, callback);
            }

        }, true);
    }

    public void getHelpContent(@NonNull GeneralCallback<HelpContentResponse> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        if (Utilities.getSaveData(context, "HelpContentTimeStamp") != null) {
            params.put(PRM_TIME_STAMP, Utilities.getSaveData(context, "HelpContentTimeStamp"));
        }

        mRemoteDataSource.getApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getHelpContent(), getGeneralParams(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {

                HelpContentResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), HelpContentResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getBody() != null && response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0)
                                callback.onSuccess(response);
                            else callback.onError(response.getHeader().getMessage());
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onError(int code, String message) {
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onNetworkError(String message) {
                callback.onNetworkError(context.getString(R.string.something_went_wrong));
            }

        }, true);
    }

    public void verifyGuid(String clientId, String guid, ProgressDialog progress, @NonNull GeneralCallback<GuidResponse> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                if (progress != null) {
                    progress.dismiss();
                }
            } catch (Exception e) {

            }
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        //params.put(PRM_CLIENT_ID, Utilities.getSaveData(context, Constants.CLIENT_ID));
        //params.put(PRM_GUID, guid);

        String urlEndpoint = mApiUrls.getVerifyGUID()
                .replace(ApiUrls.UrlTokens.ID, clientId)
                .replace(ApiUrls.UrlTokens.GUID, guid);

        mRemoteDataSource.getApiWebRequestWithAuth(getDomainUrl(context), urlEndpoint, getGeneralParams(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }

                GuidResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), GuidResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getBody() != null && response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0)
                                callback.onSuccess(response);
                            else callback.onError(response.getHeader().getMessage());
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onError(int code, String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onError(context.getString(R.string.something_went_wrong));
            }

            @Override
            public void onNetworkError(String message) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(context.getString(R.string.something_went_wrong));
            }

        }, true);
    }

    public void getAccessToken(@NonNull String baseUrl, @NonNull GeneralCallback<AccessToken> callback) {
        mRemoteDataSource.getAccessToken(baseUrl, callback);
    }

    public static String getDateTime() {
        Date date = Calendar.getInstance().getTime();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.US);
        return sdf.format(date);
    }

    private String getSignature(String dateTime) {
        return md5(dateTime + StringsValues.getSignatureSalt());
    }

    private String getPE(String dateTime) {
        return md5(dateTime + StringsValues.getPESalt() + "1");
    }

    private String getToken(String clientId) {
        return md5(clientId + StringsValues.getSignatureSalt());
    }

    private String getLocale() {
        return "en";
    }

    public static String md5(String s) {
        try {
            // Create MD5 Hash
            MessageDigest digest = java.security.MessageDigest.getInstance("MD5");
            digest.update(s.getBytes());
            byte messageDigest[] = digest.digest();

            // Create Hex String
            StringBuilder hexString = new StringBuilder();
            for (byte aMessageDigest : messageDigest) {
                String h = Integer.toHexString(0xFF & aMessageDigest);
                while (h.length() < 2)
                    h = "0" + h;
                hexString.append(h);
            }
            return hexString.toString();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private String getGeneralParamsRaw(HashMap<String, String> params, boolean sPEChk, boolean sPEntChk) {
        String dateTime = getDateTime();
        params.put(PRM_DEVICE_TYPE, Constants.getDeviceType());
        params.put(PRM_DEVICE_ID, getDeviceId(context));
        params.put(PRM_LOCALE, getLocale());
        params.put(PRM_SIGNATURE, getSignature(dateTime));
        params.put(PRM_DATETIME, dateTime);
        params.put(PRM_APP_TYPE, Constants.APP_TYPE);
        params.put(PRM_APP_VERSION, Utilities.getAppVersion(AppController.getInstance()));
        params.put(PRM_OLD_APP_VERSION, Utilities.getAppVersion(AppController.getInstance()));

        if (params.containsKey(PRM_CLIENT_ID))
            params.put(PRM_TOKEN, getToken(params.get(PRM_CLIENT_ID)));

        if (sPEChk)
            params.put(PRM_PE, getPE(dateTime));

        if (sPEntChk)
            params.put(PRM_PEnt, getPE(dateTime));

        String plainText = new JSONObject(params).toString();

        return GcmCryptoHelper.encrypt(plainText, GcmCryptoHelper.HexToByte(StringsValues.getHXK()), GcmCryptoHelper.HexToByte(StringsValues.getIVK())).replaceAll("[\\n\\t ]", "");
    }

    private HashMap<String, String> getGeneralParams(HashMap<String, String> params, boolean sPEChk, boolean sPEntChk) {
        String dateTime = getDateTime();
        params.put(PRM_DEVICE_TYPE, Constants.getDeviceType());
        params.put(PRM_DEVICE_ID, getDeviceId(context));
        params.put(PRM_LOCALE, getLocale());
        params.put(PRM_SIGNATURE, getSignature(dateTime));
        params.put(PRM_DATETIME, dateTime);
        params.put(PRM_APP_TYPE, Constants.APP_TYPE);
        params.put(PRM_APP_VERSION, Utilities.getAppVersion(AppController.getInstance()));
        params.put(PRM_OLD_APP_VERSION, Utilities.getAppVersion(AppController.getInstance()));

        if (params.containsKey(PRM_CLIENT_ID))
            params.put(PRM_TOKEN, getToken(params.get(PRM_CLIENT_ID)));

        if (sPEChk)
            params.put(PRM_PE, getPE(dateTime));

        if (sPEntChk)
            params.put(PRM_PEnt, getPE(dateTime));

        String plainText = new JSONObject(params).toString();

        HashMap<String, String> bodyParam = new HashMap<>();

        bodyParam.put(PRM_GET_BODY, GcmCryptoHelper.encrypt(plainText, GcmCryptoHelper.HexToByte(StringsValues.getHXK()), GcmCryptoHelper.HexToByte(StringsValues.getIVK())).replaceAll("[\\n\\t ]", ""));

        return bodyParam;
    }

    @SuppressLint("HardwareIds")
    private String getDeviceId(Context context) {
        if (deviceId == null)
            deviceId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        return deviceId;
    }

    String getDomainUrl(Context context) {
        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.IVACY_LAST_SUCCESS_URL))) {
            //Log.e("DomainUrl1", Utilities.getSaveData(context, Constants.IVACY_LAST_SUCCESS_URL));
            return Utilities.getSaveData(context, Constants.IVACY_LAST_SUCCESS_URL);
        } else {
            //Log.e("DomainUrl2", ApiUrls.getInstance(context).getBase_url());
            return ApiUrls.getInstance(context).getBaseUrl();
        }
    }

    public void getAllCountries(GeneralCallback<CountriesBean> countriesBeanGeneralCallback) {

    }

    public void getAllChannels(GeneralCallback<ChannelsBean> channelsBeanGeneralCallback) {
    }

    public void checkForUpdate(GeneralCallback<CheckUpdateResponse> checkUpdateResponseGeneralCallback) {
    }

    public void getQRCodeVerificationStatus(String sQRCode, GeneralCallback<QRCodeVerificationStatusResponse> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();
        params.put(PRM_QRCODE, sQRCode);

        String domainUrl = getDomainUrl(context);

        mRemoteDataSource.postApiWebRequestWithAuth(domainUrl, mApiUrls.getGetQRCodeVerificationStatus(), getGeneralParamsRaw(params, true, false), new GeneralCallback<Response<ResponseBody>>() {
            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                String responseStr = getStringFromResponse(responseObject);
                QRCodeVerificationStatusResponse response = Utilities.getObjectFromMoshi(responseStr, QRCodeVerificationStatusResponse.class);

                if (response != null) {

                    if (responseObject.isSuccessful()) {
                        if (response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0) {
                                callback.onSuccess(response);
                            } else {
                                callback.onError(response.getHeader().getMessage());
                            }
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }

            @Override
            public void onError(int code, String message) {
                callback.onError(code, message);
            }

            @Override
            public void onNetworkError(String message) {
                callback.onNetworkError(message);
            }
        }, false);
    }

    public void captureQRCode(String sQRCode, String sAppVersion, String sDeviceToken, final ProgressDialog progress, @NonNull final GeneralCallback<Header> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        params.put(PRM_QRCODE, sQRCode);
        if (sDeviceToken == null) {
            params.put(PRM_DEVICE_TOKEN, "");
        } else {
            params.put(PRM_DEVICE_TOKEN, sDeviceToken);
        }
        params.put(PRM_APP_VERSION, sAppVersion);
        params.put(PRM_OLD_APP_VERSION, sAppVersion);

        String domainUrl = getDomainUrl(context);

        mRemoteDataSource.postApiWebRequestWithAuth(domainUrl, mApiUrls.getCaptureQrCode(), getGeneralParamsRaw(params, true, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onError(String message) {
                callback.onError(message);
            }

            @Override
            public void onError(int code, String message) {
                callback.onError(code, message);
            }

            @Override
            public void onNetworkError(String message) {
                callback.onNetworkError(message);
            }

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                String responseStr = getStringFromResponse(responseObject);
                MessageResponse response = Utilities.getObjectFromMoshi(responseStr, MessageResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0) {
                                callback.onSuccess(response.getHeader());
                            } else {
                                callback.onError(response.getHeader().getMessage());
                            }
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }
        }, false);
    }

    public void getChannelServer(HashMap<String, String> params, @NonNull GeneralCallback<Server> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            return;
        }

        String domainUrl = getDomainUrl(context);

        mRemoteDataSource.postApiWebRequestWithAuth(domainUrl, mApiUrls.getChannelServer(), getGeneralParamsRaw(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onError(String message) {
                callback.onError(message);
            }

            @Override
            public void onError(int code, String message) {
                callback.onError(code, message);
            }

            @Override
            public void onNetworkError(String message) {
                callback.onNetworkError(message);
            }

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                String responseStr = getStringFromResponse(responseObject);
                ServerResponse response = Utilities.getObjectFromMoshi(responseStr, ServerResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0) {
                                callback.onSuccess(response.getServer());
                            } else {
                                callback.onError(response.getHeader().getMessage());
                            }
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }
        }, false);
    }

    public void getAllEvents(@NonNull final GeneralCallback<EventsBean> callback) {

        if (!Utilities.connection(context) || !isNetworkConnected()) {

            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        if (Utilities.getSaveData(context, PRM_TIME_STAMP) != null) {
            params.put(PRM_TIME_STAMP, Utilities.getSaveData(context, PRM_TIME_STAMP));
        }

        String domainUrl = getDomainUrl(context);

        mRemoteDataSource.postApiWebRequestWithAuth(domainUrl, mApiUrls.getHome_getMixpanelEvents(), getGeneralParamsRaw(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onError(String message) {
                callback.onError(message);
            }

            @Override
            public void onError(int code, String message) {
                callback.onError(code, message);
            }

            @Override
            public void onNetworkError(String message) {
                callback.onNetworkError(message);
            }

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                String responseStr = getStringFromResponse(responseObject);
                EventsBean response = Utilities.getObjectFromMoshi(responseStr, EventsBean.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0) {
                                callback.onSuccess(response);
                            } else {
                                callback.onError(response.getHeader().getMessage());
                            }
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }
        }, false);

    }

    public void getServer(HashMap<String, String> params, @NonNull GeneralCallback<Server> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            return;
        }

        String domainUrl = getDomainUrl(context);

        mRemoteDataSource.postApiWebRequestWithAuth(domainUrl, mApiUrls.getServer(), getGeneralParamsRaw(params, false, false), new GeneralCallback<Response<ResponseBody>>() {

            @Override
            public void onError(String message) {
                callback.onError(message);
            }

            @Override
            public void onError(int code, String message) {
                callback.onError(code, message);
            }

            @Override
            public void onNetworkError(String message) {
                callback.onNetworkError(message);
            }

            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {
                String responseStr = getStringFromResponse(responseObject);
                ServerResponse response = Utilities.getObjectFromMoshi(responseStr, ServerResponse.class);

                if (response != null) {
                    if (responseObject.isSuccessful()) {
                        if (response.getHeader() != null) {
                            if (response.getHeader().getCode() == 0) {
                                callback.onSuccess(response.getServer());
                            } else {
                                callback.onError(response.getHeader().getMessage());
                            }
                        } else {
                            callback.onError(context.getString(R.string.something_went_wrong));
                        }
                    } else {
                        callback.onError(context.getString(R.string.something_went_wrong));
                    }
                } else {
                    callback.onError(context.getString(R.string.something_went_wrong));
                }
            }
        }, false);
    }

    //    public void addPayLoader(String iClientId, int iPackagePeriod, int iProductId, String sPayloaderHash, String sVersion, String sDeviceId, String sDeviceToken, ProgressDialog progress, HashMap<String, String> params, @NonNull GeneralCallback<MessageResponse> callback) {
//        if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
//            try {
//                if (progress != null) {
//                    progress.dismiss();
//                }
//            } catch (Exception e) {
//
//            }
//            try {
//                Utilities.toast(context, context.getString(R.string.connect_internet_message));
//            } catch (Exception e) {
//
//            }
//            return;
//        }
//
//        if (progress != null) {
//            progress.show();
//        }
//        params.put(PRM_CLIENT_ID, iClientId);
//        params.put(PRM_PACKAGE_PERIOD, String.valueOf(iPackagePeriod));
//        params.put(PRM_PRODUCT_ID, String.valueOf(iProductId));
//        params.put(PRM_PAYLOADER_HASH, sPayloaderHash);
//        params.put(PRM_DEVICE_ID, sDeviceId);
//        params.put(PRM_DEVICE_TOKEN, sDeviceToken);
//        mRemoteDataSource.postApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getProduct_getProductPlans(), getGeneralParamsRaw(params, false, false), new GeneralCallback<Response<ResponseBody>>() {
//
//            @Override
//            public void onSuccess(Response<ResponseBody> responseObject) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//
//                MessageResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), MessageResponse.class);
//
//                if (response != null) {
//                    if (responseObject.isSuccessful()) {
//                        if (response.getHeader() != null) {
//                            if (response.getHeader().getCode() == 0)
//                                callback.onSuccess(response);
//                            else callback.onError(response.getHeader().getMessage());
//                        } else {
//                            callback.onError(context.getString(R.string.something_went_wrong));
//                        }
//                    } else {
//                        callback.onError(context.getString(R.string.something_went_wrong));
//                    }
//                } else {
//                    callback.onError(context.getString(R.string.something_went_wrong));
//                }
//            }
//
//            @Override
//            public void onError(String message) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//                callback.onError(context.getString(R.string.something_went_wrong));
//            }
//
//            @Override
//            public void onError(int code, String message) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//                callback.onError(context.getString(R.string.something_went_wrong));
//            }
//
//            @Override
//            public void onNetworkError(String message) {
//                if (progress != null) {
//                    progress.dismiss();
//                }
//                callback.onNetworkError(context.getString(R.string.something_went_wrong));
//            }
//
//        }, true);
//    }

//    public void getSmartConnect(ProgressDialog progress, @NonNull GeneralCallback<SmartConnectResponse> callback) {
//        if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
//            try {
//                if (progress != null) {
//                    progress.dismiss();
//                }
//            } catch (Exception e) {
//
//            }
//            try {
//                Utilities.toast(context, context.getString(R.string.connect_internet_message));
//            } catch (Exception e) {
//
//            }
//            return;
//        }
//
//        HashMap<String, String> params = new HashMap<>();
//        mRemoteDataSource.postApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getHome_smartConnect(), getGeneralParamsRaw(params, false, false), new GeneralCallback<Response<ResponseBody>>() {
//
//            @Override
//            public void onSuccess(Response<ResponseBody> responseObject) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//
//                SmartConnectResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), SmartConnectResponse.class);
//
//                if (response != null) {
//                    if (responseObject.isSuccessful()) {
//                        if (response.getBody() != null && response.getHeader() != null) {
//                            if (response.getHeader().getCode() == 0)
//                                callback.onSuccess(response);
//                            else callback.onError(response.getHeader().getMessage());
//                        } else {
//                            callback.onError(context.getString(R.string.something_went_wrong));
//                        }
//                    } else {
//                        callback.onError(context.getString(R.string.something_went_wrong));
//                    }
//                } else {
//                    callback.onError(context.getString(R.string.something_went_wrong));
//                }
//            }
//
//            @Override
//            public void onError(String message) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//                callback.onError(context.getString(R.string.something_went_wrong));
//            }
//
//            @Override
//            public void onError(int code, String message) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//                callback.onError(context.getString(R.string.something_went_wrong));
//            }
//
//            @Override
//            public void onNetworkError(String message) {
//                if (progress != null) {
//                    progress.dismiss();
//                }
//                callback.onNetworkError(context.getString(R.string.something_went_wrong));
//            }
//
//        }, true);
//    }
//
//    public void addPayment(String iClientId, int iPackagePeriod, double dPackagePrice, int iProductId, String sPackageCurrency, String sTransactionId, double dTransactionPrice, String sTransactionCurrency, String sPaymentSignature, String sPayloaderHash, String sDumpData, String sVersion, String sSKU, ProgressDialog progress, @NonNull GeneralCallback<UserResponse> callback) {
//        if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
//            try {
//                if (progress != null) {
//                    progress.dismiss();
//                }
//            } catch (Exception e) {
//
//            }
//            try {
//                Utilities.toast(context, context.getString(R.string.connect_internet_message));
//            } catch (Exception e) {
//
//            }
//            return;
//        }
//
//
//        HashMap<String, String> params = new HashMap<>();
//        params.put(PRM_CLIENT_ID, iClientId);
//        params.put(PRM_PACKAGE_PERIOD, String.valueOf(iPackagePeriod));
//        params.put(PRM_PACKAGE_PRICE, String.valueOf(dPackagePrice));
//        params.put(PRM_PRODUCT_ID, String.valueOf(iProductId));
//        params.put(PRM_PACKAGE_CURRENCY, sPackageCurrency);
//        params.put(PRM_TRANSACTION_ID, sTransactionId);
//        params.put(PRM_TRANSACTION_PRICE, String.valueOf(dTransactionPrice));
//        params.put(PRM_TRANSACTION_CURRENCY, sTransactionCurrency);
//        params.put(PRM_PAYMENT_SIGNATURE, sPaymentSignature);
//        params.put(PRM_DUMP_DATA, sDumpData);
//        params.put(PRM_PAYLOADER_HASH, sPayloaderHash);
//        params.put(PRM_SKU, sSKU);
//
//        params.put(PRM_APPS_FLYER_ID, AppsFlyerLib.getInstance().getAppsFlyerUID(AppController.getInstance()));
//        params.put(PRM_IDENTITY_FOR_ADVERTISER, Utilities.getSaveData(AppController.getInstance(), Constants.IVCAID));
//
//        mRemoteDataSource.postApiWebRequestWithAuth(getDomainUrl(context), mApiUrls.getPayment_addPayment(), getGeneralParamsRaw(params, true, false), new GeneralCallback<Response<ResponseBody>>() {
//
//            @Override
//            public void onSuccess(Response<ResponseBody> responseObject) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//
//                UserResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), UserResponse.class);
//
//                if (response != null) {
//                    if (responseObject.isSuccessful()) {
//                        if (response.getUserModel() != null && response.getHeader() != null) {
//                            if (response.getHeader().getCode() == 0)
//                                callback.onSuccess(response);
//                            else callback.onError(response.getHeader().getCode(), response.getHeader().getMessage());
//                        } else {
//                            callback.onError(context.getString(R.string.something_went_wrong));
//                        }
//                    } else {
//                        callback.onError(context.getString(R.string.something_went_wrong));
//                    }
//                } else {
//                    callback.onError(context.getString(R.string.something_went_wrong));
//                }
//            }
//
//            @Override
//            public void onError(String message) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//                callback.onError(context.getString(R.string.something_went_wrong));
//            }
//
//            @Override
//            public void onError(int code, String message) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//                callback.onError(context.getString(R.string.something_went_wrong));
//            }
//
//            @Override
//            public void onNetworkError(String message) {
//                try {
//                    if (progress != null) {
//                        progress.dismiss();
//                    }
//                } catch (Exception e) {
//
//                }
//                callback.onNetworkError(context.getString(R.string.something_went_wrong));
//            }
//
//        }, true);
//    }
}