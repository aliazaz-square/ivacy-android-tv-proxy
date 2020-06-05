package com.ivacy.ui.main;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.net.ConnectivityManager;
import android.os.Handler;
import android.system.Os;
import android.view.View;

import com.datalayermodule.models.failovers.FailoverModel;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.fragments.DialogListener;
import com.ivacy.common.logger.Log;
import com.ivacy.data.models.HelpContent;
import com.ivacy.data.retrofitResponses.HelpContentResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.ActivityMainBinding;
import com.ivacy.databinding.TvActivityMainBinding;
import com.ivacy.uiTV.aboutivacy.AboutIvacyTVActivity;
import com.ivacy.uiTV.channels.ChannelsTVActivity;
import com.ivacy.uiTV.feedback.FeedbackTVActivity;
import com.ivacy.uiTV.help.HelpTVActivity;
import com.ivacy.uiTV.location.LocationTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.uiTV.profile.ProfileTVActivity;
import com.ivacy.uiTV.supportTicket.SupportTicketTVActivity;

import java.util.Collections;

/**
 * Created by asad on 8/24/17.
 */

public class MainActivityPresenter implements MainActivityContract.Presenter {

    private final MainActivityContract.View mView;
    DrawerItemModel[] drawerItem;

    ActivityMainBinding binding;
    IvacyRepository ivacyRepository;

    MainTVActivity mTvActivity;

    TvActivityMainBinding tvBinding;

    public MainActivityPresenter(MainActivityContract.View mView, MainTVActivity mTvActivity, IvacyRepository ivacyRepository, TvActivityMainBinding tvBinding) {
        this.mView = mView;
        this.mTvActivity = mTvActivity;
        this.tvBinding = tvBinding;
        this.ivacyRepository = ivacyRepository;
    }

    @Override
    public void start() {

    }

    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) AppController.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
        if(cm!=null && cm.getActiveNetworkInfo()!=null) {
            return cm.getActiveNetworkInfo() != null;
        }else{
            return false;
        }
    }

    @Override
    public void loadHelpContent(final Context context) {
        ivacyRepository.getHelpContent(new GeneralCallback<HelpContentResponse>() {
            @Override
            public void onSuccess(HelpContentResponse responseObject) {
                if(responseObject!=null){

                    Collections.sort(responseObject.getBody().getHelpContent(), HelpContent.sortComparator);

                    Utilities.saveObject(context,"HelpContent",responseObject.getBody());
                    Utilities.saveData(context,"HelpContentTimeStamp",responseObject.getBody().getSTimeStamp());

                }
            }

            @Override
            public void onError(String message) {

            }

            @Override
            public void onError(int code, String message) {

            }

            @Override
            public void onNetworkError(String message) {

            }
        });
    }

    ////////////////  TV MEHTODS ///////////////////////

    @Override
    public void gotoAccountTVActivity(Context context) {
        Intent intent = new Intent(context, ProfileTVActivity.class);
        context.startActivity(intent);
        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void gotoAboutIvacyTVActivity(Context context) {
        Intent intent = new Intent(context, AboutIvacyTVActivity.class);
        context.startActivity(intent);
        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
    }


    @Override
    public void gotoHelpTVActivity(Context context) {
        Intent intent = new Intent(context, HelpTVActivity.class);
        context.startActivity(intent);
        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void gotoCountryTVActivity(Context context) {
       Intent intent = new Intent(context, LocationTVActivity.class);
       context.startActivity(intent);
       ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void gotoChannelsTVActivity(Context context) {
        Intent intent = new Intent(context, ChannelsTVActivity.class);
        context.startActivity(intent);
        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void gotoSupportTicketTVActivity(Context context) {
        Intent intent = new Intent(context, SupportTicketTVActivity.class);
        context.startActivity(intent);
        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void gotoFeedbackTVActivity(Context context) {
        Intent intent = new Intent(context, FeedbackTVActivity.class);
        context.startActivity(intent);
        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
    }

//    @Override
//    public FailoverModel loadFailoverFromAsset(Context context) {
//        String json = null;
//        try {
//            InputStream is = context.getAssets().open("json/failover.json");
//            int size = is.available();
//            byte[] buffer = new byte[size];
//            is.read(buffer);
//            is.close();
//            json = new String(buffer, "UTF-8");
//            //Log.e("json", json);
//
//            Gson gson = new GsonBuilder().serializeNulls().create();
//
//            FailoverModel response = gson.fromJson(json, FailoverModel.class);
//
//            if (response != null) {
//                return response;
//            } else {
//                return null;
//            }
//
//        } catch (IOException ex) {
//            ex.printStackTrace();
//            return null;
//        }
//    }

}
