package com.ivacy.network

import android.content.Context
import android.text.TextUtils
import com.ivacy.core.INetwork.IBaseNetwork
import com.ivacy.core.helper.*
import com.ivacy.core.helper.Constants.AUTHORIZATION
import com.ivacy.core.helper.Constants.IAID
import com.ivacy.core.helper.Constants.IVACY_APP_ID
import com.ivacy.core.helper.Constants.IVACY_LAST_SUCCESS_URL
import com.ivacy.core.helper.Constants.IVACY_USER_AGENT
import com.ivacy.core.helper.Constants.IVCUA
import com.ivacy.core.helper.Constants.PACKAGE
import com.ivacy.core.helper.Constants.PACKAGE_NAME
import com.ivacy.core.helper.Constants.PRM_APP_TYPE
import com.ivacy.core.helper.Constants.PRM_APP_VERSION
import com.ivacy.core.helper.Constants.PRM_CLIENT_ID
import com.ivacy.core.helper.Constants.PRM_CLIENT_IDD
import com.ivacy.core.helper.Constants.PRM_CLIENT_SECRET
import com.ivacy.core.helper.Constants.PRM_DATETIME
import com.ivacy.core.helper.Constants.PRM_DEVICE_ID
import com.ivacy.core.helper.Constants.PRM_DEVICE_TYPE
import com.ivacy.core.helper.Constants.PRM_GET_BODY
import com.ivacy.core.helper.Constants.PRM_GRANT_TYPE
import com.ivacy.core.helper.Constants.PRM_LOCALE
import com.ivacy.core.helper.Constants.PRM_OLD_APP_VERSION
import com.ivacy.core.helper.Constants.PRM_PE
import com.ivacy.core.helper.Constants.PRM_PEnt
import com.ivacy.core.helper.Constants.PRM_REFRESH_TOKEN
import com.ivacy.core.helper.Constants.PRM_SCOPE
import com.ivacy.core.helper.Constants.PRM_SIGNATURE
import com.ivacy.core.helper.Constants.PRM_TOKEN
import com.ivacy.core.helper.Constants.apiGeneralErrorMessage
import com.ivacy.core.helper.Constants.apiParsingErrorMessage
import com.ivacy.core.model.AccessTokenBody
import com.ivacy.core.model.AccessTokenModel
import com.ivacy.core.model.ApiEnvelope
import com.ivacy.core.model.Resource
import com.squareup.moshi.Types
import okhttp3.ResponseBody
import org.json.JSONObject
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import retrofit2.Response
import java.lang.reflect.ParameterizedType
import java.util.*
import kotlin.collections.HashMap


open class BaseNetworkImpl : IBaseNetwork, KoinComponent {

    protected val context: Context by inject()
    private val webRequestHelper: WebRequestHelper by inject()
    private val stringValuesHelper = StringValuesHelper()

    private suspend fun getAccessToken(): Resource<AccessTokenBody> {

        var isValid: Boolean
        val accessToken: AccessTokenBody? = AccessToken.accessTokenModel
        isValid = !isTimeExpired()
        if (accessToken == null) isValid = true
        if (accessToken != null && isValid) {
            return Resource.Success(accessToken)
        }
        val params: HashMap<String, String> = HashMap()


        //params.put(PRM_SECRET_KEY, secretKey);
        //params.put(PRM_GRANT_TYPE, isValid ? "secret" : "refresh");
        //params.put(PRM_REFRESH_TOKEN, isValid ? "" : accessToken.getRefreshToken());

        params[PRM_CLIENT_IDD] = stringValuesHelper.getIVCClient()
        params[PRM_CLIENT_SECRET] = stringValuesHelper.getIVCSecret()
        params[PRM_SCOPE] = stringValuesHelper.getIVCScope()
        params[PRM_GRANT_TYPE] =
            if (isValid) stringValuesHelper.getIVCGrant() else PRM_REFRESH_TOKEN
        params[PRM_REFRESH_TOKEN] =
            if (isValid) "" else accessToken?.refreshToken ?: ""

        val plainText = JSONObject(params as Map<*, *>).toString()

        val encryptedText: String = GcmCryptoHelper.encrypt(
            plainText,
            GcmCryptoHelper.hexToByte(stringValuesHelper.getHXK()),
            GcmCryptoHelper.hexToByte(stringValuesHelper.getIVK())
        ).replace("[\\n\\t ]".toRegex(), "")


        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, AccessTokenModel::class.java)

        val response =
            post(
                baseUrl = ApiUrls.base_url,
                endPoint = ApiUrls.auth_accessToken,
                headers = getIvacyHeaders(""),
                body = encryptedText,
                type = ApiEnvelope<AccessTokenModel>(),
                parameterizedType = parameterizedType,
                true
            )

        return when (response) {
            is Resource.Success -> {
                val decryptedResponse: String = GcmCryptoHelper.decrypt(
                    response.data.body?.data ?: "",
                    GcmCryptoHelper.hexToByte(stringValuesHelper.getHXK()),
                    GcmCryptoHelper.hexToByte(stringValuesHelper.getIVK())
                ).replace("[\\n\\t ]".toRegex(), "")

                val accessTokenBody =
                    Utilities.getObjectFromMoshi(decryptedResponse, AccessTokenBody::class.java)
                if (accessTokenBody != null) {
                    AccessToken.initToken(accessTokenBody)
                    Constants.ACCESS_TOKEN_INIT_TIME = Calendar.getInstance().time.time
                    Resource.Success(accessTokenBody)
                } else {
                    Resource.Error(Exception("Data is empty"))
                }
            }
            is Resource.Error -> Resource.Error(Exception(response.exception))
        }
    }


    private fun isTimeExpired(): Boolean {
        var lastTime = Date(Constants.ACCESS_TOKEN_INIT_TIME)
        val currentTime = Calendar.getInstance().time
        val calendar: Calendar = GregorianCalendar()
        calendar.time = lastTime
        try {
            if (AccessToken.accessTokenModel != null) {
                calendar.add(
                    GregorianCalendar.SECOND,
                    AccessToken.accessTokenModel?.expiresIn ?: 0
                )
            } else {
                calendar.add(GregorianCalendar.SECOND, 3600)
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            calendar.add(GregorianCalendar.SECOND, 3600)
        }
        lastTime = calendar.time
        return currentTime.after(lastTime)
    }

    override suspend fun <T> get(
        baseUrl: String,
        endPoint: String,
        headers: HashMap<String, String>,
        params: HashMap<String, String>,
        type: T,
        parameterizedType: ParameterizedType,
        retry: Boolean
    ): Resource<T> {
        setProperties(baseUrl, endPoint, params, headers, "")
        when (val httpResponse =
            webRequestHelper.get(apiUrl, apiEndPoint, apiHttpHeaders, apiParams)) {
            is Resource.Success -> {
                httpResponse.data.apply {
                    setHttpApiProperties(this)
                    when (code()) {
                        200 -> {
                            if (endPoint != "") {
                                Utilities.saveData(context, IVACY_LAST_SUCCESS_URL, baseUrl)
                            }
                            val response = body()?.string()
                            response?.let {
                                return when (val mapObject =
                                    Utilities.mapModel(type, it, parameterizedType)) {
                                    is Resource.Success -> {
                                        Resource.Success(mapObject.data)
                                    }
                                    is Resource.Error -> {
                                        Resource.Error(mapObject.exception)
                                    }
                                }
                            }
                            Resource.Error(Exception(apiParsingErrorMessage))
                        }
                        else -> {
                            if (retry) {
                                val retryChk = ArrayList<Boolean>()
                                retryChk.add(0, false)
                                get(
                                    Utilities.getRetryDomainUrl(baseUrl, context, retryChk),
                                    endPoint,
                                    headers,
                                    params,
                                    type,
                                    parameterizedType,
                                    retryChk[0]
                                )
                            } else {
                                Resource.Error(Exception(apiGeneralErrorMessage))

                            }
                        }
                    }
                }
            }
            is Resource.Error -> {
                return Resource.Error(httpResponse.exception)
            }
        }

        return Resource.Error(Exception(apiGeneralErrorMessage))

    }

    override suspend fun <T> post(
        baseUrl: String,
        endPoint: String,
        headers: HashMap<String, String>,
        body: String,
        type: T,
        parameterizedType: ParameterizedType,
        retry: Boolean
    ): Resource<T> {
        setProperties(baseUrl, endPoint, HashMap(), headers, body)
        when (val httpResponse =
            webRequestHelper.post(apiUrl, apiEndPoint, apiHttpHeaders, apiRequestString)) {
            is Resource.Success -> {
                httpResponse.data.apply {
                    setHttpApiProperties(this)
                    when (code()) {
                        200 -> {
                            Utilities.saveData(context, IVACY_LAST_SUCCESS_URL, baseUrl)
                            val response = body()?.string()
                            if (response != null) {
                                response.let {
                                    return when (val mapObject =
                                        Utilities.mapModel(type, it, parameterizedType)) {
                                        is Resource.Success -> {
                                            Resource.Success(mapObject.data)
                                        }
                                        is Resource.Error -> {
                                            Resource.Error(mapObject.exception)
                                        }
                                    }
                                }
                            } else {
                                Resource.Error(Exception(apiParsingErrorMessage))
                            }
                        }
                        else -> {
                            if (retry) {
                                val retryChk = ArrayList<Boolean>()
                                retryChk.add(0, false)
                                post(
                                    Utilities.getRetryDomainUrl(baseUrl, context, retryChk),
                                    endPoint,
                                    headers,
                                    body,
                                    type,
                                    parameterizedType,
                                    retryChk[0]
                                )
                            } else {
                                Resource.Error(Exception(apiGeneralErrorMessage))

                            }
                        }
                    }
                }
            }
            is Resource.Error -> {
                return Resource.Error(httpResponse.exception)
            }
        }

        return Resource.Error(Exception(apiGeneralErrorMessage))
    }

    suspend fun <T> getWithAuth(
        baseUrl: String,
        endPoint: String,
        params: HashMap<String, String>,
        headers: HashMap<String, String>,
        type: T,
        parameterizedType: ParameterizedType,
        retry: Boolean
    ): Resource<T> {
        return when (val accessToken = getAccessToken()) {
            is Resource.Success -> get(
                baseUrl,
                endPoint,
                getIvacyHeaders("${accessToken.data.tokenType} ${accessToken.data.accessToken}"),
                params,
                type,
                parameterizedType,
                retry
            )
            is Resource.Error -> Resource.Error(accessToken.exception)
        }
    }

    suspend fun <T> postWithAuth(
        baseUrl: String,
        endPoint: String,
        headers: HashMap<String, String>,
        body: String,
        type: T,
        parameterizedType: ParameterizedType,
        retry: Boolean
    ): Resource<T> {
        return when (val accessToken = getAccessToken()) {
            is Resource.Success -> post(
                baseUrl,
                endPoint,
                getIvacyHeaders("${accessToken.data.tokenType} ${accessToken.data.accessToken}"),
                body,
                type,
                parameterizedType,
                retry
            )
            is Resource.Error -> Resource.Error(accessToken.exception)
        }
    }

    override lateinit var apiEndPoint: String
    override var apiHttpResponseCode: Int = 0
    override val apiSuccessCode: Int = 0
    override var apiRequestString: String = ""
    override lateinit var apiUrl: String
    override lateinit var apiErrorMessage: String
    override lateinit var apiParams: HashMap<String, String>
    override lateinit var apiHttpHeaders: HashMap<String, String>
    override lateinit var apiHttpResponse: String
    override lateinit var apiMethod: String


    private fun setHttpApiProperties(httpResponse: Response<ResponseBody>?) {
        httpResponse?.apply {
            apiHttpResponse = body()?.toString().orEmpty()
            apiHttpResponseCode = code()
            apiErrorMessage = errorBody()?.string().orEmpty()
        }
    }


    private fun setProperties(
        url: String,
        endpoint: String,
        params: HashMap<String, String>,
        headers: HashMap<String, String>,
        body: String
    ) {
        apiUrl = url
        apiEndPoint = endpoint
        apiParams = params
        apiHttpHeaders = headers
        apiRequestString = body
    }


    protected fun getIvacyHeaders(ivacyToken: String): HashMap<String, String> {
        val headers = java.util.HashMap<String, String>()
        headers[IVACY_USER_AGENT] = getIvacyUserAgent()
        headers[IVACY_APP_ID] = getIvacyAppId()
        headers[PACKAGE] = PACKAGE_NAME
        if (!TextUtils.isEmpty(ivacyToken)) headers[AUTHORIZATION] = ivacyToken
        return headers
    }

    private fun getIvacyAppId(): String {
        if (Utilities.getSaveData(context, IAID) == null
            || TextUtils.isEmpty(Utilities.getSaveData(context, IAID))
        ) {
            Utilities.saveData(
                context,
                IAID,
                UUID.randomUUID().toString()
            )
        }
        return Utilities.getSaveData(context, IAID) ?: ""
    }

    private fun getIvacyUserAgent(): String {
        return if (!TextUtils.isEmpty(Utilities.getSaveData(context, IVCUA))) {
            try {
                CryptoHelper(stringValuesHelper.getPESalt()).decrypt(
                    Utilities.getSaveData(
                        context,
                        IVCUA
                    )
                )
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
                ApiUrls.ivacy_useragent
            }
        } else {
            ApiUrls.ivacy_useragent
        }
    }

    fun getGeneralParamsString(
        params: HashMap<String, String>,
        sPEChk: Boolean,
        sPEntChk: Boolean
    ): String {

        val dateTime: String = Utilities.getDateTime()
        params[PRM_DEVICE_TYPE] = Utilities.getDeviceType()
        params[PRM_DEVICE_ID] = Utilities.getDeviceId(context)
        params[PRM_LOCALE] = Utilities.getLocale()
        params[PRM_SIGNATURE] = Utilities.getSignature(dateTime)
        params[PRM_DATETIME] = dateTime
        params[PRM_APP_TYPE] = "swagger" //Constants.APP_TYPE);

        params[PRM_APP_VERSION] = Utilities.getAppVersion(context)
        params[PRM_OLD_APP_VERSION] = Utilities.getAppVersion(context)

        if (params.containsKey(PRM_CLIENT_ID)) params[PRM_TOKEN] =
            Utilities.getToken(params[PRM_CLIENT_ID])

        if (sPEChk) params[PRM_PE] = Utilities.getPE(dateTime)

        if (sPEntChk) params[PRM_PEnt] = Utilities.getPE(dateTime)

        val plainText: String = JSONObject(params as Map<*, *>).toString()

        return GcmCryptoHelper.encrypt(
            plainText,
            GcmCryptoHelper.hexToByte(stringValuesHelper.getHXK()),
            GcmCryptoHelper.hexToByte(stringValuesHelper.getIVK())
        ).replace("[\\n\\t ]".toRegex(), "")
    }

    open fun getGeneralParamsMap(
        params: HashMap<String, String>,
        sPEChk: Boolean,
        sPEntChk: Boolean
    ): HashMap<String, String> {
        val dateTime: String = Utilities.getDateTime()
        params[PRM_DEVICE_TYPE] = Utilities.getDeviceType()
        params[PRM_DEVICE_ID] = Utilities.getDeviceId(context)
        params[PRM_LOCALE] = Utilities.getLocale()
        params[PRM_SIGNATURE] = Utilities.getSignature(dateTime)
        params[PRM_DATETIME] = dateTime
        params[PRM_APP_TYPE] = "swagger" //Constants.APP_TYPE);
        //        params.put(PRM_APP_VERSION, Utilities.getAppVersion(AppController.getInstance()));
        params[PRM_APP_VERSION] = "5.5.0"
        params[PRM_OLD_APP_VERSION] =
            Utilities.getAppVersion(context)
        if (params.containsKey(PRM_CLIENT_ID)) params[PRM_TOKEN] =
            Utilities.getToken(params[PRM_CLIENT_ID])
        if (sPEChk) params[PRM_PE] = Utilities.getPE(dateTime)
        if (sPEntChk) params[PRM_PEnt] = Utilities.getPE(dateTime)
        val plainText = JSONObject(params as Map<*, *>).toString()
        val bodyParam = java.util.HashMap<String, String>()
        bodyParam[PRM_GET_BODY] = GcmCryptoHelper.encrypt(
            plainText,
            GcmCryptoHelper.hexToByte(stringValuesHelper.getHXK()),
            GcmCryptoHelper.hexToByte(stringValuesHelper.getIVK())
        ).replace("[\\n\\t ]".toRegex(), "")
        return bodyParam
    }


}