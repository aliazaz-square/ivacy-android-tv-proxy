package com.ivacy.ui.main.locations;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;

import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.FragmentLocationsBinding;
import com.ivacy.databinding.TvActivityLocationBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.locations.citiesListBinder.CitiesBinder;
import com.ivacy.ui.main.locations.citiesListBinder.CitiesListModel;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesBinder;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel;
import com.ivacy.ui.main.purposes.purposesDataBinder.PurposesList;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.ui.profile.ProfileActivity;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;

/**
 * Created by asad on 8/24/17.
 */

public class LocationsPresenter implements LocationsContract.Presenter {

    private final LocationsContract.View mView;

    FragmentLocationsBinding binding;
    TvActivityLocationBinding tvBinding;
    Activity activity;

    public LocationsPresenter(LocationsContract.View mView, Activity activity, FragmentLocationsBinding binding) {
        this.mView = mView;
        this.binding = binding;
        this.activity = activity;
    }

    public LocationsPresenter(LocationsContract.View mView, Activity activity, TvActivityLocationBinding tvBinding) {
        this.mView = mView;
        this.tvBinding = tvBinding;
        this.activity = activity;
    }

    @Override
    public void start() {

    }

    @Override
    public void listViewInit() {
        binding.lvCountries.setEmptyView(binding.empty);
        CountriesBinder list = new CountriesBinder(activity, false);
        binding.setContext(activity);
        binding.setCountriesList(list);

        binding.lvCities.setEmptyView(binding.empty);
        CitiesBinder list1 = new CitiesBinder(activity);
        binding.setContext(activity);
        binding.setCitiesList(list1);

        LocationsFragment.protocolChange = false;

        new Handler().postDelayed(new Runnable(){
            @Override
            public void run() {
                mView.initSelectedViewForCountry();
            }
        }, 1000);

    }

    @Override
    public void citiesListItemClick(int pos) {

//        if (!Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)) {
//            Intent intent = new Intent(activity, LoginActivity.class);
//            activity.startActivity(intent);
//            ((Activity)activity).overridePendingTransition(R.anim.enter, R.anim.exit);
//            return;
//        }
//
//        if (ConnectionProfile.getConnectingProfile().getiIsPremium() < 1) {
//            Intent intent = new Intent(activity, PricingActivity.class);
//            activity.startActivity(intent);
//            ((Activity)activity).overridePendingTransition(R.anim.enter, R.anim.exit);
//            return;
//        }
//
//        CitiesListModel cities = (CitiesListModel)binding.lvCities.getItemAtPosition(pos);
//
//        if(TextUtils.isEmpty(cities.getCity_id())){
//            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
//        }else{
//            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
//            ConnectionProfile.getConnectingProfile().setCountry_id(Integer.valueOf(cities.getCountry_id()));
//            ConnectionProfile.getConnectingProfile().setCountryName(cities.getCountryName());
//            ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(cities.getCountryIcon()));
//
//            ConnectionProfile.getConnectingProfile().setCity_id(Integer.valueOf(cities.getCity_id()));
//            ConnectionProfile.getConnectingProfile().setCityName(cities.getCityName());
//        }
//
//        MainActivity.viewPager.setCurrentItem(1);
//        QuickConnectPresenter.updateBottomView(activity, true);
    }

    @Override
    public void countriesListItemClick(int pos) {

//        if (!Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)) {
//            Intent intent = new Intent(activity, LoginActivity.class);
//            activity.startActivity(intent);
//            ((Activity)activity).overridePendingTransition(R.anim.enter, R.anim.exit);
//            return;
//        }
//
//        if (ConnectionProfile.getConnectingProfile().getiIsPremium() < 1) {
//            Intent intent = new Intent(activity, PricingActivity.class);
//            activity.startActivity(intent);
//            ((Activity)activity).overridePendingTransition(R.anim.enter, R.anim.exit);
//            return;
//        }
//
//        CountriesListModel country = (CountriesListModel)binding.lvCountries.getItemAtPosition(pos);
//        if(TextUtils.isEmpty(country.getCountry_id())){
//            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
//        }else{
//            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
//            ConnectionProfile.getConnectingProfile().setCountry_id(Integer.valueOf(country.getCountry_id()));
//            ConnectionProfile.getConnectingProfile().setCountryName(country.getCountryName());
//            ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(country.getCountryIcon()));
//            ConnectionProfile.getConnectingProfile().setCity_id(0);
//            ConnectionProfile.getConnectingProfile().setCityName("");
//
//        }
//
//        MainActivity.viewPager.setCurrentItem(1);
//        QuickConnectPresenter.updateBottomView(activity, true);
    }

    @Override
    public void citiesOnClick() {
        binding.lvCountries.setVisibility(View.GONE);
        binding.lvCities.setVisibility(View.VISIBLE);
        binding.etSearch.setText("");
        mView.initSelectedViewForCity();
    }

    @Override
    public void countriesOnClick() {
        binding.lvCountries.setVisibility(View.VISIBLE);
        binding.lvCities.setVisibility(View.GONE);
        binding.etSearch.setText("");
        mView.initSelectedViewForCountry();
    }

    /////////////////////// TV METHODS //////////////////////////////

    @Override
    public void listViewTVInit() {
        tvBinding.lvCountries.setEmptyView(tvBinding.empty);
        CountriesBinder list = new CountriesBinder(activity, true);
        tvBinding.setContext(activity);
        tvBinding.setCountriesList(list);

        new Handler().postDelayed(new Runnable(){
            @Override
            public void run() {
                mView.initSelectedViewForCountry();
            }
        }, 1000);
    }

    @Override
    public void gridViewTVItemClick(final int position) {
        if(!Utilities.isVPNConnecting(activity)) {
            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    CountriesListModel country = (CountriesListModel) tvBinding.lvCountries.getItemAtPosition(position);
                    if (TextUtils.isEmpty(country.getCountryId())) {
                        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
                        ConnectionProfile.getConnectingProfile().setCountryId(0);
                        ConnectionProfile.getConnectingProfile().setPurposeId(1);

                        ConnectionProfile.getConnectingProfile().setSelectedServerType("Smart Connect");

                    } else {

                        ConnectionProfile.getConnectingProfile().setSelectedServerType("Country");

                        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                        ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(country.getCountryId()));
                        ConnectionProfile.getConnectingProfile().setCountryName(country.getCountryName());
                        ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(country.getCountryIcon()));
                        ConnectionProfile.getConnectingProfile().setPurposeId(1);
                    }

                    ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");


                    if (!Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)) {
                        Intent intent = new Intent(activity, LoginTVActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        activity.startActivity(intent);
                        activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                        //MainTVActivity.updateCountryInTvView(false);

/*                    } else if (ConnectionProfile.getConnectingProfile().getiIsPremium() < 1) {
                        Intent intent = new Intent(activity, PricingActivity.class);
                        activity.startActivity(intent);
                        ((Activity)activity).overridePendingTransition(R.anim.enter, R.anim.exit);
                        MainTVActivity.updateCountryInTvView();
*/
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

                    CountriesListModel country = (CountriesListModel) tvBinding.lvCountries.getItemAtPosition(position);
                    if (TextUtils.isEmpty(country.getCountryId())) {
                        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
                        ConnectionProfile.getConnectingProfile().setCountryId(0);
                        ConnectionProfile.getConnectingProfile().setPurposeId(1);

                        ConnectionProfile.getConnectingProfile().setSelectedServerType("Smart Connect");

                    } else {

                        ConnectionProfile.getConnectingProfile().setSelectedServerType("Country");

                        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                        ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(country.getCountryId()));
                        ConnectionProfile.getConnectingProfile().setCountryName(country.getCountryName());
                        ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(country.getCountryIcon()));

                        ConnectionProfile.getConnectingProfile().setPurposeId(1);
                    }

                    ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");

                    MainTVActivity.updateCountryInTvView(true);

                    activity.finish();
                    activity.overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);

                }
            }, 600);
            // Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
        }
    }
}
