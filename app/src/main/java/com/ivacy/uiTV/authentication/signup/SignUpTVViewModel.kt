package com.ivacy.uiTV.authentication.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.ivacy.common.ResourceResult
import com.ivacy.data.models.UserModel
import com.ivacy.data.source.IvacyRepository
import javax.inject.Inject

class SignUpTVViewModel : ViewModel() {


    private val signUpTVRepository = SignUpTVRepository()
    val signupResponse: LiveData<ResourceResult<UserModel>> = signUpTVRepository.signUpResponse


    fun initSignUpProcess(email: String, password: String) {
        signUpTVRepository.signUp(email, password)
    }

}