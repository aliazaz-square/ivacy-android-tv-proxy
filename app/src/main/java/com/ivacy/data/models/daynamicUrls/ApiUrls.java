package com.ivacy.data.models.daynamicUrls;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import androidx.annotation.NonNull;

import com.ivacy.AppController;
import com.ivacy.common.CryptoHelper;
import com.ivacy.common.Utilities;
import com.ivacy.ui.Constants;

public class ApiUrls {

    String base_url = "https://apiv3.ivacy.com/",
            base_url_old ="https://apiv2.ivacy.com/",

            secondary_base_url ="https://gateway.ivacy.com/",

    //Authentication
            auth_accessToken = "token/authorize",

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
            capture_qrcode = "captureQRCode",
            verify_qrcode =  "verifyQRCode",
            insertEmailForVerification =   "insertEmailForVerification",
            getVerificationStatus =   "getVerificationStatus",
            verify_email =   "verifyEmail",
            getQRCodeVerificationStatus =   "getQRCodeVerificationStatus",
            home_getAllChannels =  "proxy/v1/channels",
            home_getAllCountries =  "proxy/v1/countries",
            home_getServer =  "proxy/v1/server",
            home_getChannelServer =  "proxy/v1/netflix",

    //User Agent
            ivacy_useragent ="ivacy-user-agent-android-5.12.0",
            home_getMixpanelEvents =  "mixpanel/events";


    private static ApiUrls instance;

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

    public String getBaseUrl() {
        return base_url;
    }

    public String getUserRegisterDevice() {
        return user_registerDevice;
    }

    public String getUserLogin() {
        return user_login;
    }

    public String getUserSignup() {
        return user_signup;
    }

    public String getUserProfile() {
        return user_getProfile;
    }

    public String getVerifyGUID() {
        return user_verifyGUID;
    }

    public String getProductPlans() {
        return product_getProductPlans;
    }

    public String getAddPayment() {
        return payment_addPayment;
    }

    public String getForgotPassword() {
        return password_forgotPassword;
    }

    public String getNotificationCheckForUpdate() {
        return notification_checkForUpdate;
    }

    public String getAllData() {
        return home_getAllData;
    }

    public String getCreateTicketInZendesk() {
        return home_createTicketInZendesk;
    }

    public String getGeneratePsk() {
        return home_generatePsk;
    }

    public String getHelpContent() {
        return home_getHelpContent;
    }

    public String getAppFeedback() {
        return feedback_appFeedback;
    }

    public String getCaptureQrCode() {
        return capture_qrcode;
    }

    public String getGetQRCodeVerificationStatus() {
        return getQRCodeVerificationStatus;
    }

    public String getAllChannels() {
        return home_getAllChannels;
    }

    public String getAllCountries() {
        return home_getAllCountries;
    }

    public String getServer() {
        return home_getServer;
    }

    public String getChannelServer() {
        return home_getChannelServer;
    }

    public String getHome_getMixpanelEvents() {
        return home_getMixpanelEvents;
    }

    public String getAuth_accessToken() {
        return auth_accessToken;
    }

    public void setAuth_accessToken(String auth_accessToken) {
        this.auth_accessToken = auth_accessToken;
    }

    @NonNull
    public String getSecondary_base_url() {
        return secondary_base_url;
    }

    public void setSecondary_base_url(String secondary_base_url) {
        this.secondary_base_url = secondary_base_url;
    }

    public String getIvacy_useragent() {
        return ivacy_useragent;
    }

    public void setIvacy_useragent(String _ivacy_useragent) {
        try {
            Utilities.saveData(AppController.getInstance(), Constants.IVCUA, CryptoHelper.encrypt(_ivacy_useragent));
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.ivacy_useragent = _ivacy_useragent;
    }
}
