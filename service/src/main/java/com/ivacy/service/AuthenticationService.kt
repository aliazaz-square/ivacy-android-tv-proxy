package com.ivacy.service

import com.ivacy.core.INetwork.IAuthenticationNetwork
import com.ivacy.core.IService.IAuthenticationService
import com.ivacy.core.helper.Constants
import com.ivacy.core.helper.Constants.EMAIL_ID
import com.ivacy.core.helper.Utilities
import com.ivacy.core.model.Header
import com.ivacy.core.model.Resource
import com.ivacy.core.model.UserModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AuthenticationService : BaseService(), IAuthenticationService, KoinComponent {

    private val authenticationNetwork: IAuthenticationNetwork by inject()

    override suspend fun login(username: String, password: String): Resource<UserModel> {

        return when (val response = authenticationNetwork.login(username, password)) {
            is Resource.Success -> {
                if (response.data.iIsPremium == 1) {
                    saveDataToPrefs(response.data)
                }
                registerUserDevice(response.data.clientId ?: "")
                Resource.Success(response.data)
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
        return when (val response = authenticationNetwork.signUp(username, password)) {
            is Resource.Success -> {
                if (response.data.iIsPremium == 1) {
                    saveDataToPrefs(response.data)
                }
                registerUserDevice(response.data.clientId ?: "")
                Resource.Success(response.data)
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }

        }
    }

    override suspend fun resetPassword(email: String): Resource<Header> {
        return when (val response = authenticationNetwork.resetPassword(email)) {
            is Resource.Success -> {
                Resource.Success(response.data)
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }
    }

    override suspend fun qrCodeVerificationStatus(qrCode: String): Resource<UserModel> {
        return when (val response = authenticationNetwork.qrCodeVerificationStatus(qrCode)) {
            is Resource.Success -> {
                if (response.data.iVerificationStatus == 1) {
                    if (response.data.iIsPremium == 1) {
                        saveDataToPrefs(response.data)
                    }
                    registerUserDevice(response.data.clientId ?: "")
                    Resource.Success(response.data)
                } else {
                    Resource.Error(Exception())
                }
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
        return when (val response =
            authenticationNetwork.captureQRCode(qrCode, appVersion, deviceToken)) {
            is Resource.Success -> {
                Resource.Success(response.data)
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }
    }

    override suspend fun registerUserDevice(
        clientId: String
    ): Resource<Header> {
        return when (val response =
            authenticationNetwork.registerUserDevice(clientId)) {
            is Resource.Success -> {
                Resource.Success(response.data)
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }
    }


    private fun saveDataToPrefs(userModel: UserModel) {
        Utilities.saveData(context, EMAIL_ID, userModel.email)
        Utilities.saveData(context, Constants.CLIENT_ID, userModel.clientId)
        Utilities.saveData(context, Constants.LOGIN_RESPONSE, Utilities.getJSON(userModel))
        Utilities.saveData(context, Constants.PROFILE_RESPONSE, Utilities.getJSON(userModel))
        Utilities.saveBoolean(context, Constants.LOGIN_CHK, true)
    }


}