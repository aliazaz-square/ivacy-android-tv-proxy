package com.ivacy.data.models.daynamicUrls;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.ivacy.common.Utilities;
import com.ivacy.ui.Constants;


public class ApiUrls {

    String base_url = "https://apiv3.ivacy.com/",
            base_url_old ="https://apiv2.ivacy.com/",
            user_registerDevice = "registerDevice",
            user_login = "login",
            user_signup = "signUp",
            user_getProfile = "getProfile",
            user_verifyGUID = "verifyGUID",
            product_getProductPlans = "getProductPlans",
            payment_addPayment = "addPayment",
            password_forgotPassword = "forgotPassword",
            notification_getJson = "sendPushNotification",
            notification_checkForUpdate = "checkForUpdate",
            home_getAllData =  "getAllData",
            home_createTicketInZendesk = "createTicketInZendesk",
            home_generatePsk = "generatePsk",
            home_getHelpContent = "getHelpContentForApp",
            feedback_requestChannel = "requestChannel",
            feedback_appFeedback = "captureSurvey",
            home_smartConnect = "smartConnect",
            get_failover = "getFailovers",
            capture_qrcode = "captureQRCode",
            verify_qrcode =  "verifyQRCode",
            insertEmailForVerification =   "insertEmailForVerification",
            getVerificationStatus =   "getVerificationStatus",
            verify_email =   "verifyEmail",
            getQRCodeVerificationStatus =   "getQRCodeVerificationStatus";

    private static ApiUrls instance;

    public ApiUrls(ApiUrls apiUrls) {
    }

    public ApiUrls() {
    }

    public static ApiUrls getInstance(Context context) {
        if (instance == null) {
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
            instance = Utilities.getObjectFromGSON(preferences.getString(Constants.API_URLS, null), ApiUrls.class);
        }
        if (instance == null)
            instance = new ApiUrls();
        return instance;
    }

    public static void setInstance(Context context, ApiUrls instance) {
        ApiUrls.instance = instance;
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(Constants.API_URLS, Utilities.getJSON(instance));
        editor.apply();
    }

    public String getBase_url() {
        return base_url;
    }

    public void setBase_url(String base_url) {
        this.base_url = base_url;
    }

    public String getUser_registerDevice() {
        return user_registerDevice;
    }

    public void setUser_registerDevice(String user_registerDevice) {
        this.user_registerDevice = user_registerDevice;
    }

    public String getUser_login() {
        return user_login;
    }

    public void setUser_login(String user_login) {
        this.user_login = user_login;
    }

    public String getUser_signup() {
        return user_signup;
    }

    public void setUser_signup(String user_signup) {
        this.user_signup = user_signup;
    }

    public String getUser_getProfile() {
        return user_getProfile;
    }

    public void setUser_getProfile(String user_getProfile) {
        this.user_getProfile = user_getProfile;
    }

    public String getUser_verifyGUID() {
        return user_verifyGUID;
    }

    public void setUser_verifyGUID(String user_verifyGUID) {
        this.user_verifyGUID = user_verifyGUID;
    }

    public String getProduct_getProductPlans() {
        return product_getProductPlans;
    }

    public void setProduct_getProductPlans(String product_getProductPlans) {
        this.product_getProductPlans = product_getProductPlans;
    }

    public String getPayment_addPayment() {
        return payment_addPayment;
    }

    public void setPayment_addPayment(String payment_addPayment) {
        this.payment_addPayment = payment_addPayment;
    }

    public String getPassword_forgotPassword() {
        return password_forgotPassword;
    }

    public void setPassword_forgotPassword(String password_forgotPassword) {
        this.password_forgotPassword = password_forgotPassword;
    }

    public String getNotification_getJson() {
        return notification_getJson;
    }

    public void setNotification_getJson(String notification_getJson) {
        this.notification_getJson = notification_getJson;
    }

    public String getNotification_checkForUpdate() {
        return notification_checkForUpdate;
    }

    public void setNotification_checkForUpdate(String notification_checkForUpdate) {
        this.notification_checkForUpdate = notification_checkForUpdate;
    }

    public String getHome_getAllData() {
        return home_getAllData;
    }

    public void setHome_getAllData(String home_getAllData) {
        this.home_getAllData = home_getAllData;
    }

    public String getHome_createTicketInZendesk() {
        return home_createTicketInZendesk;
    }

    public void setHome_createTicketInZendesk(String home_createTicketInZendesk) {
        this.home_createTicketInZendesk = home_createTicketInZendesk;
    }

    public String getHome_generatePsk() {
        return home_generatePsk;
    }

    public void setHome_generatePsk(String home_generatePsk) {
        this.home_generatePsk = home_generatePsk;
    }

    public String getHome_getHelpContent() {
        return home_getHelpContent;
    }

    public void setHome_getHelpContent(String home_getHelpContent) {
        this.home_getHelpContent = home_getHelpContent;
    }

    public String getFeedback_requestChannel() {
        return feedback_requestChannel;
    }

    public void setFeedback_requestChannel(String feedback_requestChannel) {
        this.feedback_requestChannel = feedback_requestChannel;
    }

    public String getFeedback_appFeedback() {
        return feedback_appFeedback;
    }

    public void setFeedback_appFeedback(String feedback_appFeedback) {
        this.feedback_appFeedback = feedback_appFeedback;
    }

    public String getHome_smartConnect() {
        return home_smartConnect;
    }

    public void setHome_smartConnect(String home_smartConnect) {
        this.home_smartConnect = home_smartConnect;
    }

    public String getGet_failover() {
        return get_failover;
    }

    public void setGet_failover(String get_failover) {
        this.get_failover = get_failover;
    }


    public String getCapture_qrcode() {
        return capture_qrcode;
    }

    public void setCapture_qrcode(String capture_qrcode) {
        this.capture_qrcode = capture_qrcode;
    }

    public String getVerify_qrcode() {
        return verify_qrcode;
    }

    public void setVerify_qrcode(String verify_qrcode) {
        this.verify_qrcode = verify_qrcode;
    }

    public String getInsertEmailForVerification() {
        return insertEmailForVerification;
    }

    public void setInsertEmailForVerification(String insertEmailForVerification) {
        this.insertEmailForVerification = insertEmailForVerification;
    }

    public String getGetVerificationStatus() {
        return getVerificationStatus;
    }

    public void setGetVerificationStatus(String getVerificationStatus) {
        this.getVerificationStatus = getVerificationStatus;
    }

    public String getVerify_email() {
        return verify_email;
    }

    public void setVerify_email(String verify_email) {
        this.verify_email = verify_email;
    }

    public String getGetQRCodeVerificationStatus() {
        return getQRCodeVerificationStatus;
    }

    public void setGetQRCodeVerificationStatus(String getQRCodeVerificationStatus) {
        this.getQRCodeVerificationStatus = getQRCodeVerificationStatus;
    }
}
