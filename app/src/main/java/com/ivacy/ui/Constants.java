package com.ivacy.ui;

import android.graphics.Bitmap;
import android.os.Build;

import com.ivacy.R;
import com.ivacy.common.mixpanel.MixPanelHelper;

/**
 * Created by asad on 3/9/17.
 */

public final class Constants {

    public final static int LOGIN_REQUEST_CODE = 8001;
    public final static int LOGIN_RESULT_CODE = 8002;
    public final static int SIGNUP_REQUEST_CODE = 8003;
    public final static int SIGNUP_RESULT_CODE = 8004;

    public final static String PURPOSE_ACTION = "purpose_action";
    public final static String PURPOSE_ID = "purpose_id";
    public final static String API_URLS = "ivacy_api_urls";
    public final static String FEEDBACK_POLICY = "feedback_policy";
    public final static String AppsFlyerCD = "apps_flyer_cd";


    private static String MODELNAME = android.os.Build.MODEL;
    private static boolean isAmazonDevice = Build.MANUFACTURER.equalsIgnoreCase("amazon");
    private static boolean ISFIRETVSTICK = MODELNAME.equalsIgnoreCase("AFTM");
    private static boolean ISSONY = MODELNAME.equalsIgnoreCase("BRAVIA*");

    public static String getDeviceType() {
        if (ISFIRETVSTICK || isAmazonDevice) {
            if(ISFIRETVSTICK){
                return DEVICE_TYPE_FIRESTICK;
            }else{
                return DEVICE_TYPE_FIRETV;
            }
        } else if (ISSONY) {
            return DEVICE_TYPE_ANDROID_TV_SONY;
        } else {
            return DEVICE_TYPE_ANDROID_TV;
        }
    }

    public static Bitmap COUNTRY_BG = null;
    public final static String DEVICE_TYPE = "android";
    public final static String DEVICE_TYPE_FIRESTICK = "firestick";
    public final static String DEVICE_TYPE_FIRETV = "firetv";
    public final static String DEVICE_TYPE_ANDROID_TV = "androidtv";
    public final static String DEVICE_TYPE_ANDROID_TV_SONY = "androidtvsony";
    public final static String APP_TYPE = "Premium";
    public final static String DEVICE_TOKEN = "device_token";
    public final static String EMAIL_ID = "email_id";
    public final static String CLIENT_ID = "client_id";
    public final static String CONN_MADE_CHECK = "conn_made_check";
    public final static String IS_DISCONNECTED_MANUALLY = "is_disconnected_manually";
    public final static String BEFORE_IP = "before_ip";
    public final static String BEFORE_COUNTRY_NAME = "before_country_name";
    public final static String BEFORE_SOURCE_ISP = "before_source_isp";

    public final static String SPLIT_TUNNELING_SETS = "splitTunnelingSets";

    public final static String AFTER_IP = "after_ip";
    public final static String CONNECT_TIME = "connect_time";
    public final static String SESSION_ID = "session_id";
    public final static String ISO_CODE = "iso_code";
    public final static String LAUNCH_TIME = "launch_time";
    public final static String PREVIOUS_LAUNCH_TIME = "previous_launch_time";
    public final static String APP_EXIT_TIME = "app_exit_time";
    public final static String LOGIN_CHK = "login_chk";
    public final static String PROFILE_COMPLETED = "profile_completed_chk";
    public final static String PASSWORD = "password";
    public final static String LOGIN_RESPONSE = "login_response";
    public final static String SIGN_UP_RESPONSE = "sign_up_response";
    public final static String VERIFY_RESPONSE = "verify_response";
    public final static String RESEND_VERIFY_RESPONSE = "resend_verify_response";
    public final static String FORGET_PASSWORD_RESPONSE = "resend_verify_response";
    public final static String PROFILE_RESPONSE = "resend_verify_response";
    public final static String SHOW_COACHMARK = "show_coachmark";
    public final static String FORCE_UPDATE = "force_update";
    public final static String UPDATED_VERSION= "updated_version";
    public final static String APP_OPEN = "app_open";
    public final static String APP_LAUNCH_EVENT_CHK = "app_launch_event_chk";
    public final static String SUCCESSFUL_CONNCTED_COUNT = "connected_count";

    public final static String LOG_OUT_USER_FROM_APP = "log_out_user_from_app";
    public final static String OLD_VERSION= "old_version";
    public final static String NEW_VERSION= "new_version";


    public final static String MODE_ASSET_URL = "/default_moods/";
    public final static String MODE_MENU_DASHBOARD_URL = "/default_moods_topbar_icon/";
    public final static String COUNTRY_BG_ASSET_URL = "/country_backgrounds/";
    public final static String ITEM_ASSET_URL = "/default_category_items/";

    public final static String SCREEN_DIMENSION= "screen_dimen";

    public final static String DIMEN_1080 = "1080";
    public final static String DIMEN_1440= "1440";
    public final static String DIMEN_720= "720";
    public final static String DIMEN_480= "480";
    public final static String DIMEN_1536= "1536";

    public final static String CONNECTED_PROFILE= "CONNECTED_PROFILE";

    //Used in dailer xn api
    public final static String METHOD_TYPE = "json";

    public static String SHARE_LINK = "share_link";
    public static String TERMS_CONDITION = "terms_condition";
    public static String PRIVACY_POLICY = "privacy_policy";
    public static String SUPPORT = "support";
    public static String DOWNLOAD_LINK = "download_link";
    public static String DOWNLOAD_IOS_LINK = "download_ios_link";
    public static String DOWNLOAD_ANDROID_LINK = "download_android_link";
    public static String DOWNLOAD_WINDOWS_LINK = "download_windows_link";
    public static String DOWNLOAD_MAC_LINK = "download_mac_link";

    public static final String IVACY_VPN_USERNAME = "pure_vpn_username";
    public static final String IVACY_VPN_PASSWORD = "pure_vpn_password";
    public static final String KEY_CUSTOM_PORT = "key_manual_port_number";
    public static final String KEY_FIRST_LAUNCH = "first_launch" ;
    public static final String KEY_FIRST_PROXY_LAUNCH = "first_proxy_launch" ;

    public static final String LOCAL_LOCATION = "LocalLocation" ;

    public final static String NO_THANKS_CHK = "no_thanks_chk";

    public final static String COUNTRY_TYPE = "Country";
    public final static String CHANNEL_TYPE = "Channel";

    public final static String PURPOSE_STREAMING_TYPE = "Streaming";
    public final static String PURPOSE_LOCATION_TYPE = "Location";

    public static final String LAST_CONNECTED_TIME = "lastConnectedTime";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss.SSS";

    public static final String IVACY_LAST_SUCCESS_URL = "ivacy_last_success_url";

    public final static String IAID = "ivacy_IAID";

    public final static String IVCUA = "ivacy_IVCUA";

    public static final String CONNECTED_START_TIME = "connectedStartTime";

}
