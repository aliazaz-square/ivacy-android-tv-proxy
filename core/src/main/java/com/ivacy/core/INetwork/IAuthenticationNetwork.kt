package com.ivacy.core.INetwork

import com.ivacy.core.model.Header
import com.ivacy.core.model.Resource
import com.ivacy.core.model.UserModel

interface IAuthenticationNetwork : IBaseNetwork {

    suspend fun login(username: String, password: String): Resource<UserModel>
    suspend fun signUp(username: String, password: String): Resource<UserModel>
    suspend fun resetPassword(email: String): Resource<Header>
}