package com.ivacy.core.IService

import com.ivacy.core.model.Resource

interface IAuthenticationService {
    suspend fun login(useranme: String, password: String): Resource<String>
    suspend fun signUp(useranme: String, password: String, confirmPassword: String): Resource<String>
    suspend fun resetPassword(email: String): Resource<String>
}