package com.ivacy.ui.main.locations;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.text.TextUtils;

import com.datalayermodule.models.Country;
import com.ivacy.ConnectionDetails;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.TvActivityLocationBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesBinder;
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

    @Override
    public void listViewTVInit() {
        tvBinding.lvCountries.setEmptyView(tvBinding.empty);
        CountriesBinder list = new CountriesBinder(activity, true);
        tvBinding.setContext(activity);
        tvBinding.setCountriesList(list);
    }

    @Override
    public void gridViewTVItemClick(final int position) {
        if(!Utilities.isVPNConnected(activity)) {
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
        }
    }


    private void setConnectionProfile(Country country) {
        if (!TextUtils.isEmpty(country.getName())) {
            ConnectionDetails.getConnectionDetails().setLaunchPackageName("");
            ConnectionDetails.getConnectionDetails().setDialingCode(country.getCode());
//            ConnectionDetails.getConnectionDetails().setCountryId(country.getCode());
            ConnectionDetails.getConnectionDetails().setCountryName(country.getName());
            ConnectionDetails.getConnectionDetails().setSelectedServerType(Constants.COUNTRY_TYPE);
            ConnectionDetails.getConnectionDetails().setConnectionAttempts(1);
            ConnectionDetails.getConnectionDetails().setServerAddress(country.getFailoverHost());
            if(!TextUtils.isEmpty(country.getFailoverPort())) {
                ConnectionDetails.getConnectionDetails().setServerPort(country.getFailoverPort());
                ConnectionDetails.getConnectionDetails().setDialedPort(Integer.parseInt(country.getFailoverPort()));
            }

            ConnectionDetails.getConnectionDetails().setChannelName("");
//            ConnectionDetails.getConnectionDetails().setChannelId("");
        }

    }
}
