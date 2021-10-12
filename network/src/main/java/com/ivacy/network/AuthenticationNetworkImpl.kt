package com.ivacy.network

import com.ivacy.core.INetwork.IAuthenticationNetwork
import com.ivacy.core.helper.ApiUrls
import com.ivacy.core.helper.Constants.DEVICE_TOKEN
import com.ivacy.core.helper.Constants.PRM_APP_VERSION
import com.ivacy.core.helper.Constants.PRM_CLIENT_ID
import com.ivacy.core.helper.Constants.PRM_DEVICE_TOKEN
import com.ivacy.core.helper.Constants.PRM_EMAIL
import com.ivacy.core.helper.Constants.PRM_EXTRA_DATA
import com.ivacy.core.helper.Constants.PRM_FTTP_UUID
import com.ivacy.core.helper.Constants.PRM_GDPR_STATUS
import com.ivacy.core.helper.Constants.PRM_OLD_APP_VERSION
import com.ivacy.core.helper.Constants.PRM_PASSWORD
import com.ivacy.core.helper.Constants.PRM_QRCODE
import com.ivacy.core.helper.Constants.PRM_REGEX_VERSION
import com.ivacy.core.helper.Constants.apiDataErrorMessage
import com.ivacy.core.helper.Utilities
import com.ivacy.core.model.*
import com.squareup.moshi.Types

class AuthenticationNetworkImpl : BaseNetworkImpl(), IAuthenticationNetwork {

    override suspend fun login(username: String, password: String): Resource<UserModel> {

        val params = HashMap<String, String>()
        params[PRM_EMAIL] = username
        params[PRM_PASSWORD] = password
        params[PRM_DEVICE_TOKEN] = Utilities.getSaveData(context, DEVICE_TOKEN) ?: ""

        val domainUrl = Utilities.getDomainUrl(context)

        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, UserModel::class.java)
        val response = postWithAuth(
            baseUrl = domainUrl,
            endPoint = ApiUrls.user_login,
            headers = HashMap(),
            body = getGeneralParamsString(
                params = params,
                sPEChk = true,
                sPEntChk = false
            ),
            type = ApiEnvelope<UserModel>(),
            parameterizedType = parameterizedType,
            retry = true
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.body ?: error(apiDataErrorMessage))
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }
    }

    override suspend fun signUp(
        username: String,
        password: String
    ): Resource<UserModel> {

        val params = HashMap<String, String>()

        params[PRM_EMAIL] = username
        params[PRM_PASSWORD] = password
        params[PRM_GDPR_STATUS] = "1"
        params[PRM_REGEX_VERSION] = "1"
        params[PRM_FTTP_UUID] = Utilities.md5(Utilities.getDeviceId(context))

        params[PRM_EXTRA_DATA] = Utilities.getAppsFlyerExtras(context)

        params[PRM_DEVICE_TOKEN] = Utilities.getSaveData(context, DEVICE_TOKEN) ?: ""

        val domainUrl = Utilities.getDomainUrl(context)


        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, UserModel::class.java)
        val response = postWithAuth(
            baseUrl = domainUrl,
            endPoint = ApiUrls.user_signup,
            headers = HashMap(),
            body = getGeneralParamsString(
                params = params,
                sPEChk = false,
                sPEntChk = true
            ),
            type = ApiEnvelope<UserModel>(),
            parameterizedType = parameterizedType,
            retry = true
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.body ?: error(apiDataErrorMessage))
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }
    }

    override suspend fun resetPassword(email: String): Resource<Header> {
        val params = HashMap<String, String>()
        params[PRM_EMAIL] = email
        val domainUrl = Utilities.getDomainUrl(context)

        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, Header::class.java)
        val response = postWithAuth(
            baseUrl = domainUrl,
            endPoint = ApiUrls.password_forgotPassword,
            headers = HashMap(),
            body = getGeneralParamsString(
                params = params,
                sPEChk = false,
                sPEntChk = false
            ),
            type = ApiEnvelope<Header>(),
            parameterizedType = parameterizedType,
            retry = true
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.header ?: error(apiDataErrorMessage))
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }
    }

    override suspend fun qrCodeVerificationStatus(qrCode: String): Resource<UserModel> {

        val params = HashMap<String, String>()
        params[PRM_QRCODE] = qrCode
        val domainUrl = Utilities.getDomainUrl(context)

        val parameterizedType =
            Types.newParameterizedType(
                ApiEnvelope::class.java,
                UserModel::class.java
            )
        val response = postWithAuth(
            baseUrl = domainUrl,
            endPoint = ApiUrls.getQRCodeVerificationStatus,
            headers = HashMap(),
            body = getGeneralParamsString(
                params = params,
                sPEChk = true,
                sPEntChk = false
            ),
            type = ApiEnvelope<UserModel>(),
            parameterizedType = parameterizedType,
            retry = false
        )
        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.body ?: error(apiDataErrorMessage))
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }

    }

    override suspend fun captureQRCode(
        qrCode: String,
        appVersion: String,
        deviceToken: String?
    ): Resource<Header> {

        val params = HashMap<String, String>()
        params[PRM_QRCODE] = qrCode
        params[PRM_DEVICE_TOKEN] = deviceToken ?: ""
        params[PRM_APP_VERSION] = appVersion
        params[PRM_OLD_APP_VERSION] = appVersion

        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, Header::class.java)

        val domainUrl = Utilities.getDomainUrl(context)

        val response = postWithAuth(
            baseUrl = domainUrl,
            endPoint = ApiUrls.capture_qrcode,
            headers = HashMap(),
            body = getGeneralParamsString(
                params = params,
                sPEChk = true,
                sPEntChk = false
            ),
            type = ApiEnvelope<Header>(),
            parameterizedType = parameterizedType,
            retry = false
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.header ?: error(apiDataErrorMessage))
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }

    }

    override suspend fun registerUserDevice(clientId: String): Resource<Header> {
        val params = HashMap<String, String>()

        params[PRM_DEVICE_TOKEN] = Utilities.getSaveData(context, DEVICE_TOKEN) ?: ""
        params[PRM_CLIENT_ID] = clientId

        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, Header::class.java)

        val domainUrl = Utilities.getDomainUrl(context)

        val response = postWithAuth(
            baseUrl = domainUrl,
            endPoint = ApiUrls.user_registerDevice,
            headers = HashMap(),
            body = getGeneralParamsString(
                params = params,
                sPEChk = false,
                sPEntChk = false
            ),
            type = ApiEnvelope<Header>(),
            parameterizedType = parameterizedType,
            retry = false
        )

        return when (response) {
            is Resource.Success -> Resource.Success(response.data.header ?: error(apiDataErrorMessage))
            is Resource.Error -> Resource.Error(response.exception)
        }

    }


}