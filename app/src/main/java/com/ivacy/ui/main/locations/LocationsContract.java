package com.ivacy.ui.main.locations;

import android.view.View;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;
import com.ivacy.ui.main.quickConnect.QuickConnectContract;

/**
 * Created by asad on 8/24/17.
 */

public class LocationsContract {
    public interface View extends BaseView<QuickConnectContract.Presenter> {
        void onClickInit();
        void initSelectedViewForCountry();
    }

    public interface Presenter extends BasePresenter {

        /////////////////////// TV METHODS //////////////////////////////
        void listViewTVInit();
        void gridViewTVItemClick(int position);
    }
}
