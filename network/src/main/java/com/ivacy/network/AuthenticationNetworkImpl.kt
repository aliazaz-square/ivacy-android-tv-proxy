package com.ivacy.network

import com.ivacy.core.INetwork.IAuthenticationNetwork
import com.ivacy.core.helper.ApiUrls
import com.ivacy.core.helper.Constants.DEVICE_TOKEN
import com.ivacy.core.helper.Constants.PRM_DEVICE_TOKEN
import com.ivacy.core.helper.Constants.PRM_EMAIL
import com.ivacy.core.helper.Constants.PRM_EXTRA_DATA
import com.ivacy.core.helper.Constants.PRM_FTTP_UUID
import com.ivacy.core.helper.Constants.PRM_GDPR_STATUS
import com.ivacy.core.helper.Constants.PRM_PASSWORD
import com.ivacy.core.helper.Constants.PRM_REGEX_VERSION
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
            body = getGeneralParamsRaw(
                params = params,
                sPEChk = true,
                sPEntChk = false
            ),
            ApiEnvelope<UserModel>(),
            parameterizedType
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.body ?: error("Couldn't receive data"))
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
            body = getGeneralParamsRaw(
                params = params,
                sPEChk = false,
                sPEntChk = true
            ),
            ApiEnvelope<UserModel>(),
            parameterizedType
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.body ?: error("Couldn't receive data"))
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
            body = getGeneralParamsRaw(
                params = params,
                sPEChk = false,
                sPEntChk = false
            ),
            ApiEnvelope<Header>(),
            parameterizedType
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.header ?: error("Couldn't receive data"))
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }
    }


}