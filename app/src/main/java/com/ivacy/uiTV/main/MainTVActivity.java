package com.ivacy.uiTV.main;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.databinding.DataBindingUtil;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.ConnectionDetails;
import com.ivacy.R;
import com.ivacy.common.GenericDialog;
import com.ivacy.common.StopWatch;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixpanelValidator;
import com.ivacy.data.retrofitResponses.CutOffResultantModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.TvActivityMainBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.MainActivityContract;
import com.ivacy.ui.main.MainActivityPresenter;
import com.purevpn.proxy.ProxyManager;
import com.squareup.picasso.Picasso;

import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;

import javax.inject.Inject;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;

/**
 * Created by asad on 1/23/18.
 */

public class MainTVActivity extends BaseActionBarActivity implements MainActivityContract.View, MainTVContract.View {


    @Inject
    Picasso picasso;

    public static MainTVContract.Presenter mTvPresenter;

    public static ConnectionButtonState connectionButtonState;

    String MODELNAME = android.os.Build.MODEL;
    boolean isAmazonDevice = Build.MANUFACTURER.equalsIgnoreCase("amazon");
    boolean ISFIRETVSTICK = MODELNAME.equalsIgnoreCase("AFTM");
    boolean ISSONY = MODELNAME.equalsIgnoreCase("BRAVIA*");

    private Tracker mTracker;


    @Override
    public void initPurposeStreamingForTv() {
        if (TextUtils.isEmpty(ConnectionDetails.getConnectionDetails().getSelectedServerType())) {
            ConnectionDetails.getConnectionDetails().setSelectedServerType(Constants.COUNTRY_TYPE);
            ConnectionDetails.getConnectionDetails().setCountryName("United States");
            ConnectionDetails.getConnectionDetails().setDialingCode("US");
            if (TextUtils.isEmpty(ConnectionDetails.getConnectionDetails().getServerAddress())) {
                ConnectionDetails.getConnectionDetails().setServerAddress("prox-usla.pointtoserver.com");
                ConnectionDetails.getConnectionDetails().setServerPort("10799");
                ConnectionDetails.getConnectionDetails().setDialedPort(10799);
            }
        }
    }

    public enum ConnectionButtonState {
        CONNECTING,
        CONNECTED,
        DISCONNECT,
        DISABLE
    }

    private MainActivityContract.Presenter mPresenter;
    private static TvActivityMainBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    ActionBarDrawerToggle mDrawerToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_main);
        Utilities.saveBoolean(getApplicationContext(), Constants.APP_OPEN, false);

        if (ISFIRETVSTICK || isAmazonDevice) {
            binding.iAppBar.contentMain.rlBg.setBackgroundResource(R.drawable.bg_1080);
            binding.iAppBar.contentMain.rlMapBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else if (ISSONY) {
            binding.iAppBar.contentMain.rlBg.setBackgroundResource(R.drawable.bg_1080);
            binding.iAppBar.contentMain.rlMapBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else {
            binding.iAppBar.contentMain.rlBg.setBackgroundResource(R.drawable.bg_4k);
            binding.iAppBar.contentMain.rlMapBg.setBackgroundResource(R.drawable.map_bg_4k);
        }

        MixpanelValidator.build(MainTVActivity.this);

        binding.iAppBar.contentMain.tvChronometer.setVisibility(View.GONE);

        AppController.get(this).getComponent().injectMainTVActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new MainActivityPresenter(this, this, ivacyRepository, binding);
        showDrawerItems();

        mPresenter.loadHelpContent(this);

        initPurposeStreamingForTv();

        mTvPresenter = new MainTVPresenter(this, this, ivacyRepository, binding);

        updateCountryInTvView(false);

        onClickInit();

        //Cutoff banner working
        callCutOffAPI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        getCutOffBannerFromStorage();
        //using tracker variable to set Screen Name
        mTracker.setScreenName(getClass().getName());
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker.send(new HitBuilders.ScreenViewBuilder().build());

        if (isVpnConnected()) {
            mTvPresenter.setupConnectedButtonState();
        } else {
            mTvPresenter.setupConnectButton();
        }

    }

    @Override
    public void setPresenter(MainActivityContract.Presenter presenter) {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (Utilities.getSavedBoolean(this, Constants.LOGIN_CHK)) {
            Utilities.saveBoolean(getApplicationContext(), Constants.APP_OPEN, false);
            Utilities.saveBoolean(getApplicationContext(), Constants.NO_THANKS_CHK, false);
            Utilities.saveData(getApplicationContext(), Constants.APP_EXIT_TIME, Utilities.getCurrentAppTime());
            Utilities.saveData(getApplicationContext(), Constants.PREVIOUS_LAUNCH_TIME, Utilities.getSaveData(this, Constants.LAUNCH_TIME));

            try {
                StopWatch.getStopWatch().stop();
                StopWatch.getStopWatch().removeListener();
            } catch (Exception e) {

            }
        }
    }

    @Override
    public void showDrawerItems() {
        try {
            final Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            ActionBar actionBar = getSupportActionBar();
            if (actionBar != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(false);
                getSupportActionBar().setHomeButtonEnabled(true);
                actionBar.setTitle("");
            }
            setupDrawerToggle();

            binding.drawerLayout.addDrawerListener(mDrawerToggle);
        } catch (Exception e) {

        }

        try {
            PackageManager manager = getPackageManager();
            PackageInfo info = manager.getPackageInfo(
                    getPackageName(), 0);
            String version = getString(R.string.app_version) + " " + info.versionName;

            binding.tvAppVersion.setText(version);

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

    }

    @Override
    public void setupDrawerToggle() {

        mDrawerToggle = new ActionBarDrawerToggle(this, binding.drawerLayout, binding.iAppBar.toolbar,
                R.string.app_name, R.string.app_name) {
            public void onDrawerClosed(View view) {
                super.onDrawerClosed(view);

            }

            public void onDrawerOpened(View drawerView) {
                super.onDrawerOpened(drawerView);
                // Do whatever you want here
                binding.drawerList.btQuickConnect.requestFocus();
            }
        };
        //mDrawerToggle = new android.support.v7.app.ActionBarDrawerToggle(this, binding.drawerLayout, binding.iAppBar.toolbar, R.string.app_name, R.string.app_name);
        //This is necessary to change the icon of the Drawer Toggle upon state change.
        mDrawerToggle.setDrawerIndicatorEnabled(false);

        //Drawable drawable = ResourcesCompat.getDrawable(getResources(), android.R.drawable.ic_menu_more, getTheme());
        //mDrawerToggle.setHomeAsUpIndicator(drawable);
        mDrawerToggle.setDrawerIndicatorEnabled(true);
        mDrawerToggle.setToolbarNavigationClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (binding.drawerLayout.isDrawerVisible(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);

                } else {
                    binding.drawerLayout.openDrawer(GravityCompat.START);

                }

            }
        });
        mDrawerToggle.syncState();
    }

    @Override
    public void onClickInit() {
        final DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);

        binding.drawerList.btQuickConnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
            }
        });

        binding.drawerList.btMyAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mPresenter.gotoAccountTVActivity(MainTVActivity.this);
                    }
                }, 300);
            }
        });

        binding.drawerList.btFeedback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mPresenter.gotoFeedbackTVActivity(MainTVActivity.this);
                    }
                }, 300);
            }
        });

        binding.drawerList.btSupportTicket.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mPresenter.gotoSupportTicketTVActivity(MainTVActivity.this);
                    }
                }, 300);
            }
        });

        binding.drawerList.btAboutUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mPresenter.gotoAboutIvacyTVActivity(MainTVActivity.this);
                    }
                }, 300);
            }
        });

        binding.drawerList.btHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                }
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mPresenter.gotoHelpTVActivity(MainTVActivity.this);
                    }
                }, 300);
            }
        });

        binding.iAppBar.contentMain.llCountrySelection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!Utilities.isVPNConnected(MainTVActivity.this)) {
                    if (ConnectionDetails.getConnectionDetails().getSelectedServerType().equalsIgnoreCase(Constants.CHANNEL_TYPE)) {
                        mPresenter.gotoChannelsTVActivity(MainTVActivity.this);
                    } else {
                        mPresenter.gotoCountryTVActivity(MainTVActivity.this);
                    }
                } else {
                    Utilities.showSnackBarSingleline(MainTVActivity.this, getString(R.string.disconnect_vpn_first));
                }
            }
        });

        binding.iAppBar.contentMain.btConnect.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    binding.iAppBar.contentMain.llConnect.setBackgroundResource(R.drawable.circle_gray_transparent);
                } else {
                    binding.iAppBar.contentMain.llConnect.setBackgroundResource(R.drawable.circle_white_transparent);
                }
            }
        });

        binding.iAppBar.contentMain.llCountrySelection.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    binding.iAppBar.contentMain.llCountrySelection.setBackgroundResource(R.drawable.circle_gray);
                } else {
                    binding.iAppBar.contentMain.llCountrySelection.setBackgroundResource(R.drawable.blue_round_button);
                }
            }
        });

        binding.iAppBar.contentMain.btPurposeCountrySelection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!Utilities.isVPNConnected(MainTVActivity.this)) {
                    mPresenter.gotoCountryTVActivity(MainTVActivity.this);
                } else {
                    Utilities.showSnackBarSingleline(MainTVActivity.this, getString(R.string.disconnect_vpn_first));
                }
            }
        });


        binding.iAppBar.contentMain.btPurposeChannelSelection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!Utilities.isVPNConnected(MainTVActivity.this)) {
                    mPresenter.gotoChannelsTVActivity(MainTVActivity.this);
                } else {
                    Utilities.showSnackBarSingleline(MainTVActivity.this, getString(R.string.disconnect_vpn_first));
                }
            }
        });


        binding.iAppBar.contentMain.btConnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mTvPresenter.onConnectClick();
            }
        });
    }

    public static void updateCountryInTvView(boolean makeConnection) {
        if (ConnectionDetails.getConnectionDetails().getSelectedServerType().equalsIgnoreCase(Constants.CHANNEL_TYPE)) {
            binding.iAppBar.contentMain.btCountrySelection.setText(ConnectionDetails.getConnectionDetails().getChannelName());
        } else {
            binding.iAppBar.contentMain.btCountrySelection.setText(ConnectionDetails.getConnectionDetails().getCountryName());
        }

        if (makeConnection) {
            mTvPresenter.onConnectClick();
        }
    }

    @Override
    public void initTabLayout() {

    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
            if (!Utilities.isVPNConnected(this)) {
                mTvPresenter.disconnectVPN();

                StopWatch.getStopWatch().stop();
                StopWatch.getStopWatch().removeListener();
            }
        }
    }


    public boolean isVpnConnected() {
        String iface = "";
        try {
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (networkInterface.isUp())
                    iface = networkInterface.getName();
                Log.d("DEBUG", "IFACE NAME: " + iface);
                if (iface.contains("tun") || iface.contains("ppp") || iface.contains("pptp")) {
                    return true;
                }
            }
        } catch (SocketException e1) {
            e1.printStackTrace();
        }

        return false;
    }

    public void callCutOffAPI() {
        mTvPresenter.callCutOffAPI();
    }

    public void getCutOffBannerFromStorage() {
        mTvPresenter.getCutOffBannerFromStorage();
    }

    @Override
    public void callCutOffBanner(CutOffResultantModel cutOffModel) {
        AppController.totalConnectionCount = 0;
        if (cutOffModel.getType() == com.datalayermodule.common.Constants.CUTOFF_ANNOUNCEMENT_TYPE.POST_CUTOFF &&
                (
                        ProxyManager.INSTANCE.isConnected() ||
                                connectionButtonState == ConnectionButtonState.CONNECTED ||
                                connectionButtonState == ConnectionButtonState.CONNECTING)
        )
            ProxyManager.INSTANCE.disconnect(getApplicationContext());

        GenericDialog.INSTANCE.showAnnouncementAlertDialog(this, cutOffModel.getType(), () -> {
            GenericDialog.INSTANCE.showCutOffAnnouncementAlertDialog(
                    MainTVActivity.this,
                    cutOffModel.getType(),
                    cutOffModel.getMemberAreaUrl());
            return null;
        });
    }
}
