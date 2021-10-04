package com.ivacy.core.helper

object ApiUrls {

    const val BASE_URL: String = "https://apps-ivacy.s3.amazonaws.com/android/premium/products/product-plans.json/"
    const val allProducts = "https://apps-ivacy.s3.amazonaws.com/android/premium/products/product-plans.json"

    var base_url = "https://api.iwaysee.com/"
    var secondary_base_url = "https://gateway.ivacy.com/"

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

    var   //User Agent
            ivacy_useragent = "ivacy-user-agent-android-5.12.0"
    var home_getMixpanelEvents = "mixpanel/events"

    const val ID = "{id}"
    const val GUID = "{guid}"

}