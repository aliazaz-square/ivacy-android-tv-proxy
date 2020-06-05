package com.ivacy.uiTV.channels;


import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;
import com.ivacy.ui.main.quickConnect.QuickConnectContract;

/**
 * Created by asad on 8/24/17.
 */

public class ChannelsContract {
    public interface View extends BaseView<QuickConnectContract.Presenter> {
        void onClickInit();
        void initSelectedViewForChannel();
    }

    public interface Presenter extends BasePresenter {

        /////////////////////// TV METHODS //////////////////////////////
        void listViewTVInit();

        void gridViewTVItemClick(int position);
    }
}
