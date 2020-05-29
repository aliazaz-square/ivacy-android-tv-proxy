package com.ivacy.ui.splash;


import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.databinding.DataBindingUtil;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;

import com.ivacy.common.AppExitCheckService;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixPanelHelper;

import com.ivacy.data.source.IvacyRepository;

import com.ivacy.databinding.ActivitySplashBinding;

import com.ivacy.ui.Constants;


import org.json.JSONException;

import javax.inject.Inject;




public class SplashActivity extends BaseActionBarActivity implements SplashActivityContract.View {

    private SplashActivityContract.Presenter mPresenter;
    private ActivitySplashBinding binding;

    @Inject
    IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppController.get(this).getComponent().injectSplashActivity(this);

        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        binding = DataBindingUtil.setContentView(this, R.layout.activity_splash);
        mPresenter = new SplashActivityPresenter(this, this, binding, ivacyRepository);


        if (Utilities.getSavedBoolean(this, Constants.LOG_OUT_USER_FROM_APP)) {
            mPresenter.logOutUser();
        }

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                new Handler().postDelayed(new Runnable() {
                    public void run() {
                        binding.animationView.playAnimation();
                    }
                }, 50);
            }
        });


        new Handler().postDelayed(new Runnable() {
            public void run() {
                mPresenter.getPreviousVersionData(SplashActivity.this);

                mPresenter.launchActivityAfterSometime(SplashActivity.this);
            }
        }, 1);

        FirebaseMessaging.getInstance().subscribeToTopic(Constants.IVACY_FORCE_UPDATED);

        FirebaseMessaging.getInstance().subscribeToTopic(Constants.IVACY_DATA_UPDATED);

        FirebaseMessaging.getInstance().subscribeToTopic(Constants.IVACY_ASSET_UPDATED);

        startService(new Intent(getBaseContext(), AppExitCheckService.class));

        Utilities.saveBoolean(getApplicationContext(), Constants.APP_OPEN, true);
        Utilities.saveBoolean(getApplicationContext(), Constants.APP_LAUNCH_EVENT_CHK, true);

        Utilities.saveData(SplashActivity.this, Constants.LAUNCH_TIME, Utilities.getCurrentAppTime());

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

        mPresenter.manageVersionsHistoryUpdates();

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
        if (binding.animationView != null) {
            binding.animationView.cancelAnimation();
        }
    }


}
