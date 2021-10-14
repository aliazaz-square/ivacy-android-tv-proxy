package com.ivacy.core.helper

import com.ivacy.core.model.ApiUrlsModel

object ApiUrls {


    const val BASE_URL: String =
        "https://apps-ivacy.s3.amazonaws.com/android/premium/products/product-plans.json/"
    const val allProducts =
        "https://apps-ivacy.s3.amazonaws.com/android/premium/products/product-plans.json"
    const val ID = "{id}"
    const val GUID = "{guid}"


    var base_url = "https://api.iwaysee.com/asdsad/"
    var secondary_base_url = "https://gateway.ivacy.com/124"
    var auth_accessToken = "token/authorize"
    var user_registerDevice = "devices/register"
    var user_login = "users/login"
    var user_signup = "users/register"
    var user_getProfile = "users/{id}/profile"
    var user_verifyGUID = "users/{id}/verify-guid/{guid}"
    var product_getProductPlans = "products/list"
    var payment_addPayment = "addPayment"
    var password_forgotPassword = "forgotPassword"
    var notification_checkForUpdate = "applications/updates"
    var home_getAllData = "getAllData"
    var home_createTicketInZendesk = "createTicketInZendesk"
    var home_generatePsk = "generatePsk"
    var home_getHelpContent = "applications/help-content/list"
    var feedback_appFeedback = "applications/feedback"
    var capture_qrcode = "applications/captureQRCode"
    var getQRCodeVerificationStatus = "getQRCodeVerificationStatus"
    var home_getAllChannels = "proxy/v1/channels"
    var home_getAllCountries = "proxy/v1/countries"
    var home_getServer = "proxy/v1/server"
    var home_getChannelServer = "proxy/v1/netflix"
    var ivacy_useragent = "ivacy-user-agent-android-5.12.0"
    var home_getMixpanelEvents = "mixpanel/events"

    var mixpanel_event: List<String> = arrayListOf(
//        "VPNApp_VPNUnableToConnect",
//        "VPNApp_VPNConnect",
//        "VPNApp_VPNDisconnected",
//        "VPNApp_VPNConnectionCancelled",
//        "VPNApp_VPNConnected",
//        "VPNApp_Login",
//        "VPNApp_LoginFailed",
//        "VPNApp_UpdateNow",
//        "VPNApp_TicketSubmit",
//        "VPNApp_Feedback",
//        "VPNApp_IvacyHelp",
//        "VPNApp_AppLaunch",
//        "VPNApp_AppExit",
//        "VPNApp_QRCodeGenerated"
    )

    fun setDynamicUrls(data: ApiUrlsModel) {
        base_url = data.base_url
        secondary_base_url = data.secondary_base_url
        auth_accessToken = data.auth_accessToken
        user_registerDevice = data.user_registerDevice
        user_login = data.user_login
        user_signup = data.user_signup
        user_getProfile = data.user_getProfile
        user_verifyGUID = data.user_verifyGUID
        product_getProductPlans = data.product_getProductPlans
        payment_addPayment = data.payment_addPayment
        password_forgotPassword = data.password_forgotPassword
        notification_checkForUpdate = data.notification_checkForUpdate
        home_getAllData = data.home_getAllData
        home_createTicketInZendesk = data.home_createTicketInZendesk
        home_generatePsk = data.home_generatePsk
        home_getHelpContent = data.home_getHelpContent
        feedback_appFeedback = data.feedback_appFeedback
        capture_qrcode = data.capture_qrcode
        getQRCodeVerificationStatus = data.getQRCodeVerificationStatus
        home_getAllChannels = data.home_getAllChannels
        home_getAllCountries = data.home_getAllCountries
        home_getServer = data.home_getServer
        home_getChannelServer = data.home_getChannelServer
        ivacy_useragent = data.ivacy_useragent
        home_getMixpanelEvents = data.home_getMixpanelEvents
        mixpanel_event = data.mixpanel_event
    }

}