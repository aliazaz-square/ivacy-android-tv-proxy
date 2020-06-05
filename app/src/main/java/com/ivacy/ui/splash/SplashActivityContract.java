package com.ivacy.ui.splash;

import android.content.Context;

import com.datalayermodule.models.AllJsonModel;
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
        AllJsonModel loadJSONFromAsset(Context context, String fileName);
        void getAllDataDBPopulate(Context context, boolean tv);
        void copyAssetFileIfExist(Context context, String fileName);
        void checkForUpdate();
        void logOutUser();
        void getPreviousVersionData(Context context);

        ////////////////////////////////////// TV METHODS //////////////////////////////////////
        void launchTvActivityAfterSometime();

    }
}
