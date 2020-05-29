package com.ivacy.ui.splash;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;

import com.atom.sdk.android.AtomManager;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.cities.CitiesRepository;
import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.countries.CountriesRepository;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.failovers.FailoversRepository;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;
import com.datalayermodule.db.dbModels.protocol.ProtocolRepository;
import com.datalayermodule.db.dbModels.protocol.ProtocolTable;
import com.datalayermodule.db.dbModels.purpose.PurposeRepository;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;
import com.datalayermodule.models.AllJsonModel;
import com.datalayermodule.models.failovers.FailoverModel;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.Version;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.retrofitResponses.CheckUpdateResponse;
import com.ivacy.data.retrofitResponses.IpToLocationResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.databinding.ActivitySplashBinding;
import com.ivacy.databinding.TvActivitySplashBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.forceupdate.ForceUpdateActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.locations.LocationsFragment;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.uiTV.splash.SplashTVActivity;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.blinkt.openvpn.core.VpnStatus;
import io.realm.RealmResults;


/**
 * Created by asad on 8/23/17.
 */

public class SplashActivityPresenter implements SplashActivityContract.Presenter {

    private final SplashActivityContract.View mView;
    IvacyRepository ivacyRepository;
    BaseActionBarActivity baseActivity;
    Activity activity;
    private ActivitySplashBinding binding;
    boolean isProtocolValidated;
    boolean isCountryValidated;
    boolean isCityValidated;
    boolean isPurposeValidated;
    boolean isFailOverValidated;
    private TvActivitySplashBinding tvBinding;


    public SplashActivityPresenter(SplashActivityContract.View mView, SplashActivity activity, ActivitySplashBinding binding, IvacyRepository ivacyRepository) {
        this.mView = mView;
        this.activity = activity;
        this.ivacyRepository = ivacyRepository;
        this.binding = binding;
        baseActivity = activity;
    }

    public SplashActivityPresenter(SplashActivityContract.View mView, SplashTVActivity tvActivity, TvActivitySplashBinding tvBinding, IvacyRepository ivacyRepository) {
        this.mView = mView;
        this.activity = tvActivity;
        this.ivacyRepository = ivacyRepository;
        this.tvBinding = tvBinding;
        baseActivity = tvActivity;
    }

    public static String getIPAddress(boolean useIPv4) {
        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface intf : interfaces) {
                List<InetAddress> addrs = Collections.list(intf.getInetAddresses());
                for (InetAddress addr : addrs) {
                    if (!addr.isLoopbackAddress()) {
                        String sAddr = addr.getHostAddress();
                        //boolean isIPv4 = InetAddressUtils.isIPv4Address(sAddr);
                        boolean isIPv4 = sAddr.indexOf(':') < 0;

                        if (useIPv4) {
                            if (isIPv4)
                                return sAddr;
                        } else {
                            if (!isIPv4) {
                                int delim = sAddr.indexOf('%'); // drop ip6 zone suffix
                                return delim < 0 ? sAddr.toUpperCase() : sAddr.substring(0, delim).toUpperCase();
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
        } // for now eat exceptions
        return "";
    }

    @Override
    public void start() {

    }

    @Override
    public void launchActivityAfterSometime(final SplashActivity context) {
        //loadJSONFromAsset(context);

        if (Utilities.getSavedBoolean(activity, Constants.FORCE_UPDATE) && !Utilities.getSavedBoolean(activity, Constants.NO_THANKS_CHK)) {
            checkForUpdate();
        } else {
            Utilities.saveBoolean(activity, Constants.NO_THANKS_CHK, false);
            getAllDataDBPopulate(activity, false);
            getFailOversPopulate(activity, false);
            getIp2Location();
        }

    }

    @Override
    public AllJsonModel loadJSONFromAsset(Context context) {
        String json = null;
        try {
            InputStream is = context.getAssets().open("json/all.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
            //Log.e("json", json);

            Gson gson = new GsonBuilder().serializeNulls().create();

            AllJsonModel response = gson.fromJson(json, AllJsonModel.class);

            if (response != null) {
                return response;
            } else {
                return null;
            }

        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public void getAllDataDBPopulate(final Context context, final boolean tv) {

        if (Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP) == null) {
            ivacyRepository.getAllData(new GeneralCallback<AllJsonModel>() {
                @Override
                public void onSuccess(final AllJsonModel responseObject) {

                    baseActivity.runOnUiThread(new Thread(new Runnable() {
                        public void run() {
                            ivacyRepository.refreshLocalDataSource(responseObject);
                        }
                    }));

                    if(validateDatabase()){
                        getFailOversPopulate(activity, tv);
                    }else{
                        getDataFromLocal(context, tv);
                    }

                    if (responseObject.getBody().getProtocol() != null) {
                        for (int i = 0; i < responseObject.getBody().getProtocol().size(); i++) {
                            if (responseObject.getBody().getProtocol().get(i).getIs_default() == 1) {
                                ConnectionProfile.getConnectingProfile().setDefaultProtocolId(responseObject.getBody().getProtocol().get(i).getId());
                                ConnectionProfile.getConnectingProfile().setProtocolId(responseObject.getBody().getProtocol().get(i).getId());
                                ConnectionProfile.getConnectingProfile().setProtocolName(responseObject.getBody().getProtocol().get(i).getName());
                                ConnectionProfile.getConnectingProfile().setProtocolNumber1(responseObject.getBody().getProtocol().get(i).getNumber());
                                LocationsFragment.protocolChange = true;
                            }
                        }
                    }

                    if (responseObject.getBody().getExternal_link() != null) {
                        Utilities.saveData(context, Constants.SHARE_LINK, responseObject.getBody().getExternal_link().getShare_link());
                        Utilities.saveData(context, Constants.TERMS_CONDITION, responseObject.getBody().getExternal_link().getTerms_conditions());
                        Utilities.saveData(context, Constants.PRIVACY_POLICY, responseObject.getBody().getExternal_link().getPrivacy_policy());
                        Utilities.saveData(context, Constants.SUPPORT, responseObject.getBody().getExternal_link().getSupport());
                        Utilities.saveData(context, Constants.DOWNLOAD_LINK, responseObject.getBody().getExternal_link().getDownload_link());
                        Utilities.saveData(context, Constants.DOWNLOAD_IOS_LINK, responseObject.getBody().getExternal_link().getIos_download_link());
                        Utilities.saveData(context, Constants.DOWNLOAD_ANDROID_LINK, responseObject.getBody().getExternal_link().getAndroid_download_link());
                        Utilities.saveData(context, Constants.DOWNLOAD_WINDOWS_LINK, responseObject.getBody().getExternal_link().getWindows_download_link());
                        Utilities.saveData(context, Constants.DOWNLOAD_MAC_LINK, responseObject.getBody().getExternal_link().getMac_download_link());

                    }

                    if (Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP) == null) {
                        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
                        ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                    }

                    if (responseObject.getBody().getProperty() != null) {
                        Utilities.saveData(context, RemoteDataSource.PRM_TIME_STAMP, responseObject.getBody().getProperty().getSTimeStamp());
                    }

                }

                @Override
                public void onError(String message) {
                    getDataFromLocal(context, tv);
                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError(String message) {
                    getDataFromLocal(context, tv);
                }
            });
        } else {
            ivacyRepository.getAllData(new GeneralCallback<AllJsonModel>() {
                @Override
                public void onSuccess(final AllJsonModel responseObject) {

                    baseActivity.runOnUiThread(new Thread(new Runnable() {
                        public void run() {
                            ivacyRepository.refreshLocalDataSource(responseObject);
                        }
                    }));

                    if(validateDatabase()){
                        getFailOversPopulate(activity, tv);
                    }else{
                        getDataFromLocal(context, tv);
                    }


                    if (responseObject.getBody().getProtocol() != null) {
                        for (int i = 0; i < responseObject.getBody().getProtocol().size(); i++) {
                            if (responseObject.getBody().getProtocol().get(i).getIs_default() == 1) {
                                ConnectionProfile.getConnectingProfile().setDefaultProtocolId(responseObject.getBody().getProtocol().get(i).getId());
                                ConnectionProfile.getConnectingProfile().setProtocolId(responseObject.getBody().getProtocol().get(i).getId());
                                ConnectionProfile.getConnectingProfile().setProtocolName(responseObject.getBody().getProtocol().get(i).getName());
                                ConnectionProfile.getConnectingProfile().setProtocolNumber1(responseObject.getBody().getProtocol().get(i).getNumber());
                                LocationsFragment.protocolChange = true;
                            }
                        }
                    }

                    if (responseObject.getBody().getExternal_link() != null) {
                        Utilities.saveData(context, Constants.SHARE_LINK, responseObject.getBody().getExternal_link().getShare_link());
                        Utilities.saveData(context, Constants.TERMS_CONDITION, responseObject.getBody().getExternal_link().getTerms_conditions());
                        Utilities.saveData(context, Constants.PRIVACY_POLICY, responseObject.getBody().getExternal_link().getPrivacy_policy());
                        Utilities.saveData(context, Constants.SUPPORT, responseObject.getBody().getExternal_link().getSupport());
                        Utilities.saveData(context, Constants.DOWNLOAD_LINK, responseObject.getBody().getExternal_link().getDownload_link());
                        Utilities.saveData(context, Constants.DOWNLOAD_IOS_LINK, responseObject.getBody().getExternal_link().getIos_download_link());
                        Utilities.saveData(context, Constants.DOWNLOAD_ANDROID_LINK, responseObject.getBody().getExternal_link().getAndroid_download_link());
                        Utilities.saveData(context, Constants.DOWNLOAD_WINDOWS_LINK, responseObject.getBody().getExternal_link().getWindows_download_link());
                        Utilities.saveData(context, Constants.DOWNLOAD_MAC_LINK, responseObject.getBody().getExternal_link().getMac_download_link());

                    }

                    if (Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP) == null) {
                        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
                        ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                    }

                    if (responseObject.getBody().getProperty() != null) {
                        Utilities.saveData(context, RemoteDataSource.PRM_TIME_STAMP, responseObject.getBody().getProperty().getSTimeStamp());
                    }

                }

                @Override
                public void onError(String message) {
                    getDataFromLocal(context, tv);
                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError(String message) {
                    getDataFromLocal(context, tv);
                }
            });
        }

    }

    @Override
    public void getFailOversPopulate(final Context context,final boolean tv) {

        if (Utilities.getSaveData(context, RemoteDataSource.PRM_FAILOVER_TIME_STAMP) == null) {
            ivacyRepository.getFailOvers(new GeneralCallback<FailoverModel>() {
                @Override
                public void onSuccess(final FailoverModel responseObject) {

                    baseActivity.runOnUiThread(new Thread(new Runnable() {
                        public void run() {
                            ivacyRepository.refreshFailOverLocalDataSource(responseObject);
                        }
                    }));


                    if(!validateFailOverDatabase()) {
                        getFailOverDataFromLocal(activity, tv);
                    }else{
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if(tv){
                                    if(Utilities.getSavedBoolean(context, Constants.LOGIN_CHK)){
                                        Intent acc = new Intent(activity, MainTVActivity.class);
                                        activity.startActivity(acc);
                                        activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                                        activity.finish();
                                    }else{
                                        Intent acc = new Intent(activity, LoginTVActivity.class);
                                        activity.startActivity(acc);
                                        activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                                        activity.finish();
                                    }
                                }else{
                                    Intent acc = new Intent(context, MainActivity.class);
                                    ((Activity) context).startActivity(acc);
                                    ((Activity) context).overridePendingTransition(R.anim.enter, R.anim.exit);
                                    ((Activity) context).finish();
                                }
                            }
                        }, 2000);
                    }


                    if (responseObject.getBody().getProperty() != null) {
                        Utilities.saveData(context, RemoteDataSource.PRM_FAILOVER_TIME_STAMP, responseObject.getBody().getProperty().getSTimeStamp());
                    }

                }

                @Override
                public void onError(String message) {
                    getFailOverDataFromLocal(context, tv);
                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError(String message) {
                    getFailOverDataFromLocal(context, tv);
                }
            });
        }else{
            ivacyRepository.getFailOvers(new GeneralCallback<FailoverModel>() {
                @Override
                public void onSuccess(final FailoverModel responseObject) {

                    baseActivity.runOnUiThread(new Thread(new Runnable() {
                        public void run() {
                            ivacyRepository.refreshFailOverLocalDataSource(responseObject);
                        }
                    }));

                    if(!validateFailOverDatabase()) {
                        getFailOverDataFromLocal(activity, tv);
                    }else{
                        new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if(tv){
                                if(Utilities.getSavedBoolean(context, Constants.LOGIN_CHK)){
                                    Intent acc = new Intent(activity, MainTVActivity.class);
                                    activity.startActivity(acc);
                                    activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                                    activity.finish();
                                }else{
                                    Intent acc = new Intent(activity, LoginTVActivity.class);
                                    activity.startActivity(acc);
                                    activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                                    activity.finish();
                                }
                            }else{
                                Intent acc = new Intent(context, MainActivity.class);
                                ((Activity) context).startActivity(acc);
                                ((Activity) context).overridePendingTransition(R.anim.enter, R.anim.exit);
                                ((Activity) context).finish();
                            }
                        }
                    }, 2000);
                    }


                    if (responseObject.getBody().getProperty() != null) {
                        Utilities.saveData(context, RemoteDataSource.PRM_FAILOVER_TIME_STAMP, responseObject.getBody().getProperty().getSTimeStamp());
                    }

                }

                @Override
                public void onError(String message) {
                    getFailOverDataFromLocal(context, tv);
                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError(String message) {
                    getFailOverDataFromLocal(context, tv);
                }
            });
        }
    }

    @Override
    public void getIp2Location() {
        /*String ip = null;

        if (Utilities.isVPNConnected(activity)) {
            ip = getConnectedIp();
        }

        ivacyRepository.getLocationFromIP(ip, new GeneralCallback<IpToLocationResponse>() {
            @Override
            public void onSuccess(IpToLocationResponse responseObject) {
                //Log.e("ip2Location", responseObject.getCountry());
                if (Utilities.isVPNConnected(activity)) {
                    Utilities.saveObject(activity, Constants.KEY_CONNECTED_LOCATION, responseObject);
                } else {
                    Utilities.saveData(activity, Constants.BEFORE_IP, responseObject.getIp());
                    Utilities.saveObject(activity, Constants.KEY_LOCAL_LOCATION, responseObject);
                    Utilities.saveData(activity, Constants.BEFORE_SOURCE_ISP, responseObject.getIsp());

                }

            }

            @Override
            public void onError(String message) {
                //Log.e("ip2Location", message);

            }

            @Override
            public void onError(int code, String message) {

            }

            @Override
            public void onNetworkError(String message) {
                //Log.e("ip2Location", message);

            }
        });*/
    }

    @Override
    public void getDataFromLocal(final Context context, final boolean tv) {
        final AllJsonModel responseObject = loadJSONFromAsset(context);

        if (responseObject != null) {

            getFailOverDataFromLocal(context, tv);


            baseActivity.runOnUiThread(new Thread(new Runnable() {
                public void run() {
                    ivacyRepository.refreshLocalDataSource(responseObject);
                }
            }));

            if (responseObject.getBody().getProtocol() != null) {
                for (int i = 0; i < responseObject.getBody().getProtocol().size(); i++) {
                    if (responseObject.getBody().getProtocol().get(i).getIs_default() == 1) {
                        ConnectionProfile.getConnectingProfile().setDefaultProtocolId(responseObject.getBody().getProtocol().get(i).getId());
                        ConnectionProfile.getConnectingProfile().setProtocolId(responseObject.getBody().getProtocol().get(i).getId());
                        ConnectionProfile.getConnectingProfile().setProtocolName(responseObject.getBody().getProtocol().get(i).getName());
                        ConnectionProfile.getConnectingProfile().setProtocolNumber1(responseObject.getBody().getProtocol().get(i).getNumber());
                        LocationsFragment.protocolChange = true;
                    }
                }
            }

            if (responseObject.getBody().getExternal_link() != null) {
                Utilities.saveData(context, Constants.SHARE_LINK, responseObject.getBody().getExternal_link().getShare_link());
                Utilities.saveData(context, Constants.TERMS_CONDITION, responseObject.getBody().getExternal_link().getTerms_conditions());
                Utilities.saveData(context, Constants.PRIVACY_POLICY, responseObject.getBody().getExternal_link().getPrivacy_policy());
                Utilities.saveData(context, Constants.SUPPORT, responseObject.getBody().getExternal_link().getSupport());
                Utilities.saveData(context, Constants.DOWNLOAD_LINK, responseObject.getBody().getExternal_link().getDownload_link());
                Utilities.saveData(context, Constants.DOWNLOAD_IOS_LINK, responseObject.getBody().getExternal_link().getIos_download_link());
                Utilities.saveData(context, Constants.DOWNLOAD_ANDROID_LINK, responseObject.getBody().getExternal_link().getAndroid_download_link());
                Utilities.saveData(context, Constants.DOWNLOAD_WINDOWS_LINK, responseObject.getBody().getExternal_link().getWindows_download_link());
                Utilities.saveData(context, Constants.DOWNLOAD_MAC_LINK, responseObject.getBody().getExternal_link().getMac_download_link());

            }

            if (Utilities.getSaveData(context, RemoteDataSource.PRM_TIME_STAMP) == null) {
                ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
                ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
            }

        }
    }


    public FailoverModel loadFailoverFromAsset(Context context) {
        String json = null;
        try {
            InputStream is = context.getAssets().open("json/failover.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
            //Log.e("json", json);

            Gson gson = new GsonBuilder().serializeNulls().create();

            FailoverModel response = gson.fromJson(json, FailoverModel.class);

            if (response != null) {
                return response;
            } else {
                return null;
            }

        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public void getFailOverDataFromLocal(final Context context,final boolean tv) {

        final FailoverModel responseObject = loadFailoverFromAsset(context);

        if (responseObject != null) {

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if(tv){
                        if(Utilities.getSavedBoolean(context, Constants.LOGIN_CHK)){
                            Intent acc = new Intent(activity, MainTVActivity.class);
                            activity.startActivity(acc);
                            activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                            activity.finish();
                        }else{
                            Intent acc = new Intent(activity, LoginTVActivity.class);
                            activity.startActivity(acc);
                            activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                            activity.finish();
                        }
                    }else{
                        Intent acc = new Intent(context, MainActivity.class);
                        ((Activity) context).startActivity(acc);
                        ((Activity) context).overridePendingTransition(R.anim.enter, R.anim.exit);
                        ((Activity) context).finish();
                    }
                }
            }, 4000);


            baseActivity.runOnUiThread(new Thread(new Runnable() {
                public void run() {
                    ivacyRepository.refreshFailOverLocalDataSource(responseObject);
                }
            }));

        }
    }

    @Override
    public void getPreviousVersionData(Context context) {

        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.IVACY_VPN_USERNAME))) {
            Utilities.saveData(context
                    , Constants.EMAIL_ID, Utilities.getSaveData(context, Constants.IVACY_VPN_USERNAME));
        }

        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.IVACY_VPN_PASSWORD))) {
            Utilities.saveData(context
                    , Constants.PASSWORD, Utilities.getSaveData(context, Constants.IVACY_VPN_PASSWORD));
        }

        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.KEY_USER_PROTOCOL))) {
            Utilities.saveData(context
                    , Constants.KEY_USER_PROTOCOL, Utilities.getSaveData(context, Constants.KEY_USER_PROTOCOL));

            String user_protocol = Utilities.getSaveData(context, Constants.KEY_USER_PROTOCOL);
            if (user_protocol != null) {
                if (user_protocol.contains("tcp")) {
                    ConnectionProfile.getConnectingProfile().setProtocolId(2);
                    ConnectionProfile.getConnectingProfile().setProtocolNumber1(8);

                } else if (user_protocol.contains("udp")) {
                    ConnectionProfile.getConnectingProfile().setProtocolId(3);
                    ConnectionProfile.getConnectingProfile().setProtocolNumber1(9);
                }
            }
        }


        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.KEY_CUSTOM_PORT))) {
            Utilities.saveData(context
                    , Constants.KEY_CUSTOM_PORT, Utilities.getSaveData(context, Constants.KEY_CUSTOM_PORT));
        }

        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.KEY_APPLICATION_PACKAGES))) {
            Utilities.saveData(context
                    , Constants.KEY_APPLICATION_PACKAGES, Utilities.getSaveData(context, Constants.KEY_APPLICATION_PACKAGES));

            getPackages(Utilities.getSaveData(context, Constants.KEY_APPLICATION_PACKAGES));
        }

        ConnectionProfile.getConnectingProfile().setSplitTunnelingEnabled(Utilities.getSavedBoolean(context, Constants.KEY_SPLIT_TUNNELING));
        ConnectionProfile.getConnectingProfile().setIKSEnabled(Utilities.getSavedBoolean(context, Constants.KEY_IKS));
        ConnectionProfile.getConnectingProfile().setMultiPortEnabled(Utilities.getSavedBoolean(context, Constants.KEY_MULTI_PORT));
        ConnectionProfile.getConnectingProfile().setAutomaticPortEnabled(Utilities.getSavedBoolean(context, Constants.KEY_AUTOMATIC_PORT));

        if (!Utilities.getSavedBoolean(activity, Constants.KEY_FIRST_LAUNCH)) {
            final String email = Utilities.getSaveData(context, Constants.IVACY_VPN_USERNAME);
            final String password = Utilities.getSaveData(context, Constants.IVACY_VPN_PASSWORD);

            if (!TextUtils.isEmpty(email) && !TextUtils.isEmpty(password))
                ivacyRepository.login(email, password, null, new GeneralCallback<UserModel>() {
                    @Override
                    public void onSuccess(final UserModel userResponseObject) {

                        Utilities.saveData(activity
                                , Constants.EMAIL_ID
                                , email);

                        Utilities.saveData(activity
                                , Constants.PASSWORD
                                , password);

                        Utilities.saveData(activity
                                , Constants.CLIENT_ID
                                , userResponseObject.getClientId());

                        Utilities.saveData(activity
                                , Constants.LOGIN_RESPONSE
                                , Utilities.getJSON(userResponseObject));

                        Utilities.saveBoolean(activity
                                , Constants.LOGIN_CHK
                                , true);

                        Utilities.saveBoolean(activity
                                , Constants.KEY_FIRST_LAUNCH
                                , true);

                        ConnectionProfile.getConnectingProfile().setClientId(userResponseObject.getClientId());

                        ConnectionProfile.getConnectingProfile().setEmail(userResponseObject.getEmail());
                        ConnectionProfile.getConnectingProfile().setClientId(userResponseObject.getClientId());
                        ConnectionProfile.getConnectingProfile().setUuid(userResponseObject.getUuid());
                        ConnectionProfile.getConnectingProfile().setUsername(userResponseObject.getUsername());
                        ConnectionProfile.getConnectingProfile().setFirstname(userResponseObject.getFirstname());
                        ConnectionProfile.getConnectingProfile().setLastname(userResponseObject.getLastname());
                        ConnectionProfile.getConnectingProfile().setPlan(userResponseObject.getPlan());
                        ConnectionProfile.getConnectingProfile().setExpiry(userResponseObject.getExpiry());
                        ConnectionProfile.getConnectingProfile().setiIsPremium(userResponseObject.getiIsPremium());
                        ConnectionProfile.getConnectingProfile().setsVPNUserName(userResponseObject.getsVPNUserName());
                        ConnectionProfile.getConnectingProfile().setsVPNPassword(userResponseObject.getsVPNPassword());
                        ConnectionProfile.getConnectingProfile().setsSKU(userResponseObject.getsSKU());
                        ConnectionProfile.getConnectingProfile().setsGUID(userResponseObject.getsGUID());

                        ivacyRepository.registerDevice(Utilities.getSaveData(activity, Constants.DEVICE_TOKEN), userResponseObject.getClientId(), null, new GeneralCallback<Header>() {
                            @Override
                            public void onSuccess(Header responseObject) {

                            }

                            @Override
                            public void onError(String message) {

                            }

                            @Override
                            public void onError(int code, String message) {

                            }

                            @Override
                            public void onNetworkError(String message) {

                            }
                        });


                    }

                    @Override
                    public void onError(String message) {

                    }

                    @Override
                    public void onError(int code, String message) {

                    }

                    @Override
                    public void onNetworkError(String message) {

                    }
                });

        }

    }

    @Override
    public void checkForUpdate() {
        ivacyRepository.checkForUpdate(new GeneralCallback<CheckUpdateResponse>() {
            @Override
            public void onSuccess(CheckUpdateResponse responseObject) {

                Version currentVersion = new Version(Utilities.getAppVersion(activity));
                Version newerVersion = new Version(responseObject.getBody().getVersion());


                if (newerVersion.compareTo(currentVersion) == 1) {

                    if (AppController.get(activity).getAtomManager().getCurrentVpnStatus(activity) != null && AppController.get(activity).getAtomManager().getCurrentVpnStatus(activity).equalsIgnoreCase(AtomManager.VPNStatus.CONNECTED)) {
                        Log.e("force_update2", "force_update2");
                        getAllDataDBPopulate(activity, false);
                        getIp2Location();

                        //if(responseObject.getBody().getForce_update() == 1) {
                        Utilities.saveData(activity, Constants.UPDATED_VERSION, responseObject.getBody().getVersion());
                        Utilities.saveBoolean(activity, Constants.FORCE_UPDATE, true);
                        //}

                    } else {

                       // if (responseObject.getBody().getForce_update() == 1) {
                            Utilities.saveData(activity, Constants.UPDATED_VERSION, responseObject.getBody().getVersion());

                            Utilities.saveBoolean(activity, Constants.FORCE_UPDATE, true);

                            Log.e("force_update3", "force_update3");
                            Intent intent = new Intent(activity, ForceUpdateActivity.class);
                            intent.putExtra("update_title", responseObject.getBody().getTitle());
                            intent.putExtra("update_description", responseObject.getBody().getDescription());
                            intent.putExtra("update_release_notes", responseObject.getBody().getRelease_note());
                            intent.putExtra("force_update_chk", responseObject.getBody().getForce_update());
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            activity.startActivity(intent);
                        //}

                    }

                } else {
                    Utilities.saveData(activity, Constants.UPDATED_VERSION, responseObject.getBody().getVersion());
                    Utilities.saveBoolean(activity, Constants.FORCE_UPDATE, false);

                    getAllDataDBPopulate(activity, false);
                    getIp2Location();

                }


                Utilities.saveInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT,0);

            }

            @Override
            public void onError(String message) {
                checkForUpdate();
            }

            @Override
            public void onError(int code, String message) {

            }

            @Override
            public void onNetworkError(String message) {
                checkForUpdate();
            }
        });
    }

    @Override
    public void logOutUser() {
        Utilities.saveBoolean(activity
                , Constants.LOG_OUT_USER_FROM_APP
                , false);

        Utilities.saveBoolean(activity
                , Constants.LOGIN_CHK
                , false);

        try {
            SharedPreferences sp = AppController.getInstance().getSharedPreferences(AppController.getInstance().getPackageName(),
                    Context.MODE_PRIVATE);
            sp.edit().remove(Constants.CLIENT_ID).apply();

            ConnectionProfile.getConnectingProfile().setEmail("");
            ConnectionProfile.getConnectingProfile().setClientId("");
            ConnectionProfile.getConnectingProfile().setUuid("");
            ConnectionProfile.getConnectingProfile().setUsername("");
            ConnectionProfile.getConnectingProfile().setFirstname("");
            ConnectionProfile.getConnectingProfile().setLastname("");
            ConnectionProfile.getConnectingProfile().setPlan("");
            ConnectionProfile.getConnectingProfile().setExpiry("");
            ConnectionProfile.getConnectingProfile().setiIsPremium(-1);
            ConnectionProfile.getConnectingProfile().setsVPNUserName("");
            ConnectionProfile.getConnectingProfile().setsVPNPassword("");
            ConnectionProfile.getConnectingProfile().setsSKU("");
            ConnectionProfile.getConnectingProfile().setsGUID("");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    @Override
//    public void startLogoAnimation() {
//        //Sequent.origin(binding.llLogo).anim(activity, Animation.FADE_IN_UP).duration(800).start();
//    }
//
//    @Override
//    public void startTextAnimation() {
//       //Sequent.origin(binding.llPMC).anim(activity, Animation.FADE_IN).delay(1500).duration(800).start();
//    }

    public Set getPackages(String json) {
        MainActivity.selectedApps = new HashSet<>();
        try {
            JSONArray packageArray = new JSONArray(json);
            for (int i = 0; i < packageArray.length(); i++) {
                MainActivity.selectedApps.add(packageArray.getString(i));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return MainActivity.selectedApps;
    }

    public String getConnectedIp() {
        String status = VpnStatus.getLastCleanLogMessage(activity);
        Log.e("status", status);
        if (status != null && !TextUtils.isEmpty(status)) {
            String statusArray[] = status.split(":");
            if (statusArray.length > 1) {
                String ipArray[] = statusArray[1].split(",");

                if (ipArray.length > 2) {

                    return ipArray[2];

                }

                if (ipArray.length > 1) {

                    return ipArray[1];

                }
            }

        }

        return "-----------";
    }

    public void manageVersionsHistoryUpdates() {
        String oldVersion = Utilities.getSaveData(activity, Constants.OLD_VERSION);
        String newVersion = Utilities.getSaveData(activity, Constants.NEW_VERSION);
        if (TextUtils.isEmpty(oldVersion)) {
            Utilities.saveData(activity, Constants.OLD_VERSION, Utilities.getAppVersion(activity));
            Utilities.saveData(activity, Constants.NEW_VERSION, Utilities.getAppVersion(activity));
        } else {
            if (newVersion != null) {
                
                Version nVersion = new Version(newVersion);
                Version oVersion = new Version(oldVersion);

                if (!nVersion.equals(oVersion)) {

                    Utilities.saveData(activity, Constants.OLD_VERSION, newVersion);
                    Utilities.saveData(activity, Constants.NEW_VERSION, Utilities.getAppVersion(activity));

                    try {
                        MixPanelHelper.trackUpdateNowEvent(newVersion, Utilities.getAppVersion(activity));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        }


    }

    boolean validateDatabase(){

        ProtocolRepository protocolRepository = new ProtocolRepository();
        protocolRepository.getAllProtocols(new RealmResultCallback<ProtocolTable>() {
            @Override
            public void onSuccess(RealmResults<ProtocolTable> list) {
                if(list!=null) {
                    if (list.size() > 0) {
                        isProtocolValidated = true;
                    }
                }
            }

            @Override
            public void onError(String message) {
                isProtocolValidated= false;
            }
        });

        CountriesRepository countriesRepository = new CountriesRepository();
        countriesRepository.getAllCountries(new RealmResultCallback<CountriesTable>() {
            @Override
            public void onSuccess(RealmResults<CountriesTable> list) {
                if(list!=null) {
                    if (list.size() > 0) {
                        isCountryValidated = true;
                    }
                }
            }

            @Override
            public void onError(String message) {
                isCountryValidated =false;

            }
        });


        CitiesRepository citiesRepository = new CitiesRepository();
        citiesRepository.getAllCities(new RealmResultCallback<CitiesTable>() {
            @Override
            public void onSuccess(RealmResults<CitiesTable> list) {
                if(list!=null) {
                    if (list.size() > 0) {
                        isCityValidated = true;
                    }
                }
            }

            @Override
            public void onError(String message) {
                isCityValidated =false;

            }
        });

        PurposeRepository purposeRepository = new PurposeRepository();
        purposeRepository.getAllPurposes(new RealmResultCallback<PurposeTable>() {
            @Override
            public void onSuccess(RealmResults<PurposeTable> list) {
                if(list!=null) {
                    if (list.size() > 0) {
                        isPurposeValidated = true;
                    }
                }
            }

            @Override
            public void onError(String message) {
                isPurposeValidated = false;
            }
        });

        if(isProtocolValidated && isCountryValidated && isCityValidated && isPurposeValidated){
            return true;
        } else{
            return false;

        }

    }


    boolean validateFailOverDatabase(){

        FailoversRepository failoversRepository = new FailoversRepository();
        failoversRepository.getAllFailovers(new RealmResultCallback<FailoversTable>() {
            @Override
            public void onSuccess(RealmResults<FailoversTable> list) {
                if(list!=null) {
                    if (list.size() > 0) {
                        isFailOverValidated = true;
                    }
                }
            }

            @Override
            public void onError(String message) {
                isFailOverValidated = false;

            }
        });

        return isFailOverValidated;

    }



    ////////////////////////////////////// TV METHODS //////////////////////////////////////

    @Override
    public void launchTvActivityAfterSometime() {
        if(!Utilities.isVPNConnecting(activity)
                && !Utilities.isVPNConnected(activity)) {
            getAllDataDBPopulate(activity, true);
            getIp2Location();
        }else{
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {

                    if(Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)){
                        Intent acc = new Intent(activity, MainTVActivity.class);
                        activity.startActivity(acc);
                        activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                        activity.finish();
                    }else{
                        Intent acc = new Intent(activity, LoginTVActivity.class);
                        activity.startActivity(acc);
                        activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                        activity.finish();
                    }

                }
            }, 4000);

            getIp2Location();
        }

    }

}
