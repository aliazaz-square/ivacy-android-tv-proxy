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
        void addDrawerItems(MainActivity context);
        DrawerItemModel[] getDrawerItems();
        void onClickDrawerItems(int version,int position, Context context);
        void onClickDrawerItems(int position, Context context);
        void onClickHelpMenu(Context context);
        void onClickProfile(Context context);
        void onClickSignInOrSignUp(Context context);
        void loadHelpContent(Context context);

        ///////////  TV MEHTODS ///////////////////////
        void gotoAccountTVActivity(Context context);
        void gotoAboutIvacyTVActivity(Context context);
        void gotoProtocolsTVActivity(Context context);
        void gotoHelpTVActivity(Context context);
        void gotoLocationTVActivity(Context context);
        void gotoSupportTicketTVActivity(Context context);
        void gotoFeedbackTVActivity(Context context);
        //FailoverModel loadFailoverFromAsset(Context context);
    }

}
