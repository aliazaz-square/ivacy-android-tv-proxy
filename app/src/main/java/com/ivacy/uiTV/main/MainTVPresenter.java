package com.ivacy.uiTV.main;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.core.app.NotificationCompat;

import com.atom.core.models.Protocol;
import com.atom.sdk.android.AtomManager;
import com.atom.sdk.android.ConnectionDetails;
import com.atom.sdk.android.Errors;
import com.atom.sdk.android.VPNCredentials;
import com.atom.sdk.android.VPNProperties;
import com.atom.sdk.android.VPNStateListener;
import com.atom.sdk.android.exceptions.AtomException;
import com.atom.sdk.android.exceptions.AtomValidationException;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.failovers.FailoversRepository;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;
import com.datalayermodule.db.dbModels.protocol.ProtocolRepository;
import com.datalayermodule.db.dbModels.protocol.ProtocolTable;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.StopWatch;
import com.ivacy.common.Utilities;
import com.ivacy.common.animation.RotateAnimation;
import com.ivacy.data.models.SmartConnect;
import com.ivacy.data.retrofitResponses.GuidResponse;
import com.ivacy.data.retrofitResponses.IpToLocationResponse;
import com.ivacy.data.retrofitResponses.PskModel;
import com.ivacy.data.retrofitResponses.SmartConnectResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.databinding.TvActivityMainBinding;
import com.ivacy.databinding.TvContentMainBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.uiTV.splash.SplashTVActivity;

import com.ivacy.common.mixpanel.MixPanelHelper;

import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import de.blinkt.openvpn.core.VpnStatus;
import io.realm.RealmResults;

/**
 * Created by asad on 2/12/18.
 */

public class MainTVPresenter implements MainTVContract.Presenter, VPNStateListener {

    public static MainTVContract.View mView;

    public static TvContentMainBinding binding;
    public static Enum vpnStatus;
    public static boolean disableConnectButton = false;
    Activity activity;
    int loopCount = 0;
    IvacyRepository repository;
    String dataCentersSorted = "";
    boolean isLocationFetched;

    int connectionAttempts=0;
    String sourceISP="";
    String dialedProtocol="";

    boolean isUTCShownToUser= false;
    boolean isDialedWithSelectedProtocol = false;
    boolean isConnectedWithFailOver = false;

    final String CONNECTED_NOTIFICATION_CHANNEL_ID = "connected_notify_001";
    final int CONNECTED_NOTIFICATION_ID = 1001;
    boolean isFailOverExist = false;

    private boolean manualDisconnect = false;
    private boolean connectStatus = false;
    private boolean isDialedWithFailOver = false;

    public MainTVPresenter(MainTVContract.View mView, Activity activity, IvacyRepository repository, TvActivityMainBinding binding) {
        this.mView = mView;
        this.binding = binding.iAppBar.contentMain;
        this.repository = repository;
        this.activity = activity;
        AtomManager.addVPNStateListener(this);
        startRotation();
        String ip = null;

        if (Utilities.isVPNConnected(activity)) {
            ip = AppController.getInstance().getAtomManager().getConnectedIp(activity);
            getLocationFromIp(ip, activity.getString(R.string.lbl_connected));

            if(!ConnectionProfile.getConnectingProfile().isSmartConnectEnabled()){
                binding.iAppBar.contentMain.tvLocation.setText(ConnectionProfile.getConnectingProfile().getCountryName());
            }

        }else{
            showLocalLocation();
            getLocationFromIp(ip, AtomManager.VPNStatus.DISCONNECTED);
        }

    }

    @Override
    public void setupConnectButton() {

        disableConnectButton = false;
        binding.tvTapToConnect.setVisibility(View.VISIBLE);
        binding.tvChronometer.setVisibility(View.GONE);
        binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
        binding.quick.setText(R.string.quick_connect_tv);
        binding.btConnect.setBackgroundResource(R.drawable.ic_connect_button_tv);
        binding.tvConnectingBg.setVisibility(View.GONE);
        vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
        showLocalLocation();
    }

    @Override
    public void setupConnectedButtonState() {
        disableConnectButton = false;
        if (vpnStatus == MainTVActivity.ConnectionButtonState.CONNECTED) {
            MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.CONNECTED;
            binding.tvChronometer.setVisibility(View.VISIBLE);
            binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connected));
            binding.tvTapToConnect.setVisibility(View.GONE);
            binding.quick.setText(R.string.after_connected_message);
            binding.btConnect.setBackgroundResource(R.drawable.ic_connected_button_tv);
            binding.tvConnectingBg.setVisibility(View.GONE);
            showTimer();
        }
    }

    @Override
    public void onConnectClick() {

        if (!Utilities.connection(activity) || !isNetworkConnected()) {
            Utilities.toast(activity, activity.getString(R.string.connect_internet_message));
            return;
        }

        try {
            if (Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)) {
                if (ConnectionProfile.getConnectingProfile().getiIsPremium() == 1) {
                    if (MainTVActivity.connectionButtonState == MainTVActivity.ConnectionButtonState.DISCONNECT) {

                        manualDisconnect = false;
                        resetMixPanelProperties();

                        binding.llCountrySelection.requestFocus();

                        Utilities.saveData(activity, Constants.CONNECT_TIME, Utilities.getCurrentAppTime());
                        Utilities.saveData(activity, Constants.SESSION_ID, UUID.randomUUID().toString());

                        try {
                            MixPanelHelper.trackVpnConnectEvent(ConnectionProfile.getConnectingProfile().getCountryName(), connectionAttempts);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        disableConnectButton = true;
                        connectStatus = true;
                        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISABLE;

                        if (!ConnectionProfile.getConnectingProfile().isSmartConnectEnabled()) {
                            binding.tvTapToConnect.setText(activity.getString(R.string.finding_fastest_server));
                            binding.btConnect.setBackgroundResource(R.drawable.connecting_logo_tv);
                            binding.tvConnectingBg.setVisibility(View.VISIBLE);
                            dataCentersSorted = "[]";
                            generatePSKCall(dataCentersSorted);

                        } else {

                            String smartConnectJson = Utilities.getSaveData(activity, Constants.KEY_SMART_CONNECT_SERVERS);
                            SmartConnectResponse smartConnectResponse = Utilities.getObjectFromGSON(smartConnectJson, SmartConnectResponse.class);
                            if (smartConnectResponse != null) {
                                binding.tvTapToConnect.setText(activity.getString(R.string.finding_fastest_server));
                                binding.btConnect.setBackgroundResource(R.drawable.connecting_logo_tv);
                                binding.tvConnectingBg.setVisibility(View.VISIBLE);
                                List<SmartConnect> smartConnectList = smartConnectResponse.getBody().getSmartConnect();

                                SmartConnect smartConnect = null;

                                for (int i = 0; i < smartConnectList.size(); i++) {
                                    if (smartConnectList.get(i).getProtocol_number() == ConnectionProfile.getConnectingProfile().getProtocolNumber1()) {
                                        smartConnect = smartConnectList.get(i);
                                    }
                                }

                                if (smartConnect != null) {
                                    Log.e("smartConnect", smartConnect.getDns());
                                    ConnectionProfile.getConnectingProfile().setProtocolSwitchNumber(smartConnect.getProtocol_switch().getProtocolNumber());
                                    startDialingSmartConnect(smartConnect, ConnectionProfile.getConnectingProfile().getProtocolNumber1());
                                }else{
                                    for (int i = 0; i < smartConnectList.size(); i++) {
                                        if (smartConnectList.get(i).getProtocol_switch().getProtocolNumber() == ConnectionProfile.getConnectingProfile().getProtocolNumber1()) {
                                            smartConnect = smartConnectList.get(i);
                                        }
                                    }

                                    if (smartConnect != null) {
                                        Log.e("smartConnect", smartConnect.getDns());
                                        ConnectionProfile.getConnectingProfile().setProtocolSwitchNumber(smartConnect.getProtocol_switch().getProtocolNumber());
                                        startDialingSmartConnect(smartConnect, smartConnect.getProtocol_switch().getProtocolNumber());
                                    }

                                }

                            }
                        }

                    } else if (MainTVActivity.connectionButtonState == MainTVActivity.ConnectionButtonState.CONNECTED) {

                        if (!disableConnectButton) {
                            binding.tvChronometer.setVisibility(View.GONE);
                            manualDisconnect = true;
                            connectStatus = false;
                            AppController.getInstance().getAtomManager().disconnect(activity);
                            disconnectButton();
                        }
                    } else if (MainTVActivity.connectionButtonState == MainTVActivity.ConnectionButtonState.CONNECTING) {

                        if (!disableConnectButton) {
                            binding.tvChronometer.setVisibility(View.GONE);
                            manualDisconnect = true;
                            connectStatus = false;
                            AppController.getInstance().getAtomManager().cancel(activity);
                            disconnectButton();
                        }
                    }
                } else {
                    Utilities.showSnackBarMultiline(activity, activity.getString(R.string.non_premium_user_message));
                    /*Intent intent = new Intent(activity, PricingActivity.class);
                    activity.startActivity(intent);
                    activity.overridePendingTransition(R.anim.enter, R.anim.exit);*/
                }
            } else {
                /*Intent intent = new Intent(activity, LoginTVActivity.class);
                activity.startActivity(intent);
                activity.overridePendingTransition(R.anim.enter, R.anim.exit);*/

            }
        } catch (Exception e) {

        }
    }


    @Override
    public void generatePSKCall(String dataCenters) {
        HashMap<String, String> params = new HashMap<>();

        if (ConnectionProfile.getConnectingProfile().getPurposeId() > 0) {
            Log.e("PRM_PURPOSE_ID", ConnectionProfile.getConnectingProfile().getPurposeId() + "");
            params.put(RemoteDataSource.PRM_PURPOSE_ID, String.valueOf(ConnectionProfile.getConnectingProfile().getPurposeId()));
        }

        if (ConnectionProfile.getConnectingProfile().getChannelId() > 0) {
            Log.e("PRM_CHANNEL_ID", ConnectionProfile.getConnectingProfile().getChannelId() + "");
            params.put(RemoteDataSource.PRM_CHANNEL_ID, String.valueOf(ConnectionProfile.getConnectingProfile().getChannelId()));
        }

        if (ConnectionProfile.getConnectingProfile().getCityId() > 0) {
            Log.e("PRM_CITY_ID", ConnectionProfile.getConnectingProfile().getCityId() + "");
            params.put(RemoteDataSource.PRM_CITY_ID, String.valueOf(ConnectionProfile.getConnectingProfile().getCityId()));
        }

        if (ConnectionProfile.getConnectingProfile().getCountryId() > 0) {
            Log.e("PRM_COUNTRY_ID", ConnectionProfile.getConnectingProfile().getCountryId() + "");
            params.put(RemoteDataSource.PRM_COUNTRY_ID, String.valueOf(ConnectionProfile.getConnectingProfile().getCountryId()));
        }

        params.put(RemoteDataSource.PRM_CLIENT_ID, ConnectionProfile.getConnectingProfile().getClientId());
        params.put(RemoteDataSource.PRM_GUID, ConnectionProfile.getConnectingProfile().getsGUID());
        params.put(RemoteDataSource.PRM_PROTOCOL_NUMBER_1, String.valueOf(ConnectionProfile.getConnectingProfile().getProtocolNumber1()));
        ConnectionProfile.getConnectingProfile().setProtocolNumber3(ConnectionProfile.getConnectingProfile().getProtocolNumber1());

//        if (ConnectionProfile.getConnectingProfile().getProtocolNumber1() == ProtocolType.TCP) {
//            ConnectionProfile.getConnectingProfile().setProtocolNumber2(ProtocolType.UDP);
//        }
//
//        if (ConnectionProfile.getConnectingProfile().getProtocolNumber1() == ProtocolType.UDP) {
//            ConnectionProfile.getConnectingProfile().setProtocolNumber2(ProtocolType.TCP);
//        }

        params.put(RemoteDataSource.PRM_PROTOCOL_NUMBER_2, String.valueOf(ConnectionProfile.getConnectingProfile().getProtocolNumber2()));
        params.put(RemoteDataSource.PRM_PROTOCOL_NUMBER_3, String.valueOf(ConnectionProfile.getConnectingProfile().getProtocolNumber3()));
        params.put(RemoteDataSource.PRM_EMAIL, ConnectionProfile.getConnectingProfile().getEmail());

        if (ConnectionProfile.getConnectingProfile().isSmartTorrentingEnabled()) {
            if (ConnectionProfile.getConnectingProfile().getAdvanceFeatureJSON() != null) {
                params.put(RemoteDataSource.PRM_EXTRAS, ConnectionProfile.getConnectingProfile().getAdvanceFeatureJSON());
            }
        }

        repository.generatePSK(params, new GeneralCallback<PskModel>() {
            @Override
            public void onSuccess(PskModel responseObject) {

                Log.v("responseObject", responseObject.toString());
                //responseObject.setPsk("jahdsahhdsajhkjas8729");
                if (!TextUtils.isEmpty(responseObject.getPsk())) {

                    VPNProperties.Builder vpnPropertiesBuilder = null;
                    try {
                            vpnPropertiesBuilder = new VPNProperties.Builder(responseObject.getPsk());

                        /*if (ConnectionProfile.getConnectingProfile().isSplitTunnelingEnabled()) {
                            if (MainTActivity.selectedApps.size() > 0) {
                                String[] packagesArray = new String[MainActivity.selectedApps.size()];
                                packagesArray = MainActivity.selectedApps.toArray(packagesArray);

                                vpnPropertiesBuilder.withSplitTunneling(packagesArray);
                            }
                        }*/

                        /*if (ConnectionProfile.getConnectingProfile().isMultiPortEnabled()) {
                            if (ConnectionProfile.getConnectingProfile().isAutomaticPortEnabled()) {
                                vpnPropertiesBuilder.withAutomaticPort();
                            } else {
                                vpnPropertiesBuilder.withManualPort(ConnectionProfile.getConnectingProfile().getCustomPort());
                            }
                        }*/

                        if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNUserName()) && !TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNPassword())) {
                            AppController.getInstance().getAtomManager().setVPNCredentials(new VPNCredentials(responseObject.getVpnUsername(), responseObject.getVpnPassword()));
                            AppController.getInstance().getAtomManager().connect(activity, vpnPropertiesBuilder.build());
                        } else {
                            try {
                                showUtcToUser(activity, activity.getString(R.string.general_error_message));
                                MixPanelHelper.trackVpnErrorEvent(0, "VPN Credentials are empty", null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            onDisconnected(false);
                        }
                    } catch (AtomValidationException e) {
                        e.printStackTrace();
                        try {
                            showUtcToUser(activity, activity.getString(R.string.general_error_message));
                            MixPanelHelper.trackVpnErrorEvent(0, e.getMessage(), null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (JSONException ex) {
                            ex.printStackTrace();
                        }

                        onDisconnected(false);
                    }
                } else {

                    try {
                        showUtcToUser(activity, activity.getString(R.string.general_error_message));
                        MixPanelHelper.trackVpnErrorEvent(0, "PSK is empty", null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                    } catch (JSONException ex) {
                        ex.printStackTrace();
                    }

                    onDisconnected(false);
                }


            }

            public void onError(String message) {

//                disableConnectButton = false;
//                activity.runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//
//                        vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
//                        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
//                        binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
//                        binding.animationView.cancelAnimation();
//                        setupConnectButton();
//                        showLocalLocation();
//                    }
//                });

                if (!isConnectedWithFailOver && isFailOverExist()) {

                    if (!TextUtils.isEmpty(message)) {
                        try {
                            isUTCShownToUser = false;
                            MixPanelHelper.trackVpnErrorEvent(0, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    } else {
                        try {
                            isUTCShownToUser = false;
                            MixPanelHelper.trackVpnErrorEvent(0, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    connectionAttempts++;
                    setupFailOverConnection();

                } else {
                    try {
                        isUTCShownToUser = true;
                        showUtcToUser(activity, activity.getString(R.string.general_error_message));
                        MixPanelHelper.trackVpnErrorEvent(0, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }

            }

            @Override
            public void onError(int code, String message) {
                // 326 User disabled
                // 325 User expired
                if (code == 326 || code == 325) {
                    try {
                        isUTCShownToUser = true;
                        showUtcToUser(activity, message);
                        MixPanelHelper.trackVpnErrorEvent(code, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            disableConnectButton = false;
                            vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                            binding.tvTapToConnect.setVisibility(View.VISIBLE);
                            binding.tvChronometer.setVisibility(View.GONE);
                            MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
                            binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                            binding.quick.setText(R.string.quick_connect_tv);
                            binding.btConnect.setBackgroundResource(R.drawable.ic_connect_button_tv);
                            binding.tvConnectingBg.setVisibility(View.GONE);
                            setupConnectButton();
                            showLocalLocation();
                        }
                    });
                } else {
                    if (!isConnectedWithFailOver && isFailOverExist()) {

                        if (!TextUtils.isEmpty(message)) {
                            try {
                                isUTCShownToUser = false;
                                MixPanelHelper.trackVpnErrorEvent(0, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                        } else {
                            try {
                                isUTCShownToUser = false;
                                MixPanelHelper.trackVpnErrorEvent(0, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }

                        connectionAttempts++;
                        setupFailOverConnection();

                    } else {
                        try {
                            isUTCShownToUser = true;
                            showUtcToUser(activity, activity.getString(R.string.general_error_message));
                            MixPanelHelper.trackVpnErrorEvent(0, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }
                }
            }

            @Override
            public void onNetworkError(String message) {

//                disableConnectButton = false;
//
//                Log.e("generatePSKCall Network", "exception");
//                activity.runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
//                        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
//                        binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
//                        binding.animationView.cancelAnimation();
//                        setupConnectButton();
//                        showLocalLocation();
//                    }
//                });

                if (!isConnectedWithFailOver && isFailOverExist()) {

                    if (!TextUtils.isEmpty(message)) {
                        try {
                            isUTCShownToUser = false;
                            MixPanelHelper.trackVpnErrorEvent(0, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    } else {
                        try {
                            isUTCShownToUser = false;
                            MixPanelHelper.trackVpnErrorEvent(0, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    connectionAttempts++;

                    setupFailOverConnection();

                } else {
                    try {
                        isUTCShownToUser = true;
                        showUtcToUser(activity, activity.getString(R.string.general_error_message));
                        MixPanelHelper.trackVpnErrorEvent(0, message, null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }


            }
        });
    }

    @Override
    public void disconnectButton() {
        setupConnectButton();
        isLocationFetched = false;
    }

    @Override
    public void onConnected() {
        Log.e("state", "connected");


        try {
            Utilities.saveBoolean(activity, Constants.CONN_MADE_CHECK, true);

            disableConnectButton = false;

            //stopIksIfEnabled();

            if (vpnStatus == MainTVActivity.ConnectionButtonState.CONNECTING) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        vpnStatus = MainTVActivity.ConnectionButtonState.CONNECTED;
                        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.CONNECTED;
                        showConnectedLocationFromLocal();
                        binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connected));
                        binding.quick.setText(R.string.after_connected_message);
                        binding.tvChronometer.setVisibility(View.VISIBLE);
                        binding.tvTapToConnect.setVisibility(View.GONE);
                        binding.btConnect.setBackgroundResource(R.drawable.ic_connected_button_tv);
                        binding.tvConnectingBg.setVisibility(View.GONE);
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                getLocationFromIp(getConnectedIp(), AtomManager.VPNStatus.CONNECTING);
                            }
                        }, 2000);
                        showTimer();
                    }
                });


            } else {

                MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.CONNECTED;
                vpnStatus = MainTVActivity.ConnectionButtonState.CONNECTED;
                showConnectedLocationFromLocal();

                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        //Do something after 100ms
                        connectedButtonAnimation();

                        binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connected));
                        binding.quick.setText(R.string.after_connected_message);
                        binding.tvChronometer.setVisibility(View.VISIBLE);
                        binding.tvTapToConnect.setVisibility(View.GONE);
                        binding.btConnect.setBackgroundResource(R.drawable.ic_connected_button_tv);
                        binding.tvConnectingBg.setVisibility(View.GONE);
                        getLocationFromIp(getConnectedIp(), activity.getString(R.string.lbl_connected));
                    }
                }, 2000);
                showTimer();
            }


            sendConnectedNotification(activity, ConnectionProfile.getConnectingProfile().getCountryName());


        } catch (Exception e) {
            e.printStackTrace();
        }

        if (Utilities.getSavedInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT) >= 0) {
            Utilities.saveInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT, Utilities.getSavedInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT) + 1);
        }

        /*if (FeedbackPolicyResponse.getInstance(activity) != null) {
            int duration = 0;
            try {
                duration = FeedbackPolicyResponse.getInstance(activity).getBody().getPolicy().get(0).getDuration();
            } catch (Exception e) {

            } finally {
                if (Utilities.getSavedInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT) == duration && duration > 0) {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            RatingDialog ratingDialog = new RatingDialog(activity);
                            ratingDialog.show();
                        }
                    });
                }

            }
        }*/


    }

    @Override
    public void onConnected(ConnectionDetails connectionDetails) {

    }

    @Override
    public void onConnecting() {
        try {
            if (!ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Smart Connect")) {
                disableConnectButton = false;
            }

            Log.e("state", "connecting");

            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    //binding.tvChronometer.setVisibility(View.INVISIBLE);
                    vpnStatus = MainTVActivity.ConnectionButtonState.CONNECTING;
                    binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connecting));
                    binding.btConnect.setBackgroundResource(R.drawable.connecting_logo_tv);
                    binding.tvConnectingBg.setVisibility(View.VISIBLE);
                    MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.CONNECTING;
                }
            });

            Log.e("hostname", AppController.getInstance().getAtomManager().getLastDialedHost() + "");
        } catch (Exception e) {

        }

    }

    @Override
    public void onRedialing(AtomException e, ConnectionDetails connectionDetails) {
        String vpnErrorMessage = e.getMessage();
        int errorCode = e.getCode();
        String exception = e.toString();
        try {
            Log.e("connectionAttempts", connectionAttempts + "");
            MixPanelHelper.trackVpnErrorEvent(errorCode, vpnErrorMessage, exception, connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
        } catch (JSONException ex) {
            ex.printStackTrace();
        }

        connectionAttempts++;

    }

    @Override
    public void onDialError(AtomException e, final ConnectionDetails connectionDetails) {

        final String vpnErrorMessage = e.getMessage();
        final int errorCode = e.getCode();
        final String exception = e.toString();

        try {
            Log.e("state", vpnErrorMessage + " : " + errorCode + " : " + exception);

            Log.e("state", e.getMessage() + " : " + e.getCode() + " : " + e.getLocalizedMessage());

            if (errorCode == Errors._5059 || errorCode == Errors._5060) {


                String message = "";
                if (errorCode == Errors._5059) {
                    message = Errors.getErrorMessage(Errors._5059);
                }

                if (errorCode == Errors._5060) {
                    message = Errors.getErrorMessage(Errors._5060);
                }

                try {
                    Log.e("connectionAttempts", connectionAttempts + "");
                    showUtcToUser(activity, message);
                    MixPanelHelper.trackVpnErrorEvent(errorCode, vpnErrorMessage, exception, connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                } catch (JSONException ex) {
                    ex.printStackTrace();
                }

                connectionAttempts++;

                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        disableConnectButton = false;
                        vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                        binding.tvTapToConnect.setVisibility(View.VISIBLE);
                        binding.tvChronometer.setVisibility(View.GONE);
                        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
                        binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                        binding.quick.setText(R.string.quick_connect_tv);
                        binding.btConnect.setBackgroundResource(R.drawable.ic_connect_button_tv);
                        binding.tvConnectingBg.setVisibility(View.GONE);
                        setupConnectButton();
                        showLocalLocation();
                    }
                });

            } else if (errorCode == Errors._5038) {

                try {
                    Log.e("connectionAttempts", connectionAttempts + "");
                    showUtcToUser(activity, activity.getString(R.string.general_error_message));
                    MixPanelHelper.trackVpnErrorEvent(errorCode, vpnErrorMessage, exception, connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                } catch (JSONException ex) {
                    ex.printStackTrace();
                }

                connectionAttempts++;

                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        disableConnectButton = false;
                        vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                        binding.tvTapToConnect.setVisibility(View.VISIBLE);
                        binding.tvChronometer.setVisibility(View.GONE);
                        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
                        binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                        binding.quick.setText(R.string.quick_connect_tv);
                        binding.btConnect.setBackgroundResource(R.drawable.ic_connect_button_tv);
                        binding.tvConnectingBg.setVisibility(View.GONE);
                        setupConnectButton();
                        showLocalLocation();
                    }
                });

                repository.verifyGuid(ConnectionProfile.getConnectingProfile().getsGUID(), null,
                        new GeneralCallback<GuidResponse>() {
                            @Override
                            public void onSuccess(GuidResponse responseObject) {
                                if (!responseObject.getBody().getVerified()) {
                                    Utilities.saveBoolean(activity
                                            , Constants.LOGIN_CHK
                                            , false);

                                    try {
                                        SharedPreferences sp = activity.getApplicationContext().getSharedPreferences(activity.getPackageName(),
                                                Context.MODE_PRIVATE);
                                        sp.edit().remove(Constants.CLIENT_ID).apply();
                                    } catch (Exception e) {

                                    }

                                    Intent acc = new Intent(activity, SplashTVActivity.class);
                                    activity.startActivity(acc);
                                    activity.overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
                                    activity.finish();
                                }
                            }

                            @Override
                            public void onError(String message) {

                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                                        binding.tvTapToConnect.setVisibility(View.VISIBLE);
                                        binding.tvChronometer.setVisibility(View.GONE);
                                        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
                                        binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                                        binding.quick.setText(R.string.quick_connect_tv);
                                        binding.btConnect.setBackgroundResource(R.drawable.ic_connect_button_tv);
                                        binding.tvConnectingBg.setVisibility(View.GONE);
                                        setupConnectButton();
                                        showLocalLocation();
                                    }
                                });

                            }

                            @Override
                            public void onError(int code, String message) {

                            }

                            @Override
                            public void onNetworkError(String message) {

                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                                        binding.tvTapToConnect.setVisibility(View.VISIBLE);
                                        binding.tvChronometer.setVisibility(View.GONE);
                                        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
                                        binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                                        binding.quick.setText(R.string.quick_connect_tv);
                                        binding.btConnect.setBackgroundResource(R.drawable.ic_connect_button_tv);
                                        binding.tvConnectingBg.setVisibility(View.GONE);
                                        setupConnectButton();
                                        showLocalLocation();
                                    }
                                });

                            }
                        });
            } else if (errorCode != Errors._5039) {

                if (ConnectionProfile.getConnectingProfile().isSmartConnectEnabled()) {

                    if (connectionAttempts <= 2) {
                        try {
                            Log.e("onDial Error", connectionAttempts + "");
                            MixPanelHelper.trackVpnErrorEvent(errorCode, vpnErrorMessage, exception, connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (JSONException ex) {
                            ex.printStackTrace();
                        }

                        connectionAttempts++;

                        String smartConnectJson = Utilities.getSaveData(activity, Constants.KEY_SMART_CONNECT_SERVERS);
                        SmartConnectResponse smartConnectResponse = Utilities.getObjectFromGSON(smartConnectJson, SmartConnectResponse.class);
                        if (smartConnectResponse != null) {

                            List<SmartConnect> smartConnectList = smartConnectResponse.getBody().getSmartConnect();

                            SmartConnect smartConnect = null;

                            for (int i = 0; i < smartConnectList.size(); i++) {
                                if (smartConnectList.get(i).getProtocol_number() == ConnectionProfile.getConnectingProfile().getProtocolSwitchNumber()) {
                                    smartConnect = smartConnectList.get(i);
                                }
                            }

                            if (smartConnect != null) {
                                Log.e("smartConnect", smartConnect.getDns());
                                startDialingSmartConnect(smartConnect, ConnectionProfile.getConnectingProfile().getProtocolSwitchNumber());
                            }

                        }
                    } else {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                disableConnectButton = false;
                                vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                                binding.tvTapToConnect.setVisibility(View.VISIBLE);
                                binding.tvChronometer.setVisibility(View.GONE);
                                MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
                                binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                                binding.quick.setText(R.string.quick_connect_tv);
                                binding.btConnect.setBackgroundResource(R.drawable.ic_connect_button_tv);
                                binding.tvConnectingBg.setVisibility(View.GONE);
                                setupConnectButton();
                                showLocalLocation();
                            }
                        });
                    }
                } else {

                    if (!isConnectedWithFailOver && isFailOverExist()) {

                        try {
                            Log.e("connectionAttempts", connectionAttempts + "");
                            MixPanelHelper.trackVpnErrorEvent(errorCode, vpnErrorMessage, exception, connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (JSONException ex) {
                            ex.printStackTrace();
                        }

                        connectionAttempts++;

                        setupFailOverConnection();

                    } else {

                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {

                                try {
                                    Log.e("connectionAttempts", connectionAttempts + "");
                                    showUtcToUser(activity, activity.getString(R.string.general_error_message));
                                    MixPanelHelper.trackVpnErrorEvent(errorCode, vpnErrorMessage, exception, connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                                connectionAttempts++;
                                onDisconnected(false);
                            }
                        });
                    }

                }

            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void onDisconnected(boolean isCancelled) {

        try {

            StopWatch.getStopWatch().stop();
            StopWatch.getStopWatch().removeListener();

            resetMixPanelProperties();

            connectStatus = false;

            if (disableConnectButton) {
                vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
                disableConnectButton = false;
                setupConnectButton();
                return;

            }
            disableConnectButton = false;

            Log.e("state", "onDisconnected");
            Log.e("isCancelled", isCancelled + "");

            if (!manualDisconnect) {
                //startIKSIfEnable();
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        //binding.tvChronometer.setVisibility(View.INVISIBLE);
                        setupConnectButton();
                    }
                });
            } else {
                //stopIksIfEnabled();
            }

            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    //binding.tvChronometer.setVisibility(View.INVISIBLE);
                    vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                    MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
                    binding.tvTapToConnect.setVisibility(View.VISIBLE);
                    binding.tvChronometer.setVisibility(View.GONE);
                    binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                    binding.quick.setText(R.string.quick_connect_tv);
                    binding.btConnect.setBackgroundResource(R.drawable.ic_connect_button_tv);
                    binding.tvConnectingBg.setVisibility(View.GONE);
                    showLocalLocation();
                }
            });

            isLocationFetched = false;


            if (isCancelled) {
                try {
                    MixPanelHelper.trackVPNConnectionCancelledEvent();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    MixPanelHelper.trackVpnDisconnectedEvent(manualDisconnect
                            , Utilities.getTwoDateAndTimesDiff(
                                    Utilities.getSaveData(activity
                                            , Constants.CONNECT_TIME), Utilities.getCurrentAppTime()));
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            if (Utilities.getSavedBoolean(activity, Constants.LOG_OUT_USER_FROM_APP)) {
                logOutUser();
            }

        } catch (Exception e) {

        }
    }

    @Override
    public void onDisconnected(ConnectionDetails connectionDetails) {

    }


    @Override
    public void onStateChange(String state) {


        Log.d("state", state);

        try {
            if (!isNetworkConnected()) {
                if (connectStatus) {
                    //startIKSIfEnable();
                    AppController.getInstance().getAtomManager().disconnect(activity);
                    //onDisconnected(false);
                }

            }

            if (state.equals("")) {
                onDisconnected(false);
            }
        } catch (Exception ex) {

        }

//        if(!manualDisconnect){
//            startIKSIfEnable();
//            activity.runOnUiThread(new Runnable() {
//                @Override
//                public void run() {
//                    binding.animationView.cancelAnimation();
//                    setupConnectButton();
//                }
//            });
//        }
    }

    @Override
    public void onPacketsTransmitted(String s, String s1) {

    }

    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) AppController.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            if (cm.getActiveNetworkInfo() != null)
                return true;
        }
        return false;
    }

    @Override
    public void getLocationFromIp(final String ip, final String callFrom) {
        repository.getLocationFromIP(ip, new GeneralCallback<IpToLocationResponse>() {
            @Override
            public void onSuccess(IpToLocationResponse responseObject) {
                Utilities.saveData(activity, Constants.ISO_CODE, responseObject.getIso2());
                if (Utilities.isVPNConnected(activity)) {
                    if (callFrom.equalsIgnoreCase(AtomManager.VPNStatus.CONNECTED)) {
                        try {
                            Utilities.saveObject(activity, Constants.CONNECTED_LOCATION, responseObject.getCountry());
                            showConnectedLocation();
                            isLocationFetched = true;

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }else if (callFrom.equalsIgnoreCase(AtomManager.VPNStatus.CONNECTING)) {
                        try {
                            Utilities.saveObject(activity, Constants.CONNECTED_LOCATION, responseObject.getCountry());
                            showConnectedLocation();
                            isLocationFetched = true;

                            //Gson gson = new Gson();
                            String localLocation = Utilities.getObject(activity, Constants.CONNECTED_LOCATION);
                            //IpToLocationResponse locationObj = gson.fromJson(localLocation, IpToLocationResponse.class);
                            MixPanelHelper.trackVpnConnectedEvent(
                                    ConnectionProfile.getConnectingProfile().getCountryName(), localLocation.replace("\"", ""), Utilities.getTwoDateAndTimesDiff(Utilities.getSaveData(activity
                                            , Constants.CONNECT_TIME), Utilities.getCurrentAppTime()), isConnectedWithFailOver, connectionAttempts, sourceISP, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }


                } else {
                    if (callFrom.equalsIgnoreCase(AtomManager.VPNStatus.DISCONNECTED)) {
                        try {
                            //Utilities.saveData(activity, Constants.BEFORE_IP, responseObject.getIp());
                            Utilities.saveObject(activity, Constants.LOCAL_LOCATION, responseObject.getCountry());
                            Utilities.saveData(activity, Constants.BEFORE_SOURCE_ISP, responseObject.getIsp());

                            showLocalLocation();
                            isLocationFetched = false;
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                }

            }

            @Override
            public void onError(String message) {

            }

            @Override
            public void onError(int code, String message) {

            }

            @Override
            public void onNetworkError(String message) {
                getLocationFromIp(ip, callFrom);
            }
        });
    }

    @Override
    public String getConnectedIp() {
        String status = VpnStatus.getLastCleanLogMessage(activity);
        if (status != null && !TextUtils.isEmpty(status)) {
            String statusArray[] = status.split(":");
            if (statusArray.length > 1) {
                String ipArray[] = statusArray[1].split(",");

                if (ipArray.length > 1) {

                    return ipArray[1];

                }
            }

        }

        return "-----------";
    }


    @Override
    public void showLocalLocation() {
        String localLocation = Utilities.getObject(activity, Constants.LOCAL_LOCATION);
        //IpToLocationResponse locationObj = gson.fromJson(localLocation, IpToLocationResponse.class);
        if (localLocation != null) {
            //String location = "";
//            if (!TextUtils.isEmpty(locationObj.getCity())) {
//                location = locationObj.getCity() + ", ";
//            }

            if (!TextUtils.isEmpty(localLocation)) {
                binding.tvLocation.setText(localLocation.replace("\"", ""));
            }

            //binding.tvIpLocation.setText(locationObj.getIp());
        }

    }

    @Override
    public void showConnectedLocation() {
        //Gson gson = new Gson();
        String localLocation = Utilities.getObject(activity, Constants.CONNECTED_LOCATION);
        //IpToLocationResponse locationObj = gson.fromJson(localLocation, IpToLocationResponse.class);
        if (localLocation != null) {
            //String location = "";
//            if (!TextUtils.isEmpty(locationObj.getCity())) {
//                location = locationObj.getCity() + ", ";
//            }

            if (!TextUtils.isEmpty(localLocation)) {
                binding.tvLocation.setText(localLocation.replace("\"", ""));
            }



            //startTextAnimation();


        }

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
            SharedPreferences sp = activity.getSharedPreferences(activity.getPackageName(),
                    Context.MODE_PRIVATE);
            sp.edit().remove(Constants.CLIENT_ID).apply();
            sp.edit().remove(RemoteDataSource.PRM_TIME_STAMP).apply();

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
            ConnectionProfile.getConnectingProfile().setSelectedServerType("Smart Connect");

        } catch (Exception e) {
            com.ivacy.common.logger.Log.e("exception", e.toString());
        }

        Intent login = new Intent(activity, SplashTVActivity.class);
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(login);

    }

    @Override
    public void disconnectVPN() {
        binding.tvChronometer.setVisibility(View.GONE);
        manualDisconnect = true;
        connectStatus = false;
        AppController.getInstance().getAtomManager().cancel(activity);
        disconnectButton();
    }

    private void connectedButtonAnimation() {
        if (vpnStatus == MainTVActivity.ConnectionButtonState.CONNECTED) {
            MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.CONNECTED;

            if (!isLocationFetched) {
                if (Utilities.isVPNConnected(activity)) {
                    getLocationFromIp(getConnectedIp(), activity.getString(R.string.lbl_connected));
                }
            }

        }
    }

    @Override
    public void getSmartConnectServers() {
        repository.getSmartConnect(null, new GeneralCallback<SmartConnectResponse>() {
            @Override
            public void onSuccess(SmartConnectResponse responseObject) {
                Utilities.saveObject(activity, Constants.KEY_SMART_CONNECT_SERVERS, responseObject);

                List<SmartConnect> smartConnectList = responseObject.getBody().getSmartConnect();

                SmartConnect smartConnect = null;

                for (int i = 0; i < smartConnectList.size(); i++) {
                    if (smartConnectList.get(i).getProtocol_number() == ConnectionProfile.getConnectingProfile().getProtocolNumber1()) {
                        smartConnect = smartConnectList.get(i);
                    }
                }

                if (smartConnect != null) {
                    Log.e("smartConnect", smartConnect.getDns());
                }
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

    private void showConnectedLocationFromLocal() {

        if (ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Smart Connect")) {
            binding.tvLocation.setText(activity.getString(R.string.anonymous));
        } else {
            binding.tvLocation.setText(ConnectionProfile.getConnectingProfile().getCountryName());
        }

    }


    public void startDialingSmartConnect(SmartConnect smartConnect, int protocol_number) {

        ProtocolRepository protocolRepository = new ProtocolRepository();
        final SmartConnect finalSmartConnect = smartConnect;
        protocolRepository.getProtocolByNumber(String.valueOf(protocol_number), new com.datalayermodule.db.callbacks.GeneralCallback<ProtocolTable>() {
            @Override
            public void onSuccess(ProtocolTable responseObject) {

                Protocol protocol1 = new Protocol();
                protocol1.setProtocol(responseObject.getName());
                protocol1.setName(responseObject.getName());
                /*boolean multiPortSupport = false;

                if (finalSmartConnect.getMultiport() == 1) {
                    multiPortSupport = true;
                } else {
                    multiPortSupport = false;
                }*/
                VPNProperties.Builder vpnPropertiesBuilder = null;
                try {
                    vpnPropertiesBuilder = new VPNProperties.Builder( finalSmartConnect.getDns(),protocol1);
                } catch (AtomValidationException e) {
                    e.printStackTrace();
                }
                /*if (ConnectionProfile.getConnectingProfile().isSplitTunnelingEnabled()) {
                    if (MainActivity.selectedApps.size() > 0) {
                        String[] packagesArray = new String[MainActivity.selectedApps.size()];
                        packagesArray = MainActivity.selectedApps.toArray(packagesArray);

                        vpnPropertiesBuilder.withSplitTunneling(packagesArray);
                    }
                }*/

                /*if (multiPortSupport) {
                    vpnPropertiesBuilder.withAutomaticPort();
                }*/

                if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNUserName()) && !TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNPassword())) {
                    AppController.getInstance().getAtomManager().setVPNCredentials(new VPNCredentials(ConnectionProfile.getConnectingProfile().getsVPNUserName(), ConnectionProfile.getConnectingProfile().getsVPNPassword()));
                    AppController.getInstance().getAtomManager().connect(activity, vpnPropertiesBuilder.build());

                    final Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            disableConnectButton = false;
                        }
                    }, 10000);
                } else {

                    try {
                        showUtcToUser(activity, activity.getString(R.string.general_error_message));
                        MixPanelHelper.trackVpnErrorEvent(0, "VPN Credentials are empty", null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    onDisconnected(false);


                }
            }

            @Override
            public void onError(String message) {

                try {
                    showUtcToUser(activity, activity.getString(R.string.general_error_message));
                    MixPanelHelper.trackVpnErrorEvent(0, "Exception getting fastest smart connect server", null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                onDisconnected(false);

            }
        });

    }


    public void startDialingWithFailOver(final String dns, int protocol_number) {

        ProtocolRepository protocolRepository = new ProtocolRepository();
        protocolRepository.getProtocolByNumber(String.valueOf(protocol_number), new com.datalayermodule.db.callbacks.GeneralCallback<ProtocolTable>() {
            @Override
            public void onSuccess(ProtocolTable responseObject) {



                Protocol protocol1 = new Protocol();
                protocol1.setProtocol(responseObject.getName());
                protocol1.setName(responseObject.getName());
                //boolean multiPortSupport = false;

                /*if (ConnectionProfile.getConnectingProfile().isMultiPortEnabled()) {
                    multiPortSupport = true;
                } else {
                    multiPortSupport = false;
                }*/
                VPNProperties.Builder vpnPropertiesBuilder = null;
                try {
                    vpnPropertiesBuilder = new VPNProperties.Builder(dns,protocol1 );
                } catch (AtomValidationException e) {
                    e.printStackTrace();
                }
                /*if (ConnectionProfile.getConnectingProfile().isSplitTunnelingEnabled()) {
                    if (MainActivity.selectedApps.size() > 0) {
                        String[] packagesArray = new String[MainActivity.selectedApps.size()];
                        packagesArray = MainActivity.selectedApps.toArray(packagesArray);

                        vpnPropertiesBuilder.withSplitTunneling(packagesArray);
                    }
                }*/

                /*if (multiPortSupport) {
                    vpnPropertiesBuilder.withAutomaticPort();
                }*/

                if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNUserName()) && !TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNPassword())) {
                    AppController.getInstance().getAtomManager().setVPNCredentials(new VPNCredentials(ConnectionProfile.getConnectingProfile().getsVPNUserName(), ConnectionProfile.getConnectingProfile().getsVPNPassword()));
                    AppController.getInstance().getAtomManager().connect(activity, vpnPropertiesBuilder.build());
                    isDialedWithFailOver = true;
                    isConnectedWithFailOver = true;
                    final Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            disableConnectButton = false;
                        }
                    }, 10000);
                } else {
                    Log.e("disable", disableConnectButton + "");

                    try {
                        showUtcToUser(activity, activity.getString(R.string.general_error_message));
                        MixPanelHelper.trackVpnErrorEvent(0, "VPN Credentials are empty", null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    onDisconnected(false);

                }
            }

            @Override
            public void onError(String message) {
                try {
                    showUtcToUser(activity, activity.getString(R.string.general_error_message));
                    MixPanelHelper.trackVpnErrorEvent(0, "Exception getting fastest smart connect server", null, connectionAttempts, isUTCShownToUser, sourceISP, null, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                onDisconnected(false);

            }
        });

    }



    private void setupFailOverConnection(){

        ConnectionProfile.getConnectingProfile().setSelectedServerType("Purpose");

        if(ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Purpose")) {

            FailoversRepository failoversRepository = new FailoversRepository();
            failoversRepository.getAllFailoversByPurposeAndProtocol(String.valueOf(ConnectionProfile.getConnectingProfile().getCountryId()), String.valueOf(ConnectionProfile.getConnectingProfile().getProtocolId()), new RealmResultCallback<FailoversTable>() {
                @Override
                public void onSuccess(RealmResults<FailoversTable> list) {
                    if (list != null) {
                        if(list.size()>0) {
                            if (list.get(0).getFailover() != null) {
                                Log.e("failover", list.get(0).getFailover());

                                startDialingWithFailOver(list.get(0).getFailover(), ConnectionProfile.getConnectingProfile().getProtocolNumber1());
                            }
                        }else {
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    //startIKSIfEnable();
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
//                                                if (!TextUtils.isEmpty(exception)) {
//                                                    Utilities.showSnackBarSingleline(activity, exception);
//                                                }

                                            showLocalLocation();
                                            onDisconnected(false);
                                        }
                                    });
                                }
                            });
                        }
                    }

                }

                @Override
                public void onError(String message) {

                }
            });

        }

    }


    public void sendConnectedNotification(final Context context, String connectedTo) {

        if(ConnectionProfile.getConnectingProfile().isSmartConnectEnabled()) {
            connectedTo = "Smart Connect";
        }

        NotificationCompat.Builder mBuilder =
                new NotificationCompat.Builder(context.getApplicationContext(), CONNECTED_NOTIFICATION_CHANNEL_ID);


        NotificationCompat.BigTextStyle bigText = new NotificationCompat.BigTextStyle();
        bigText.bigText(context.getString(R.string.notification_connected_body)+" " +connectedTo);
        bigText.setBigContentTitle(context.getString(R.string.ivacy));
        bigText.setSummaryText(context.getString(R.string.notification_connected_body)+" " +connectedTo);

        mBuilder.setSmallIcon(R.mipmap.ivacy_launcher);
        mBuilder.setAutoCancel(true);
        mBuilder.setContentTitle(context.getString(R.string.ivacy));
        mBuilder.setContentText(context.getString(R.string.notification_connected_body)+" " +connectedTo);
        mBuilder.setPriority(Notification.PRIORITY_MAX);
        mBuilder.setStyle(bigText);

        NotificationManager mNotificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CONNECTED_NOTIFICATION_CHANNEL_ID,
                    context.getString(R.string.notification_connected_body)+" " +connectedTo,
                    NotificationManager.IMPORTANCE_DEFAULT);
            if (mNotificationManager != null) {
                mNotificationManager.createNotificationChannel(channel);
            }
        }

        if(mNotificationManager!=null)
            mNotificationManager.notify(CONNECTED_NOTIFICATION_ID, mBuilder.build());

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                //Do something after 4000ms
                cancelNotification(context,CONNECTED_NOTIFICATION_ID);
            }
        }, 800);

    }


    private void cancelNotification(Context ctx, int notifyId) {
        NotificationManager notificationManager = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.cancel(notifyId);
        }
    }

    private void resetMixPanelProperties(){
        isDialedWithFailOver = false;
        connectionAttempts = 1;
        sourceISP = Utilities.getSaveData(activity, Constants.BEFORE_SOURCE_ISP);
        isUTCShownToUser = false;
        isConnectedWithFailOver = false;
    }

    private boolean isFailOverExist() {
        isFailOverExist = false;
        if (ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("City")) {
            FailoversRepository failoversRepository = new FailoversRepository();
            failoversRepository.getAllFailoversByCityAndProtocol(String.valueOf(ConnectionProfile.getConnectingProfile().getCityId()), String.valueOf(ConnectionProfile.getConnectingProfile().getProtocolId()), new RealmResultCallback<FailoversTable>() {
                @Override
                public void onSuccess(RealmResults<FailoversTable> list) {

                    if (list != null) {
                        if (list.size() > 0) {
                            if (list.get(0).getFailover() != null) {
                                Log.e("failover", list.get(0).getFailover());

                                isFailOverExist = true;
                            }
                        }

                    }

                }

                @Override
                public void onError(String message) {
                }
            });


        } else if (ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Country")) {
            FailoversRepository failoversRepository = new FailoversRepository();
            failoversRepository.getAllFailoversByCountryIdAndProtocol(String.valueOf(ConnectionProfile.getConnectingProfile().getCountryId()), String.valueOf(ConnectionProfile.getConnectingProfile().getProtocolId()), new RealmResultCallback<FailoversTable>() {
                @Override
                public void onSuccess(RealmResults<FailoversTable> list) {

                    if (list != null) {
                        if (list.size() > 0) {
                            if (list.get(0).getFailover() != null) {
                                Log.e("failover", list.get(0).getFailover());
                                isFailOverExist = true;
                            }
                        }
                    }

                }

                @Override
                public void onError(String message) {
                }
            });
        } else if (ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Purpose")) {


            if (ConnectionProfile.getConnectingProfile().isSmartTorrentingEnabled()) {


                FailoversRepository failoversRepository = new FailoversRepository();
                failoversRepository.getAllFailoversByAdvanceFeaturePurposeCountryProtocol(String.valueOf(ConnectionProfile.getConnectingProfile().getPurposeId()), String.valueOf(ConnectionProfile.getConnectingProfile().getCountryId()), String.valueOf(ConnectionProfile.getConnectingProfile().getAdvanceFeatureId()), String.valueOf(ConnectionProfile.getConnectingProfile().getProtocolId()), new RealmResultCallback<FailoversTable>() {
                    @Override
                    public void onSuccess(RealmResults<FailoversTable> list) {

                        if (list != null) {
                            if (list.size() > 0) {
                                if (list.get(0).getFailover() != null) {
                                    Log.e("failover", list.get(0).getFailover());

                                    isFailOverExist = true;
                                }
                            }
                        }

                    }

                    @Override
                    public void onError(String message) {

                    }
                });
            } else {

                FailoversRepository failoversRepository = new FailoversRepository();
                failoversRepository.getAllFailoversByPurposeAndProtocol(String.valueOf(ConnectionProfile.getConnectingProfile().getCountryId()), String.valueOf(ConnectionProfile.getConnectingProfile().getProtocolId()), new RealmResultCallback<FailoversTable>() {
                    @Override
                    public void onSuccess(RealmResults<FailoversTable> list) {
                        if (list != null) {
                            if (list.size() > 0) {
                                if (list.get(0).getFailover() != null) {
                                    Log.e("failover", list.get(0).getFailover());

                                    isFailOverExist = true;
                                }
                            }
                        }

                    }

                    @Override
                    public void onError(String message) {

                    }
                });
            }
        }

        return isFailOverExist;
    }

    private void startRotation(){
        RotateAnimation.create().with(binding.tvConnectingBg)
                .setRepeatCount(RotateAnimation.INFINITE)
                .setRepeatMode(RotateAnimation.RESTART)
                .setDuration(2000)
                .start();
    }

    private void showUtcToUser(final Activity mActivity, final String message) {
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                isUTCShownToUser = true;
                Utilities.showSnackBarSingleline(mActivity, message);
            }
        });
    }

    private void showTimer() {
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    long startTime = 0L;
                    Calendar c = Calendar.getInstance();
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
                    String currentTime = dateFormat.format(c.getTime());
                    if (!TextUtils.isEmpty(AppController.getInstance().getAtomManager().getLastConnectedTime())) {
                        startTime = Utilities.getTwoDateAndTimesDifference(AppController.getInstance().getAtomManager().getLastConnectedTime(), currentTime);

                        StopWatch.getStopWatch().setListener(new StopWatch.StopWatchListener() {
                            @Override
                            public void onTick(String time) {
                                binding.tvChronometer.setText(time);
                                binding.tvChronometer.setVisibility(View.VISIBLE);
                            }
                        });

                        if (startTime > 0) {
                            startTime = startTime * 1000;
                        }

                        StopWatch.getStopWatch().start(startTime);
                    }
                } catch (Exception e) {

                }


            }
        }, 20);
    }

}
