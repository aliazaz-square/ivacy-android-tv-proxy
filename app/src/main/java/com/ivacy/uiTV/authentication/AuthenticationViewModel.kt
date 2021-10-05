package com.ivacy.uiTV.authentication

import android.content.Context
import android.os.Handler
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.zxing.WriterException
import com.ivacy.common.Version
import com.ivacy.common.mixpanel.MixPanelHelper
import com.ivacy.core.IService.IAuthenticationService
import com.ivacy.core.helper.StringValuesHelper
import com.ivacy.core.helper.Utilities
import com.ivacy.core.model.Header
import com.ivacy.core.model.QRCodeVerificationStatusModel
import com.ivacy.core.model.Resource
import com.ivacy.core.model.UserModel
import com.ivacy.data.source.IvacyRepository
import com.ivacy.ui.ConnectionProfile
import com.ivacy.ui.Constants
import com.ivacy.ui.authentication.login.LoginPresenter
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AuthenticationViewModel : ViewModel(), KoinComponent {

    private val authenticationService: IAuthenticationService by inject()
    private val context: Context by inject()

    val loginSignUpResponse: MutableLiveData<Resource<UserModel>> = MutableLiveData()
    val resetPasswordResponse: MutableLiveData<Resource<Header>> = MutableLiveData()
    val captureQrCodeResponse: MutableLiveData<Resource<Header>> = MutableLiveData()
    val qrCodeToServerResponse: MutableLiveData<Resource<QRCodeVerificationStatusModel>> =
        MutableLiveData()

    var qrCode = ""
    private var qrCodeVerificationCount = 0
    private val prefix = "IVACYAPP_"
    private var successfulLogin = false
    var version: Version? = null

    fun login(
        username: String,
        password: String
    ) = viewModelScope.launch {
        when (val response = authenticationService.login(username, password)) {
            is Resource.Success -> {
                loginSignUpResponse.postValue(response)
                saveDataToPrefs(response.data, username, password)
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
                loginSignUpResponse.postValue(response)
                saveDataToPrefs(response.data, username, password)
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

    fun sendQrCodeToServer() {

        val currentVersion = version?.get() ?: "5.5.0"

        viewModelScope.launch {
            if (version?.get() != null)
            val response = authenticationService.captureQRCode(
                qrCode,
                currentVersion,
                Utilities.getSaveData(context, Constants.DEVICE_TOKEN)
            )
            when (response) {
                is Resource.Success -> {
                    Handler().postDelayed({ qrVerificationStatus() }, 10000)
                    captureQrCodeResponse.postValue(response)
                }
                is Resource.Error -> {
                    captureQrCodeResponse.postValue(Resource.Error(response.exception))
                }
            }
        }
    }

    private fun qrVerificationStatus() {
        if (qrCodeVerificationCount < 6 && !successfulLogin) {
            qrCodeVerificationCount++

            viewModelScope.launch {
                when (val response = authenticationService.qrCodeVerificationStatus(qrCode)) {
                    is Resource.Success -> {
                        if (response.data.iVerificationStatus == 1) {
                            if (response.data.iIsPremium == 1) {
                                successfulLogin = true
                                val userModel = UserModel()

                                userModel.email = response.data.sEmail
                                userModel.clientId = response.data.iClientId.toString()
                                userModel.uuid = response.data.sUuid
                                userModel.sFirstName = response.data.sFirstName
                                userModel.sLastName = response.data.sLastName
                                userModel.username = response.data.sUserName
                                userModel.plan = response.data.sPlan
                                userModel.expiry = response.data.sExpiry
                                userModel.iIsPremium = response.data.iIsPremium ?: 0
                                userModel.sVPNUserName = response.data.sVPNUserName
                                userModel.sVPNUserName = response.data.sVPNUserName
                                userModel.sVPNPassword = response.data.sVPNPassword
                                userModel.sGUID = response.data.sGUID
                                userModel.sSKU = response.data.sSKU

                                saveDataToPrefs(userModel)
                            }
                        }
                    }
                    is Resource.Error -> TODO()
                }

            }
        }
    }

    private fun saveDataToPrefs(userModel: UserModel, email: String? = null, password: String? = null) {

        if (userModel.iIsPremium == 1) {

            Utilities.saveData(context, Constants.EMAIL_ID,email ?: userModel.email)
            Utilities.saveData(context, Constants.PASSWORD, password ?: "")
            Utilities.saveData(context, Constants.CLIENT_ID, userModel.clientId)
            Utilities.saveData(context, Constants.LOGIN_RESPONSE, Utilities.getJSON(userModel))
            Utilities.saveData(context, Constants.PROFILE_RESPONSE, Utilities.getJSON(userModel))
            Utilities.saveBoolean(context, Constants.LOGIN_CHK, true)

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

            val timeStamp = Utilities.getSaveData(context, IvacyRepository.PRM_TIME_STAMP)
//            registerUserDevice(userModel.clientId, context)


        }
    }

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


}