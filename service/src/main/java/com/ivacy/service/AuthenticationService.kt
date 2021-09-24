package com.ivacy.service

import com.ivacy.core.INetwork.IAuthenticationNetwork
import com.ivacy.core.IService.IAuthenticationService
import com.ivacy.core.model.Resource
import org.koin.standalone.KoinComponent
import org.koin.standalone.inject

class AuthenticationService : BaseService(), IAuthenticationService, KoinComponent {

    private val authenticationNetwork: IAuthenticationNetwork by inject()

    override suspend fun login(useranme: String, password: String): Resource<String> {

        return when (val response = authenticationNetwork.login(useranme, password)) {
            is Resource.Success -> {
                Resource.Success(response.data)
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
            is Resource.Loading -> Resource.Loading
        }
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