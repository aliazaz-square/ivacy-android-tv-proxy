package com.ivacy.core.INetwork

import com.ivacy.core.model.Header
import com.ivacy.core.model.Resource
import com.ivacy.core.model.UserModel

interface IAuthenticationNetwork : IBaseNetwork {

    suspend fun login(username: String, password: String): Resource<UserModel>
    suspend fun signUp(username: String, password: String): Resource<UserModel>
    suspend fun resetPassword(email: String): Resource<Header>
    suspend fun qrCodeVerificationStatus(qrCode:String) : Resource<UserModel>
    suspend fun captureQRCode(qrCode:String,appVersion:String,deviceToken:String?) : Resource<Header>
    suspend fun registerUserDevice(deviceToken:String?,clientId:String) : Resource<Header>

}