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
        void initSelectedViewForCity();
    }

    public interface Presenter extends BasePresenter {
        void listViewInit();
        void citiesListItemClick(int pos);
        void countriesListItemClick(int pos);
        void citiesOnClick();
        void countriesOnClick();

        /////////////////////// TV METHODS //////////////////////////////
        void listViewTVInit();
        void gridViewTVItemClick(int position);
    }
}
