package com.ivacy.uiTV.splash;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Bundle;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.google.firebase.messaging.FirebaseMessaging;
import com.ivacy.common.AppExitCheckService;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.databinding.TvActivitySplashBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.splash.SplashActivityContract;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.ui.splash.SplashActivityPresenter;

import org.json.JSONException;

import javax.inject.Inject;

public class SplashTVActivity extends BaseActionBarActivity implements SplashActivityContract.View {

    private SplashActivityContract.Presenter mPresenter;
    private TvActivitySplashBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    @Inject
    public Context applicationContext;

    String MODEL_NAME = android.os.Build.MODEL;
    boolean isAmazonDevice = Build.MANUFACTURER.equalsIgnoreCase("amazon");
    boolean IS_FIRE_TV_STICK = MODEL_NAME.equalsIgnoreCase("AFTM");
    boolean IS_SONY = MODEL_NAME.equalsIgnoreCase("BRAVIA*");

    private Tracker mTracker;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_splash);

        if (IS_FIRE_TV_STICK || isAmazonDevice) {
            binding.llBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else if (IS_SONY) {
            binding.llBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else {
            binding.llBg.setBackgroundResource(R.drawable.map_bg_4k);
        }

        AppController.get(this).getComponent().injectSplashTVActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new SplashActivityPresenter(applicationContext,this, this, binding, ivacyRepository);
        mPresenter.start();

        if (Utilities.getSavedBoolean(this, Constants.LOG_OUT_USER_FROM_APP)) {
            mPresenter.logOutUser();
        }

        new Handler().postDelayed(new Runnable() {
            public void run() {
                mPresenter.launchTvActivityAfterSometime();
            }
        }, 1);

        startService(new Intent(getBaseContext(), AppExitCheckService.class));

        Utilities.saveBoolean(getApplicationContext(), Constants.APP_OPEN, true);
        Utilities.saveBoolean(getApplicationContext(), Constants.APP_LAUNCH_EVENT_CHK, true);

        Utilities.saveData(SplashTVActivity.this, Constants.LAUNCH_TIME, Utilities.getCurrentAppTime());

        if (Utilities.getSavedBoolean(this, Constants.APP_LAUNCH_EVENT_CHK)) {
            try {
                if (Utilities.getSaveData(this, Constants.PREVIOUS_LAUNCH_TIME) != null) {
                    MixPanelHelper.trackAppExitEvent(
                            Utilities.getSavedBoolean(getApplicationContext(), Constants.CONN_MADE_CHECK)
                            , Utilities.getTwoDateAndTimesDiff(
                                    Utilities.getSaveData(this
                                            , Constants.PREVIOUS_LAUNCH_TIME),
                                    Utilities.getSaveData(this
                                            , Constants.APP_EXIT_TIME)));
                }
                Utilities.saveBoolean(this, Constants.CONN_MADE_CHECK, false);
                MixPanelHelper.trackAppLaunchEvent(Utilities.getSaveData(this, Constants.LAUNCH_TIME));
                Utilities.saveBoolean(this, Constants.APP_LAUNCH_EVENT_CHK, false);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        //using tracker variable to set Screen Name
        mTracker.setScreenName(getClass().getName());
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker.send(new HitBuilders.ScreenViewBuilder().build());
    }

    @Override
    public void setPresenter(SplashActivityContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {

    }

    @Override
    public void showResponseError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showNetworkError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

}
