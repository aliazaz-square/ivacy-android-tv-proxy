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
import com.ivacy.common.CryptoHelper;
import com.ivacy.common.GcmCryptoHelper;
import com.ivacy.common.Utilities;
import com.ivacy.data.models.AccessToken;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.Server;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.models.daynamicUrls.ApiUrls;
import com.ivacy.data.retrofitResponses.AccessTokenResponse;
import com.ivacy.data.retrofitResponses.CheckUpdateResponse;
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
import com.squareup.moshi.JsonDataException;
import com.squareup.moshi.JsonEncodingException;

import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import javax.inject.Inject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static androidx.core.util.Preconditions.checkNotNull;

public class RemoteDataSource {

    public Context context;
    private IvacyApi mApi;


    private static long ACCESS_TOKEN_INIT_TIME = 0;

//    private static final String PRM_SECRET_KEY = "secretKey";
//    private static final String PRM_GRANT_TYPE = "grantType";
//    private static final String PRM_REFRESH_TOKEN = "refreshToken";

    private static final String PRM_CLIENT_ID = "client_id";
    private static final String PRM_CLIENT_SECRET = "client_secret";
    private static final String PRM_SCOPE = "scope";
    private static final String PRM_GRANT_TYPE = "grant_type";
    private static final String PRM_REFRESH_TOKEN = "refresh_token";

    private final class IvacyHeaders {
        private final static String IVACY_USER_AGENT = "Ivacy-UserAgent";
        private final static String IVACY_APP_ID = "Ivacy-AppID";
        private final static String AUTHORIZATION = "authorization";
        private final static String X_ACCESS_TOKEN = "X-AccessToken";
        private final static String PACKAGE = "package";
        private final static String PACKAGE_NAME = "com.android.ivacy";
    }

    @Inject
    public RemoteDataSource(Context context, IvacyApi mApi) {
        this.mApi = mApi;
        this.context = context;
    }

    @SuppressLint("RestrictedApi")
    public void postApiWebRequest(@NonNull String baseUrl,
                                  @NonNull String urlEndpoint,
                                  HashMap<String, String> headers,
                                  @NonNull String params,
                                  @NonNull GeneralCallback callback, boolean retry) {
        checkNotNull(callback, "callback cannot be null");
        String url = baseUrl + urlEndpoint;
        mApi.postApiCall(
                url
                , headers
                , params)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {

                        if (response.code() == 200) {
                            Utilities.saveData(AppController.getInstance(), Constants.IVACY_LAST_SUCCESS_URL, baseUrl);
                            callback.onSuccess(response);
                        } else {// response is not 200
                            if (retry) {
                                List<Boolean> retryChk = new ArrayList<>();
                                retryChk.add(0, false);
                                postApiWebRequest(getRetryDomainUrl(baseUrl, AppController.getInstance(), retryChk), urlEndpoint, headers, params, callback, retryChk.get(0));
                            } else {
                                callback.onError(response.code(), response.message());
                            }
                        }


                    }


                    @Override
                    public void onFailure(Call call, Throwable t) {
                        if (t instanceof JsonDataException || t instanceof JsonEncodingException) {
                            callback.onError(getLocalizedMessage(t));
                        } else {
                            if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
                                callback.onNetworkError(getLocalizedMessage(t));
                            } else {
                                if (retry) {
                                    List<Boolean> retryChk = new ArrayList<>();
                                    retryChk.add(0, false);
                                    postApiWebRequest(getRetryDomainUrl(baseUrl, AppController.getInstance(), retryChk), urlEndpoint, headers, params, callback, retryChk.get(0));
                                } else {
                                    callback.onNetworkError(getLocalizedMessage(t));
                                }
                            }
                        }
                    }

                });
    }

    @SuppressLint("RestrictedApi")
    public void postApiWebRequestWithAuth(@NonNull String baseUrl,
                                          @NonNull String urlEndpoint,
                                          @NonNull String params,
                                          @NonNull GeneralCallback callback, boolean retry) {
        checkNotNull(callback, "callback cannot be null");

        getAccessToken(baseUrl, new GeneralCallback<AccessToken>() {
            @Override
            public void onSuccess(AccessToken responseObject) {
                postApiWebRequest(baseUrl,
                        urlEndpoint,
                        getIvacyHeaders(responseObject.getTokenType() + " " + responseObject.getAccessToken()),
                        params,
                        callback, retry);

            }

            @Override
            public void onError(String message) {
                callback.onError(context.getString(R.string.authentication_failed));
            }

            @Override
            public void onError(int code, String message) {
                callback.onError(message);
            }

            @Override
            public void onNetworkError(String message) {
                callback.onNetworkError(message);
            }
        });

    }

    @SuppressLint("RestrictedApi")
    public void getApiWebRequest(@NonNull String baseUrl,
                                 @NonNull String urlEndpoint,
                                 HashMap<String, String> headers,
                                 @NonNull HashMap<String, String> params,
                                 @NonNull GeneralCallback callback, boolean retry) {
        checkNotNull(callback, "callback cannot be null");
        String url = baseUrl + urlEndpoint;
        mApi.getApiCall(url, headers, params)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {

                        if (response.code() == 200) {

                            if(!urlEndpoint.equals("")){
                                Utilities.saveData(AppController.getInstance(), Constants.IVACY_LAST_SUCCESS_URL, baseUrl);
                            }

                            callback.onSuccess(response);
                        } else {// response is not 200
                            if (retry) {
                                List<Boolean> retryChk = new ArrayList<>();
                                retryChk.add(0, false);
                                getApiWebRequest(getRetryDomainUrl(baseUrl, AppController.getInstance(), retryChk), urlEndpoint, headers, params, callback, retryChk.get(0));
                            } else {
                                callback.onError(response.code(), response.message());
                            }
                        }

                    }

                    @Override
                    public void onFailure(@NonNull Call call, @NonNull Throwable t) {

                        if (t instanceof JsonDataException || t instanceof JsonEncodingException) {
                            callback.onError(getLocalizedMessage(t));
                        } else {
                            if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
                                callback.onNetworkError(getLocalizedMessage(t));
                            } else {
                                if (retry) {
                                    List<Boolean> retryChk = new ArrayList<>();
                                    retryChk.add(0, false);
                                    getApiWebRequest(getRetryDomainUrl(baseUrl, AppController.getInstance(), retryChk), urlEndpoint, headers, params, callback, retryChk.get(0));
                                } else {
                                    callback.onNetworkError(getLocalizedMessage(t));
                                }
                            }
                        }

                    }

                });
    }

    @SuppressLint("RestrictedApi")
    public void getApiWebRequestWithAuth(@NonNull String baseUrl,
                                         @NonNull String urlEndpoint,
                                         @NonNull HashMap<String, String> params,
                                         @NonNull GeneralCallback callback, boolean retry) {
        checkNotNull(callback, "callback cannot be null");

        getAccessToken(baseUrl, new GeneralCallback<AccessToken>() {
            @Override
            public void onSuccess(AccessToken responseObject) {
                getApiWebRequest(baseUrl,
                        urlEndpoint,
                        getIvacyHeaders(responseObject.getTokenType() + " " + responseObject.getAccessToken()),
                        params,
                        callback, retry);

            }

            @Override
            public void onError(String message) {
                callback.onError(context.getString(R.string.authentication_failed));
            }

            @Override
            public void onError(int code, String message) {
                callback.onError(message);
            }

            @Override
            public void onNetworkError(String message) {
                callback.onNetworkError(message);
            }
        });

    }

    public void getAccessToken(@NonNull String baseUrl, @NonNull final GeneralCallback<AccessToken> callback) {
        boolean isValid;
        final AccessToken accessToken = AccessToken.getInstance();
        isValid = !isTimeExpired();
        if (accessToken == null) isValid = true;
        if (accessToken != null && isValid) {
            callback.onSuccess(accessToken);
            return;
        }

        HashMap<String, String> params = new HashMap<>();

        //params.put(PRM_SECRET_KEY, secretKey);
        //params.put(PRM_GRANT_TYPE, isValid ? "secret" : "refresh");
        //params.put(PRM_REFRESH_TOKEN, isValid ? "" : accessToken.getRefreshToken());

        params.put(PRM_CLIENT_ID, StringsValues.getIVCClient());
        params.put(PRM_CLIENT_SECRET,  StringsValues.getIVCSecret());
        params.put(PRM_SCOPE, StringsValues.getIVCScope());
        params.put(PRM_GRANT_TYPE, isValid ? StringsValues.getIVCGrant() : PRM_REFRESH_TOKEN);
        params.put(PRM_REFRESH_TOKEN, isValid ? "" : accessToken.getRefreshToken());

        String plainText = new JSONObject(params).toString();

        String encryptedText = GcmCryptoHelper.encrypt(plainText, GcmCryptoHelper.HexToByte(StringsValues.getHXK()), GcmCryptoHelper.HexToByte(StringsValues.getIVK())).replaceAll("[\\n\\t ]", "");

        postApiWebRequest(baseUrl, ApiUrls.getInstance(context).getAuth_accessToken(), getIvacyHeaders(""), encryptedText, new GeneralCallback<Response<ResponseBody>>() {
            @Override
            public void onSuccess(Response<ResponseBody> responseObject) {

                AccessTokenResponse response = Utilities.getObjectFromMoshi(getStringFromResponse(responseObject), AccessTokenResponse.class);

                if (response != null) {
                    Header header = response.getHeader();
                    if (header != null) {
                        if (header.getCode() == 1) {

                            if(response.getBody() != null && !TextUtils.isEmpty(response.getBody().getData())){

                                String decryptedResponse = GcmCryptoHelper.decrypt(response.getBody().getData(), GcmCryptoHelper.HexToByte(StringsValues.getHXK()), GcmCryptoHelper.HexToByte(StringsValues.getIVK())).replaceAll("[\\n\\t ]", "");

                                AccessToken accessTokenResponse = Utilities.getObjectFromMoshi(decryptedResponse, AccessToken.class);

                                if(accessTokenResponse != null){
                                    AccessToken.setInstance(accessTokenResponse);
                                    saveCurrentTime(getCurrentTime());
                                    callback.onSuccess(accessTokenResponse);
                                } else {
                                    onError("Data is null");
                                }

                            } else {
                                onError("Body is null");
                            }

                        } else {
                            onError(header.getMessage());
                        }
                    } else {
                        onError("Header is null");
                    }

                } else {
                    onError("Response is null");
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
        }, true);

    }

    private HashMap<String, String> getIvacyHeaders(String ivacyToken) {
        HashMap<String, String> headers = new HashMap<String, String>();

        headers.put(IvacyHeaders.IVACY_USER_AGENT, getIvacyUserAgent());
        headers.put(IvacyHeaders.IVACY_APP_ID, getIvacyAppId());
        headers.put(IvacyHeaders.PACKAGE, IvacyHeaders.PACKAGE_NAME);

        if(!TextUtils.isEmpty(ivacyToken))
            headers.put(IvacyHeaders.AUTHORIZATION, ivacyToken);

        return headers;
    }

    public HashMap<String, String> getAtomHeaders(String atomToken) {
        HashMap<String, String> headers = new HashMap<String, String>();
        headers.put(IvacyHeaders.X_ACCESS_TOKEN, atomToken);
        return headers;
    }

    public static boolean isTimeExpired() {
        Date lastTime = new Date(ACCESS_TOKEN_INIT_TIME);
        Date currentTime = Calendar.getInstance().getTime();
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(lastTime);
        try {
            if (AccessToken.getInstance() != null) {
                calendar.add(GregorianCalendar.SECOND, AccessToken.getInstance().getExpiry());
            } else {
                calendar.add(GregorianCalendar.SECOND, 3600);
            }
        } catch (Exception e) {
            e.printStackTrace();
            calendar.add(GregorianCalendar.SECOND, 3600);
        }
        lastTime = calendar.getTime();
        return currentTime.after(lastTime);
    }

    private void saveCurrentTime(long currentTimeMilliseconds) {
        ACCESS_TOKEN_INIT_TIME = currentTimeMilliseconds;
    }

    private long getCurrentTime() {
        return Calendar.getInstance().getTime().getTime();
    }

    @NotNull
    private String getStringFromResponse(Response<ResponseBody> responseObject) {
        String strResponse = "";
        try {
            if (responseObject.body() != null) {
                strResponse = responseObject.body().string();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return strResponse;
    }

    public static String getLocalizedMessage(Throwable t) {
        String localizedMessage = "";
        try {
            if (t != null && t.getMessage()!=null) {
                localizedMessage = t.getMessage();
            }else if (t != null && t.getLocalizedMessage()!=null) {
                localizedMessage = t.getLocalizedMessage();
            }
        } catch (Exception e) {

        }
        return localizedMessage;
    }

    private String getIvacyAppId(){

        if(Utilities.getSaveData(context, Constants.IAID) == null
                || TextUtils.isEmpty(Utilities.getSaveData(context, Constants.IAID))){
            Utilities.saveData(context, Constants.IAID, UUID.randomUUID().toString());
        }

        return Utilities.getSaveData(context, Constants.IAID);
    }

    private String getIvacyUserAgent(){
        if(!TextUtils.isEmpty(Utilities.getSaveData(AppController.getInstance(), Constants.IVCUA))){
            try {
                return CryptoHelper.decrypt(Utilities.getSaveData(AppController.getInstance(), Constants.IVCUA));
            } catch (Exception e) {
                e.printStackTrace();
                return ApiUrls.getInstance(context).getIvacy_useragent();
            }
        } else {
            return ApiUrls.getInstance(context).getIvacy_useragent();
        }
    }

    String getRetryDomainUrl(@NonNull String baseUrl, @NonNull Context context, List<Boolean> retry) {

        if(!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.IVACY_LAST_SUCCESS_URL))){
            if(Utilities.getSaveData(context, Constants.IVACY_LAST_SUCCESS_URL).equals(baseUrl)){
                if(!baseUrl.equals(ApiUrls.getInstance(context).getBaseUrl())
                        && !baseUrl.equals(ApiUrls.getInstance(context).getSecondary_base_url())){
                    retry.set(0, true);
                }
            }
        }

        if(!baseUrl.equals(ApiUrls.getInstance(context).getBaseUrl())){
            //Log.e("RetryDomainUrl1", ApiUrls.getInstance(context).getBase_url());
            return ApiUrls.getInstance(context).getBaseUrl();
        }else if(!baseUrl.equals(ApiUrls.getInstance(context).getSecondary_base_url())) {
            //Log.e("RetryDomainUrl2", ApiUrls.getInstance(context).getSecondary_base_url());
            return ApiUrls.getInstance(context).getSecondary_base_url();
        }

        return baseUrl;
    }


}
