package com.ivacy.uiTV.authentication.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.ivacy.common.ResourceResult
import com.ivacy.data.models.UserModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SignUpTVViewModel @Inject constructor(
        private val repository: SignUpTVRepository
) : ViewModel() {


    val signupResponse: LiveData<ResourceResult<UserModel>> = repository.signUpResponse

    fun initSignUpProcess(email: String, password: String) {
        repository.signUp(email, password)
    }

}