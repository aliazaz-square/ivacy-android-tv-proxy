package com.ivacy.ui.main.locations;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.text.TextUtils;

import com.datalayermodule.models.Channel;
import com.datalayermodule.models.Country;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.TvActivityLocationBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesBinder;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;

/**
 * Created by asad on 8/24/17.
 */

public class LocationsPresenter implements LocationsContract.Presenter {

    private final LocationsContract.View mView;

    TvActivityLocationBinding tvBinding;
    Activity activity;



    public LocationsPresenter(LocationsContract.View mView, Activity activity, TvActivityLocationBinding tvBinding) {
        this.mView = mView;
        this.tvBinding = tvBinding;
        this.activity = activity;
    }

    @Override
    public void start() {

    }

    /////////////////////// TV METHODS //////////////////////////////

    @Override
    public void listViewTVInit() {
        tvBinding.lvCountries.setEmptyView(tvBinding.empty);
        CountriesBinder list = new CountriesBinder(activity, true);
        tvBinding.setContext(activity);
        tvBinding.setCountriesList(list);

//        new Handler().postDelayed(new Runnable(){
//            @Override
//            public void run() {
//                mView.initSelectedViewForCountry();
//            }
//        }, 1000);
    }

    @Override
    public void gridViewTVItemClick(final int position) {
        if(!Utilities.isVPNConnecting(activity)) {
            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    Country country = (Country) tvBinding.lvCountries.getItemAtPosition(position);
                    setConnectionProfile(country);

                    if (!Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)) {
                        Intent intent = new Intent(activity, LoginTVActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        activity.startActivity(intent);
                        activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                    }else{
                        MainTVActivity.updateCountryInTvView(true);
                        activity.finish();
                        activity.overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
                    }

                }
            }, 100);
        }else{

            AppController.getInstance().getAtomManager().disconnect(activity);
            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    Country country = (Country) tvBinding.lvCountries.getItemAtPosition(position);
                    setConnectionProfile(country);

                    MainTVActivity.updateCountryInTvView(true);

                    activity.finish();
                    activity.overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);

                }
            }, 600);
        }
    }


    private void setConnectionProfile(Country country) {
        if (!TextUtils.isEmpty(country.getName())) {
            ConnectionProfile.getConnectingProfile().setLaunchPackageName("");
            ConnectionProfile.getConnectingProfile().setDialingCode(country.getCode());
            ConnectionProfile.getConnectingProfile().setCountryId(country.getCode());
            ConnectionProfile.getConnectingProfile().setPurposeName(Constants.PURPOSE_LOCATION_TYPE);
            ConnectionProfile.getConnectingProfile().setCountryName(country.getName());
            ConnectionProfile.getConnectingProfile().setSelectedServerType(Constants.COUNTRY_TYPE);
        }
    }
}
