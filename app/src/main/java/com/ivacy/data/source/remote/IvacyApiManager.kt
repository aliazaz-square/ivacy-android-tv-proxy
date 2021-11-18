//package com.ivacy.data.source.remote
//
//import android.annotation.SuppressLint
//import android.content.Context
//import android.text.TextUtils
//import androidx.core.util.Preconditions
//import com.ivacy.AppController
//import com.ivacy.R
//import com.ivacy.StringsValues
//import com.ivacy.common.CryptoHelper
//import com.ivacy.common.GcmCryptoHelper
//import com.ivacy.common.Utilities
//import com.ivacy.data.models.AccessToken
//import com.ivacy.data.models.daynamicUrls.ApiUrls
//import com.ivacy.data.retrofitResponses.AccessTokenResponse
//import com.ivacy.data.source.ApiHelper
//import com.ivacy.data.source.callbacks.GeneralCallback
//import com.ivacy.ui.Constants
//import com.squareup.moshi.JsonDataException
//import com.squareup.moshi.JsonEncodingException
//import okhttp3.ResponseBody
//import org.json.JSONObject
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//import java.util.*
//import javax.inject.Inject
//
//class IvacyApiManager @Inject constructor(var context: Context, private val mApi: ApiHelper) {
//    private object IvacyHeaders {
//        const val IVACY_USER_AGENT = "Ivacy-UserAgent"
//        const val IVACY_APP_ID = "Ivacy-AppID"
//        const val AUTHORIZATION = "authorization"
//        const val X_ACCESS_TOKEN = "X-AccessToken"
//        const val PACKAGE = "package"
//        const val PACKAGE_NAME = "com.android.ivacy"
//    }
//
//    @SuppressLint("RestrictedApi")
//    fun <T> postApiWebRequest(
//        baseUrl: String,
//        urlEndpoint: String,
//        headers: HashMap<String?, String?>?,
//        params: String,
//        callback: GeneralCallback<Response<ResponseBody?>?>, retry: Boolean
//    ) {
//        Preconditions.checkNotNull(callback, "callback cannot be null")
//        val url = baseUrl + urlEndpoint
//        mApi.postApiCall(
//            url, headers, params
//        )?.enqueue(object : Callback<Response<ResponseBody?>> {
//            override fun onResponse(
//                call: Call<ResponseBody?>,
//                response: Response<ResponseBody?>?
//            ) {
//                if (response?.code() == 200) {
//                    Utilities.saveData(
//                        AppController.getInstance(),
//                        Constants.IVACY_LAST_SUCCESS_URL,
//                        baseUrl
//                    )
//                    callback.onSuccess(response)
//                } else { // response is not 200
//                    if (retry) {
//                        val retryChk: MutableList<Boolean> = ArrayList()
//                        retryChk.add(0, false)
//                        postApiWebRequest(
//                            getRetryDomainUrl(baseUrl, AppController.getInstance(), retryChk),
//                            urlEndpoint,
//                            headers,
//                            params,
//                            callback,
//                            retryChk[0]
//                        )
//                    } else {
//                        if (response != null)
//                            callback.onError(response.code(), response.message())
//                        else
//                            callback.onError(-1, "")
//                    }
//                }
//            }
//
//            override fun onFailure(call: Call<ResponseBody?>, t: Throwable) {
//                if (t is JsonDataException || t is JsonEncodingException) {
//                    callback.onError(getLocalizedMessage(t))
//                } else {
//                    if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
//                        callback.onNetworkError(getLocalizedMessage(t))
//                    } else {
//                        if (retry) {
//                            val retryChk: MutableList<Boolean> = ArrayList()
//                            retryChk.add(0, false)
//                            postApiWebRequest(
//                                getRetryDomainUrl(
//                                    baseUrl,
//                                    AppController.getInstance(),
//                                    retryChk
//                                ), urlEndpoint, headers, params, callback,
//                                retryChk[0]
//                            )
//                        } else {
//                            callback.onNetworkError(getLocalizedMessage(t))
//                        }
//                    }
//                }
//            }
//        })
//    }
//
//    @SuppressLint("RestrictedApi")
//    fun <T> postApiWebRequestWithAuth(
//        baseUrl: String,
//        urlEndpoint: String,
//        params: String,
//        callback: GeneralCallback<Response<ResponseBody?>>, retry: Boolean
//    ) {
//        Preconditions.checkNotNull(callback, "callback cannot be null")
//        getAccessToken(baseUrl, object : GeneralCallback<AccessToken?> {
//            override fun onSuccess(responseObject: AccessToken?) {
//                postApiWebRequest(
//                    baseUrl,
//                    urlEndpoint,
//                    getIvacyHeaders(
//                        responseObject?.tokenType
//                            .toString() + " " + responseObject?.accessToken
//                    ),
//                    params,
//                    callback, retry
//                )
//            }
//
//            override fun onError(message: String) {
//                callback.onError(context.getString(R.string.authentication_failed))
//            }
//
//            override fun onError(code: Int, message: String) {
//                callback.onError(message)
//            }
//
//            override fun onNetworkError(message: String) {
//                callback.onNetworkError(message)
//            }
//        })
//    }
//
//    @SuppressLint("RestrictedApi")
//    fun <T> getApiWebRequest(
//        baseUrl: String,
//        urlEndpoint: String,
//        headers: HashMap<String?, String?>?,
//        params: HashMap<String?, String?>,
//        callback: GeneralCallback<Response<ResponseBody?>>, retry: Boolean
//    ) {
//        Preconditions.checkNotNull(callback, "callback cannot be null")
//        val url = baseUrl + urlEndpoint
//        mApi.getApiCall(url, headers, params)?.enqueue(object : Callback<Response<ResponseBody?>> {
//            override fun onResponse(
//                call: Call<Response<ResponseBody?>>,
//                response: Response<ResponseBody?>?
//            ) {
//                if (response?.code() == 200) {
//                    if (urlEndpoint != "") {
//                        Utilities.saveData(
//                            AppController.getInstance(),
//                            Constants.IVACY_LAST_SUCCESS_URL,
//                            baseUrl
//                        )
//                    }
//                    callback.onSuccess(response)
//                } else { // response is not 200
//                    if (retry) {
//                        val retryChk: MutableList<Boolean> = ArrayList()
//                        retryChk.add(0, false)
//                        getApiWebRequest(
//                            getRetryDomainUrl(baseUrl, AppController.getInstance(), retryChk),
//                            urlEndpoint,
//                            headers,
//                            params,
//                            callback,
//                            retryChk[0]
//                        )
//                    } else {
//                        if (response != null)
//                            callback.onError(response.code(), response.message())
//                        else
//                            callback.onError(-1, "")
//                    }
//                }
//            }
//
//            override fun onFailure(call: Call<ResponseBody?>, t: Throwable) {
//                if (t is JsonDataException || t is JsonEncodingException) {
//                    callback.onError(getLocalizedMessage(t))
//                } else {
//                    if (!Utilities.connection(context) || !Utilities.isNetworkConnected()) {
//                        callback.onNetworkError(getLocalizedMessage(t))
//                    } else {
//                        if (retry) {
//                            val retryChk: MutableList<Boolean> = ArrayList()
//                            retryChk.add(0, false)
//                            getApiWebRequest(
//                                getRetryDomainUrl(
//                                    baseUrl,
//                                    AppController.getInstance(),
//                                    retryChk
//                                ), urlEndpoint, headers, params, callback,
//                                retryChk[0]
//                            )
//                        } else {
//                            callback.onNetworkError(getLocalizedMessage(t))
//                        }
//                    }
//                }
//            }
//        })
//    }
//
//    @SuppressLint("RestrictedApi")
//    fun <T> getApiWebRequestWithAuth(
//        baseUrl: String,
//        urlEndpoint: String,
//        params: HashMap<String?, String?>,
//        callback: GeneralCallback<Response<ResponseBody?>>, retry: Boolean
//    ) {
//        Preconditions.checkNotNull(callback, "callback cannot be null")
//        getAccessToken(baseUrl, object : GeneralCallback<AccessToken?> {
//            override fun onSuccess(responseObject: AccessToken?) {
//                getApiWebRequest(
//                    baseUrl,
//                    urlEndpoint,
//                    getIvacyHeaders(
//                        responseObject?.tokenType
//                            .toString() + " " + responseObject?.accessToken
//                    ),
//                    params,
//                    callback, retry
//                )
//            }
//
//            override fun onError(message: String) {
//                callback.onError(context.getString(R.string.authentication_failed))
//            }
//
//            override fun onError(code: Int, message: String) {
//                callback.onError(message)
//            }
//
//            override fun onNetworkError(message: String) {
//                callback.onNetworkError(message)
//            }
//        })
//    }
//
//    fun getAccessToken(baseUrl: String, callback: GeneralCallback<AccessToken?>) {
//        var isValid: Boolean
//        val accessToken: AccessToken? = AccessToken.instance
//        isValid = !isTimeExpired
//        if (accessToken == null) isValid = true
//        if (accessToken != null && isValid) {
//            callback.onSuccess(accessToken)
//            return
//        }
//        val params = HashMap<String?, String?>()
//
//        //params.put(PRM_SECRET_KEY, secretKey);
//        //params.put(PRM_GRANT_TYPE, isValid ? "secret" : "refresh");
//        //params.put(PRM_REFRESH_TOKEN, isValid ? "" : accessToken.getRefreshToken());
//        params[PRM_CLIENT_ID] = StringsValues.getIVCClient()
//        params[PRM_CLIENT_SECRET] = StringsValues.getIVCSecret()
//        params[PRM_SCOPE] = StringsValues.getIVCScope()
//        params[PRM_GRANT_TYPE] = if (isValid) StringsValues.getIVCGrant() else PRM_REFRESH_TOKEN
//        params[PRM_REFRESH_TOKEN] = if (isValid) "" else accessToken?.refreshToken
//        val plainText = JSONObject(params as Map<*, *>).toString()
//        val encryptedText = GcmCryptoHelper.encrypt(
//            plainText, GcmCryptoHelper.HexToByte(
//                StringsValues.getHXK()
//            ), GcmCryptoHelper.HexToByte(StringsValues.getIVK())
//        ).replace("[\\n\\t ]".toRegex(), "")
//        postApiWebRequest<Response<ResponseBody?>?>(
//            baseUrl,
//            ApiUrls.getInstance(context).auth_accessToken,
//            getIvacyHeaders(""),
//            encryptedText,
//            object : GeneralCallback<Response<ResponseBody?>?> {
//                override fun onSuccess(responseObject: Response<ResponseBody?>?) {
//                    val response: AccessTokenResponse = Utilities.getObjectFromMoshi(
//                        responseObject?.let { getStringFromResponse(it) },
//                        AccessTokenResponse::class.java
//                    )
//                    if (response != null) {
//                        val header = response.header
//                        if (header != null) {
//                            if (header.code == 1) {
//                                if (response.body != null && !TextUtils.isEmpty(response.body!!.data)) {
//                                    val decryptedResponse = GcmCryptoHelper.decrypt(
//                                        response.body!!.data,
//                                        GcmCryptoHelper.HexToByte(StringsValues.getHXK()),
//                                        GcmCryptoHelper.HexToByte(
//                                            StringsValues.getIVK()
//                                        )
//                                    ).replace("[\\n\\t ]".toRegex(), "")
//                                    val accessTokenResponse: AccessToken =
//                                        Utilities.getObjectFromMoshi(
//                                            decryptedResponse,
//                                            AccessToken::class.java
//                                        )
//                                    AccessToken.instance = accessTokenResponse
//                                    saveCurrentTime(currentTime)
//                                    callback.onSuccess(accessTokenResponse)
//                                } else {
//                                    onError("Body is null")
//                                }
//                            } else {
//                                onError(header.message)
//                            }
//                        } else {
//                            onError("Header is null")
//                        }
//                    } else {
//                        onError("Response is null")
//                    }
//                }
//
//                override fun onError(message: String) {
//                    callback.onError(message)
//                }
//
//                override fun onError(code: Int, message: String) {
//                    callback.onError(code, message)
//                }
//
//                override fun onNetworkError(message: String) {
//                    callback.onNetworkError(message)
//                }
//            },
//            true
//        )
//    }
//
//    private fun getIvacyHeaders(ivacyToken: String): HashMap<String?, String?> {
//        val headers = HashMap<String?, String?>()
//        headers[IvacyHeaders.IVACY_USER_AGENT] = ivacyUserAgent
//        headers[IvacyHeaders.IVACY_APP_ID] = ivacyAppId
//        headers[IvacyHeaders.PACKAGE] = IvacyHeaders.PACKAGE_NAME
//        if (!TextUtils.isEmpty(ivacyToken)) headers[IvacyHeaders.AUTHORIZATION] =
//            ivacyToken
//        return headers
//    }
//
//    fun getAtomHeaders(atomToken: String): HashMap<String, String> {
//        val headers = HashMap<String, String>()
//        headers[IvacyHeaders.X_ACCESS_TOKEN] = atomToken
//        return headers
//    }
//
//    private fun saveCurrentTime(currentTimeMilliseconds: Long) {
//        ACCESS_TOKEN_INIT_TIME = currentTimeMilliseconds
//    }
//
//    private val currentTime: Long
//        private get() = Calendar.getInstance().time.time
//
//    private fun getStringFromResponse(responseObject: Response<ResponseBody?>): String {
//        var strResponse = ""
//        try {
//            if (responseObject.body() != null) {
//                strResponse = responseObject.body()!!.string()
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//        return strResponse
//    }
//
//    private val ivacyAppId: String
//        private get() {
//            if (Utilities.getSaveData(context, Constants.IAID) == null
//                || TextUtils.isEmpty(Utilities.getSaveData(context, Constants.IAID))
//            ) {
//                Utilities.saveData(context, Constants.IAID, UUID.randomUUID().toString())
//            }
//            return Utilities.getSaveData(context, Constants.IAID)
//        }
//    private val ivacyUserAgent: String
//        private get() = if (!TextUtils.isEmpty(
//                Utilities.getSaveData(
//                    AppController.getInstance(),
//                    Constants.IVCUA
//                )
//            )
//        ) {
//            try {
//                CryptoHelper.decrypt(
//                    Utilities.getSaveData(
//                        AppController.getInstance(),
//                        Constants.IVCUA
//                    )
//                )
//            } catch (e: Exception) {
//                e.printStackTrace()
//                ApiUrls.getInstance(context).ivacy_useragent
//            }
//        } else {
//            ApiUrls.getInstance(context).ivacy_useragent
//        }
//
//    fun getRetryDomainUrl(baseUrl: String, context: Context, retry: MutableList<Boolean>): String {
//        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.IVACY_LAST_SUCCESS_URL))) {
//            if (Utilities.getSaveData(context, Constants.IVACY_LAST_SUCCESS_URL) == baseUrl) {
//                if (baseUrl != ApiUrls.getInstance(context).baseUrl
//                    && baseUrl != ApiUrls.getInstance(context).getSecondary_base_url()
//                ) {
//                    retry[0] = true
//                }
//            }
//        }
//        if (baseUrl != ApiUrls.getInstance(context).baseUrl) {
//            //Log.e("RetryDomainUrl1", ApiUrls.getInstance(context).getBase_url());
//            return ApiUrls.getInstance(context).baseUrl
//        } else if (baseUrl != ApiUrls.getInstance(context).getSecondary_base_url()) {
//            //Log.e("RetryDomainUrl2", ApiUrls.getInstance(context).getSecondary_base_url());
//            return ApiUrls.getInstance(context).getSecondary_base_url()
//        }
//        return baseUrl
//    }
//
//    companion object {
//        private var ACCESS_TOKEN_INIT_TIME: Long = 0
//
//        //    private static final String PRM_SECRET_KEY = "secretKey";
//        //    private static final String PRM_GRANT_TYPE = "grantType";
//        //    private static final String PRM_REFRESH_TOKEN = "refreshToken";
//        private const val PRM_CLIENT_ID = "client_id"
//        private const val PRM_CLIENT_SECRET = "client_secret"
//        private const val PRM_SCOPE = "scope"
//        private const val PRM_GRANT_TYPE = "grant_type"
//        private const val PRM_REFRESH_TOKEN = "refresh_token"
//        val isTimeExpired: Boolean
//            get() {
//                var lastTime = Date(ACCESS_TOKEN_INIT_TIME)
//                val currentTime = Calendar.getInstance().time
//                val calendar: Calendar = GregorianCalendar()
//                calendar.time = lastTime
//                try {
//                    if (AccessToken.instance != null) {
//                        calendar.add(
//                            GregorianCalendar.SECOND,
//                            AccessToken.instance!!.expiry
//                        )
//                    } else {
//                        calendar.add(GregorianCalendar.SECOND, 3600)
//                    }
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    calendar.add(GregorianCalendar.SECOND, 3600)
//                }
//                lastTime = calendar.time
//                return currentTime.after(lastTime)
//            }
//
//        fun getLocalizedMessage(t: Throwable?): String? {
//            var localizedMessage: String? = ""
//            try {
//                if (t?.message != null) {
//                    localizedMessage = t.message
//                } else if (t != null && t.localizedMessage != null) {
//                    localizedMessage = t.localizedMessage
//                }
//            } catch (e: Exception) {
//            }
//            return localizedMessage
//        }
//    }
//}