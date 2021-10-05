package com.ivacy.service

import com.ivacy.core.INetwork.IAuthenticationNetwork
import com.ivacy.core.IService.IAuthenticationService
import com.ivacy.core.model.Header
import com.ivacy.core.model.QRCodeVerificationStatusModel
import com.ivacy.core.model.Resource
import com.ivacy.core.model.UserModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AuthenticationService : BaseService(), IAuthenticationService, KoinComponent {

    private val authenticationNetwork: IAuthenticationNetwork by inject()

    override suspend fun login(username: String, password: String): Resource<UserModel> {

        return when (val response = authenticationNetwork.login(username, password)) {
            is Resource.Success -> {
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

    override suspend fun qrCodeVerificationStatus(qrCode: String): Resource<QRCodeVerificationStatusModel> {
        return when (val response = authenticationNetwork.qrCodeVerificationStatus(qrCode)) {
            is Resource.Success -> {
                Resource.Success(response.data)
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


}