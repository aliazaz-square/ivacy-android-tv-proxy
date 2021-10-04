package com.ivacy.uiTV.authentication

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivacy.core.IService.IAuthenticationService
import com.ivacy.core.model.Header
import com.ivacy.core.model.Resource
import com.ivacy.core.model.UserModel
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AuthenticationViewModel : ViewModel(), KoinComponent {

    private val authenticationService: IAuthenticationService by inject()

    val loginSignUpResponse: MutableLiveData<Resource<UserModel>> = MutableLiveData()
    val resetPasswordResponse: MutableLiveData<Resource<Header>> = MutableLiveData()

    fun login(
        username: String,
        password: String
    ) = viewModelScope.launch {
        when (val response = authenticationService.login(username, password)) {
            is Resource.Success -> loginSignUpResponse.postValue(response)
            is Resource.Error -> loginSignUpResponse.postValue(Resource.Error(response.exception))
        }
    }

    fun signUp(
        username: String,
        password: String,
    ) = viewModelScope.launch {
        when (val response = authenticationService.signUp(username, password)) {
            is Resource.Success -> loginSignUpResponse.postValue(response)
            is Resource.Error -> loginSignUpResponse.postValue(Resource.Error(response.exception))
        }
    }

    fun resetPassword(
        email: String
    ) = viewModelScope.launch {
        when (val response = authenticationService.resetPassword(email)) {
            is Resource.Success -> resetPasswordResponse.postValue(response)
            is Resource.Error -> resetPasswordResponse.postValue(Resource.Error(response.exception))
        }
    }

}