package com.ivacy.common.mixpanel;


import android.content.Context;
import android.os.Build;
import android.text.TextUtils;

import androidx.annotation.StringDef;
import com.ivacy.AppController;
import com.ivacy.ConnectionDetails;
import com.ivacy.common.Utilities;
import com.ivacy.common.logger.Log;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.mixpanel.android.mpmetrics.MixpanelAPI;
import com.purevpn.proxy.ProxyManager;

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

    public static void identify(ConnectionProfile connectionProfile) {
        if (connectionProfile != null) {
            if (connectionProfile.getClientId().trim().length() <= 0) {
                identify("-1");
            } else {
                identify(connectionProfile.getClientId());
            }
        }
    }

    private static void identify(String distinctId) {

        AppController.getInstance().getMixpanelAPI()
                .identify(distinctId);

        AppController.getInstance().getMixpanelAPI()
                .getPeople().identify(distinctId);
        // Sets up GCM registration and handling of GCM messages
        // for Google API project number '607084264279'

//        MixpanelAPI.People people = AppController.getInstance().getMixpanelAPI()
//                .getPeople();

//        //Ivacy Project Id
//        AppController.getInstance().getMixpanelAPI()
//                .getPeople().initPushHandling("1030884229546");

        /*if (!TextUtils.isEmpty(Utilities.getSaveData(AppController.getInstance(), Constants.DEVICE_TOKEN))) {
            AppController.getInstance().getMixpanelAPI()
                    .getPeople().setPushRegistrationId(Utilities.getSaveData(AppController.getInstance(), Constants.DEVICE_TOKEN));
        }*/
        if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getEmail())) {
            AppController.getInstance().getMixpanelAPI()
                    .getPeople().set("$email", ConnectionProfile.getConnectingProfile().getEmail());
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
                if (ProxyManager.INSTANCE.isConnected()) {
                    properties.put(EventProperties.VpnStatus, "Connected");
                } else {
                    properties.put(EventProperties.VpnStatus, "Disconnected");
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
                if(Utilities.isValidEmail(ConnectionProfile.getConnectingProfile().getEmail())) {
                    properties.put(EventProperties.UserEmail, ConnectionProfile.getConnectingProfile().getEmail());
                }
                properties.put(EventProperties.Username, ConnectionProfile.getConnectingProfile().getEmail());
                properties.put(EventProperties.SessionId, Utilities.getSaveData(context, Constants.SESSION_ID));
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


                    if (!TextUtils.isEmpty(ConnectionDetails.getConnectionDetails().getSelectedServerType())) {
                        properties.put(EventProperties.SelectedServerType, ConnectionDetails.getConnectionDetails().getSelectedServerType());
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        Utilities.printJSON(TAG + ".getProperties()", properties);
        return properties;
    }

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
     * @param connectionDetails       selected Country Name VPN is connected
     * @throws JSONException
     */
    public static void trackVpnConnectedEvent(ConnectionDetails connectionDetails, long totalTimeTakenToConnect) throws JSONException {
        /**
         * Removed VPN_CONNECTED event.
         */
        JSONObject properties = new JSONObject();

        properties =mapConnectionDetails(connectionDetails, properties);

        properties.put(EventProperties.TotalTimeTakenToConnect, totalTimeTakenToConnect);


        properties.put("time",getTime());

        track(Event.VPN_CONNECTED, properties);
    }

    private static JSONObject mapConnectionDetails(ConnectionDetails connectionDetails, JSONObject properties) throws JSONException {

        if (!TextUtils.isEmpty(connectionDetails.getSelectedServerType())) {
            if (connectionDetails.getSelectedServerType().equalsIgnoreCase(Constants.CHANNEL_TYPE)) {
                properties.put(EventProperties.ChannelName, connectionDetails.getChannelName());
                properties.put(EventProperties.SelectedServerType, connectionDetails.getSelectedServerType());

            }else{
                properties.put(EventProperties.CountryName, connectionDetails.getCountryName());
                properties.put(EventProperties.SelectedServerType, connectionDetails.getSelectedServerType());
            }
        }

        properties.put(EventProperties.DialedCode, connectionDetails.getDialingCode());
        properties.put(EventProperties.ServerAddress, connectionDetails.getServerAddress());
        properties.put(EventProperties.DialedPort, connectionDetails.getDialedPort());

        properties.put(EventProperties.ConnectionAttempts, connectionDetails.getConnectionAttempts());
        properties.put(EventProperties.IsConnectedWithFailOver, connectionDetails.isConnectedWithFailOver());
        properties.put(EventProperties.IsDialedWithFailOver, connectionDetails.isDialedWithFailOver());

        return properties;
    }

    /**
     * Helper method to track VPN Connect
     *
     * @param connectionDetails connection details
     * @throws JSONException
     */
    public static void trackVpnConnectEvent(ConnectionDetails connectionDetails) throws JSONException {
        JSONObject properties = new JSONObject();

        properties = mapConnectionDetails(connectionDetails,properties);

        properties.put("time",getTime());
        track(Event.VPN_CONNECT, properties);
    }

    /**
     * @param isDisconnectedManually
     * @param sessionLength
     * @throws JSONException
     */
    public static void trackVpnDisconnectedEvent(boolean isDisconnectedManually, long sessionLength, ConnectionDetails connectionDetails) throws JSONException {
        JSONObject properties = new JSONObject();

        mapConnectionDetails(connectionDetails,properties);

        properties.put(EventProperties.IsDisconnectedManually, isDisconnectedManually);
        properties.put(EventProperties.ConnectionSessionLength, sessionLength);
        properties.put("time",getTime());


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
        track(Event.APP_LAUNCH, properties);
    }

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
        track(Event.APP_EXIT, properties);
    }

    /**
     * Helper method to track VPN Connection Cancelled event
     *
     * @throws JSONException
     */
    public static void trackVPNConnectionCancelledEvent() throws JSONException {

        JSONObject properties = new JSONObject();

        properties.put("time",getTime());
        track(Event.VPN_CONNECTION_CANCELLED, properties);
    }

    /**
     * @param vpnErrorCode
     * @param vpnErrorMessage
     * @param vpnNetworkException
     * @throws JSONException
     */
    public static void trackVpnErrorEvent(int vpnErrorCode, String vpnErrorMessage, String vpnNetworkException,
                                          int connectionAttempts, boolean isUTCShownToUser, ConnectionDetails connectionDetails,boolean isDialedWithFailOver) throws JSONException {
        JSONObject properties = new JSONObject();
        properties.put(EventProperties.VPNErrorCode, vpnErrorCode);
        properties.put(EventProperties.VPNErrorMessage, vpnErrorMessage);
        if (!TextUtils.isEmpty(vpnNetworkException)) {
            properties.put(EventProperties.VPNNetworkException, vpnErrorMessage);
        }

        if (connectionDetails != null) {
            properties.put(EventProperties.ServerAddress, connectionDetails.getServerAddress());
        } else {
            properties.put(EventProperties.ServerAddress, "");

        }

        // New added properties
        properties.put(EventProperties.ConnectionAttempts, connectionAttempts);
        properties.put(EventProperties.IsDialedWithFailOver, isDialedWithFailOver);
        properties.put(EventProperties.ConnectionAttempts, connectionAttempts);
        properties.put(EventProperties.IsUTCShownToUser, isUTCShownToUser);
        properties.put("time",getTime());

        track(Event.VPN_UNABLE_TO_CONNECT, properties);
    }

//    /**
//     * @param
//     * @throws JSONException
//     */
//    public static void trackSuccessfulGooglePaymentEvent(Purchase purchase, int billingCycle, double billingPrice, String currency, String status, int response, String message) throws JSONException {
//        JSONObject properties = new JSONObject();
//        if (purchase != null) {
//            properties.put(EventProperties.ItemType, purchase.getItemType());
//            properties.put(EventProperties.OrderId, purchase.getOrderId());
//            properties.put(EventProperties.PackageName, purchase.getPackageName());
//            properties.put(EventProperties.Sku, purchase.getSku());
//            properties.put(EventProperties.PurchaseTime, purchase.getPurchaseTime());
//            properties.put(EventProperties.PurchaseState, purchase.getPurchaseState());
//            properties.put(EventProperties.DeveloperPayload, purchase.getDeveloperPayload());
//            properties.put(EventProperties.Token, purchase.getToken());
//            properties.put(EventProperties.OriginalJson, purchase.getOriginalJson());
//            properties.put(EventProperties.Signature, purchase.getSignature());
//            properties.put(EventProperties.IsAutoRenewing, purchase.isAutoRenewing());
//        }
//
//        properties.put(EventProperties.BillingCycle, billingCycle);
//        properties.put(EventProperties.BillingPrice, billingPrice);
//        properties.put(EventProperties.BillingCurrency, currency);
//        properties.put(EventProperties.BillingStatus, status);
//        properties.put(EventProperties.BillingResponse, response);
//        properties.put(EventProperties.BillingMessage, message);
//
//        track(Event.IN_APP_BILLING, properties);
//    }


//    /**
//     * @param
//     * @throws JSONException
//     */
//    public static void trackAddPaymentEvent(Purchase purchase, int billingCycle, double billingPrice, String currency, String status, int response, String message) throws JSONException {
//        JSONObject properties = new JSONObject();
//        if (purchase != null) {
//            properties.put(EventProperties.ItemType, purchase.getItemType());
//            properties.put(EventProperties.OrderId, purchase.getOrderId());
//            properties.put(EventProperties.PackageName, purchase.getPackageName());
//            properties.put(EventProperties.Sku, purchase.getSku());
//            properties.put(EventProperties.PurchaseTime, purchase.getPurchaseTime());
//            properties.put(EventProperties.PurchaseState, purchase.getPurchaseState());
//            properties.put(EventProperties.DeveloperPayload, purchase.getDeveloperPayload());
//            properties.put(EventProperties.Token, purchase.getToken());
//            properties.put(EventProperties.OriginalJson, purchase.getOriginalJson());
//            properties.put(EventProperties.Signature, purchase.getSignature());
//            properties.put(EventProperties.IsAutoRenewing, purchase.isAutoRenewing());
//        }
//        properties.put(EventProperties.BillingCycle, billingCycle);
//        properties.put(EventProperties.BillingPrice, billingPrice);
//        properties.put(EventProperties.BillingCurrency, currency);
//        properties.put(EventProperties.BillingStatus, status);
//        if (response != 0) {
//            properties.put(EventProperties.BillingResponse, response);
//        }
//        properties.put(EventProperties.BillingMessage, message);
//        track(Event.INVOICE_CREATED, properties);
//    }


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
        String SelectedPurpose = NAMESPACE_PROPERTIES + "SelectedPurpose";

        String VpnStatus = NAMESPACE_PROPERTIES + "VpnStatus";
        String DeviceType = NAMESPACE_PROPERTIES + "DeviceType";
        String VersionAndroid = NAMESPACE_PROPERTIES + "VersionAndroid";
        String Username = NAMESPACE_PROPERTIES + "Username";
        String UserEmail = NAMESPACE_PROPERTIES + "UserEmail";

        String UserClientId = NAMESPACE_PROPERTIES + "UserClientId";
        String OperatingSystem = NAMESPACE_PROPERTIES + "OperatingSystem";
        String OSVersionAndroid = NAMESPACE_PROPERTIES + "OSVersionAndroid";
        String LoginErrorMessage = NAMESPACE_PROPERTIES + "LoginErrorMessage";
        String VPNErrorMessage = NAMESPACE_PROPERTIES + "VPNErrorMessage";
        String VPNNetworkException = NAMESPACE_PROPERTIES + "VPNNetworkException";
        String VPNServerType = NAMESPACE_PROPERTIES + "VPNServerType";

        String VPNErrorCode = NAMESPACE_PROPERTIES + "VPNErrorCode";
        String VersionFrom = NAMESPACE_PROPERTIES + "VersionFrom";
        String VersionTo = NAMESPACE_PROPERTIES + "VersionTo";
        String HelpURL = NAMESPACE_PROPERTIES + "HelpURL";
        String IsDisconnectedManually = NAMESPACE_PROPERTIES + "IsDisconnectedManually";
        String SelectedServerType = NAMESPACE_PROPERTIES + "SelectedServerType";
        String ApplicationLaunchTime = NAMESPACE_PROPERTIES + "ApplicationLaunchTime";
        String TotalSessionLength = NAMESPACE_PROPERTIES + "TotalSessionLength";
        String ConnectionSessionLength = NAMESPACE_PROPERTIES + "ConnectionSessionLength";
        String TotalTimeTakenToConnect = NAMESPACE_PROPERTIES + "TotalTimeTakenToConnect";
        String IsConnectionMadeInThisSession = NAMESPACE_PROPERTIES + "IsConnectionMadeInThisSession";
        String CountryName = NAMESPACE_PROPERTIES + "SelectedCountry";
        String ChannelName = NAMESPACE_PROPERTIES + "SelectedChannelName";
        String DialedCode = NAMESPACE_PROPERTIES + "DialedCode";
        String DialedPort = NAMESPACE_PROPERTIES + "DialedPort";
        String SessionId = NAMESPACE_PROPERTIES + "SessionId";
        String IsUserFree = NAMESPACE_PROPERTIES + "IsUserFree";
        String IsUserExpired = NAMESPACE_PROPERTIES + "IsUserExpired";
        String ServerAddress = NAMESPACE_PROPERTIES + "ServerAddress";
        String ConnectionAttempts = NAMESPACE_PROPERTIES + "ConnectionAttempts";
        String IsUTCShownToUser = NAMESPACE_PROPERTIES + "IsUTCShownToUser";
        String IsConnectedWithFailOver = NAMESPACE_PROPERTIES + "IsConnectedWithFailOver";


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
        String VPN_CONNECTION_CANCELLED = NAMESPACE_EVENT + "VPNConnectionCancelled";
        String LOGIN = NAMESPACE_EVENT + "Login";
        String LOGIN_FAILED = NAMESPACE_EVENT + "LoginFailed";
        String SUPPORT_TICKET = NAMESPACE_EVENT + "TicketSubmit";
        String UPDATE_NOW = NAMESPACE_EVENT + "UpdateNow";
        String FEEDBACK = NAMESPACE_EVENT + "Feedback";
        String IVACY_HELP = NAMESPACE_EVENT + "IvacyHelp";
        String APP_LAUNCH = NAMESPACE_EVENT + "AppLaunch";
        String APP_EXIT = NAMESPACE_EVENT + "AppExit";
        String IN_APP_BILLING = NAMESPACE_EVENT + "InAppBilling";
        String INVOICE_CREATED = NAMESPACE_EVENT + "InvoiceCreated";
        String QR_CODE_GENERATED = NAMESPACE_EVENT + "QRCodeGenerated";
    }


}
