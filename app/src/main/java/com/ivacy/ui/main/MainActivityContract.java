package com.ivacy.ui.main;

import android.content.Context;

import com.datalayermodule.models.failovers.FailoverModel;
import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 8/24/17.
 */

public class MainActivityContract {

    public interface View extends BaseView<Presenter> {
        void showDrawerItems();
        void setupDrawerToggle();
        void onClickInit();
        void initTabLayout();
    }

    public interface Presenter extends BasePresenter {
        void loadHelpContent(Context context);

        ///////////  TV MEHTODS ///////////////////////
        void gotoAccountTVActivity(Context context);
        void gotoAboutIvacyTVActivity(Context context);
        void gotoHelpTVActivity(Context context);
        void gotoCountryTVActivity(Context context);
        void gotoChannelsTVActivity(Context context);
        void gotoSupportTicketTVActivity(Context context);
        void gotoFeedbackTVActivity(Context context);
        //FailoverModel loadFailoverFromAsset(Context context);
    }

}
