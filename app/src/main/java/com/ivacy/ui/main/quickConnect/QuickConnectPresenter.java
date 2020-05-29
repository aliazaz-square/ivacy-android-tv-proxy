package com.ivacy.ui.main.quickConnect;

import android.animation.Animator;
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
import com.atom.sdk.android.ConnectionDetails;
import com.atom.sdk.android.Errors;
import com.atom.sdk.android.ProtocolType;
import com.atom.sdk.android.ServerType;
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
import com.easyandroidanimations.library.FadeInAnimation;
import com.fujiyuu75.sequent.Animation;
import com.fujiyuu75.sequent.Sequent;
import com.github.florent37.viewanimator.ViewAnimator;
import com.google.gson.Gson;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.StopWatch;
import com.ivacy.common.Utilities;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.SmartConnect;
import com.ivacy.data.retrofitResponses.FeedbackPolicyResponse;
import com.ivacy.data.retrofitResponses.GuidResponse;
import com.ivacy.data.retrofitResponses.IpToLocationResponse;
import com.ivacy.data.retrofitResponses.PskModel;
import com.ivacy.data.retrofitResponses.SmartConnectResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.databinding.FragmentQuickConnectBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.AuthenticationActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.ui.splash.SplashActivity;


import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

import de.blinkt.openvpn.core.VpnStatus;
import io.realm.RealmResults;

import static android.content.Context.NOTIFICATION_SERVICE;

/**
 * Created by asad on 8/24/17.
 */

public class QuickConnectPresenter implements QuickConnectContract.Presenter, VPNStateListener {

    public static QuickConnectContract.View mView;

    public static FragmentQuickConnectBinding binding;
    public static Enum vpnStatus;
    public static boolean disableConnectButton = false;
    public static boolean isUnableToConnectCalled = false;
    public static boolean manualDisconnect = false;
    private final String CONNECTED_NOTIFICATION_CHANNEL_ID = "connected_notify_001";
    private final int CONNECTED_NOTIFICATION_ID = 1001;
    boolean isConnecting = false;
    boolean isFailOverExist = false;

    private boolean isDialedWithFailOver = false;

    Animator.AnimatorListener
            animation0 = new Animator.AnimatorListener() {
        @Override
        public void onAnimationStart(Animator animator) {
            //Log.e("start", "animation0");
        }

        @Override
        public void onAnimationEnd(final Animator animator) {
            //Log.e("end0", "end0");
        }

        @Override
        public void onAnimationCancel(Animator animator) {
            // Log.e("cancel", "cancel");

        }

        @Override
        public void onAnimationRepeat(Animator animator) {
            //Log.e("repeat", "repeat");

        }
    };
    Animator.AnimatorListener
            animation5 = new Animator.AnimatorListener() {
        @Override
        public void onAnimationStart(Animator animator) {
            //Log.e("start", "animation5");
        }

        @Override
        public void onAnimationEnd(Animator animator) {
            //Log.e("end5", "end5");

            try {
                if (vpnStatus == QuickConnectFragment.ConnectionButtonState.CONNECTED) {
                    QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.CONNECTED;
                    if (animation5 != null) {
                        binding.animationView.removeAnimatorListener(animation5);
                    }
                    binding.animationView.setAnimation("connected_pulse.json");
                    binding.animationView.loop(true);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            binding.animationView.playAnimation();
                        }
                    }, 50);
                }
            } catch (Exception e) {

            }

        }

        @Override
        public void onAnimationCancel(Animator animator) {
            //Log.e("cancel", "cancel");

        }

        @Override
        public void onAnimationRepeat(Animator animator) {
            //Log.e("repeat", "repeat");

        }
    };
    Animator.AnimatorListener
            animation4 = new Animator.AnimatorListener() {
        @Override
        public void onAnimationStart(Animator animator) {
            //Log.e("start", "animation4");
        }

        @Override
        public void onAnimationEnd(Animator animator) {
            //Log.e("end4", "end4");

            try {
                if (vpnStatus == QuickConnectFragment.ConnectionButtonState.CONNECTED) {

                    if (animation4 != null) {
                        binding.animationView.removeAnimatorListener(animation4);
                    }
                    binding.animationView.loop(false);
                    binding.animationView.setAnimation("connected_inn.json");
                    binding.animationView.loop(false);
                    binding.animationView.addAnimatorListener(animation5);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            binding.animationView.playAnimation();
                        }
                    }, 50);
                }
            } catch (Exception e) {

            }

        }

        @Override
        public void onAnimationCancel(Animator animator) {
            //Log.e("cancel", "cancel");

        }

        @Override
        public void onAnimationRepeat(Animator animator) {
            //Log.e("repeat", "repeat");


        }
    };
    Animator.AnimatorListener
            animation3 = new Animator.AnimatorListener() {
        @Override
        public void onAnimationStart(Animator animator) {

            //Log.e("start2", "animation3");
        }

        @Override
        public void onAnimationEnd(Animator animator) {
            //Log.e("end3", "end3");


        }

        @Override
        public void onAnimationCancel(Animator animator) {
            //Log.e("cancel", "cancel");

        }

        @Override
        public void onAnimationRepeat(Animator animator) {
            //Log.e("repeat", "repeat");

            try {
                if (vpnStatus == QuickConnectFragment.ConnectionButtonState.CONNECTED) {

                    if (animation3 != null) {
                        binding.animationView.removeAnimatorListener(animation3);
                    }
                    binding.animationView.loop(false);
                    binding.animationView.setAnimation("connecting_out.json");
                    binding.animationView.loop(false);
                    if (animation4 != null) {
                        binding.animationView.addAnimatorListener(animation4);
                    }
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            binding.animationView.playAnimation();
                        }
                    }, 50);
                }

            } catch (Exception e) {

            }

        }
    };
    Animator.AnimatorListener
            animation2 = new Animator.AnimatorListener() {
        @Override
        public void onAnimationStart(Animator animator) {
            //Log.e("start", "animation2");
        }

        @Override
        public void onAnimationEnd(Animator animator) {
            //Log.e("end2", "end2");

            try {
                if (animation2 != null) {
                    binding.animationView.removeAnimatorListener(animation2);
                }
                binding.animationView.setAnimation("connecting_loop.json");
                binding.animationView.loop(true);
                binding.animationView.addAnimatorListener(animation3);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.animationView.playAnimation();
                    }
                }, 50);
            } catch (Exception e) {

            }


        }

        @Override
        public void onAnimationCancel(Animator animator) {
            //Log.e("cancel", "cancel");

        }

        @Override
        public void onAnimationRepeat(Animator animator) {
            //Log.e("repeat", "repeat");

        }
    };
    Animator.AnimatorListener
            animation1 = new Animator.AnimatorListener() {
        @Override
        public void onAnimationStart(Animator animator) {
            //Log.e("start", "animation1");
        }

        @Override
        public void onAnimationEnd(final Animator animator) {
            //Log.e("end1", "end1");
            try {
                if (animation1 != null) {
                    binding.animationView.removeAnimatorListener(animation1);
                }
                binding.animationView.loop(false);
                binding.animationView.setAnimation("connecting_inn.json");
                binding.animationView.loop(false);
                binding.animationView.addAnimatorListener(animation2);

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.animationView.playAnimation();
                    }
                }, 50);
            } catch (Exception e) {

            }

        }

        @Override
        public void onAnimationCancel(Animator animator) {
            //Log.e("cancel", "cancel");

        }

        @Override
        public void onAnimationRepeat(Animator animator) {
            //Log.e("repeat", "repeat");

        }
    };
    private Activity activity;
    //private int loopCount = 0;
    private IvacyRepository repository;
    private String dataCentersSorted = "";
    private boolean isLocationFetched;
    private int connectionAttempts = 1;
    private String sourceISP = "";
    private boolean isUTCShownToUser = false;
    private boolean isConnectedWithFailOver = false;
    private boolean connectStatus = false;


    public QuickConnectPresenter(QuickConnectContract.View mView, Activity activity, IvacyRepository repository, FragmentQuickConnectBinding binding) {
        this.mView = mView;
        this.binding = binding;
        this.repository = repository;
        this.activity = activity;
        AppController.getInstance().getAtomManager().registerConnectionListener(activity, this);

    }

    public static void updateBottomView(Context context, boolean autoConnect) {
        if (!ConnectionProfile.getConnectingProfile().isSmartConnectEnabled()) {
            binding.ivCountryFlag.setImageResource(ConnectionProfile.getConnectingProfile().getCountryIcon());
            binding.tvCountryName.setText(ConnectionProfile.getConnectingProfile().getCountryName());
        } else {
            binding.tvCountryName.setText(context.getString(R.string.automatic));
            binding.ivCountryFlag.setImageResource(R.drawable.ic_globe);
        }

        if (autoConnect) {
            mView.onAutoConnect();
        }
    }

    @Override
    public void start() {

    }

    @Override
    public void setupConnectButton() {

        disableConnectButton = false;

        try {
            if (animation0 != null) {
                binding.animationView.removeAnimatorListener(animation0);
            }

            binding.animationView.loop(false);
            binding.animationView.setAnimation("connecting_button_popup.json");
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    binding.animationView.playAnimation();
                }
            }, 50);
        } catch (Exception e) {

        }
        binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
        vpnStatus = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
        QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
        showLocalLocation();

    }

    @Override
    public void setupConnectedButtonState() {
        disableConnectButton = false;
        try {
            if (vpnStatus == QuickConnectFragment.ConnectionButtonState.CONNECTED) {
                QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.CONNECTED;
                if (animation5 != null) {
                    binding.animationView.removeAnimatorListener(animation5);
                }
                binding.animationView.setAnimation("connected_pulse.json");
                binding.animationView.loop(true);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.animationView.playAnimation();
                    }
                }, 50);
            }
        } catch (Exception e) {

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
                    if (QuickConnectFragment.connectionButtonState == QuickConnectFragment.ConnectionButtonState.DISCONNECT) {

                        manualDisconnect = false;
                        resetMixPanelProperties();

                        Utilities.saveData(activity, Constants.CONNECT_TIME, Utilities.getCurrentAppTime());
                        Utilities.saveData(activity, Constants.SESSION_ID, UUID.randomUUID().toString());

                        try {
                            MixPanelHelper.trackVpnConnectEvent(ConnectionProfile.getConnectingProfile().getCountryName(), connectionAttempts);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        disableConnectButton = true;
                        connectStatus = true;
                        QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.DISABLE;

                        if (!ConnectionProfile.getConnectingProfile().isSmartConnectEnabled()) {
                            binding.tvTapToConnect.setText(activity.getString(R.string.finding_fastest_server));
                            clickConnectButtonAnimation();
                            dataCentersSorted = "[]";
                            generatePSKCall(dataCentersSorted);

                        } else {

                            String smartConnectJson = Utilities.getSaveData(activity, Constants.KEY_SMART_CONNECT_SERVERS);
                            SmartConnectResponse smartConnectResponse = Utilities.getObjectFromGSON(smartConnectJson, SmartConnectResponse.class);
                            if (smartConnectResponse != null) {
                                binding.tvTapToConnect.setText(activity.getString(R.string.finding_fastest_server));

                                clickConnectButtonAnimation();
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
                                }

                            }
                        }

                    } else if (QuickConnectFragment.connectionButtonState == QuickConnectFragment.ConnectionButtonState.CONNECTED) {

                        if (!disableConnectButton) {
                            manualDisconnect = true;
                            connectStatus = false;
                            AppController.getInstance().getAtomManager().disconnect(activity);
                            disconnectButton();
                        }
                    } else if (QuickConnectFragment.connectionButtonState == QuickConnectFragment.ConnectionButtonState.CONNECTING) {

                        if (!disableConnectButton) {
                            manualDisconnect = true;
                            connectStatus = false;
                            AppController.getInstance().getAtomManager().cancel(activity);
                            disconnectButton();
                        }
                    }
                } else {
                    Intent intent = new Intent(activity, PricingActivity.class);
                    activity.startActivity(intent);
                    activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                }
            } else {
                Intent intent = new Intent(activity, AuthenticationActivity.class);
                activity.startActivity(intent);
                activity.overridePendingTransition(R.anim.enter, R.anim.exit);

            }
        } catch (Exception e) {

        }
    }

    @Override
    public void startTextAnimation() {
        Sequent.origin(binding.llText).anim(activity, Animation.FADE_IN_DOWN).duration(300).start();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.tvTapToConnect.setVisibility(View.VISIBLE);
                new FadeInAnimation(binding.tvTapToConnect).animate();
            }
        }, 500);

    }


    @Override
    public void startBottomAnimation() {

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                binding.rlBottom.setVisibility(View.VISIBLE);
                ViewAnimator
                        .animate(binding.rlBottom)
                        .waitForHeight() //wait until a ViewTreeObserver notification
                        .dp().height(0, 150).duration(500)
                        .start();
            }
        }, 500);

    }

    @Override
    public void connectButtonAnimation() {

        disableConnectButton = true;
        try {
            if (vpnStatus != QuickConnectFragment.ConnectionButtonState.CONNECTING && vpnStatus != QuickConnectFragment.ConnectionButtonState.CONNECTED) {
                QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.CONNECTING;

                binding.animationView.loop(false);
                binding.animationView.setAnimation("connecting_button_out.json");
                binding.animationView.addAnimatorListener(animation1);
                binding.animationView.loop(false);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.animationView.playAnimation();
                    }
                }, 50);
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
                if (!TextUtils.isEmpty(responseObject.getPsk())) {

                    VPNProperties.Builder vpnPropertiesBuilder = null;
                    try {
                            vpnPropertiesBuilder = new VPNProperties.Builder(responseObject.getPsk());

                        if (ConnectionProfile.getConnectingProfile().isSplitTunnelingEnabled()) {
                            if (MainActivity.selectedApps.size() > 0) {
                                String[] packagesArray = new String[MainActivity.selectedApps.size()];
                                packagesArray = MainActivity.selectedApps.toArray(packagesArray);

                                vpnPropertiesBuilder.withSplitTunneling(packagesArray);
                            }
                        }

                        if (ConnectionProfile.getConnectingProfile().isMultiPortEnabled()) {
                            if (ConnectionProfile.getConnectingProfile().isAutomaticPortEnabled()) {
                                vpnPropertiesBuilder.withAutomaticPort();
                            } else {
                                vpnPropertiesBuilder.withManualPort(ConnectionProfile.getConnectingProfile().getCustomPort());
                            }
                        }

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
                    }
                }


            }

            public void onError(String message) {

//                disableConnectButton = false;
//                activity.runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//
//                        vpnStatus = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
//                        QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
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

            }

            @Override
            public void onNetworkError(String message) {

//                disableConnectButton = false;
//
//                Log.e("generatePSKCall Network", "exception");
//                activity.runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        vpnStatus = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
//                        QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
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
    public void clickConnectButtonAnimation() {

        connectButtonAnimation();
    }

    @Override
    public void disconnectButton() {
        try {
            binding.animationView.cancelAnimation();
        } catch (Exception e) {

        }
        setupConnectButton();
        isLocationFetched = false;
    }

    @Override
    public void onConnected() {
        Log.e("state", "connected");

        try {

            Utilities.saveBoolean(activity, Constants.CONN_MADE_CHECK, true);

            disableConnectButton = false;

            stopIksIfEnabled();

            if (vpnStatus == QuickConnectFragment.ConnectionButtonState.CONNECTING) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        vpnStatus = QuickConnectFragment.ConnectionButtonState.CONNECTED;
                        QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.CONNECTED;
                        showConnectedLocationFromLocal();
                        binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connected));

                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                getLocationFromIp(getConnectedIp(), activity.getString(R.string.lbl_connected));
                            }
                        }, 2000);
                    }
                });
            } else {

                QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.CONNECTED;
                vpnStatus = QuickConnectFragment.ConnectionButtonState.CONNECTED;


                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        //Do something after 100ms
                        showConnectedLocationFromLocal();
                        try {
                            binding.animationView.cancelAnimation();
                        } catch (Exception e) {

                        }
                        connectedButtonAnimation();

                        binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connected));
                        getLocationFromIp(getConnectedIp(), activity.getString(R.string.lbl_connected));


                    }
                }, 2000);
            }


            //sendConnectedNotification(activity, ConnectionProfile.getConnectingProfile().getCountryName());


        } catch (Exception e) {
            e.printStackTrace();
        }

        if (Utilities.getSavedInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT) >= 0 && isConnecting) {
            Utilities.saveInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT, Utilities.getSavedInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT) + 1);
        }

        if (FeedbackPolicyResponse.getInstance(activity) != null) {
            int duration = 0;
            try {
                duration = FeedbackPolicyResponse.getInstance(activity).getBody().getPolicy().get(0).getDuration();
            } catch (Exception e) {

            } finally {
                if (Utilities.getSavedInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT) == duration && duration > 0) {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (activity != null && !activity.isFinishing()) {
                                RatingDialog ratingDialog = new RatingDialog(activity);
                                ratingDialog.show();
                            }
                        }
                    });
                }

            }
        }


    }

    @Override
    public void onConnected(ConnectionDetails connectionDetails) {

    }


    @Override
    public void onConnecting() {
        try {
            isConnecting = true;
            if (!ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("Smart Connect")) {
                disableConnectButton = false;
            }

            Log.e("state", "connecting");

            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    binding.tvChronometer.setVisibility(View.INVISIBLE);
                    vpnStatus = QuickConnectFragment.ConnectionButtonState.CONNECTING;
                    binding.tvTapToConnect.setText(activity.getString(R.string.lbl_connecting));
                    QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.CONNECTING;
                }
            });

            Log.e("hostname", AppController.getInstance().getAtomManager().getLastDialedHost() + "");
        } catch (Exception e) {

        }

    }


    @Override
    public void onRedialing(AtomException e, ConnectionDetails connectionDetails) {
        try {
            Log.e("connectionAttempts", connectionAttempts + "");
            MixPanelHelper.trackVpnErrorEvent(e.getCode(), e.getMessage(), e.toString(), connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
        } catch (JSONException ex) {
            ex.printStackTrace();
        }

        connectionAttempts++;

    }

    @Override
    public void onDisconnected(boolean isCancelled) {

        try {

            StopWatch.getStopWatch().stop();
            StopWatch.getStopWatch().removeListener();

            resetMixPanelProperties();

            connectStatus = false;

            if (disableConnectButton) {
                binding.animationView.cancelAnimation();
                vpnStatus = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                disableConnectButton = false;
                setupConnectButton();
                return;

            }
            disableConnectButton = false;

            Log.e("isCancelled", isCancelled + "");

            if (!manualDisconnect) {
                startIKSIfEnable();
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        binding.tvChronometer.setVisibility(View.INVISIBLE);
                        binding.animationView.cancelAnimation();
                        setupConnectButton();
                    }
                });
            } else {
                stopIksIfEnabled();
            }

            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    binding.tvChronometer.setVisibility(View.INVISIBLE);
                    vpnStatus = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                    QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                    binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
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
                    if (!isUnableToConnectCalled) {
                        MixPanelHelper.trackVpnDisconnectedEvent(manualDisconnect
                                , Utilities.getTwoDateAndTimesDiff(
                                        Utilities.getSaveData(activity
                                                , Constants.CONNECT_TIME), Utilities.getCurrentAppTime()));
                    }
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
    public void onDialError(final AtomException e, final ConnectionDetails connectionDetails) {

        try {
            Log.e("state", e.getMessage() + " : " + e.getCode() + " : " + e.toString());

            if (e.getCode() != Errors._5039) {

                if (ConnectionProfile.getConnectingProfile().isSmartConnectEnabled()) {

                    try {
                        Log.e("connectionAttempts", connectionAttempts + "");
                        MixPanelHelper.trackVpnErrorEvent(e.getCode(), e.getMessage(), e.toString(), connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                    } catch (JSONException ex) {
                        ex.printStackTrace();
                    }

                    connectionAttempts++;

                    String smartConnectJson = Utilities.getSaveData(activity, Constants.KEY_SMART_CONNECT_SERVERS);
                    SmartConnectResponse smartConnectResponse = Utilities.getObjectFromGSON(smartConnectJson, SmartConnectResponse.class);
                    if (smartConnectResponse != null) {

                        //clickConnectButtonAnimation();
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

                    if (e.getCode() == Errors._5038) {

                        try {
                            Log.e("connectionAttempts", connectionAttempts + "");
                            showUtcToUser(activity, activity.getString(R.string.general_error_message));
                            MixPanelHelper.trackVpnErrorEvent(e.getCode(), e.getMessage(), e.toString(), connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                        } catch (JSONException ex) {
                            ex.printStackTrace();
                        }

                        connectionAttempts++;

                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                disableConnectButton = false;
                                vpnStatus = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                                QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                                binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                                binding.animationView.cancelAnimation();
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

                                            Intent acc = new Intent(activity, SplashActivity.class);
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
                                                vpnStatus = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                                                QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                                                binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                                                try {
                                                    binding.animationView.cancelAnimation();
                                                    setupConnectButton();
                                                    showLocalLocation();
                                                } catch (Exception e) {

                                                }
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
                                                vpnStatus = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                                                QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.DISCONNECT;
                                                binding.tvTapToConnect.setText(activity.getString(R.string.tap_to_connect));
                                                try {
                                                    binding.animationView.cancelAnimation();
                                                    setupConnectButton();
                                                    showLocalLocation();
                                                } catch (Exception e) {

                                                }
                                            }
                                        });

                                    }
                                });
                    } else {

                        if (!isConnectedWithFailOver && isFailOverExist()) {

                            try {
                                Log.e("connectionAttempts", connectionAttempts + "");
                                MixPanelHelper.trackVpnErrorEvent(e.getCode(), e.getMessage(), e.toString(), connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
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
                                        MixPanelHelper.trackVpnErrorEvent(e.getCode(), e.getMessage(), e.toString(), connectionAttempts, isUTCShownToUser, sourceISP, connectionDetails, AppController.getInstance().getAtomManager().getLastDialedProtocol(), isDialedWithFailOver);
                                    } catch (JSONException ex) {
                                        ex.printStackTrace();
                                    }

                                    connectionAttempts++;
                                    onDisconnected(false);
                                }
                            });
                        }

                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void onStateChange(String state) {


        Log.d("state", state);

        try {
            if (!isNetworkConnected()) {
                if (connectStatus) {
                    startIKSIfEnable();
                    AppController.getInstance().getAtomManager().disconnect(activity);
                    //onDisconnected(false);
                }

            }

            if (state.equals("")) {
                onDisconnected(false);
            }
        } catch (Exception ex) {

        }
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
                    if (callFrom.equalsIgnoreCase("Connected")) {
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
                    if (callFrom.equalsIgnoreCase("Disconnect")) {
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
    public void stopIksIfEnabled() {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(activity);
        if (pref.getBoolean("enabled", false)) {
            pref.edit().putBoolean("enabled", false).apply();
            //SinkholeService.stop("switch off", activity);
        }
    }

    @Override
    public void startIKSIfEnable() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            boolean iks = Utilities.getSavedBoolean(activity, Constants.KEY_IKS);
            if (iks) {
                Log.e("IKS", "startIKSIfEnable");
                SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(activity);
                pref.edit().putBoolean("enabled", true).apply();
                //SinkholeService.start("prepared", activity);
            }
        }
    }

    @Override
    public void showLocalLocation() {
        String localLocation = Utilities.getObject(activity, Constants.LOCAL_LOCATION);
        //IpToLocationResponse locationObj = gson.fromJson(localLocation, IpToLocationResponse.class);
        if (localLocation != null) {
            String location = "";
//            if (!TextUtils.isEmpty(locationObj.getCity())) {
//                location = locationObj.getCity() + ", ";
//            }

            if (!TextUtils.isEmpty(localLocation)) {
                location = location + localLocation;
            }

            binding.tvLocation.setText(location.replace("\"", ""));
            //binding.tvIpLocation.setText(localLocation);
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


            //binding.tvIpLocation.setText(locationObj.getIp());

            //startTextAnimation();

            showTimer();

        }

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

        Intent login = new Intent(activity, SplashActivity.class);
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(login);

    }

    private void connectedButtonAnimation() {
        try {
            if (vpnStatus == QuickConnectFragment.ConnectionButtonState.CONNECTED) {
                QuickConnectFragment.connectionButtonState = QuickConnectFragment.ConnectionButtonState.CONNECTED;

                if (animation5 != null) {
                    binding.animationView.removeAnimatorListener(animation5);
                }
                binding.animationView.setAnimation("connected_pulse.json");
                binding.animationView.addAnimatorListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animator) {

                    }

                    @Override
                    public void onAnimationEnd(Animator animator) {

                    }

                    @Override
                    public void onAnimationCancel(Animator animator) {

                    }

                    @Override
                    public void onAnimationRepeat(Animator animator) {

                        if (!isLocationFetched) {
                            if (Utilities.isVPNConnected(activity)) {
                                getLocationFromIp(getConnectedIp(), activity.getString(R.string.lbl_connected));
                            }
                        }

                    }
                });
                binding.animationView.loop(true);

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        binding.animationView.playAnimation();
                    }
                }, 50);

            }
        } catch (Exception e) {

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
            binding.tvLocation.setText("Anonymous");
            binding.tvIpLocation.setText(getConnectedIp());

        } else {
            binding.tvLocation.setText(ConnectionProfile.getConnectingProfile().getCountryName());
            binding.tvIpLocation.setText(getConnectedIp());
        }

        startTextAnimation();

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
                boolean multiPortSupport = false;

                if (finalSmartConnect.getMultiport() == 1) {
                    multiPortSupport = true;
                } else {
                    multiPortSupport = false;
                }
                VPNProperties.Builder vpnPropertiesBuilder = null;
                try {
                    vpnPropertiesBuilder = new VPNProperties.Builder(finalSmartConnect.getDns(),protocol1);
                } catch (AtomValidationException e) {
                    e.printStackTrace();
                }
                if (ConnectionProfile.getConnectingProfile().isSplitTunnelingEnabled()) {
                    if (MainActivity.selectedApps.size() > 0) {
                        String[] packagesArray = new String[MainActivity.selectedApps.size()];
                        packagesArray = MainActivity.selectedApps.toArray(packagesArray);

                        vpnPropertiesBuilder.withSplitTunneling(packagesArray);
                    }
                }

                if (multiPortSupport) {
                    vpnPropertiesBuilder.withAutomaticPort();
                }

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
                boolean multiPortSupport = false;

                if (ConnectionProfile.getConnectingProfile().isMultiPortEnabled()) {
                    multiPortSupport = true;
                } else {
                    multiPortSupport = false;
                }
                VPNProperties.Builder vpnPropertiesBuilder = null;
                try {
                    vpnPropertiesBuilder = new VPNProperties.Builder(dns,protocol1);
                } catch (AtomValidationException e) {
                    e.printStackTrace();
                }
                if (ConnectionProfile.getConnectingProfile().isSplitTunnelingEnabled()) {
                    if (MainActivity.selectedApps.size() > 0) {
                        String[] packagesArray = new String[MainActivity.selectedApps.size()];
                        packagesArray = MainActivity.selectedApps.toArray(packagesArray);

                        vpnPropertiesBuilder.withSplitTunneling(packagesArray);
                    }
                }

                if (multiPortSupport) {
                    vpnPropertiesBuilder.withAutomaticPort();
                }

                if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNUserName()) && !TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNPassword())) {
                    AppController.getInstance().getAtomManager().setVPNCredentials(new VPNCredentials(ConnectionProfile.getConnectingProfile().getsVPNUserName(), ConnectionProfile.getConnectingProfile().getsVPNPassword()));
                    AppController.getInstance().getAtomManager().connect(activity, vpnPropertiesBuilder.build());

                    isConnectedWithFailOver = true;
                    isDialedWithFailOver = true;
                    isFailOverExist = true;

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


    private void setupFailOverConnection() {

        if (ConnectionProfile.getConnectingProfile().getSelectedServerType().equalsIgnoreCase("City")) {
            FailoversRepository failoversRepository = new FailoversRepository();
            failoversRepository.getAllFailoversByCityAndProtocol(String.valueOf(ConnectionProfile.getConnectingProfile().getCityId()), String.valueOf(ConnectionProfile.getConnectingProfile().getProtocolId()), new RealmResultCallback<FailoversTable>() {
                @Override
                public void onSuccess(RealmResults<FailoversTable> list) {

                    if (list != null) {
                        if (list.size() > 0) {
                            if (list.get(0).getFailover() != null) {
                                Log.e("failover", list.get(0).getFailover());

                                startDialingWithFailOver(list.get(0).getFailover(), ConnectionProfile.getConnectingProfile().getProtocolNumber1());
                            }
                        } else {

                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    startIKSIfEnable();
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {


                                            showUtcToUser(activity, activity.getString(R.string.general_error_message));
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
                    showUtcToUser(activity, activity.getString(R.string.general_error_message));
                    showLocalLocation();
                    onDisconnected(false);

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

                                startDialingWithFailOver(list.get(0).getFailover(), ConnectionProfile.getConnectingProfile().getProtocolNumber1());
                            }
                        } else {
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    startIKSIfEnable();
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            showUtcToUser(activity, activity.getString(R.string.general_error_message));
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
                    showUtcToUser(activity, activity.getString(R.string.general_error_message));
                    showLocalLocation();
                    onDisconnected(false);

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

                                    startDialingWithFailOver(list.get(0).getFailover(), ConnectionProfile.getConnectingProfile().getProtocolNumber1());
                                }
                            } else {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        startIKSIfEnable();
                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                showUtcToUser(activity, activity.getString(R.string.general_error_message));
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
                        showUtcToUser(activity, activity.getString(R.string.general_error_message));
                        showLocalLocation();
                        onDisconnected(false);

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

                                    startDialingWithFailOver(list.get(0).getFailover(), ConnectionProfile.getConnectingProfile().getProtocolNumber1());
                                }
                            } else {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        startIKSIfEnable();
                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                showUtcToUser(activity, activity.getString(R.string.general_error_message));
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
                        showUtcToUser(activity, activity.getString(R.string.general_error_message));
                        showLocalLocation();
                        onDisconnected(false);

                    }
                });
            }
        }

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

    public void sendConnectedNotification(final Context context, String connectedTo) {

        if (ConnectionProfile.getConnectingProfile().isSmartConnectEnabled()) {
            connectedTo = "Smart Connect";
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
                (NotificationManager) context.getSystemService(NOTIFICATION_SERVICE);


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

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                //Do something after 4000ms
                cancelNotification(context, CONNECTED_NOTIFICATION_ID);
            }
        }, 4000);


    }


    private void cancelNotification(final Context context, int notifyId) {
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                NotificationManager notificationManager = (NotificationManager) context.getApplicationContext().getSystemService(NOTIFICATION_SERVICE);
                if (notificationManager != null)
                    notificationManager.cancelAll();
            }
        }, 4000);
    }

    private void resetMixPanelProperties() {
        isDialedWithFailOver = true;
        connectionAttempts = 1;
        sourceISP = Utilities.getSaveData(activity, Constants.BEFORE_SOURCE_ISP);
        isUTCShownToUser = false;
        isConnectedWithFailOver = false;
        isConnecting = false;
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

}
