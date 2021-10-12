package com.ivacy.uiTV.authentication

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.zxing.WriterException
import com.ivacy.common.Version
import com.ivacy.common.mixpanel.MixPanelHelper
import com.ivacy.core.IService.IAuthenticationService
import com.ivacy.core.helper.Constants.mustBePremiumMessage
import com.ivacy.core.helper.StringValuesHelper
import com.ivacy.core.helper.Utilities
import com.ivacy.core.model.Header
import com.ivacy.core.model.Resource
import com.ivacy.core.model.UserModel
import com.ivacy.ui.ConnectionProfile
import com.ivacy.ui.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AuthenticationViewModel : ViewModel(), KoinComponent {

    private val authenticationService: IAuthenticationService by inject()
    private val context: Context by inject()


    //    val qrCodeToServerResponse: MutableLiveData<Resource<UserModel>> = MutableLiveData()
    val loginSignUpResponse: MutableLiveData<Resource<UserModel>> = MutableLiveData()
    val resetPasswordResponse: MutableLiveData<Resource<Header>> = MutableLiveData()
    val captureQrCodeResponse: MutableLiveData<Resource<Header>> = MutableLiveData()

    //    private var qrCodeVerificationCount = 0
//    private var successfulLogin = false
    private val prefix = "IVACYAPP_"
    var version: Version? = null


    companion object {
        var qrCode = ""
        val qrCodeToServerResponse: MutableLiveData<Resource<UserModel>> = MutableLiveData()
        var qrCodeVerificationCount = 0
        var successfulLogin = false


        fun setConnectionProfile(
            userModel: UserModel
        ) {

            ConnectionProfile.getConnectingProfile().email = userModel.email
            ConnectionProfile.getConnectingProfile().clientId = userModel.clientId
            ConnectionProfile.getConnectingProfile().uuid = userModel.uuid
            ConnectionProfile.getConnectingProfile().username = userModel.username
            ConnectionProfile.getConnectingProfile().firstname = userModel.sFirstName
            ConnectionProfile.getConnectingProfile().lastname = userModel.sLastName
            ConnectionProfile.getConnectingProfile().plan = userModel.plan
            ConnectionProfile.getConnectingProfile().expiry = userModel.expiry
            ConnectionProfile.getConnectingProfile().setiIsPremium(userModel.iIsPremium)
            ConnectionProfile.getConnectingProfile().setsVPNUserName(userModel.sVPNUserName)
            ConnectionProfile.getConnectingProfile().setsVPNPassword(userModel.sVPNPassword)
            ConnectionProfile.getConnectingProfile().setsSKU(userModel.sSKU)
            ConnectionProfile.getConnectingProfile().setsGUID(userModel.sGUID)
            ConnectionProfile.getConnectingProfile().subscriptionId = userModel.iSubscriberId

            MixPanelHelper.identify(ConnectionProfile.getConnectingProfile())

        }
    }


    fun login(
        username: String,
        password: String
    ) = viewModelScope.launch {
        when (val response = authenticationService.login(username, password)) {
            is Resource.Success -> {
                if (response.data.iIsPremium == 1) {
                    loginSignUpResponse.postValue(response)
                    setConnectionProfile(response.data)
                    //tracking the mix panel event.
                    delay(1000)
                    MixPanelHelper.trackLoginEvent(qrCode, false)
                } else {
                    loginSignUpResponse.postValue(Resource.Error(Exception(mustBePremiumMessage)))
                }
            }
            is Resource.Error -> loginSignUpResponse.postValue(Resource.Error(response.exception))
        }
    }

    fun signUp(
        username: String,
        password: String,
    ) = viewModelScope.launch {
        when (val response = authenticationService.signUp(username, password)) {
            is Resource.Success -> {
                if (response.data.iIsPremium == 1) {
                    loginSignUpResponse.postValue(response)
                    setConnectionProfile(response.data)
                } else {
                    loginSignUpResponse.postValue(Resource.Error(Exception(mustBePremiumMessage)))
                }
            }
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

    private fun sendQrCodeToServer() {

        val currentVersion = version?.get() ?: "5.5.0"

        viewModelScope.launch(Dispatchers.IO) {
            if (version?.get() != null) {
                val response = authenticationService.captureQRCode(
                    qrCode,
                    currentVersion,
                    Utilities.getSaveData(context, Constants.DEVICE_TOKEN)
                )
                when (response) {
                    is Resource.Success -> {
                        captureQrCodeResponse.postValue(response)
                        MixPanelHelper.trackQRCodeGeneratedEvent(qrCode)
                        delay(100000)
                        qrVerificationStatus()
                    }
                    is Resource.Error -> {
                        captureQrCodeResponse.postValue(Resource.Error(response.exception))
                    }
                }
            }
        }
    }

    private fun qrVerificationStatus() {

        if (qrCodeVerificationCount < 6 && !successfulLogin) {
            qrCodeVerificationCount++

            viewModelScope.launch(Dispatchers.IO) {
                when (val response = authenticationService.qrCodeVerificationStatus(qrCode)) {
                    is Resource.Success -> {
                        if (response.data.iVerificationStatus == 1) {
                            if (response.data.iIsPremium == 1) {
                                successfulLogin = true
                                setConnectionProfile(response.data)
                                qrCodeToServerResponse.postValue(response)
                            } else {
                                delay(5000)
                                qrCodeToServerResponse
                                    .postValue(Resource.Error(Exception(mustBePremiumMessage)))
                            }
                        } else {
                            delay(10000)
                            qrVerificationStatus()
                        }
                    }
                    is Resource.Error -> {
                        delay(10000)
                        qrVerificationStatus()
                    }
                }
            }
        } else {
            qrCodeToServerResponse
                .postValue(Resource.Error(Exception("QR code expired, retry to generate again")))
        }
    }

//    fun setConnectionProfile(
//        userModel: UserModel
//    ) {
//
//        ConnectionProfile.getConnectingProfile().email = userModel.email
//        ConnectionProfile.getConnectingProfile().clientId = userModel.clientId
//        ConnectionProfile.getConnectingProfile().uuid = userModel.uuid
//        ConnectionProfile.getConnectingProfile().username = userModel.username
//        ConnectionProfile.getConnectingProfile().firstname = userModel.sFirstName
//        ConnectionProfile.getConnectingProfile().lastname = userModel.sLastName
//        ConnectionProfile.getConnectingProfile().plan = userModel.plan
//        ConnectionProfile.getConnectingProfile().expiry = userModel.expiry
//        ConnectionProfile.getConnectingProfile().setiIsPremium(userModel.iIsPremium)
//        ConnectionProfile.getConnectingProfile().setsVPNUserName(userModel.sVPNUserName)
//        ConnectionProfile.getConnectingProfile().setsVPNPassword(userModel.sVPNPassword)
//        ConnectionProfile.getConnectingProfile().setsSKU(userModel.sSKU)
//        ConnectionProfile.getConnectingProfile().setsGUID(userModel.sGUID)
//        ConnectionProfile.getConnectingProfile().subscriptionId = userModel.iSubscriberId
//
//        MixPanelHelper.identify(ConnectionProfile.getConnectingProfile())
//
//    }

//    fun registerUserDevice(clientId: String?) {
//
//        viewModelScope.launch(Dispatchers.IO) {
//            clientId?.let {
//                when (val response = authenticationService.registerUserDevice(it)) {
//                    is Resource.Error -> registerUserDevice(clientId)
//                    is Resource.Success -> registerUserDeviceResponse.postValue(response)
//                }
//            }
//        }
//    }

    fun generateQRCode(): String {
        val dateTime = Utilities.getDateTime()
        val randSeed = Math.random() * 1000
        return try {
            qrCode = prefix + getQrCode(dateTime, randSeed.toString())
            version = Version(Utilities.getAppVersion(context))
            qrCodeVerificationCount = 0
            successfulLogin = false
            sendQrCodeToServer()
            qrCode
        } catch (e: WriterException) {
            e.printStackTrace()
            ""
        }
    }

    fun getQrCode(dateTime: String, code: String): String {
        return Utilities.md5(dateTime + code + StringValuesHelper().getSignatureSalt())
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.coroutineContext
    }
}