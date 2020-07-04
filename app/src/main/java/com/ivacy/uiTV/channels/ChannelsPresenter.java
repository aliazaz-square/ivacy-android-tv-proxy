package com.ivacy.uiTV.channels;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.text.TextUtils;

import com.datalayermodule.models.Channel;
import com.ivacy.AppController;
import com.ivacy.ConnectionDetails;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.logger.Log;
import com.ivacy.databinding.TvActivityChannelsBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesBinder;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.channels.channelsbinder.ChannelsBinder;
import com.ivacy.uiTV.main.MainTVActivity;
import com.purevpn.proxy.ProxyManager;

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
        tvBinding.lvChannels.setEmptyView(tvBinding.empty);
        ChannelsBinder list = new ChannelsBinder(activity, true);
        tvBinding.setContext(activity);
        tvBinding.setChannelsList(list);

//        new Handler().postDelayed(new Runnable(){
//            @Override
//            public void run() {
//                mView.initSelectedViewForChannel();
//            }
//        }, 1000);
    }

    @Override
    public void gridViewTVItemClick(final int position) {
        if(!Utilities.isVPNConnected(activity)) {
            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    Channel channel = (Channel) tvBinding.lvChannels.getItemAtPosition(position);
                    setConnectionProfile(channel);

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

            //AppController.getInstance().getAtomManager().disconnect(activity);
//            ProxyManager.Companion.disconnect(activity);
//            final Handler handler = new Handler();
//            handler.postDelayed(new Runnable() {
//                @Override
//                public void run() {
//
//                    Channel channel = (Channel) tvBinding.lvChannels.getItemAtPosition(position);
//                    setConnectionProfile(channel);
//
//                    MainTVActivity.updateCountryInTvView(true);
//
//                    activity.finish();
//                    activity.overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
//
//                }
//            }, 600);
        }
    }

    private void setConnectionProfile(Channel channel) {
        if (!TextUtils.isEmpty(channel.getName())) {

            if(!TextUtils.isEmpty(channel.getPackageName())) {
                ConnectionDetails.getConnectionDetails().setLaunchPackageName(channel.getPackageName());
            }

            if(!TextUtils.isEmpty(channel.getPackageName())) {
                ConnectionDetails.getConnectionDetails().setLaunchPackageName(channel.getPackageName());
            }
            ConnectionDetails.getConnectionDetails().setDialingCode(channel.getCode());
//            ConnectionDetails.getConnectionDetails().setChannelId(channel.getCode());
            ConnectionDetails.getConnectionDetails().setChannelName(channel.getName());
            ConnectionDetails.getConnectionDetails().setSelectedServerType(Constants.CHANNEL_TYPE);
            ConnectionDetails.getConnectionDetails().setConnectionAttempts(1);
            ConnectionDetails.getConnectionDetails().setServerAddress(channel.getFailoverHost());
            if(!TextUtils.isEmpty(channel.getFailoverPort())) {
                ConnectionDetails.getConnectionDetails().setServerPort(channel.getFailoverPort());
                ConnectionDetails.getConnectionDetails().setDialedPort(Integer.parseInt(channel.getFailoverPort()));
            }

            ConnectionDetails.getConnectionDetails().setCountryName("");
//            ConnectionDetails.getConnectionDetails().setCountryId("");
        }
    }
}
