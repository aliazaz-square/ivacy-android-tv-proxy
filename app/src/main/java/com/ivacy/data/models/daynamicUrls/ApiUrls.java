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

    String base_url = "https://api.iwaysee.com/";
    String secondary_base_url = "https://gateway.ivacy.com/";

    String auth_accessToken = "token/authorize";
    String user_registerDevice = "devices/register";
    String user_login = "users/login";
    String user_signup = "users/register";
    String user_getProfile = "users/{id}/profile";
    String user_verifyGUID = "users/{id}/verify-guid/{guid}";
    String product_getProductPlans = "products/list";
    String payment_addPayment = "addPayment";
    String password_forgotPassword = "forgotPassword";
    String notification_checkForUpdate = "applications/updates";
    String home_getAllData = "getAllData";
    String home_createTicketInZendesk = "applications/createTicketInZendesk";
    String home_generatePsk = "generatePsk";
    String home_getHelpContent = "applications/help-content/list";
    String feedback_appFeedback = "applications/feedback";
    String capture_qrcode = "applications/captureQRCode";
    String getQRCodeVerificationStatus = "applications/getQRCodeVerificationStatus";
    String home_getAllChannels = "applications/proxy-channels";
    String home_getAllCountries = "applications/proxy-countries";
    String home_getServer = "applications/proxy-server";
    String home_getChannelServer = "proxy/v1/netflix";

    String//User Agent
            ivacy_useragent = "ivacy-user-agent-android-5.12.0";
    String home_getMixpanelEvents = "mixpanel/events";

    public final static class UrlTokens {
        public final static String ID = "{id}";
        public final static String GUID = "{guid}";
    }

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
