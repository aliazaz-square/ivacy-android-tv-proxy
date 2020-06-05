package com.ivacy.uiTV.channels;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.text.TextUtils;

import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.TvActivityChannelsBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesBinder;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.channels.channelsbinder.ChannelsBinder;
import com.ivacy.uiTV.main.MainTVActivity;

/**
 * Created by asad on 8/24/17.
 */

public class ChannelsPresenter implements ChannelsContract.Presenter {

    private final ChannelsContract.View mView;

    TvActivityChannelsBinding tvBinding;
    Activity activity;



    public ChannelsPresenter(ChannelsContract.View mView, Activity activity, TvActivityChannelsBinding tvBinding) {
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
        ChannelsBinder list = new ChannelsBinder(activity, true);
        tvBinding.setContext(activity);
        tvBinding.setChannelsList(list);

        new Handler().postDelayed(new Runnable(){
            @Override
            public void run() {
                mView.initSelectedViewForChannel();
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
