package com.ivacy.common.mixpanel;


import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.StringDef;

import com.atom.core.models.Protocol;
import com.atom.sdk.android.AtomManager;


import com.atom.sdk.android.ConnectionDetails;
import com.ivacy.AppController;
import com.ivacy.common.Utilities;
import com.ivacy.inappUtils.Purchase;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.mixpanel.android.mpmetrics.MixpanelAPI;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Field;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.TimeZone;


/**
 * Created by anas on 8/30/16.
 */

public class MixPanelHelper {

    private static final String TAG = "MixPanelHelper";
    private static final String NAMESPACE_PROPERTIES = "App_";
    private static final String NAMESPACE_EVENT = "VPNApp_";
    private static final String KEY_MIXPANEL_IDENTIFY = "key_mixpanel_identify";
    private static String OPERATING_SYSTEM;
    private static boolean hasDisconnectedOnce;

    private static String MODELNAME = android.os.Build.MODEL;
    private static boolean isAmazonDevice = Build.MANUFACTURER.equalsIgnoreCase("amazon");
    private static boolean ISFIRETVSTICK = MODELNAME.equalsIgnoreCase("AFTM");
    private static boolean ISSONY = MODELNAME.equalsIgnoreCase("BRAVIA*");


    static {
        Field[] fields = Build.VERSION_CODES.class.getFields();
        for (Field field : fields) {
            String fieldName = field.getName();
            int fieldValue = -1;

            try {
                fieldValue = field.getInt(new Object());
            } catch (IllegalArgumentException | IllegalAccessException | NullPointerException e) {
                e.printStackTrace();
            }

            if (fieldValue == Build.VERSION.SDK_INT) {
                OPERATING_SYSTEM = "Android " + fieldName;
            }
        }
    }

    public static void track(String eventName, JSONObject properties) throws JSONException {

        MixpanelValidator.validateAndPostEvent(eventName, properties);


    }

    public static void track(String eventName) {
        Log.e(TAG, "track: " + eventName);
        MixpanelValidator.validateAndPostEvent(eventName, getProperties(eventName));

    }

    public static void identify(ConnectionProfile connectionProfile) {
        if (connectionProfile != null) {
            if (connectionProfile.getClientId().trim().length() <= 0) {
                identify("-1");
            } else {
                identify(connectionProfile.getClientId());
            }
        } else {
            identify(connectionProfile.getClientId());
        }
//            setPeopleProfile(userModel);

    }

    private static void identify(String distinctId) {

        AppController.getInstance().getMixpanelAPI()
                .identify(distinctId);

        AppController.getInstance().getMixpanelAPI()
                .getPeople().identify(distinctId);
        // Sets up GCM registration and handling of GCM messages
        // for Google API project number '607084264279'

        MixpanelAPI.People people = AppController.getInstance().getMixpanelAPI()
                .getPeople();

        Log.e("people", people.getDistinctId());

        //Ivacy Project Id
        AppController.getInstance().getMixpanelAPI()
                .getPeople().initPushHandling("1030884229546");

        if (!TextUtils.isEmpty(Utilities.getSaveData(AppController.getInstance(), Constants.DEVICE_TOKEN))) {
            AppController.getInstance().getMixpanelAPI()
                    .getPeople().setPushRegistrationId(Utilities.getSaveData(AppController.getInstance(), Constants.DEVICE_TOKEN));
        }

        Utilities.saveBoolean(
                AppController.getInstance().getBaseContext()
                , KEY_MIXPANEL_IDENTIFY, true);

    }


    public static MixpanelAPI getInstance() {
        return AppController.getInstance().getMixpanelAPI();
    }

    public static JSONObject getProperties(String eventName) {
        Context context = AppController.getInstance().getBaseContext();
        JSONObject properties = new JSONObject();
        ConnectionProfile user = ConnectionProfile.getConnectingProfile();


        try {
            try {
                // Generic properties
                if (AppController.getInstance().getAtomManager() != null) {
                    properties.put(EventProperties.VpnStatus, AppController.getInstance().getAtomManager().getCurrentVpnStatus(context));
                } else {
                    properties.put(EventProperties.VpnStatus, AtomManager.VPNStatus.DISCONNECTED);
                }

                if (ISFIRETVSTICK || isAmazonDevice) {
                    if(ISFIRETVSTICK){
                        properties.put(EventProperties.DeviceType, Constants.DEVICE_TYPE_FIRESTICK);
                    }else{
                        properties.put(EventProperties.DeviceType, Constants.DEVICE_TYPE_FIRETV);
                    }
                } else if (ISSONY) {
                    properties.put(EventProperties.DeviceType, Constants.DEVICE_TYPE_ANDROID_TV_SONY);
                } else {
                    properties.put(EventProperties.DeviceType, Constants.DEVICE_TYPE_ANDROID_TV);
                }

                properties.put(EventProperties.VersionAndroid, Utilities.getAppVersion(context));
                properties.put(EventProperties.OperatingSystem, OPERATING_SYSTEM);
                properties.put(EventProperties.OSVersionAndroid, Build.VERSION.RELEASE);
                properties.put(EventProperties.SelectedProtocol, ConnectionProfile.getConnectingProfile().getProtocolName());
                properties.put(EventProperties.Username, ConnectionProfile.getConnectingProfile().getEmail());
                properties.put(EventProperties.SessionId, Utilities.getSaveData(context, Constants.SESSION_ID));
                properties.put(EventProperties.IsMultiPortEnabled, ConnectionProfile.getConnectingProfile().isMultiPortEnabled());
                properties.put(EventProperties.IsIksEnabled, Utilities.getSavedBoolean(context, Constants.KEY_IKS));
                properties.put(EventProperties.IsSplitTunnelingEnabled, ConnectionProfile.getConnectingProfile().isSplitTunnelingEnabled());
                properties.put(EventProperties.IsoCode, Utilities.getSaveData(context, Constants.ISO_CODE));

            } catch (JSONException e) {
                e.printStackTrace();
            }

            if (user != null) {
                try {
                    // User Properties
                    if (!TextUtils.isEmpty(user.getEmail()))
                        properties.put(EventProperties.Username, user.getEmail());

                    if (!TextUtils.isEmpty(user.getClientId()))
                        properties.put(EventProperties.UserClientId, user.getClientId());

                    if (user.getiIsPremium() == 1) {
                        properties.put(EventProperties.IsUserFree, false);
                        properties.put(EventProperties.IsUserExpired, false);

                    }

                    if (user.getiIsPremium() == 0) {
                        properties.put(EventProperties.IsUserFree, true);
                        properties.put(EventProperties.IsUserExpired, true);
                    }

                    if (user.getiIsPremium() == -1) {
                        properties.put(EventProperties.IsUserFree, false);
                        properties.put(EventProperties.IsUserExpired, true);
                    }


                    if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getSelectedServerType())) {
                        properties.put(EventProperties.SelectedServerType, ConnectionProfile.getConnectingProfile().getSelectedServerType());
                        if(ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("City")){
                            properties.put(EventProperties.SelectedCity, ConnectionProfile.getConnectingProfile().getCityName());
                            properties.put(EventProperties.SelectedCountry, ConnectionProfile.getConnectingProfile().getCountryName());
                        }

                        if(ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Purpose")){
                            properties.put(EventProperties.SelectedPurpose, ConnectionProfile.getConnectingProfile().getPurposeName());
                            properties.put(EventProperties.SelectedCountry, ConnectionProfile.getConnectingProfile().getCountryName());
                        }

                        if(ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Country")){
                            properties.put(EventProperties.SelectedCountry, ConnectionProfile.getConnectingProfile().getCountryName());
                        }


                    }

                    if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getProtocolName()))
                        properties.put(EventProperties.SelectedProtocol, ConnectionProfile.getConnectingProfile().getProtocolName());


                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

//            if (eventName != VPN_CONNECT) {
//                LastConnectionDetail mConnectionDetail = LastConnectionDetail.getInstance(context);
//                if (mConnectionDetail != null) {
//                    properties.put(SelectedCountry.getValue(), mConnectionDetail.getCountryName());
//                    properties.put(SelectedCity.getValue(), mConnectionDetail.getCityName());
//                    properties.put(SelectedPurpose.getValue(), mConnectionDetail.getPurposeName());
//                    if (MainActivity.CONNECTION_TYPE != null)
//                        properties.put(SelectedServerType.getValue(), MainActivity.CONNECTION_TYPE.getValue());
//                    properties.put(ServerAddress.getValue(), mConnectionDetail.getDns());
//                    properties.put(LastConnectionTime.getValue(), convertMilliSecToDate(mConnectionDetail.getLastConnectionTime()));
//                    if (mConnectionDetail.getTimeToConnectLastServer() > 0)
//                        properties.put(TimeTakenToConnectLastServer.getValue(), mConnectionDetail.getTimeToConnectLastServer());
//                }
//            }


        } catch (Exception e) {
            e.printStackTrace();
        }

        Utilities.printJSON(TAG + ".getProperties()", properties);
        return properties;
    }


    /**
     * Helper method to track Purpose Selected
     *
     * @throws JSONException
     */
//    public static void trackPurposeSelectedEvent(String purposeName, String protocolName) throws JSONException {
//
//        JSONObject properties = new JSONObject();
//        properties.put(EventProperties.SelectedPurpose,purposeName);
//        properties.put(EventProperties.SelectedProtocol,protocolName);
//        track(Event.PURPOSE_SELECTED, properties);
//    }


    /**
     * Helper method to track Country Selected
     *
     * @param selectedCountry  selected country name
     * @throws JSONException
     */
//    public static void trackCountrySelectedEvent(String selectedCountry) throws JSONException {
//
//        JSONObject properties = new JSONObject();
//        properties.put(EventProperties.SelectedServerType, selectedCountry);
//
//        track(Event.COUNTRY_SELECTED, properties);
//    }

    /**
     * Helper method to track Update Now event
     *
     * @param versionFrom selected version from
     * @param versionFrom selected version to
     * @throws JSONException
     */
    public static void trackUpdateNowEvent(String versionFrom, String versionTo) throws JSONException {

        JSONObject properties = new JSONObject();
        properties.put(EventProperties.VersionFrom, versionFrom);
        properties.put(EventProperties.VersionTo, versionTo);
        track(Event.UPDATE_NOW, properties);
    }

    /**
     * Helper method to track QR Code Generated event
     *
     * @param generatedQRCode generated qr code
     * @throws JSONException
     */
    public static void trackQRCodeGeneratedEvent(String generatedQRCode) throws JSONException {

        JSONObject properties = new JSONObject();
        properties.put(EventProperties.GeneratedQRCode, generatedQRCode);
        track(Event.QR_CODE_GENERATED, properties);
    }


    /**
     * Helper method to track Update Now event
     *
     * @throws JSONException
     */
    public static void trackSupportTicketEvent() throws JSONException {

        JSONObject properties = new JSONObject();
        track(Event.SUPPORT_TICKET, properties);
    }

    /**
     * Helper method to track Update Now event
     *
     * @throws JSONException
     */
    public static void trackFeedbackEvent() throws JSONException {

        JSONObject properties = new JSONObject();
        track(Event.FEEDBACK, properties);
    }


    /**
     * Helper method to track Help event
     *
     * @param helpUrl clicked help url
     * @throws JSONException
     */
    public static void trackHelpEvent(String helpUrl) throws JSONException {

        JSONObject properties = new JSONObject();
        properties.put(EventProperties.HelpURL, helpUrl);
        track(Event.IVACY_HELP, properties);
    }


    /**
     * Helper method to track VPN Connected
     *
     * @param selectedCountryName       selected Country Name VPN is connected
     * @param afterConnectionCountry    country after VPN is connected
     * @throws JSONException
     */
    public static void trackVpnConnectedEvent(String selectedCountryName, String afterConnectionCountry, long totalTimeTakenToConnect, boolean isConnectedWithFailOver, int connectionAttempts, String sourceISP, Protocol protocol, boolean isDialedWithFailOver) throws JSONException {
        /**
         * Removed VPN_CONNECTED event.
         */

        QuickConnectPresenter.isUnableToConnectCalled = false;
        JSONObject properties = new JSONObject();
        //properties.put(EventProperties.BeforeConnectionIPAddress, beforeConnectionIPAddress);
        //properties.put(EventProperties.AfterConnectionIPAddress, afterConnectionIPAddress);
        if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getAdvanceFeatureJSON())) {
            properties.put(EventProperties.IsSecureDownloadingEnabled, true);
        } else {
            properties.put(EventProperties.IsSecureDownloadingEnabled, false);
        }

        if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getSelectedServerType())) {
            if (!ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Smart Connect")) {
                properties.put(EventProperties.SelectedCountry, selectedCountryName);
            }
        }

        properties.put(EventProperties.AfterConnectionCountry, afterConnectionCountry);
        properties.put(EventProperties.TotalTimeTakenToConnect, totalTimeTakenToConnect);
        properties.put(EventProperties.VPNServerType, AppController.getInstance().getAtomManager().getLastDialedHostServerType());
        if( !TextUtils.isEmpty(AppController.getInstance().getAtomManager().getLastDialedHostMethod())) {
            properties.put(EventProperties.VPNSpeedTestMethod, AppController.getInstance().getAtomManager().getLastDialedHostMethod());
        }else{

            if(ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Smart Connect")) {
                properties.put(EventProperties.VPNSpeedTestMethod, "SC");
            }

        }
        properties.put(EventProperties.ServerAddress, AppController.getInstance().getAtomManager().getLastDialedHost());

        // New added properties
        properties.put(EventProperties.ConnectionAttempts, connectionAttempts);
        properties.put(EventProperties.IsConnectedWithFailOver, isConnectedWithFailOver);
        properties.put(EventProperties.IsDialedWithFailOver, isDialedWithFailOver);

        if(protocol!=null) {
            properties.put(EventProperties.DialedProtocol, protocol.getName());
            if (protocol.getProtocol().equalsIgnoreCase(ConnectionProfile.getConnectingProfile().getProtocolName())) {
                properties.put(EventProperties.IsDialedWithSelectedProtocol, true);
            } else {
                properties.put(EventProperties.IsDialedWithSelectedProtocol, false);
            }
        }else{
            properties.put(EventProperties.IsDialedWithSelectedProtocol, true);
            properties.put(EventProperties.DialedProtocol, "");

        }
        properties.put(EventProperties.ConnectionAttempts, connectionAttempts);
        properties.put(EventProperties.SourceISP, sourceISP);
        properties.put("time",getTime());


        track(Event.VPN_CONNECTED, properties);
    }

    /**
     * Helper method to track VPN Connect
     *
     * @param destinationCountryName
     * @throws JSONException
     */
    public static void trackVpnConnectEvent(String destinationCountryName, int connectionAttempts) throws JSONException {
        hasDisconnectedOnce = false;
        QuickConnectPresenter.isUnableToConnectCalled = false;
        JSONObject properties = new JSONObject();
        if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getSelectedServerType())) {
            if (!ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Smart Connect")) {
                properties.put(EventProperties.SelectedCountry, destinationCountryName);
            }
        }

        if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getAdvanceFeatureJSON())) {
            properties.put(EventProperties.IsSecureDownloadingEnabled, true);
        } else {
            properties.put(EventProperties.IsSecureDownloadingEnabled, false);
        }
        properties.put(EventProperties.ConnectionAttempts, connectionAttempts);
        properties.put("time",getTime());
        track(Event.VPN_CONNECT, properties);
    }

    /**
     * @param isDisconnectedManually
     * @param sessionLength
     * @throws JSONException
     */
    public static void trackVpnDisconnectedEvent(boolean isDisconnectedManually, long sessionLength) throws JSONException {
        QuickConnectPresenter.isUnableToConnectCalled = false;
        JSONObject properties = new JSONObject();
        properties.put(EventProperties.IsDisconnectedManually, isDisconnectedManually);
        properties.put(EventProperties.ConnectionSessionLength, sessionLength);
        properties.put("time",getTime());

        if (!TextUtils.isEmpty(AppController.getInstance().getAtomManager().getLastDialedHostServerType())) {
            properties.put(EventProperties.VPNServerType, AppController.getInstance().getAtomManager().getLastDialedHostServerType());
        }

        if( !TextUtils.isEmpty(AppController.getInstance().getAtomManager().getLastDialedHostMethod())) {
            properties.put(EventProperties.VPNSpeedTestMethod, AppController.getInstance().getAtomManager().getLastDialedHostMethod());
        }else{

            if(ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Smart Connect")) {
                properties.put(EventProperties.VPNSpeedTestMethod, "SC");
            }
        }

        track(Event.VPN_DISCONNECTED, properties);

    }


    /**
     * Helper method to track Login
     *
     * @throws JSONException
     */
    public static void trackLoginEvent(String generatedQRCode, boolean isLoginQrCode) throws JSONException {
        AppController.getInstance().getMixpanelAPI().identify(ConnectionProfile.getConnectingProfile().getClientId());
        JSONObject properties = new JSONObject();
        properties.put(EventProperties.IsLoginWithQRCode, isLoginQrCode);
        properties.put(EventProperties.GeneratedQRCode, generatedQRCode);
        track(Event.LOGIN, properties);
    }


    /**
     * @param reason login failed reason
     * @throws JSONException
     */
    public static void trackLoginFailedEvent(String reason, String username, String generatedQRCode, boolean isLoginQrCode) throws JSONException {
        AppController.getInstance().getMixpanelAPI().identify("-1");
        JSONObject properties = new JSONObject();
        properties.put(EventProperties.LoginErrorMessage, reason);
        properties.put(EventProperties.Username, username);
        properties.put(EventProperties.IsLoginWithQRCode, isLoginQrCode);
        properties.put(EventProperties.GeneratedQRCode, generatedQRCode);
        track(Event.LOGIN_FAILED, properties);
    }

    /**
     * Helper method to track App Launch event
     *
     * @param time app launch time
     * @throws JSONException
     */
    public static void trackAppLaunchEvent(String time) throws JSONException {

        JSONObject properties = new JSONObject();
        properties.put(EventProperties.ApplicationLaunchTime, time);
        track(Event.AppLaunch, properties);
    }


    /**
     * Helper method to track Protocol Selected
     *
     * @param protocolName
     * @throws JSONException
     */
//    public static void trackSelectedProtocol(String protocolName) throws JSONException {
//
//        JSONObject properties = new JSONObject();
//        properties.put(EventProperties.SelectedProtocol, protocolName);
//        track(Event.PROTOCOL_SELECTED, properties);
//    }



    /**
     * Helper method to track App Exit event
     *
     * @param connection bool value identifying if the connection has been made in this session.
     * @throws JSONException
     */
    public static void trackAppExitEvent(boolean connection, long sessionLength) throws JSONException {

        JSONObject properties = new JSONObject();
        properties.put(EventProperties.IsConnectionMadeInThisSession, connection);
        properties.put(EventProperties.TotalSessionLength, sessionLength);
        track(Event.AppExit, properties);
    }

    /**
     * Helper method to track VPN Connection Cancelled event
     *
     * @throws JSONException
     */
    public static void trackVPNConnectionCancelledEvent() throws JSONException {

        QuickConnectPresenter.isUnableToConnectCalled = false;
        JSONObject properties = new JSONObject();
        properties.put("time",getTime());
        track(Event.VPNConnectionCancelled, properties);
    }





//    /**
//     * @param failedPercentage
//     * @param failedServers
//     * @throws JSONException
//     */
//    public static void trackOnDemandPingEvent(String failedPercentage, String failedServers) throws JSONException {
//        JSONObject properties = new JSONObject();
//        properties.put(FailedServerPercentage.getValue(), failedPercentage);
//        properties.put(FailedServers.getValue(), failedServers);
//        track(ON_DEMAND_PING, properties);
//    }

//    /**
//     * @param languageFrom
//     * @param languageTo
//     * @throws JSONException
//     */
//    public static void trackChangeLanguageEvent(String languageFrom, String languageTo) throws JSONException {
//        JSONObject properties = new JSONObject();
//        properties.put(LanguageFrom.getValue(), languageFrom);
//        properties.put(LanguageTo.getValue(), languageTo);
//        track(CHANGES_LANGUAGE, properties);
//    }

    /**
     * @param vpnErrorCode
     * @param vpnErrorMessage
     * @param vpnNetworkException
     * @throws JSONException
     */
    public static void trackVpnErrorEvent(int vpnErrorCode, String vpnErrorMessage, String vpnNetworkException,
                                          int connectionAttempts, boolean isUTCShownToUser, String sourceISP, ConnectionDetails connectionDetails, Protocol protocol, boolean isDialedWithFailOver) throws JSONException {
        QuickConnectPresenter.isUnableToConnectCalled = true;
        JSONObject properties = new JSONObject();
        properties.put(EventProperties.VPNErrorCode, vpnErrorCode);
        properties.put(EventProperties.VPNErrorMessage, vpnErrorMessage);
        if (!TextUtils.isEmpty(vpnNetworkException)) {
            properties.put(EventProperties.VPNNetworkException, vpnErrorMessage);
        }

        if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getAdvanceFeatureJSON())) {
            properties.put(EventProperties.IsSecureDownloadingEnabled, true);
        } else {
            properties.put(EventProperties.IsSecureDownloadingEnabled, false);
        }

        if (connectionDetails != null) {
            properties.put(EventProperties.VPNServerType, connectionDetails.getServerType());
            properties.put(EventProperties.ServerAddress, connectionDetails.getServerAddress());
//            if(!TextUtils.isEmpty(connectionDetails.getSpeedTestMethod())) {
//                properties.put(EventProperties.VPNSpeedTestMethod, connectionDetails.getSpeedTestMethod());
//            }else{
//                if(ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Smart Connect")) {
//                    properties.put(EventProperties.VPNSpeedTestMethod, "SC");
//                }
//            }
        } else {
            properties.put(EventProperties.VPNServerType, "");
            properties.put(EventProperties.VPNSpeedTestMethod, "");
            properties.put(EventProperties.ServerAddress, "");

            if(ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Smart Connect")) {
                properties.put(EventProperties.VPNSpeedTestMethod, "SC");
            }
        }

        // New added properties
        properties.put(EventProperties.ConnectionAttempts, connectionAttempts);
        properties.put(EventProperties.IsDialedWithFailOver, isDialedWithFailOver);
        if(protocol!=null) {
            properties.put(EventProperties.DialedProtocol, protocol.getName());
            if (protocol.getProtocol().equalsIgnoreCase(ConnectionProfile.getConnectingProfile().getProtocolName())) {
                properties.put(EventProperties.IsDialedWithSelectedProtocol, true);
            } else {
                properties.put(EventProperties.IsDialedWithSelectedProtocol, false);
            }
        }else{
            properties.put(EventProperties.DialedProtocol, "");
            properties.put(EventProperties.IsDialedWithSelectedProtocol, true);

        }
        properties.put(EventProperties.ConnectionAttempts, connectionAttempts);
        properties.put(EventProperties.SourceISP, sourceISP);
        properties.put(EventProperties.IsUTCShownToUser, isUTCShownToUser);
        properties.put("time",getTime());

        track(Event.VPN_UNABLE_TO_CONNECT, properties);
    }

    /**
     * @param vpnErrorMessage
     * @throws JSONException
     */
    public static void trackVpnErrorEvent(String vpnErrorMessage) throws JSONException {
        JSONObject properties = new JSONObject();
        properties.put(EventProperties.VPNErrorMessage, vpnErrorMessage);
        track(Event.VPN_UNABLE_TO_CONNECT, properties);
    }

    /**
     * @throws JSONException
     */
    public static void trackIKSEvent() throws JSONException {
        JSONObject properties = new JSONObject();
        properties.put(EventProperties.IsIksEnabled, Utilities.getSavedBoolean(AppController.getInstance(), Constants.KEY_IKS));
        track(Event.IKS, properties);
    }


    /**
     * @param
     * @throws JSONException
     */
    public static void trackSuccessfulGooglePaymentEvent(Purchase purchase, int billingCycle, double billingPrice, String currency, String status, int response, String message) throws JSONException {
        JSONObject properties = new JSONObject();
        if (purchase != null) {
            properties.put(EventProperties.ItemType, purchase.getItemType());
            properties.put(EventProperties.OrderId, purchase.getOrderId());
            properties.put(EventProperties.PackageName, purchase.getPackageName());
            properties.put(EventProperties.Sku, purchase.getSku());
            properties.put(EventProperties.PurchaseTime, purchase.getPurchaseTime());
            properties.put(EventProperties.PurchaseState, purchase.getPurchaseState());
            properties.put(EventProperties.DeveloperPayload, purchase.getDeveloperPayload());
            properties.put(EventProperties.Token, purchase.getToken());
            properties.put(EventProperties.OriginalJson, purchase.getOriginalJson());
            properties.put(EventProperties.Signature, purchase.getSignature());
            properties.put(EventProperties.IsAutoRenewing, purchase.isAutoRenewing());
        }

        properties.put(EventProperties.BillingCycle, billingCycle);
        properties.put(EventProperties.BillingPrice, billingPrice);
        properties.put(EventProperties.BillingCurrency, currency);
        properties.put(EventProperties.BillingStatus, status);
        properties.put(EventProperties.BillingResponse, response);
        properties.put(EventProperties.BillingMessage, message);

        track(Event.INAPP_BILLING, properties);
    }


    /**
     * @param
     * @throws JSONException
     */
    public static void trackAddPaymentEvent(Purchase purchase, int billingCycle, double billingPrice, String currency, String status, int response, String message) throws JSONException {
        JSONObject properties = new JSONObject();
        if (purchase != null) {
            properties.put(EventProperties.ItemType, purchase.getItemType());
            properties.put(EventProperties.OrderId, purchase.getOrderId());
            properties.put(EventProperties.PackageName, purchase.getPackageName());
            properties.put(EventProperties.Sku, purchase.getSku());
            properties.put(EventProperties.PurchaseTime, purchase.getPurchaseTime());
            properties.put(EventProperties.PurchaseState, purchase.getPurchaseState());
            properties.put(EventProperties.DeveloperPayload, purchase.getDeveloperPayload());
            properties.put(EventProperties.Token, purchase.getToken());
            properties.put(EventProperties.OriginalJson, purchase.getOriginalJson());
            properties.put(EventProperties.Signature, purchase.getSignature());
            properties.put(EventProperties.IsAutoRenewing, purchase.isAutoRenewing());
        }
        properties.put(EventProperties.BillingCycle, billingCycle);
        properties.put(EventProperties.BillingPrice, billingPrice);
        properties.put(EventProperties.BillingCurrency, currency);
        properties.put(EventProperties.BillingStatus, status);
        if (response != 0) {
            properties.put(EventProperties.BillingResponse, response);
        }
        properties.put(EventProperties.BillingMessage, message);
        track(Event.INVOICE_CREATED, properties);
    }


    public static JSONObject getMergedProperties(JSONObject... jsonObjects) throws JSONException {
        JSONObject jsonObject = new JSONObject();
        for (JSONObject temp : jsonObjects) {
            Iterator<String> keys = temp.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                jsonObject.put(key, temp.get(key));
            }
        }
        Utilities.printJSON(TAG + ".getMergedProperties()", jsonObject);
        return jsonObject;
    }

    public static String getTime(){
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        //if (!BuildConfig.DEBUG)
        return dateFormat.format(new Date());
    }

    private static String convertMilliSecToDate(long currentTimeMilliSec) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(currentTimeMilliSec);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy MMM dd, HH:mm:ss", Locale.ENGLISH);
        return sdf.format(calendar.getTime());
    }

    @StringDef({})
    @Retention(RetentionPolicy.SOURCE)
    @interface EventProperties {
        String SelectedProtocol = NAMESPACE_PROPERTIES + "SelectedProtocol";
        String SelectedCountry = NAMESPACE_PROPERTIES + "SelectedCountry";
        String SelectedPurpose = NAMESPACE_PROPERTIES + "SelectedPurpose";
        String SelectedCity = NAMESPACE_PROPERTIES + "SelectedCity";

        String VpnStatus = NAMESPACE_PROPERTIES + "VpnStatus";
        String DeviceType = NAMESPACE_PROPERTIES + "DeviceType";
        String VersionAndroid = NAMESPACE_PROPERTIES + "VersionAndroid";
        String Username = NAMESPACE_PROPERTIES + "Username";
        String UserClientId = NAMESPACE_PROPERTIES + "UserClientId";
        // String UserType  =NAMESPACE_PROPERTIES+"UserType";
        //String SelectedCity  =NAMESPACE_PROPERTIES+"SelectedCity";
        // String SelectedPurpose  =NAMESPACE_PROPERTIES+"SelectedPurpose";
        String OperatingSystem = NAMESPACE_PROPERTIES + "OperatingSystem";
        String OSVersionAndroid = NAMESPACE_PROPERTIES + "OSVersionAndroid";
        String LoginErrorMessage = NAMESPACE_PROPERTIES + "LoginErrorMessage";
        String VPNErrorMessage = NAMESPACE_PROPERTIES + "VPNErrorMessage";
        String VPNNetworkException = NAMESPACE_PROPERTIES + "VPNNetworkException";
        String VPNServerType = NAMESPACE_PROPERTIES + "VPNServerType";
        String VPNSpeedTestMethod = NAMESPACE_PROPERTIES + "VPNSpeedTestMethod";

        String VPNErrorCode = NAMESPACE_PROPERTIES + "VPNErrorCode";
        String VersionFrom = NAMESPACE_PROPERTIES + "VersionFrom";
        String VersionTo = NAMESPACE_PROPERTIES + "VersionTo";
        String UpdateNowClicked = NAMESPACE_PROPERTIES + "UpdateNowClicked";
        // String CurrentLanguage  =NAMESPACE_PROPERTIES+"CurrentLanguage";
        String HelpURL = NAMESPACE_PROPERTIES + "HelpURL";
        String IsDisconnectedManually = NAMESPACE_PROPERTIES + "IsDisconnectedManually";
        //String BeforeConnectionIPAddress = NAMESPACE_PROPERTIES + "BeforeConnectionIPAddress";
        //String AfterConnectionIPAddress = NAMESPACE_PROPERTIES + "AfterConnectionIPAddress";
        String SelectedServerType = NAMESPACE_PROPERTIES + "SelectedServerType";
        String ApplicationLaunchTime = NAMESPACE_PROPERTIES + "ApplicationLaunchTime";
        String TotalSessionLength = NAMESPACE_PROPERTIES + "TotalSessionLength";
        String ConnectionSessionLength = NAMESPACE_PROPERTIES + "ConnectionSessionLength";
        String LastConnectionTime = NAMESPACE_PROPERTIES + "LastConnectionTime";
        String TotalTimeTakenToConnect = NAMESPACE_PROPERTIES + "TotalTimeTakenToConnect";
        String IsConnectionMadeInThisSession = NAMESPACE_PROPERTIES + "IsConnectionMadeInThisSession";
        String AfterConnectionCountry = NAMESPACE_PROPERTIES + "AfterConnectionCountry";
        String SessionId = NAMESPACE_PROPERTIES + "SessionId";
        // String ChannelName=NAMESPACE_PROPERTIES+"SelectedChannelName";
        String IsUserFree = NAMESPACE_PROPERTIES + "IsUserFree";
        String IsUserExpired = NAMESPACE_PROPERTIES + "IsUserExpired";
        String IsSecureDownloadingEnabled = NAMESPACE_PROPERTIES + "IsSecureDownloadingEnabled";
        String ServerAddress = NAMESPACE_PROPERTIES + "ServerAddress";
        String IsIksEnabled = NAMESPACE_PROPERTIES + "IsIksEnabled";
        String IsSplitTunnelingEnabled = NAMESPACE_PROPERTIES + "IsSplitTunnelingEnabled";
        String IsMultiPortEnabled = NAMESPACE_PROPERTIES + "IsMultiPortEnabled";
        String ConnectionAttempts = NAMESPACE_PROPERTIES + "ConnectionAttempts";
        String IsUTCShownToUser = NAMESPACE_PROPERTIES + "IsUTCShownToUser";
        String SourceISP = NAMESPACE_PROPERTIES + "SourceISP";
        String DialedProtocol = NAMESPACE_PROPERTIES + "DialedProtocol";
        String IsDialedWithSelectedProtocol = NAMESPACE_PROPERTIES + "IsDialedWithSelectedProtocol";
        String IsConnectedWithFailOver = NAMESPACE_PROPERTIES + "IsConnectedWithFailOver";


        // Properties for Billing   and   //Properties for AddPayment Success
        String ItemType = NAMESPACE_PROPERTIES + "ItemType";
        String OrderId = NAMESPACE_PROPERTIES + "OrderId";
        String PackageName = NAMESPACE_PROPERTIES + "PackageName";
        String Sku = NAMESPACE_PROPERTIES + "Sku";
        String PurchaseTime = NAMESPACE_PROPERTIES + "PurchaseTime";
        String PurchaseState = NAMESPACE_PROPERTIES + "PurchaseState";
        String DeveloperPayload = NAMESPACE_PROPERTIES + "DeveloperPayload";
        String Token = NAMESPACE_PROPERTIES + "Token";
        String OriginalJson = NAMESPACE_PROPERTIES + "OriginalJson";
        String Signature = NAMESPACE_PROPERTIES + "Signature";
        String IsAutoRenewing = NAMESPACE_PROPERTIES + "IsAutoRenewing";

        String BillingCycle = NAMESPACE_PROPERTIES + "BillingCycle";
        String BillingPrice = NAMESPACE_PROPERTIES + "BillingPrice";
        String BillingCurrency = NAMESPACE_PROPERTIES + "BillingCurrency";
        String BillingStatus = NAMESPACE_PROPERTIES + "BillingStatus";
        String BillingResponse = NAMESPACE_PROPERTIES + "BillingResponse";
        String BillingMessage = NAMESPACE_PROPERTIES + "BillingMessage";

        String IsLoginWithQRCode = NAMESPACE_PROPERTIES + "IsLoginWithQRCode";
        String GeneratedQRCode = NAMESPACE_PROPERTIES + "GeneratedQRCode";
        String IsDialedWithFailOver = NAMESPACE_PROPERTIES + "IsDialedWithFailOver";
        String IsoCode = NAMESPACE_PROPERTIES + "IsoCode";

    }


    @StringDef({})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Event {
        String VPN_UNABLE_TO_CONNECT = NAMESPACE_EVENT + "VPNUnableToConnect";
        String VPN_CONNECT = NAMESPACE_EVENT + "VPNConnect";
        String VPN_CONNECTED = NAMESPACE_EVENT + "VPNConnected";
        String VPN_DISCONNECTED = NAMESPACE_EVENT + "VPNDisconnected";
        //String PURPOSE_SELECTED = NAMESPACE_EVENT+"PurposeSelected";
        String LOGIN = NAMESPACE_EVENT + "Login";
        String LOGIN_FAILED = NAMESPACE_EVENT + "LoginFailed";
        String SUPPORT_TICKET = NAMESPACE_EVENT + "TicketSubmit";
        //String COUNTRY_SELECTED = NAMESPACE_EVENT+"CountrySelected";
        String UPDATE_NOW = NAMESPACE_EVENT + "UpdateNow";
        String FEEDBACK = NAMESPACE_EVENT + "Feedback";
        String IVACY_HELP = NAMESPACE_EVENT + "IvacyHelp";
        String AppLaunch = NAMESPACE_EVENT + "AppLaunch";
        String AppExit = NAMESPACE_EVENT + "AppExit";
        String VPNConnectionCancelled = NAMESPACE_EVENT + "VPNConnectionCancelled";
        //String PROTOCOL_SELECTED = NAMESPACE_EVENT+"SelectedProtocol";
        String IKS = NAMESPACE_EVENT + "IKS";
        String INAPP_BILLING = NAMESPACE_EVENT + "InAppBilling";
        String INVOICE_CREATED = NAMESPACE_EVENT + "InvoiceCreated";
        String QR_CODE_GENERATED = NAMESPACE_EVENT + "QRCodeGenerated";
    }


}
