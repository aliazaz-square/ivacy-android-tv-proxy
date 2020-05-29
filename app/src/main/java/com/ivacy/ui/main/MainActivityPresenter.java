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
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.aboutIvacy.AboutIvacyActivity;
import com.ivacy.ui.authentication.AuthenticationActivity;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.feedback.FeedbackActivity;
import com.ivacy.ui.help.HelpActivity;
import com.ivacy.ui.language.LanguageActivity;
import com.ivacy.ui.multiPort.MultiPortActivity;
import com.ivacy.ui.profile.ProfileActivity;
import com.ivacy.ui.protocols.ProtocolsActivity;
import com.ivacy.ui.splash.SplashActivity;
import com.ivacy.ui.splitTunneling.SplitTunnelingActivity;
import com.ivacy.uiTV.aboutivacy.AboutIvacyTVActivity;
import com.ivacy.uiTV.feedback.FeedbackTVActivity;
import com.ivacy.uiTV.help.HelpTVActivity;
import com.ivacy.uiTV.location.LocationTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.uiTV.profile.ProfileTVActivity;
import com.ivacy.uiTV.protocols.ProtocolsTVActivity;
import com.ivacy.uiTV.supportTicket.SupportTicketTVActivity;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;

/**
 * Created by asad on 8/24/17.
 */

public class MainActivityPresenter implements MainActivityContract.Presenter {

    private final MainActivityContract.View mView;
    DrawerItemModel[] drawerItem;

    MainActivity mActivity;

    ActivityMainBinding binding;
    IvacyRepository ivacyRepository;

    MainTVActivity mTvActivity;

    TvActivityMainBinding tvBinding;

    public MainActivityPresenter(MainActivityContract.View mView, MainActivity mActivity, IvacyRepository ivacyRepository, ActivityMainBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.binding = binding;
        this.ivacyRepository = ivacyRepository;
    }

    public MainActivityPresenter(MainActivityContract.View mView, MainTVActivity mTvActivity, IvacyRepository ivacyRepository, TvActivityMainBinding tvBinding) {
        this.mView = mView;
        this.mTvActivity = mTvActivity;
        this.tvBinding = tvBinding;
        this.ivacyRepository = ivacyRepository;
    }

    @Override
    public void start() {

    }

    @Override
    public void addDrawerItems(MainActivity context) {

        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // only for gingerbread and newer versions

            drawerItem = new DrawerItemModel[8];
            drawerItem[0] = new DrawerItemModel(R.drawable.ic_menu_iks, context.getResources().getString(R.string.internet_kill_switch), true, false);
            drawerItem[1] = new DrawerItemModel(R.drawable.ic_menu_splittunneling, context.getResources().getString(R.string.split_tunneling), false, true);
            drawerItem[2] = new DrawerItemModel(R.drawable.ic_menu_mutliport, context.getResources().getString(R.string.multi_port), false, true);
            drawerItem[3] = new DrawerItemModel(R.drawable.ic_menu_protocols, context.getResources().getString(R.string.protocol), false, true);
            // drawerItem[4] = new DrawerItemModel(R.drawable.ic_menu_language, context.getResources().getString(R.string.language), false, true);
            drawerItem[4] = new DrawerItemModel(R.drawable.ic_menu_about, context.getResources().getString(R.string.about), false, true);
            drawerItem[5] = new DrawerItemModel(R.drawable.ic_menu_feedback, context.getResources().getString(R.string.app_feedback), false, true);
            drawerItem[6] = new DrawerItemModel(R.drawable.ic_menu_share, context.getResources().getString(R.string.sharenow), false, false);
            drawerItem[7] = new DrawerItemModel(R.drawable.ic_menu_logout, context.getResources().getString(R.string.log_out), false, false);

            mView.showDrawerItems();

        }else{

            drawerItem = new DrawerItemModel[6];
            drawerItem[0] = new DrawerItemModel(R.drawable.ic_menu_mutliport, context.getResources().getString(R.string.multi_port), false, true);
            drawerItem[1] = new DrawerItemModel(R.drawable.ic_menu_protocols, context.getResources().getString(R.string.protocol), false, true);
            // drawerItem[4] = new DrawerItemModel(R.drawable.ic_menu_language, context.getResources().getString(R.string.language), false, true);
            drawerItem[2] = new DrawerItemModel(R.drawable.ic_menu_about, context.getResources().getString(R.string.about), false, true);
            drawerItem[3] = new DrawerItemModel(R.drawable.ic_menu_feedback, context.getResources().getString(R.string.app_feedback), false, true);
            drawerItem[4] = new DrawerItemModel(R.drawable.ic_menu_share, context.getResources().getString(R.string.sharenow), false, false);
            drawerItem[5] = new DrawerItemModel(R.drawable.ic_menu_logout, context.getResources().getString(R.string.log_out), false, false);

            mView.showDrawerItems();

        }
    }

    @Override
    public DrawerItemModel[] getDrawerItems() {
        return drawerItem;
    }

    @Override
    public void onClickDrawerItems(int version, int position,final Context context) {

            switch (position) {
                case 0://iks

                    if(Utilities.isVPNConnecting(context)){
                        Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
                    }else {
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                Intent intent = new Intent(context, MultiPortActivity.class);
                                context.startActivity(intent);
                                ((Activity) context).overridePendingTransition(R.anim.enter, R.anim.exit);
                            }
                        }, 250);
                    }
                    break;
                case 1://protocols
                    if(Utilities.isVPNConnecting(context)){
                        Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
                    }else {
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                Intent intent = new Intent(context, ProtocolsActivity.class);
                                context.startActivity(intent);
                                ((Activity) context).overridePendingTransition(R.anim.enter, R.anim.exit);
                            }
                        }, 250);
                    }
                    break;
//            case 4://language
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        Intent intent = new Intent(context, LanguageActivity.class);
//                        context.startActivity(intent);
//                        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
//                    }
//                }, 250);
//                break;
                case 2://about
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(context, AboutIvacyActivity.class);
                            context.startActivity(intent);
                            ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
                        }
                    }, 250);
                    break;
                case 3://app feedback
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(context, FeedbackActivity.class);
                            context.startActivity(intent);
                            ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
                        }
                    }, 250);
                    break;
                case 4://share now
                    String shareBody = "http://play.google.com/store/apps/details?id="+context.getPackageName();
                    shareBody = mActivity.getString(R.string.share_message_content)+" "+shareBody;
                    Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
                    sharingIntent.setType("text/plain");
                    sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Ivacy");
                    sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
                    context.startActivity(Intent.createChooser(sharingIntent, context.getResources().getString(R.string.share_using)));
                    break;
                case 5://logout

                    if(Utilities.isVPNConnecting(context)){
                        Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
                    }else {
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                final BaseActionBarActivity activity = (BaseActionBarActivity) context;
                                activity.showDialog(
                                        context.getString(R.string.logout_title)
                                        , context.getString(R.string.logout_message)
                                        , context.getString(R.string.logout_positive)
                                        , context.getString(R.string.logout_negative)
                                        , new DialogListener() {
                                            @Override
                                            public void onPositiveButtonClick() {

                                                Utilities.saveBoolean(mActivity
                                                        , Constants.LOGIN_CHK
                                                        , false);

                                                try {
                                                    SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                                                            Context.MODE_PRIVATE);
                                                    sp.edit().remove(Constants.CLIENT_ID).apply();

                                                    ConnectionProfile.getConnectingProfile().setEmail("");
                                                    ConnectionProfile.getConnectingProfile().setClientId("");
                                                    ConnectionProfile.getConnectingProfile().setUuid("");
                                                    ConnectionProfile.getConnectingProfile().setUsername("");
                                                    ConnectionProfile.getConnectingProfile().setFirstname("");
                                                    ConnectionProfile.getConnectingProfile().setLastname("");
                                                    ConnectionProfile.getConnectingProfile().setPlan("");
                                                    ConnectionProfile.getConnectingProfile().setExpiry("");
                                                    ConnectionProfile.getConnectingProfile().setiIsPremium(-1);
                                                    ConnectionProfile.getConnectingProfile().setsVPNUserName("");
                                                    ConnectionProfile.getConnectingProfile().setsVPNPassword("");
                                                    ConnectionProfile.getConnectingProfile().setsSKU("");
                                                    ConnectionProfile.getConnectingProfile().setsGUID("");

                                                } catch (Exception e) {
                                                    Log.e("exception",e.toString());
                                                }

                                                binding.header.llLogoutLayout.setVisibility(View.VISIBLE);
                                                binding.header.llLoginLayout.setVisibility(View.GONE);
                                                Intent acc = new Intent(mActivity, SplashActivity.class);
                                                mActivity.startActivity(acc);
                                                mActivity.overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
                                                mActivity.finish();
                                            }

                                            @Override
                                            public void onNegativeButtonClick() {

                                            }
                                        });
                            }
                        }, 250);
                    }
                    break;

                default:
                    break;
            }

    }

    @Override
    public void onClickDrawerItems(int position, final Context context) {
        switch (position) {
            case 0://iks

                if(Utilities.isVPNConnecting(mActivity)){
                    Log.e("connected","connected");
                    Utilities.showSnackBarSingleline(mActivity,mActivity.getString(R.string.disconnect_vpn_first));
                }

                break;
            case 1://split tunneling
                if(Utilities.isVPNConnecting(context)){
                        Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
                }else {
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(context, SplitTunnelingActivity.class);
                            context.startActivity(intent);
                            ((Activity) context).overridePendingTransition(R.anim.enter, R.anim.exit);
                        }
                    }, 250);
                }
                break;
            case 2://multi port
                if(Utilities.isVPNConnecting(context)){
                    Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
                }else {
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(context, MultiPortActivity.class);
                            context.startActivity(intent);
                            ((Activity) context).overridePendingTransition(R.anim.enter, R.anim.exit);
                        }
                    }, 250);
                }
                break;
            case 3://protocols
                if(Utilities.isVPNConnecting(context)){
                    Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
                }else {
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(context, ProtocolsActivity.class);
                            context.startActivity(intent);
                            ((Activity) context).overridePendingTransition(R.anim.enter, R.anim.exit);
                        }
                    }, 250);
                }
                break;
//            case 4://language
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        Intent intent = new Intent(context, LanguageActivity.class);
//                        context.startActivity(intent);
//                        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
//                    }
//                }, 250);
//                break;
            case 4://about
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent = new Intent(context, AboutIvacyActivity.class);
                        context.startActivity(intent);
                        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
                    }
                }, 250);
                break;
            case 5://app feedback
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent = new Intent(context, FeedbackActivity.class);
                        context.startActivity(intent);
                        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
                    }
                }, 250);
                break;
            case 6://share now
                String shareBody = "http://play.google.com/store/apps/details?id="+context.getPackageName();
                shareBody = mActivity.getString(R.string.share_message_content)+" "+shareBody;
                Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
                sharingIntent.setType("text/plain");
                sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Ivacy");
                sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
                context.startActivity(Intent.createChooser(sharingIntent, context.getResources().getString(R.string.share_using)));
                break;
            case 7://logout

                if(Utilities.isVPNConnecting(context)){
                    Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
                }else {
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            final BaseActionBarActivity activity = (BaseActionBarActivity) context;
                            activity.showDialog(
                                    context.getString(R.string.logout_title)
                                    , context.getString(R.string.logout_message)
                                    , context.getString(R.string.logout_positive)
                                    , context.getString(R.string.logout_negative)
                                    , new DialogListener() {
                                        @Override
                                        public void onPositiveButtonClick() {

                                            Utilities.saveBoolean(mActivity
                                                    , Constants.LOGIN_CHK
                                                    , false);

                                            try {
                                                SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                                                        Context.MODE_PRIVATE);
                                                sp.edit().remove(Constants.CLIENT_ID).apply();

                                                ConnectionProfile.getConnectingProfile().setEmail("");
                                                ConnectionProfile.getConnectingProfile().setClientId("");
                                                ConnectionProfile.getConnectingProfile().setUuid("");
                                                ConnectionProfile.getConnectingProfile().setUsername("");
                                                ConnectionProfile.getConnectingProfile().setFirstname("");
                                                ConnectionProfile.getConnectingProfile().setLastname("");
                                                ConnectionProfile.getConnectingProfile().setPlan("");
                                                ConnectionProfile.getConnectingProfile().setExpiry("");
                                                ConnectionProfile.getConnectingProfile().setiIsPremium(-1);
                                                ConnectionProfile.getConnectingProfile().setsVPNUserName("");
                                                ConnectionProfile.getConnectingProfile().setsVPNPassword("");
                                                ConnectionProfile.getConnectingProfile().setsSKU("");
                                                ConnectionProfile.getConnectingProfile().setsGUID("");

                                            } catch (Exception e) {
                                                Log.e("exception",e.toString());
                                            }

                                            binding.header.llLogoutLayout.setVisibility(View.VISIBLE);
                                            binding.header.llLoginLayout.setVisibility(View.GONE);
                                            Intent acc = new Intent(mActivity, SplashActivity.class);
                                            mActivity.startActivity(acc);
                                            mActivity.overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
                                            mActivity.finish();
                                        }

                                        @Override
                                        public void onNegativeButtonClick() {

                                        }
                                    });
                        }
                    }, 250);
                }
                break;

            default:
                break;
        }
    }

    @Override
    public void onClickHelpMenu(Context context) {
        Intent intent = new Intent(context, HelpActivity.class);
        context.startActivity(intent);
        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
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
    public void onClickProfile(Context context) {

        if(!Utilities.connection(context) || !isNetworkConnected()){
            Utilities.toast(context, context.getString(R.string.connect_internet_message));
            return;
        }

        Intent intent = new Intent(context, ProfileActivity.class);
        context.startActivity(intent);
        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void onClickSignInOrSignUp(Context context) {
        Intent intent = new Intent(context, LoginActivity.class);
        context.startActivity(intent);
        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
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
    public void gotoProtocolsTVActivity(Context context) {
        Intent intent = new Intent(context, ProtocolsTVActivity.class);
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
    public void gotoLocationTVActivity(Context context) {
        Intent intent = new Intent(context, LocationTVActivity.class);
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
