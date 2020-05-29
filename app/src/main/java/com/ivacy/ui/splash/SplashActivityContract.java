package com.ivacy.ui.splash;

import android.content.Context;

import com.datalayermodule.models.AllJsonModel;
import com.ivacy.databinding.ActivitySplashBinding;
import com.ivacy.databinding.TvActivitySplashBinding;
import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 8/23/17.
 */

public class SplashActivityContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
        void showResponseError(String message);
        void showNetworkError(String message);
    }

    public interface Presenter extends BasePresenter {
        void launchActivityAfterSometime(SplashActivity context);
        AllJsonModel loadJSONFromAsset(Context context);
        void getAllDataDBPopulate(Context context, boolean tv);
        void getFailOversPopulate(Context context, boolean tv);
        void getIp2Location();
        void getDataFromLocal(Context context, boolean tv);
        void getFailOverDataFromLocal(Context context, boolean tv);
        void getPreviousVersionData(Context context);
        void checkForUpdate();
        void logOutUser();
        void manageVersionsHistoryUpdates();

        ////////////////////////////////////// TV METHODS //////////////////////////////////////
        void launchTvActivityAfterSometime();

    }
}
