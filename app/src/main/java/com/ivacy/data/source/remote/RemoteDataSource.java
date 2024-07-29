package com.ivacy.data.source.remote;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.datalayermodule.models.ChannelsBean;
import com.datalayermodule.models.CountriesBean;
import com.datalayermodule.models.EventsBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.StringsValues;
import com.ivacy.common.Utilities;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.Server;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.models.daynamicUrls.ApiUrls;
import com.ivacy.data.retrofitResponses.CheckUpdateResponse;
import com.ivacy.data.retrofitResponses.CutOffModel;
import com.ivacy.data.retrofitResponses.CutOffModelResponse;
import com.ivacy.data.retrofitResponses.GuidResponse;
import com.ivacy.data.retrofitResponses.HelpContentResponse;
import com.ivacy.data.retrofitResponses.IpToLocationResponse;
import com.ivacy.data.retrofitResponses.MessageResponse;
import com.ivacy.data.retrofitResponses.PSKResponse;
import com.ivacy.data.retrofitResponses.ProductPlanResponse;
import com.ivacy.data.retrofitResponses.PskModel;
import com.ivacy.data.retrofitResponses.QRCodeVerificationStatusResponse;
import com.ivacy.data.retrofitResponses.ServerResponse;
import com.ivacy.data.retrofitResponses.UserResponse;
import com.ivacy.data.source.IvacyApi;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.ui.Constants;

import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import javax.inject.Inject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RemoteDataSource implements RemoteDataInterface {
    public static final String PRM_CLIENT_ID = "iClientId";
    public static final String PRM_SUUID = "sUuid";
    public static final String PRM_DEVICE_TYPE = "sDeviceType";
    public static final String PRM_LOCALE = "sLocale";
    public static final String PRM_SIGNATURE = "sSignature";
    public static final String PRM_DATETIME = "sDateTime";
    public static final String PRM_TIME_STAMP = "sTimeStamp";
    public static final String PRM_FAILOVER_TIME_STAMP = "sFailOverTimeStamp";
    public static final String PRM_COUNTRY_ID = "iCountryId";
    public static final String PRM_PROTOCOL_NUMBER_1 = "iProtocolNumber1";
    public static final String PRM_PROTOCOL_NUMBER_2 = "iProtocolNumber2";
    public static final String PRM_PROTOCOL_NUMBER_3 = "iProtocolNumber3";
    public static final String PRM_MCS = "iMcs";
    public static final String PRM_UUID = "uuid";
    public static final String PRM_DATA_CENTERS = "sDataCenters";
    public static final String PRM_EXTRAS = "sExtras";
    public static final String PRM_EMAIL = "sEmail";
    public static final String PRM_DEVICE_ID = "sDeviceId";
    public static final String PRM_APP_TYPE = "sAppType";
    public static final String PRM_TOKEN = "sToken";
    public static final String PRM_CURRENCY = "sCurrency";
    public static final String PRM_PACKAGE_PERIOD = "iPackagePeriod";
    public static final String PRM_PACKAGE_PRICE = "dPackagePrice";
    public static final String PRM_PRODUCT_ID = "iProductId";
    public static final String PRM_PAYLOADER_HASH = "sPayloaderHash";
    private static final String PRM_PASSWORD = "sPassword";
    private static final String PRM_TRIAL = "iTrial";
    private static final String PRM_RATING = "iRating";
    private static final String PRM_FEEDBACK = "sFeedback";
    private static final String PRM_CODE = "sCode";
    private static final String PRM_MESSAGE = "sMessage";
    private static final String PRM_BODY = "sBody";
    private static final String PRM_DEVICE_TOKEN = "sDeviceToken";
    private static final String PRM_LOCATION = "sLocation";
    private static final String PRM_IP = "sIP";
    private static final String PRM_CHANNEL_NAME = "sChannelName";
    private static final String PRM_PACKAGE_CURRENCY = "sPackageCurrency";
    private static final String PRM_TRANSACTION_ID = "sTransactionId";
    private static final String PRM_TRANSACTION_PRICE = "dTransactionPrice";
    private static final String PRM_TRANSACTION_CURRENCY = "sTransactionCurrency";
    private static final String PRM_PAYMENT_SIGNATURE = "sPaymentSignature";
    private static final String PRM_DUMP_DATA = "sDumpData";
    private static final String PRM_APP_VERSION = "sVersion";
    private static final String PRM_SKU = "sSKU";
    public static final String PRM_GUID = "sGUID";

    private static final String PRM_QRCODE = "sQRCode";
    private static final String PRM_APPS_VERSION = "sAppVersion";

    public static final String PRM_CITY_ID = "iCityId";
    public static final String PRM_PURPOSE_ID = "iPurposeId";
    public static final String PRM_CHANNEL_ID = "iChannelId";

    public static final String PRM_USERNAME = "sUsername";
    public static final String PRM_PURPOSE_CODE = "sPurposeCode";
    public static final String PRM_COUNTRY_CODE = "countryCode";

    String MODELNAME = android.os.Build.MODEL;
    boolean isAmazonDevice = Build.MANUFACTURER.equalsIgnoreCase("amazon");
    boolean ISFIRETVSTICK = MODELNAME.equalsIgnoreCase("AFTM");
    boolean ISSONY = MODELNAME.equalsIgnoreCase("BRAVIA*");


    private static String deviceId;
    private final String API_FAIL_ERROR = "Something went wrong, Please try again later!";
    public Context context;
    private IvacyApi mApi;
    private ApiUrls mApiUrls;

    @Inject
    public RemoteDataSource(Context context, IvacyApi mApi) {
        this.mApi = mApi;
        this.context = context;
        mApiUrls = ApiUrls.getInstance(context);
        ApiUrls.setInstance(context, mApiUrls);
    }

    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) AppController.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm != null) {
            return cm.getActiveNetworkInfo() != null;
        } else {
            return false;
        }
    }

    @Override
    public void signUp(String email, String password, final ProgressDialog progress, @NonNull final GeneralCallback<UserModel> callback) {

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
        params.put(PRM_PASSWORD, password);
        if (Utilities.getSaveData(context, Constants.DEVICE_TOKEN) == null) {
            params.put(PRM_DEVICE_TOKEN, "");
        } else {
            params.put(PRM_DEVICE_TOKEN, Utilities.getSaveData(context, Constants.DEVICE_TOKEN));
        }

        Call<UserResponse> call = mApi.signUp(mApiUrls.getUserSignup(), getGeneralParams(params));
        call.enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {

                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader() != null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body().getUserModel());
                        else callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(t.getMessage());
            }
        });


    }

    @Override
    public void login(String userName, String password, ProgressDialog progress, @NonNull final GeneralCallback<UserModel> callback) {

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

            mApi.login(mApiUrls.getUserLogin(), getGeneralParams(params)).enqueue(new Callback<UserResponse>() {
                @Override
                public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                    if (response.isSuccessful()) {
                        if (response.body()!=null && response.body().getHeader() != null) {
                            if (response.body().getHeader().getCode() == 0) {
                                callback.onSuccess(response.body().getUserModel());
                            } else {
                                callback.onError(response.body().getHeader().getMessage());
                            }
                        } else {
                            callback.onError(API_FAIL_ERROR);
                        }
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
                }

                @Override
                public void onFailure(Call<UserResponse> call, Throwable t) {
                    callback.onNetworkError(t.getMessage());
                }
            });
        } catch (Exception e) {

        }
    }

    @Override
    public void getAllChannels(@NonNull final GeneralCallback<ChannelsBean> callback) {

        if (!Utilities.connection(context) || !isNetworkConnected()) {

            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        if (Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP) != null) {
            params.put(PRM_TIME_STAMP, Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP));
        }

        mApi.getAllChannels(mApiUrls.getAllChannels(), getGeneralParams(params)).enqueue(new Callback<ChannelsBean>() {
            @Override
            public void onResponse(Call<ChannelsBean> call, Response<ChannelsBean> response) {
                if (response.isSuccessful())
                    if (response.body()!=null && response.body().getHeader()!=null) {
                        if(response.body().getHeader().getCode() == 1)
                            callback.onSuccess(response.body());
                        else
                            callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
            }

            @Override
            public void onFailure(Call<ChannelsBean> call, Throwable t) {
                callback.onNetworkError(t.getMessage());
            }
        });

    }


    @Override
    public void getAllEvents(@NonNull final GeneralCallback<EventsBean> callback) {

        if (!Utilities.connection(context) || !isNetworkConnected()) {

            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        if (Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP) != null) {
            params.put(PRM_TIME_STAMP, Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP));
        }

        mApi.getAllEvents(mApiUrls.getHome_getMixpanelEvents(), getGeneralParams(params)).enqueue(new Callback<EventsBean>() {
            @Override
            public void onResponse(Call<EventsBean> call, Response<EventsBean> response) {
                if (response.isSuccessful())
                    if (response.body()!=null && response.body().getHeader()!=null) {
                        if(response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body());
                        else
                            callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
            }

            @Override
            public void onFailure(Call<EventsBean> call, Throwable t) {
                callback.onNetworkError(t.getMessage());
            }
        });

    }

    @Override
    public void getAllCountries(@NonNull GeneralCallback<CountriesBean> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {

            callback.onNetworkError(context.getString(R.string.connect_internet_message));
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        if (Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP) != null) {
            params.put(PRM_TIME_STAMP, Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP));
        }

        mApi.getAllCountries(mApiUrls.getAllCountries(), getGeneralParams(params)).enqueue(new Callback<CountriesBean>() {
            @Override
            public void onResponse(Call<CountriesBean> call, Response<CountriesBean> response) {
                if (response.isSuccessful())
                    if (response.body()!=null && response.body().getHeader()!=null) {
                        if(response.body().getHeader().getCode() == 1)
                            callback.onSuccess(response.body());
                        else
                            callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
            }

            @Override
            public void onFailure(Call<CountriesBean> call, Throwable t) {
                callback.onNetworkError(t.getMessage());
            }
        });

    }

    @Override
    public void appFeedBack(int iRating, String feedback, String clientId, final ProgressDialog progress, @NonNull final GeneralCallback<Header> callback) {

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
        params.put(PRM_MESSAGE, feedback);
        mApi.appFeedBack(mApiUrls.getAppFeedback(), getGeneralParams(params)).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception ignored) {

                }
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader() != null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body().getHeader());
                        else callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void registerDevice(String deviceToken, String clientId, final ProgressDialog progress, @NonNull final GeneralCallback<Header> callback) {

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
        mApi.registerDevice(mApiUrls.getUserRegisterDevice(), getGeneralParams(params)).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader() != null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body().getHeader());
                        else callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }


    @Override
    public void getProfile(String clientId, final ProgressDialog progress, @NonNull final GeneralCallback<UserModel> callback) {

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
        mApi.getProfile(mApiUrls.getUserProfile(), getGeneralParams(params)).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader() != null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body().getUserModel());
                        else callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void forgotPassword(String email, final ProgressDialog progress, @NonNull final GeneralCallback<Header> callback) {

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
        mApi.forgotPassword(mApiUrls.getForgotPassword(), getGeneralParams(params)).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                if (response.isSuccessful()) {
                    if(response.body()!=null && response.body().getHeader()!=null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body().getHeader());
                        else callback.onError(response.body().getHeader().getMessage());
                    }else{
                        callback.onError(API_FAIL_ERROR);
                    }
                }else{
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                if (progress != null) {
                    progress.dismiss();
                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void createTicketInZendesk(String clientId, String message, final ProgressDialog progress, @NonNull final GeneralCallback<MessageResponse> callback) {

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
        params.put(PRM_EMAIL, Utilities.getSaveData(context, Constants.EMAIL_ID));
        //params.put("sSubject", "adas");
        //params.put("sFirstName", "wqew");
        params.put(PRM_BODY, message);
        mApi.createTicketInZendesk(mApiUrls.getCreateTicketInZendesk(), getGeneralParams(params)).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                if (progress != null) {
                    progress.dismiss();
                }
                if (response.isSuccessful()) {
                    if(response.body()!=null && response.body().getHeader()!=null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body());
                        else callback.onError(response.body().getHeader().getMessage());
                    }else{
                        callback.onError(API_FAIL_ERROR);
                    }
                }else{
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                if (progress != null) {
                    progress.dismiss();
                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void getProductPlans(String clientId, String currency, final ProgressDialog progress, @NonNull final GeneralCallback<ProductPlanResponse> callback) {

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
        if (!TextUtils.isEmpty(clientId)) {
            params.put(PRM_CLIENT_ID, clientId);
        }
        params.put(PRM_CURRENCY, currency);
        mApi.getProductPlans(mApiUrls.getProductPlans(), getGeneralParams(params)).enqueue(new Callback<ProductPlanResponse>() {
            @Override
            public void onResponse(Call<ProductPlanResponse> call, Response<ProductPlanResponse> response) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader()!=null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body());
                        else callback.onError(response.body().getHeader().getMessage());
                    }else{
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<ProductPlanResponse> call, Throwable t) {
                if (progress != null) {
                    progress.dismiss();
                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void getHelpContent(final @NonNull GeneralCallback<HelpContentResponse> callback) {

        try {
            InputStream helpInputStream = context.getAssets().open("json/help_content.json");
            String content = Utilities.convertStreamToString(helpInputStream);
            if (!TextUtils.isEmpty(content)) {
                Gson gson = new GsonBuilder().serializeNulls().create();
                HelpContentResponse response = gson.fromJson(content, HelpContentResponse.class);
                callback.onSuccess(response);
            }
        }catch (Exception e){

        }

//        if (!Utilities.connection(context) || !isNetworkConnected()) {
//
//            return;
//        }
//
//        HashMap<String, String> params = new HashMap<>();
//
//        if (Utilities.getSaveData(context, "HelpContentTimeStamp") != null) {
//            params.put(PRM_TIME_STAMP, Utilities.getSaveData(context, "HelpContentTimeStamp"));
//        }
//
//        mApi.getHelpContent(mApiUrls.getHelpContent(), getGeneralParams(params)).enqueue(new Callback<HelpContentResponse>() {
//            @Override
//            public void onResponse(Call<HelpContentResponse> call, Response<HelpContentResponse> response) {
//                if (response.isSuccessful()) {
//                    if (response.body()!=null && response.body().getHeader()!=null) {
//                        if (response.body().getHeader().getCode() == 0)
//                            callback.onSuccess(response.body());
//                        else callback.onError(response.body().getHeader().getMessage());
//                    }else{
//                        callback.onError(API_FAIL_ERROR);
//                    }
//                }else{
//                    callback.onError(API_FAIL_ERROR);
//                }
//            }
//
//            @Override
//            public void onFailure(Call<HelpContentResponse> call, Throwable t) {
//                callback.onNetworkError(t.getMessage());
//            }
//        });
    }

    @Override
    public void addPayLoader(String iClientId, int iPackagePeriod, int iProductId, String sPayloaderHash, String sVersion, String sDeviceId, String sDeviceToken, final ProgressDialog progress, HashMap<String, String> params, final @NonNull GeneralCallback<MessageResponse> callback) {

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

        if (progress != null) {
            progress.show();
        }
        params.put(PRM_CLIENT_ID, iClientId);
        params.put(PRM_PACKAGE_PERIOD, String.valueOf(iPackagePeriod));
        params.put(PRM_PRODUCT_ID, String.valueOf(iProductId));
        params.put(PRM_PAYLOADER_HASH, sPayloaderHash);
        params.put(PRM_APP_VERSION, sVersion);
        params.put(PRM_DEVICE_ID, sDeviceId);
        params.put(PRM_DEVICE_TOKEN, sDeviceToken);
        mApi.addPayLoader(mApiUrls.getProductPlans(), getGeneralParams(params)).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader() != null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body());
                        else callback.onError(response.body().getHeader().getMessage());
                    }else{
                        callback.onError(API_FAIL_ERROR);
                    }
                }else{
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                if (progress != null) {
                    progress.dismiss();
                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void addPayment(String iClientId, int iPackagePeriod, double dPackagePrice, int iProductId, String sPackageCurrency, String sTransactionId, double dTransactionPrice, String sTransactionCurrency, String sPaymentSignature, String sPayloaderHash, String sDumpData, String sVersion, String sSKU, final ProgressDialog progress, final @NonNull GeneralCallback<UserResponse> callback) {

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
        params.put(PRM_CLIENT_ID, iClientId);
        params.put(PRM_PACKAGE_PERIOD, String.valueOf(iPackagePeriod));
        params.put(PRM_PACKAGE_PRICE, String.valueOf(dPackagePrice));
        params.put(PRM_PRODUCT_ID, String.valueOf(iProductId));
        params.put(PRM_PACKAGE_CURRENCY, sPackageCurrency);
        params.put(PRM_TRANSACTION_ID, sTransactionId);
        params.put(PRM_TRANSACTION_PRICE, String.valueOf(dTransactionPrice));
        params.put(PRM_TRANSACTION_CURRENCY, sTransactionCurrency);
        params.put(PRM_PAYMENT_SIGNATURE, sPaymentSignature);
        params.put(PRM_DUMP_DATA, sDumpData);
        params.put(PRM_PAYLOADER_HASH, sPayloaderHash);
        params.put(PRM_APP_VERSION, sVersion);
        params.put(PRM_SKU, sSKU);
        mApi.addPayment(mApiUrls.getAddPayment(), getGeneralParams(params)).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                if (response.isSuccessful()) {
                    if(response.body()!=null && response.body().getHeader()!=null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body());
                        else callback.onError(response.body().getHeader().getMessage());
                    }else{
                        callback.onError(API_FAIL_ERROR);
                    }
                }else{
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void verifyGuid(String guid, final ProgressDialog progress, @NonNull final GeneralCallback<GuidResponse> callback) {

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

        params.put(PRM_CLIENT_ID, Utilities.getSaveData(context, Constants.CLIENT_ID));
        params.put(PRM_GUID, guid);
        mApi.verifyGuid(mApiUrls.getVerifyGUID(), getGeneralParams(params)).enqueue(new Callback<GuidResponse>() {
            @Override
            public void onResponse(Call<GuidResponse> call, Response<GuidResponse> response) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader()!=null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body());
                        else callback.onError(response.body().getHeader().getMessage());
                    }else{
                        callback.onError(API_FAIL_ERROR);
                    }
                }else{
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<GuidResponse> call, Throwable t) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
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
        if(sDeviceToken == null){
            params.put(PRM_DEVICE_TOKEN, "");
        }else{
            params.put(PRM_DEVICE_TOKEN, sDeviceToken);
        }

        params.put(PRM_APPS_VERSION, sAppVersion);
        mApi.captureQRCode(mApiUrls.getCaptureQrCode(), getGeneralParams(params)).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {

                if (response.isSuccessful()) {

                        if (response.body() != null && response.body().getHeader() != null) {
                            if (response.body().getHeader().getCode() == 0) {
                                callback.onSuccess(response.body().getHeader());

                            } else {
                                callback.onError(response.body().getHeader().getMessage());
                            }
                        }else{
                            callback.onError(API_FAIL_ERROR);
                        }
                    }else{
                        callback.onError(API_FAIL_ERROR);
                    }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {

                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void getQRCodeVerificationStatus(String sQRCode,final @NonNull GeneralCallback<QRCodeVerificationStatusResponse> callback) {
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

        mApi.getQRCodeVerificationStatus(mApiUrls.getGetQRCodeVerificationStatus(), getGeneralParams(params)).enqueue(new Callback<QRCodeVerificationStatusResponse>() {
            @Override
            public void onResponse(Call<QRCodeVerificationStatusResponse> call, Response<QRCodeVerificationStatusResponse> response) {
                if (response.isSuccessful()) {
                        if (response.body() != null && response.body().getHeader() != null) {
                            if (response.body().getHeader().getCode() == 0) {
                                callback.onSuccess(response.body());

                            } else {
                                callback.onError(response.body().getHeader().getMessage());
                            }
                        }else{
                            callback.onError(API_FAIL_ERROR);
                        }
                    }else{
                        callback.onError(API_FAIL_ERROR);
                    }

            }

            @Override
            public void onFailure(Call<QRCodeVerificationStatusResponse> call, Throwable t) {
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void getLocationFromIP(String ip, final @NonNull GeneralCallback<IpToLocationResponse> callback) {

        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            return;
        }
    }

    @Override
    public void generatePSK(HashMap<String, String> params, @NonNull final GeneralCallback<PskModel> callback) {

        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            return;
        }

        mApi.generatePSK(mApiUrls.getGeneratePsk(), getGeneralParams(params)).enqueue(new Callback<PSKResponse>() {
            @Override
            public void onResponse(Call<PSKResponse> call, Response<PSKResponse> response) {
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader() != null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body().getPsk());
                        else callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<PSKResponse> call, Throwable t) {
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void getServer(String type, HashMap<String, String> params, @NonNull GeneralCallback<Server> callback) {

        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            return;
        }

        mApi.getServer(mApiUrls.getServer(),"test",  getGeneralParams(params)).enqueue(new Callback<ServerResponse>() {
            @Override
            public void onResponse(Call<ServerResponse> call, Response<ServerResponse> response) {
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader() != null) {
                        if (response.body().getHeader().getCode() == 1)
                            callback.onSuccess(response.body().getServer());
                        else callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<ServerResponse> call, Throwable t) {
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void getChannelServer(HashMap<String, String> params, @NonNull GeneralCallback<Server> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            return;
        }
        mApi.getChannelServer(mApiUrls.getChannelServer(),"test", getGeneralParams(params)).enqueue(new Callback<ServerResponse>() {
            @Override
            public void onResponse(Call<ServerResponse> call, Response<ServerResponse> response) {
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader() != null) {
                        if (response.body().getHeader().getCode() == 1)
                            callback.onSuccess(response.body().getServer());
                        else callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<ServerResponse> call, Throwable t) {
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    @Override
    public void checkForUpdate(@NonNull final GeneralCallback<CheckUpdateResponse> callback) {
        if (!Utilities.connection(context) || !isNetworkConnected()) {
            try {
                Utilities.toast(context, context.getString(R.string.connect_internet_message));
            } catch (Exception e) {

            }
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        mApi.checkForUpdate(mApiUrls.getNotificationCheckForUpdate(), getGeneralParams(params)).enqueue(new Callback<CheckUpdateResponse>() {
            @Override
            public void onResponse(Call<CheckUpdateResponse> call, Response<CheckUpdateResponse> response) {
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader() != null) {
                        if (response.body().getHeader().getCode() == 0)
                            callback.onSuccess(response.body());
                        else callback.onError(response.body().getHeader().getMessage());
                    } else {
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<CheckUpdateResponse> call, Throwable t) {
                callback.onNetworkError(t.getMessage());
            }
        });
    }

    private HashMap<String, String> getGeneralParams(HashMap<String, String> params) {
        String dateTime = getDateTime();

        if (ISFIRETVSTICK || isAmazonDevice) {
            params.put(PRM_DEVICE_TYPE, Constants.DEVICE_TYPE_FIRESTICK);
        } else if (ISSONY) {
            params.put(PRM_DEVICE_TYPE, Constants.DEVICE_TYPE_ANDROID_TV);
        } else {
            params.put(PRM_DEVICE_TYPE, Constants.DEVICE_TYPE_ANDROID_TV);
        }

        params.put(PRM_DEVICE_ID, getDeviceId());
        params.put(PRM_APP_TYPE, Constants.APP_TYPE);
        params.put(PRM_LOCALE, getLocale());
        params.put(PRM_SIGNATURE, getSignature(dateTime));
        params.put(PRM_DATETIME, dateTime);
        params.put(PRM_APP_VERSION, Utilities.getAppVersion(context));
        params.put(PRM_APPS_VERSION, Utilities.getAppVersion(context));

        if (params.containsKey(PRM_CLIENT_ID))
            params.put(PRM_TOKEN, getToken(params.get(PRM_CLIENT_ID)));

        return params;
    }

    public static String getDateTime() {
        Date date = Calendar.getInstance().getTime();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.US);
        return sdf.format(date);
    }

    public static String getSignature(String dateTime) {
        return md5(dateTime + StringsValues.getSignatureSalt());
    }

    public static String getToken(String clientId) {
        return md5(clientId + StringsValues.getSignatureSalt());
    }

    public static String getLocale() {
        return "en";//locale.toString();
    }

    @SuppressLint("HardwareIds")
    public String getDeviceId() {
        if (deviceId == null)
//            generateDeviceId
            deviceId = Settings.Secure.getString(context.getContentResolver(),
                    Settings.Secure.ANDROID_ID);
        return deviceId;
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
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "";
    }

    @Override
    public void getCutOffAnnouncement(String clientId, String suuid, final ProgressDialog progress, @NonNull final GeneralCallback<CutOffModel> callback) {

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
        params.put(PRM_SUUID, suuid);
        mApi.getCutOffAnnouncement(mApiUrls.getCutoffEndpoint(), getGeneralParams(params)).enqueue(new Callback<CutOffModelResponse>() {
            @Override
            public void onResponse(Call<CutOffModelResponse> call, Response<CutOffModelResponse> response) {
                try {
                    if (progress != null) {
                        progress.dismiss();
                    }
                } catch (Exception e) {

                }
                if (response.isSuccessful()) {
                    if (response.body()!=null && response.body().getHeader()!=null) {
                        if (response.body().getHeader().getCode() == 1)
                            callback.onSuccess(response.body().getBody());
                        else callback.onError(response.body().getHeader().getMessage());
                    }else{
                        callback.onError(API_FAIL_ERROR);
                    }
                } else {
                    callback.onError(API_FAIL_ERROR);
                }
            }

            @Override
            public void onFailure(Call<CutOffModelResponse> call, Throwable t) {
                if (progress != null) {
                    progress.dismiss();
                }
                callback.onNetworkError(t.getMessage());
            }
        });
    }

}
