package com.ivacy.uiTV.main;

import static com.ivacy.inappUtils.UtilsKt.convertIntoDate;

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
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.db.dbModels.channels.ChannelsRepository;
import com.datalayermodule.db.dbModels.countries.CountriesRepository;
import com.datalayermodule.models.Channel;
import com.datalayermodule.models.Country;
import com.ivacy.AppController;
import com.ivacy.ConnectionDetails;
import com.ivacy.R;
import com.ivacy.common.StopWatch;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.animation.RotateAnimation;
import com.ivacy.data.retrofitResponses.CutOffModel;
import com.ivacy.data.retrofitResponses.CutOffResultantModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.databinding.TvActivityMainBinding;
import com.ivacy.databinding.TvContentMainBinding;
import com.ivacy.modules.IvacyNetworkModule;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.uiTV.splash.SplashTVActivity;

import com.ivacy.common.mixpanel.MixPanelHelper;
import com.purevpn.common.ConnectivityListener;
import com.purevpn.proxy.ProxyManager;
import com.purevpn.proxy.core.AppProxyNotification;
import com.purevpn.proxy.core.OnStatusChangedListener;
import com.purevpn.proxy.properties.ConnectionProperties;
import com.purevpn.proxy.properties.Credentials;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONException;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import br.com.zbra.androidlinq.Linq;


/**
 * Created by asad on 2/12/18.
 */

public class MainTVPresenter implements MainTVContract.Presenter, ConnectivityListener, OnStatusChangedListener {

    public static MainTVContract.View mView;

    public static TvContentMainBinding binding;
    static Enum vpnStatus;
    final String CONNECTED_NOTIFICATION_CHANNEL_ID = "connected_notify_001";
    final int CONNECTED_NOTIFICATION_ID = 1001;
    boolean disableConnectButton = false;
    BaseActionBarActivity activity;
    IvacyRepository repository;
    int connectionAttempts = 0;
    boolean isUTCShownToUser = false;

    private boolean manualDisconnect = false;
    private boolean isDialedWithFailOver = false;

    MainTVPresenter(MainTVContract.View mView, MainTVActivity activity, IvacyRepository repository, TvActivityMainBinding binding) {
        this.mView = mView;
        this.binding = binding.iAppBar.contentMain;
        this.repository = repository;
        this.activity = activity;
        ProxyManager.INSTANCE.addOnStatusChangedListener(this);
        startRotation();
        com.purevpn.common.Utilities.INSTANCE.internetConnectivityAvailable(activity, this);

//        if (ConnectionDetails.getConnectionDetails().getSelectedServerType().equalsIgnoreCase(Constants.CHANNEL_TYPE)) {
//            binding.iAppBar.contentMain.tvLocation.setText(ConnectionDetails.getConnectionDetails().getChannelName());
//        } else {
//            binding.iAppBar.contentMain.tvLocation.setText(ConnectionDetails.getConnectionDetails().getCountryName());
//        }

        if (Utilities.isVPNConnected(activity)) {
            setupConnectedButtonState();
//            showTimer(activity);
        } else {
            setupConnectButton();
        }
    }

    @Override
    public void setupConnectButton() {
        disableConnectButton = false;
        binding.btPurposeCountrySelection.setClickable(true);
        binding.btPurposeChannelSelection.setClickable(true);
        binding.llCountrySelection.setClickable(true);
        binding.tvChronometer.setVisibility(View.INVISIBLE);
        binding.tvLocation.setVisibility(View.INVISIBLE);
        binding.tvConnectingBg.setVisibility(View.GONE);
        binding.tvTapToConnect.setVisibility(View.VISIBLE);
        binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
        binding.quick.setText(R.string.quick_connect_tv);
        binding.btConnect.setBackgroundResource(R.drawable.ic_connect_button_tv);
        vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
        showLocalLocation();
    }

    @Override
    public void setupConnectedButtonState() {
        disableConnectButton = false;
        binding.btPurposeCountrySelection.setClickable(true);
        binding.btPurposeChannelSelection.setClickable(true);
        binding.llCountrySelection.setClickable(true);
        if (vpnStatus == MainTVActivity.ConnectionButtonState.CONNECTED) {
            MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.CONNECTED;
            binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connected));
            binding.tvTapToConnect.setVisibility(View.VISIBLE);
            binding.quick.setText(R.string.after_connected_message);
            binding.tvLocation.setVisibility(View.VISIBLE);
            binding.btConnect.setBackgroundResource(R.drawable.ic_connected_button_tv);
            binding.tvConnectingBg.setVisibility(View.GONE);
            showConnectedLocationFromLocal();
            showTimer(activity);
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

                        binding.btPurposeCountrySelection.setClickable(false);
                        binding.btPurposeChannelSelection.setClickable(false);
                        binding.llCountrySelection.setClickable(false);

                        manualDisconnect = false;
                        isUTCShownToUser = false;

                        binding.llCountrySelection.requestFocus();

                        Utilities.saveData(activity, Constants.LAST_CONNECTED_TIME, "");
                        Utilities.saveData(activity, Constants.SESSION_ID, UUID.randomUUID().toString());

                        disableConnectButton = true;
                        MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISABLE;

                        ConnectionDetails.getConnectionDetails().setConnectionAttempts(1);

                        resetMixPanelProperties();

                        Utilities.saveData(activity, Constants.CONNECT_TIME, Utilities.getCurrentAppTime());


                        try {
                            MixPanelHelper.trackVpnConnectEvent(ConnectionDetails.getConnectionDetails());
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }


                        if (ConnectionDetails.getConnectionDetails().getConnectionAttempts() == 1) {
                            binding.tvTapToConnect.setText(activity.getString(R.string.finding_fastest_server));
                            binding.btConnect.setBackgroundResource(R.drawable.connecting_logo_tv);
                            binding.tvConnectingBg.setVisibility(View.VISIBLE);

                            getServer(ConnectionDetails.getConnectionDetails().getSelectedServerType(), ConnectionDetails.getConnectionDetails().getDialingCode(), ConnectionProfile.getConnectingProfile().getsVPNUserName());

                        }

                    } else if (MainTVActivity.connectionButtonState == MainTVActivity.ConnectionButtonState.CONNECTED) {

                        if (!disableConnectButton) {
                            binding.tvChronometer.setVisibility(View.INVISIBLE);
                            manualDisconnect = true;
                            ConnectionDetails.getConnectionDetails().setDisconnectedManually(true);
                            ConnectionDetails.getConnectionDetails().setCancelled(false);
                            disconnectVPN();

                        }
                    } else if (MainTVActivity.connectionButtonState == MainTVActivity.ConnectionButtonState.CONNECTING) {

                        if (!disableConnectButton) {
                            binding.tvChronometer.setVisibility(View.INVISIBLE);
                            manualDisconnect = true;
                            isUTCShownToUser = false;
                            ProxyManager.INSTANCE.disconnect(activity);
                            ConnectionDetails.getConnectionDetails().setDisconnectedManually(true);
                            ConnectionDetails.getConnectionDetails().setCancelled(true);
                            disconnectVPN();
                        }
                    }
                } else {
                    Utilities.showSnackBarMultiline(activity, activity.getString(R.string.non_premium_user_message));
                    /*Intent intent = new Intent(activity, PricingActivity.class);
                    activity.startActivity(intent);
                    activity.overridePendingTransition(R.anim.enter, R.anim.exit);*/
                }
            }
        } catch (Exception ignored) {

        }
    }


    @Override
    public void getServer(String type, String code, String username) {
        HashMap<String, String> params = new HashMap<>();

        if (type.equalsIgnoreCase(Constants.CHANNEL_TYPE)) {
            params.put(RemoteDataSource.PRM_PURPOSE_CODE, code);
        } else {
            params.put(RemoteDataSource.PRM_COUNTRY_CODE, code);
        }

        params.put("X-AccessToken", "test");
        params.put(RemoteDataSource.PRM_USERNAME, username);
        repository.getServer(type, params, new GeneralCallback<com.ivacy.data.models.Server>() {
            @Override
            public void onSuccess(com.ivacy.data.models.Server server) {
                disableConnectButton = false;
                binding.btPurposeCountrySelection.setClickable(true);
                binding.btPurposeChannelSelection.setClickable(true);
                binding.llCountrySelection.setClickable(true);
                onConnecting();

                if (!TextUtils.isEmpty(server.getProxyPort()) && !TextUtils.isEmpty(server.getProxyHost())) {

                    ConnectionDetails.getConnectionDetails().setDialedWithFailOver(false);
                    ConnectionDetails.getConnectionDetails().setConnectedWithFailOver(false);

                    ConnectionDetails.getConnectionDetails().setServerAddress(server.getProxyHost());
                    ConnectionDetails.getConnectionDetails().setServerPort(server.getProxyPort());
                    ConnectionDetails.getConnectionDetails().setServerIPAddress(server.getProxyIpAddress());
                    ConnectionDetails.getConnectionDetails().setDialedPort(Integer.parseInt(server.getProxyPort()));
//
//                    if (!TextUtils.isEmpty(server.getProxyPortHttps())) {
//                        ConnectionDetails.getConnectionDetails().setServerPort(server.getProxyPortHttps());
//                        ConnectionDetails.getConnectionDetails().setDialedPort(Integer.parseInt(server.getProxyPortHttps()));
//                    } else {
//
//                    }
                    tryDialingServer(ConnectionDetails.getConnectionDetails());
                }

            }

            @Override
            public void onError(String message) {
                disableConnectButton = false;
                binding.btPurposeCountrySelection.setClickable(true);
                binding.btPurposeChannelSelection.setClickable(true);
                binding.llCountrySelection.setClickable(true);
                ConnectionDetails.getConnectionDetails().setDialedWithFailOver(true);
                ConnectionDetails.getConnectionDetails().setConnectedWithFailOver(true);
                ConnectionDetails.getConnectionDetails().setServerAddress("");
                onConnecting();
                tryDialingServer(ConnectionDetails.getConnectionDetails());
            }

            @Override
            public void onError(int code, String message) {
                disableConnectButton = false;
                binding.btPurposeCountrySelection.setClickable(true);
                binding.btPurposeChannelSelection.setClickable(true);
                binding.llCountrySelection.setClickable(true);
                ConnectionDetails.getConnectionDetails().setDialedWithFailOver(true);
                ConnectionDetails.getConnectionDetails().setConnectedWithFailOver(true);
                ConnectionDetails.getConnectionDetails().setServerAddress("");

                onConnecting();
                tryDialingServer(ConnectionDetails.getConnectionDetails());
            }

            @Override
            public void onNetworkError(String message) {
                disableConnectButton = false;
                binding.btPurposeCountrySelection.setClickable(true);
                binding.btPurposeChannelSelection.setClickable(true);
                binding.llCountrySelection.setClickable(true);
                ConnectionDetails.getConnectionDetails().setDialedWithFailOver(true);
                ConnectionDetails.getConnectionDetails().setConnectedWithFailOver(true);
                ConnectionDetails.getConnectionDetails().setServerAddress("");
                onConnecting();
                tryDialingServer(ConnectionDetails.getConnectionDetails());
            }
        });
    }

    void tryDialingServer(ConnectionDetails connectionDetails) {
        if (!TextUtils.isEmpty(connectionDetails.getServerAddress())) {

            if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNUserName()) && !TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNPassword())) {

                String connectedTo = "";

                if (ConnectionDetails.getConnectionDetails().getSelectedServerType().equalsIgnoreCase(Constants.CHANNEL_TYPE)) {
                    connectedTo = ConnectionDetails.getConnectionDetails().getChannelName();
                } else {
                    connectedTo = ConnectionDetails.getConnectionDetails().getCountryName();
                }

                Utilities.saveBoolean(activity, Constants.CONN_MADE_CHECK, false);
                Utilities.saveData(activity, Constants.LAST_CONNECTED_TIME, "");
                ConnectionProperties connectionProperties = new ConnectionProperties(
                        ConnectionDetails.getConnectionDetails().getServerAddress(),
                        ConnectionDetails.getConnectionDetails().getServerIPAddress(),
                        ConnectionDetails.getConnectionDetails().getServerPort(),
                        "http", getNotificationObject(connectedTo));

                Credentials credentials = new Credentials(ConnectionProfile.getConnectingProfile().getsVPNUserName(), ConnectionProfile.getConnectingProfile().getsVPNPassword());
                ProxyManager.INSTANCE.connect(activity, connectionProperties, credentials);
            } else {
                try {
                    showUtcToUser(activity, activity.getString(R.string.general_error_message));
                    MixPanelHelper.trackVpnErrorEvent(0, "VPN Credentials are empty", null, connectionAttempts, isUTCShownToUser, null, isDialedWithFailOver);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                disconnectVPN();
            }

        } else {

            if (connectionDetails.getSelectedServerType().equalsIgnoreCase(Constants.CHANNEL_TYPE)) {

                ChannelsRepository channelsRepository = new ChannelsRepository(activity);
                channelsRepository.getChannels(new CollectionsCallback<Channel>() {
                    @Override
                    public void onSuccess(List<Channel> list) {
                        Channel channel = Linq.stream(list).where(c -> c.getCode().equalsIgnoreCase(ConnectionDetails.getConnectionDetails().getDialingCode())).firstOrNull();

                        ConnectionDetails.getConnectionDetails().setServerAddress(channel.getFailoverHost());
                        ConnectionDetails.getConnectionDetails().setServerPort(channel.getFailoverPort());
                        ConnectionDetails.getConnectionDetails().setDialedPort(Integer.parseInt(channel.getFailoverPort()));

                        tryDialingServer(ConnectionDetails.getConnectionDetails());

                    }

                    @Override
                    public void onError(String message) {
                        try {
                            showUtcToUser(activity, activity.getString(R.string.general_error_message));
                            MixPanelHelper.trackVpnErrorEvent(0, "Server host is empty", null, connectionAttempts, isUTCShownToUser, null, isDialedWithFailOver);
                        } catch (JSONException ex) {
                            ex.printStackTrace();
                        }

                        onDisconnected(false);
                    }
                });

            } else {
                CountriesRepository countriesRepository = new CountriesRepository(activity);
                countriesRepository.getAllCountries(new CollectionsCallback<Country>() {
                    @Override
                    public void onSuccess(List<Country> list) {

                        Country country = Linq.stream(list).where(c -> c.getCode().equalsIgnoreCase(ConnectionDetails.getConnectionDetails().getDialingCode())).firstOrNull();

                        ConnectionDetails.getConnectionDetails().setServerAddress(country.getFailoverHost());
                        ConnectionDetails.getConnectionDetails().setServerPort(country.getFailoverPort());
                        ConnectionDetails.getConnectionDetails().setDialedPort(Integer.parseInt(country.getFailoverPort()));


                        tryDialingServer(ConnectionDetails.getConnectionDetails());
                    }

                    @Override
                    public void onError(String message) {
                        try {
                            showUtcToUser(activity, activity.getString(R.string.general_error_message));
                            MixPanelHelper.trackVpnErrorEvent(0, "Server host is empty", null, connectionAttempts, isUTCShownToUser, null, isDialedWithFailOver);
                        } catch (JSONException ex) {
                            ex.printStackTrace();
                        }

                        onDisconnected(false);

                    }
                });
            }

        }
    }

    private AppProxyNotification getNotificationObject(String connectedTo) {

        return new AppProxyNotification(
                7458,
                "proxy_notification_channel",
                "Ivacy",
                "Connected to " + connectedTo,
                "Connecting...",
                "Packets",
                "Disconnected",
                R.color.colorPrimary,
                R.mipmap.ivacy_launcher,
                R.mipmap.ivacy_launcher,
                "Disconnected",
                "MainTVActivity"
        );
    }

    @Override
    public void disconnectButton() {
        setupConnectButton();
    }

    @Override
    public void onConnected() {
        try {
            Utilities.saveBoolean(activity, Constants.CONN_MADE_CHECK, true);
            Utilities.saveData(activity, Constants.LAST_CONNECTED_TIME, Utilities.getCurrentTime(Calendar.getInstance()));

            binding.btPurposeCountrySelection.setClickable(true);
            binding.btPurposeChannelSelection.setClickable(true);
            binding.llCountrySelection.setClickable(true);


            disableConnectButton = false;

            MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.CONNECTED;
            vpnStatus = MainTVActivity.ConnectionButtonState.CONNECTED;

            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    showConnectedLocationFromLocal();
                    connectedButtonAnimation();

                    binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connected));
                    binding.quick.setText(R.string.after_connected_message);
                    //binding.tvChronometer.setVisibility(View.VISIBLE);
//                    binding.tvTapToConnect.setVisibility(View.GONE);
                    binding.btConnect.setBackgroundResource(R.drawable.ic_connected_button_tv);
                    binding.tvConnectingBg.setVisibility(View.GONE);
                    showTimer(activity);
                }
            });


            if (ConnectionDetails.getConnectionDetails().getSelectedServerType().equalsIgnoreCase(Constants.COUNTRY_TYPE))
                sendConnectedNotification(activity, ConnectionDetails.getConnectionDetails().getCountryName());
            else
                sendConnectedNotification(activity, "Streaming");


        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            MixPanelHelper.trackVpnConnectedEvent(ConnectionDetails.getConnectionDetails(), Utilities.getTwoDateAndTimesDiff(
                    Utilities.getSaveData(activity
                            , Constants.CONNECT_TIME), Utilities.getCurrentAppTime()));
        } catch (JSONException e) {
            e.printStackTrace();
        }

        if (IvacyNetworkModule.okHttpClient != null) {
            try {
                IvacyNetworkModule.okHttpClient.connectionPool().evictAll();
            } catch (Exception e) {

            }
        }


        if (Utilities.getSavedInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT) >= 0) {
            Utilities.saveInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT, Utilities.getSavedInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT) + 1);
        }
    }


    public void onConnecting() {

        Utilities.saveData(activity, Constants.LAST_CONNECTED_TIME, "");

        try {
            if (!TextUtils.isEmpty(ConnectionDetails.getConnectionDetails().getSelectedServerType())) {
                binding.btPurposeCountrySelection.setClickable(true);
                binding.btPurposeChannelSelection.setClickable(true);
                binding.llCountrySelection.setClickable(true);
                disableConnectButton = false;
            }

            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    vpnStatus = MainTVActivity.ConnectionButtonState.CONNECTING;
                    binding.tvChronometer.setVisibility(View.INVISIBLE);
                    binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connecting));
                    binding.btConnect.setBackgroundResource(R.drawable.connecting_logo_tv);
                    binding.tvConnectingBg.setVisibility(View.VISIBLE);
                    MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.CONNECTING;
                    binding.tvChronometer.setVisibility(View.INVISIBLE);

                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void onDisconnected(boolean isCancelled) {

        try {
            Utilities.saveBoolean(activity, Constants.CONN_MADE_CHECK, false);
            Utilities.saveData(activity, Constants.LAST_CONNECTED_TIME, "");

            StopWatch.getStopWatch().stop();
            StopWatch.getStopWatch().removeListener();

            if (disableConnectButton) {
                vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.DISCONNECT;
                binding.btPurposeCountrySelection.setClickable(true);
                binding.btPurposeChannelSelection.setClickable(true);
                binding.llCountrySelection.setClickable(true);
                disableConnectButton = false;
                setupConnectButton();
                return;

            }
            binding.llCountrySelection.setClickable(true);
            disableConnectButton = false;
            binding.btPurposeCountrySelection.setClickable(true);
            binding.btPurposeChannelSelection.setClickable(true);

            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    setupConnectButton();
                }
            });

            if (isCancelled) {
                try {
                    MixPanelHelper.trackVPNConnectionCancelledEvent();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {

                long timeDiff = 0;
                try {
                    timeDiff = Utilities.getTwoDateAndTimesDiff(
                            Utilities.getSaveData(activity
                                    , Constants.CONNECT_TIME), Utilities.getCurrentAppTime());
                } catch (Exception e) {

                }

                try {
                    MixPanelHelper.trackVpnDisconnectedEvent(manualDisconnect
                            , timeDiff, ConnectionDetails.getConnectionDetails());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            resetMixPanelProperties();

            if (IvacyNetworkModule.okHttpClient != null) {
                try {
                    IvacyNetworkModule.okHttpClient.connectionPool().evictAll();
                } catch (Exception e) {

                }
            }

            if (Utilities.getSavedBoolean(activity, Constants.LOG_OUT_USER_FROM_APP)) {
                logOutUser();
            }

        } catch (Exception e) {

        }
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
    public void showLocalLocation() {
        String localLocation = Utilities.getObject(activity, Constants.LOCAL_LOCATION);
        if (localLocation != null) {
            if (!TextUtils.isEmpty(localLocation)) {
                binding.tvLocation.setText("1");
            }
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

        } catch (Exception e) {
            com.ivacy.common.logger.Log.e("exception", e.toString());
        }

        Intent login = new Intent(activity, SplashTVActivity.class);
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(login);

    }

    @Override
    public void disconnectVPN() {
        manualDisconnect = true;
        ProxyManager.INSTANCE.disconnect(activity);
        disconnectButton();
    }

    private void connectedButtonAnimation() {
        if (vpnStatus == MainTVActivity.ConnectionButtonState.CONNECTED) {
            MainTVActivity.connectionButtonState = MainTVActivity.ConnectionButtonState.CONNECTED;
        }
    }

    private void showConnectedLocationFromLocal() {

        if (ConnectionDetails.getConnectionDetails().getSelectedServerType().equalsIgnoreCase(Constants.CHANNEL_TYPE)) {
//            if (!TextUtils.isEmpty(ConnectionDetails.getConnectionDetails().getChannelName())) {
//                binding.tvLocation.setText("Connected");
//                binding.tvLocation.setVisibility(View.VISIBLE);
//            } else {
//                binding.tvLocation.setVisibility(View.INVISIBLE);
//            }
        } else {
//            if (!TextUtils.isEmpty(ConnectionDetails.getConnectionDetails().getCountryName())) {
//                binding.tvLocation.setText("Connected");
//                binding.tvLocation.setVisibility(View.VISIBLE);
//            } else {
//                binding.tvLocation.setVisibility(View.INVISIBLE);
//            }

        }

    }


    public void sendConnectedNotification(final Context context, String connectedTo) {

        if (ConnectionDetails.getConnectionDetails().getSelectedServerType().equalsIgnoreCase(Constants.CHANNEL_TYPE)) {
            connectedTo = Constants.CHANNEL_TYPE;
        } else {
            connectedTo = Constants.COUNTRY_TYPE;
        }

        NotificationCompat.Builder mBuilder =
                new NotificationCompat.Builder(context.getApplicationContext(), CONNECTED_NOTIFICATION_CHANNEL_ID);


        NotificationCompat.BigTextStyle bigText = new NotificationCompat.BigTextStyle();
        bigText.bigText(context.getString(R.string.notification_connected_body) + " " + connectedTo);
        bigText.setBigContentTitle(context.getString(R.string.ivacy));
        bigText.setSummaryText(context.getString(R.string.notification_connected_body) + " " + connectedTo);

        mBuilder.setSmallIcon(R.mipmap.ivacy_launcher);
        mBuilder.setAutoCancel(true);
        mBuilder.setContentTitle(context.getString(R.string.ivacy));
        mBuilder.setContentText(context.getString(R.string.notification_connected_body) + " " + connectedTo);
        mBuilder.setPriority(Notification.PRIORITY_MAX);
        mBuilder.setStyle(bigText);

        NotificationManager mNotificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CONNECTED_NOTIFICATION_CHANNEL_ID,
                    context.getString(R.string.notification_connected_body) + " " + connectedTo,
                    NotificationManager.IMPORTANCE_DEFAULT);
            if (mNotificationManager != null) {
                mNotificationManager.createNotificationChannel(channel);
            }
        }

        if (mNotificationManager != null)
            mNotificationManager.notify(CONNECTED_NOTIFICATION_ID, mBuilder.build());

        final Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                //Do something after 4000ms
                cancelNotification(context, CONNECTED_NOTIFICATION_ID);
            }
        }, 800);

    }


    private void cancelNotification(Context ctx, int notifyId) {
        NotificationManager notificationManager = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.cancel(notifyId);
        }
    }

    private void resetMixPanelProperties() {
        isDialedWithFailOver = false;
        connectionAttempts = 1;
    }

    private void startRotation() {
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

    private void showTimer(Activity activity) {

        String currentTime = Utilities.getCurrentTime(Calendar.getInstance());
        String lastConnectedTime;

        if (Utilities.getSaveData(activity, Constants.CONNECT_TIME).equals("")) {
            lastConnectedTime = currentTime;
        } else {
            lastConnectedTime = Utilities.getSaveData(activity, Constants.CONNECT_TIME);
        }


        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    long startTime = 0L;

                    if (!TextUtils.isEmpty(lastConnectedTime)) {
                        startTime = Utilities.getTwoDateAndTimesDifference(lastConnectedTime, currentTime);

                        Log.e("startTime", startTime + "");

                        if (startTime > 0 || ProxyManager.INSTANCE.isConnected()) {
                            StopWatch.getStopWatch().setListener(new StopWatch.StopWatchListener() {
                                @Override
                                public void onTick(String time) {
                                    Log.e("tick", time);
                                    if (ProxyManager.INSTANCE.isConnected()) {
                                        binding.tvChronometer.setText(time);
                                        binding.tvChronometer.setVisibility(View.VISIBLE);
                                        showConnectedLocationFromLocal();
                                        binding.tvLocation.setVisibility(View.VISIBLE);

                                    } else {
                                        binding.tvChronometer.setText("");
                                        binding.tvChronometer.setVisibility(View.INVISIBLE);
                                        binding.tvLocation.setVisibility(View.INVISIBLE);

                                    }
                                }
                            });

                            if (startTime > 0) {
                                startTime = startTime * 1000;
                            }

                            StopWatch.getStopWatch().start(startTime);
                        }
                    } else {
                        StopWatch.getStopWatch().stop();
                        binding.tvChronometer.setText("");
                        binding.tvChronometer.setVisibility(View.INVISIBLE);
                        binding.tvLocation.setVisibility(View.INVISIBLE);

                    }
                } catch (Exception e) {
                    StopWatch.getStopWatch().stop();
                    binding.tvChronometer.setText("");
                    binding.tvChronometer.setVisibility(View.INVISIBLE);
                    binding.tvLocation.setVisibility(View.INVISIBLE);

                }
            }
        });
    }

    @Override
    public void onStatusChanged(@NotNull String status, @Nullable Boolean isRunning) {
        if (isRunning != null) {
            if (isRunning) {
                if (status.equalsIgnoreCase("Proxy Connected")) {
                    if (isRunning != null && isRunning) {
                        //Log.e("connected", "connected");
                        vpnStatus = MainTVActivity.ConnectionButtonState.CONNECTED;
                        AppController.totalConnectionCount++;

                        onConnected();
                    }
                }

            } else {
                if (vpnStatus == MainTVActivity.ConnectionButtonState.CONNECTING) {
                    //Log.e("cancelled","cancelled");
                    onDisconnected(true);
                    vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                    StopWatch.getStopWatch().stop();
                    StopWatch.getStopWatch().removeListener();
                } else if (vpnStatus == MainTVActivity.ConnectionButtonState.DISCONNECT) {
                    //Log.e("disconnected","disconnected");
                    onDisconnected(false);
                    vpnStatus = MainTVActivity.ConnectionButtonState.DISCONNECT;
                    StopWatch.getStopWatch().stop();
                    StopWatch.getStopWatch().removeListener();
                }
            }

        }

        if (status.equalsIgnoreCase(ProxyManager.PROXY_PERMISSION_CANCELED)) {
            Utilities.toast(activity, activity.getString(R.string.permission_denied));
            disconnectVPN();
            StopWatch.getStopWatch().stop();
            StopWatch.getStopWatch().removeListener();
        }

    }

    @Override
    public void onLogReceived(@NotNull String logString) {
        Log.d("Ivacy logger: ", logString);
    }

    @Override
    public void onDisconnected() {
        Log.d("Ivacy logger: ", "disconnected");

    }

    @Override
    public void onPacketReceived(@NonNull String overallReceived, @NonNull String overallSent, @NonNull String bytesReceived, @NonNull String bytesSent) {

    }


    @Override
    public void callCutOffAPI() {
        if (activity.progressDailog != null && !activity.isFinishing()) {
            activity.progressDailog.show();
        }

        String clientId = Utilities.getSaveData(activity, Constants.CLIENT_ID);
        repository.getCutOffAnnouncement(
                clientId,
                ConnectionProfile.getConnectingProfile().getUuid(),
                activity.progressDailog,
                new GeneralCallback<CutOffModel>() {

                    @Override
                    public void onError(String message) {
                        Log.e("response-ee", message);
                        fetchCutOffModel();
                    }

                    @Override
                    public void onError(int code, String message) {
                        Log.e("response-e", message);
                        fetchCutOffModel();
                    }

                    @Override
                    public void onNetworkError(String message) {
                        Log.e("response-n", message);
                        fetchCutOffModel();
                    }

                    @Override
                    public void onSuccess(CutOffModel responseObject) {
                        Log.e("response-s", responseObject.getPreCutOffDateTime().toString());
                        Date currentTime = new Date();
                        Date preCutOffTime = convertIntoDate(responseObject.getPreCutOffDateTime());
                        Date postCutOffTime = convertIntoDate(responseObject.getPostCutOffDateTime());

                        if (currentTime.after(postCutOffTime) || currentTime.equals(postCutOffTime)) {
                            CutOffResultantModel updatedCutOffModel = getUpdatedCutOffModel(
                                    true,
                                    com.datalayermodule.common.Constants.CUTOFF_ANNOUNCEMENT_TYPE.POST_CUTOFF,
                                    responseObject
                            );
                            notifyUpdatedCutOffModel(updatedCutOffModel);
                        } else if (currentTime.after(preCutOffTime) || currentTime.equals(preCutOffTime)) {
                            CutOffResultantModel updatedCutOffModel = getUpdatedCutOffModel(
                                    true,
                                    com.datalayermodule.common.Constants.CUTOFF_ANNOUNCEMENT_TYPE.PRE_CUTOFF,
                                    responseObject
                            );
                            notifyUpdatedCutOffModel(updatedCutOffModel);
                        } else {
                            CutOffResultantModel updatedCutOffModel = getUpdatedCutOffModel(
                                    false,
                                    null,
                                    responseObject
                            );
                            Utilities.setObjectToSharedPreferences(activity, updatedCutOffModel);
                        }
                    }
                }
        );
    }

    @Override
    public void getCutOffBannerFromStorage() {
        boolean appOpen = Utilities.getSavedBoolean(activity, Constants.APP_OPEN);
        if (!appOpen) return;
        if (AppController.totalConnectionCount <= Utilities.getSavedInt(activity, Constants.CUTOFF_CONNECTION_COUNT))
            return;
        fetchCutOffModel();
    }

    private void fetchCutOffModel(){
        CutOffResultantModel cutOffModel = Utilities.getObjectFromSharedPreferences(activity, CutOffResultantModel.class);
        if (cutOffModel != null && cutOffModel.isShowBanner())
            mView.callCutOffBanner(cutOffModel);
    }

    private CutOffResultantModel getUpdatedCutOffModel(
            boolean showCutOffBanner,
            com.datalayermodule.common.Constants.CUTOFF_ANNOUNCEMENT_TYPE cutoffAnnouncementType,
            CutOffModel cutOffModel
    ) {
        return new CutOffResultantModel(
                showCutOffBanner,
                cutOffModel.getConnectionCount(),
                cutOffModel.getMemberAreaUrl(),
                cutoffAnnouncementType
        );
    }

    private void notifyUpdatedCutOffModel(CutOffResultantModel updatedCutOffModel) {
        Utilities.setObjectToSharedPreferences(activity, updatedCutOffModel);
        Utilities.saveInt(activity, Constants.CUTOFF_CONNECTION_COUNT, updatedCutOffModel.getConnectionCount());
        mView.callCutOffBanner(updatedCutOffModel);
    }

}
