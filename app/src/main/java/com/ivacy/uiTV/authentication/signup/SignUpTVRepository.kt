package com.ivacy.uiTV.authentication.signup

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.ivacy.AppController
import com.ivacy.common.ResourceResult
import com.ivacy.data.models.UserModel
import com.ivacy.data.source.IvacyRepository
import com.ivacy.data.source.callbacks.GeneralCallback
import javax.inject.Inject

class SignUpTVRepository  {

    @Inject
    lateinit var ivacyRepository: IvacyRepository

    init {
        AppController.getInstance().component.injectSignUpTVRepository(this)
    }

    val signUpResponse: MutableLiveData<ResourceResult<UserModel>> = MutableLiveData()


    fun signUp(email: String, password: String) {

        signUpResponse.postValue(ResourceResult.Loading())

        ivacyRepository.signUp(email, password, null, object : GeneralCallback<UserModel> {
            override fun onSuccess(responseObject: UserModel?) {
                signUpResponse.postValue(ResourceResult.Success(responseObject!!))
            }

            override fun onError(message: String?) {
                signUpResponse.postValue(ResourceResult.Error(message ?: "", null))
            }

            override fun onError(code: Int, message: String?) {
                signUpResponse.postValue(ResourceResult.Error(message ?: "", null))
            }

            override fun onNetworkError(message: String?) {
                signUpResponse.postValue(ResourceResult.Error(message ?: "", null))
            }

        })

    }

}