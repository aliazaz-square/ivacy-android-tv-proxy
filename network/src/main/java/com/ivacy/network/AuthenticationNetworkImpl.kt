package com.ivacy.network

import com.ivacy.core.INetwork.IAuthenticationNetwork
import com.ivacy.core.model.Resource

class AuthenticationNetworkImpl : BaseNetworkImpl(), IAuthenticationNetwork {

    override suspend fun login(useranme: String, password: String): Resource<String> {
      return Resource.Success("Success")
    }

    override suspend fun signUp(
        useranme: String,
        password: String,
        confirmPassword: String
    ): Resource<String> {
        TODO("Not yet implemented")
    }

    override suspend fun resetPassword(email: String): Resource<String> {
        TODO("Not yet implemented")
    }


}