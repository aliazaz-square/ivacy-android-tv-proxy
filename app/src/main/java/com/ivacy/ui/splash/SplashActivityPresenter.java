package com.ivacy.ui.splash;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;

import com.datalayermodule.models.ChannelsBean;
import com.datalayermodule.models.CountriesBean;
import com.datalayermodule.models.EventsBean;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Common;
import com.ivacy.common.Utilities;
import com.ivacy.common.Version;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.common.mixpanel.MixpanelValidator;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.retrofitResponses.CheckUpdateResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.ActivitySplashBinding;
import com.ivacy.databinding.TvActivitySplashBinding;
import com.ivacy.modules.IvacyNetworkModule;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.forceupdate.ForceUpdateActivity;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.uiTV.splash.SplashTVActivity;
import com.purevpn.proxy.ProxyManager;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;


/**
 * Created by asad on 8/23/17.
 */
public class SplashActivityPresenter implements SplashActivityContract.Presenter {

    public enum LOCAL_FILENAME {
        CHANNELS("channels.json"),
        COUNTRIES("countries.json"),
        EVENTS("events.json");

        private String name;

        LOCAL_FILENAME(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    private final SplashActivityContract.View mView;
    IvacyRepository ivacyRepository;
    BaseActionBarActivity baseActivity;
    Activity activity;
    private ActivitySplashBinding binding;
    private TvActivitySplashBinding tvBinding;


    public SplashActivityPresenter(SplashActivityContract.View mView, SplashTVActivity tvActivity, TvActivitySplashBinding tvBinding, IvacyRepository ivacyRepository) {
        this.mView = mView;
        this.activity = tvActivity;
        this.ivacyRepository = ivacyRepository;
        this.tvBinding = tvBinding;
        baseActivity = tvActivity;
    }

    @Override
    public void start() {

        if (!Utilities.getSavedBoolean(activity, Constants.KEY_FIRST_PROXY_LAUNCH)) {
            Utilities.clearSharedPreferences(activity);

            Utilities.saveBoolean(activity, Constants.KEY_FIRST_PROXY_LAUNCH, true);
        }

    }

    @Override
    public String loadJSONFromAsset(Context context, String fileName) {
        String json = null;
        try {
            InputStream is = context.getAssets().open("json" + "/" + fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
            if (json != null) {
                return json;
            } else {
                return null;
            }

        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public void getAllDataDBPopulate(final Context context, final boolean tv) {

        if (IvacyNetworkModule.INSTANCE.getOkHttpClient() != null) {
            try {
                IvacyNetworkModule.INSTANCE.getOkHttpClient().connectionPool().evictAll();
            } catch (Exception e) {

            }
        }

        copyAssetFileIfExist(context, LOCAL_FILENAME.EVENTS.getName());
        copyAssetFileIfExist(context, LOCAL_FILENAME.COUNTRIES.getName());
        copyAssetFileIfExist(context, LOCAL_FILENAME.CHANNELS.getName());


        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (tv) {
                    if (Utilities.getSavedBoolean(context, Constants.LOGIN_CHK)) {
                        Intent acc = new Intent(activity, MainTVActivity.class);
                        activity.startActivity(acc);
                        activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                        activity.finish();
                    } else {
                        Intent acc = new Intent(activity, LoginTVActivity.class);
                        activity.startActivity(acc);
                        activity.overridePendingTransition(R.anim.enter, R.anim.exit);
                        activity.finish();
                    }
                }
            }
        }, 2000);


//        ivacyRepository.getAllEvents(new GeneralCallback<EventsBean>() {
//
//            @Override
//            public void onError(String message) {
//
//            }
//
//            @Override
//            public void onError(int code, String message) {
//
//            }
//
//            @Override
//            public void onNetworkError(String message) {
//
//            }
//
//            @Override
//            public void onSuccess(EventsBean responseObject) {
//                ivacyRepository.refreshLocalDataSource(LOCAL_FILENAME.EVENTS.getName(), Common.objectToString(responseObject));
//
//                try {
//                    MixpanelValidator.build(activity);
//                }catch (Exception e){
//
//                }
//            }
//        });


        ivacyRepository.getAllCountries(new GeneralCallback<CountriesBean>() {
            @Override
            public void onSuccess(final CountriesBean responseObject) {

                ivacyRepository.refreshLocalDataSource(LOCAL_FILENAME.COUNTRIES.getName(), Common.objectToString(responseObject));

            }

            @Override
            public void onError(String message) {
                Log.d("Error: ", message);
            }

            @Override
            public void onError(int code, String message) {
                Log.d("Error: ", message);
            }

            @Override
            public void onNetworkError(String message) {
                Log.d("Error: ", message);
            }
        });


        ivacyRepository.getAllChannels(new GeneralCallback<ChannelsBean>() {
            @Override
            public void onSuccess(final ChannelsBean responseObject) {

                ivacyRepository.refreshLocalDataSource(LOCAL_FILENAME.CHANNELS.getName(), Common.objectToString(responseObject));
            }

            @Override
            public void onError(String message) {
                Log.d("Error: ", message);
            }

            @Override
            public void onError(int code, String message) {
                Log.d("Error: ", message);
            }

            @Override
            public void onNetworkError(String message) {
                Log.d("Error: ", message);
            }
        });


    }

    @Override
    public void copyAssetFileIfExist(Context context, String fileName) {

        try {
            boolean isFileExistInApp = isLocalFileExistInApp(context, fileName);
            if (!isFileExistInApp) {
                String content = loadJSONFromAsset(context, fileName);
                if (content != null)
                    ivacyRepository.refreshLocalDataSource(fileName, content);
            }
        } catch (Exception ignored) {
            //Log.e("exc",ignored.getMessage());
        }
    }

    boolean isLocalFileExistInApp(Context mContext, String fileName) {
        try {
            File myFile = new File(mContext.getFilesDir(), fileName);
            return myFile.exists();
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void getPreviousVersionData(Context context) {

        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.IVACY_VPN_USERNAME))) {
            Utilities.saveData(context
                    , Constants.EMAIL_ID, Utilities.getSaveData(context, Constants.IVACY_VPN_USERNAME));
        }

        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.IVACY_VPN_PASSWORD))) {
            Utilities.saveData(context
                    , Constants.PASSWORD, Utilities.getSaveData(context, Constants.IVACY_VPN_PASSWORD));
        }

        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.KEY_CUSTOM_PORT))) {
            Utilities.saveData(context
                    , Constants.KEY_CUSTOM_PORT, Utilities.getSaveData(context, Constants.KEY_CUSTOM_PORT));
        }

        if (!Utilities.getSavedBoolean(activity, Constants.KEY_FIRST_LAUNCH)) {
            final String email = Utilities.getSaveData(context, Constants.IVACY_VPN_USERNAME);
            final String password = Utilities.getSaveData(context, Constants.IVACY_VPN_PASSWORD);

            if (!TextUtils.isEmpty(email) && !TextUtils.isEmpty(password))
                ivacyRepository.login(email, password, null, new GeneralCallback<UserModel>() {
                    @Override
                    public void onSuccess(final UserModel userResponseObject) {

                        Utilities.saveData(activity
                                , Constants.EMAIL_ID
                                , email);

                        Utilities.saveData(activity
                                , Constants.PASSWORD
                                , password);

                        Utilities.saveData(activity
                                , Constants.CLIENT_ID
                                , userResponseObject.getClientId());

                        Utilities.saveData(activity
                                , Constants.LOGIN_RESPONSE
                                , Utilities.getJSON(userResponseObject));

                        Utilities.saveBoolean(activity
                                , Constants.LOGIN_CHK
                                , true);

                        Utilities.saveBoolean(activity
                                , Constants.KEY_FIRST_LAUNCH
                                , true);

                        ConnectionProfile.getConnectingProfile().setClientId(userResponseObject.getClientId());

                        ConnectionProfile.getConnectingProfile().setEmail(userResponseObject.getEmail());
                        ConnectionProfile.getConnectingProfile().setClientId(userResponseObject.getClientId());
                        ConnectionProfile.getConnectingProfile().setUuid(userResponseObject.getUuid());
                        ConnectionProfile.getConnectingProfile().setUsername(userResponseObject.getUsername());
                        ConnectionProfile.getConnectingProfile().setFirstname(userResponseObject.getFirstName());
                        ConnectionProfile.getConnectingProfile().setLastname(userResponseObject.getLastName());
                        ConnectionProfile.getConnectingProfile().setPlan(userResponseObject.getPlan());
                        ConnectionProfile.getConnectingProfile().setExpiry(userResponseObject.getExpiry());
                        ConnectionProfile.getConnectingProfile().setiIsPremium(userResponseObject.getIsPremium());
                        ConnectionProfile.getConnectingProfile().setsVPNUserName(userResponseObject.getsVPNUserName());
                        ConnectionProfile.getConnectingProfile().setsVPNPassword(userResponseObject.getsVPNPassword());
                        ConnectionProfile.getConnectingProfile().setsSKU(userResponseObject.getsSKU());
                        ConnectionProfile.getConnectingProfile().setsGUID(userResponseObject.getsGUID());

                        ivacyRepository.registerDevice(Utilities.getSaveData(activity, Constants.DEVICE_TOKEN), userResponseObject.getClientId(), null, new GeneralCallback<Header>() {
                            @Override
                            public void onSuccess(Header responseObject) {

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

    }

    @Override
    public void checkForUpdate() {
        ivacyRepository.checkForUpdate(new GeneralCallback<CheckUpdateResponse>() {
            @Override
            public void onSuccess(CheckUpdateResponse responseObject) {

                //Log.e("message0",Common.objectToString(responseObject));

                Version currentVersion = new Version(Utilities.getAppVersion(activity));
                Version newerVersion = new Version(responseObject.getBody().getVersion());

                if (newerVersion.compareTo(currentVersion) == 1) {

                    if (ProxyManager.Companion.isConnected()) {
                        Log.e("force_update2", "force_update2");
                        getAllDataDBPopulate(activity, false);

                        //if(responseObject.getBody().getForce_update() == 1) {
                        Utilities.saveData(activity, Constants.UPDATED_VERSION, responseObject.getBody().getVersion());
                        Utilities.saveBoolean(activity, Constants.FORCE_UPDATE, true);
                        //}

                    } else {

                        // if (responseObject.getBody().getForce_update() == 1) {
                        Utilities.saveData(activity, Constants.UPDATED_VERSION, responseObject.getBody().getVersion());

                        Utilities.saveBoolean(activity, Constants.FORCE_UPDATE, true);

                        Log.e("force_update3", "force_update3");
                        Intent intent = new Intent(activity, ForceUpdateActivity.class);
                        intent.putExtra("update_title", responseObject.getBody().getTitle());
                        intent.putExtra("update_description", responseObject.getBody().getDescription());
                        intent.putExtra("update_release_notes", responseObject.getBody().getRelease_note());
                        intent.putExtra("force_update_chk", responseObject.getBody().getForce_update());
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        activity.startActivity(intent);
                        //}

                    }

                } else {
                    Utilities.saveData(activity, Constants.UPDATED_VERSION, responseObject.getBody().getVersion());
                    Utilities.saveBoolean(activity, Constants.FORCE_UPDATE, false);

                    getAllDataDBPopulate(activity, false);
                }

            }

            @Override
            public void onError(String message) {
                checkForUpdate();
            }

            @Override
            public void onError(int code, String message) {

            }

            @Override
            public void onNetworkError(String message) {

                checkForUpdate();
            }
        });
    }

    @Override
    public void logOutUser() {
        Utilities.saveBoolean(activity
                , Constants.LOG_OUT_USER_FROM_APP
                , false);

        Utilities.saveBoolean(activity
                , Constants.LOGIN_CHK
                , false);

        try {
            SharedPreferences sp = AppController.getInstance().getSharedPreferences(AppController.getInstance().getPackageName(),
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
            e.printStackTrace();
        }
    }

//    @Override
//    public void startLogoAnimation() {
//        //Sequent.origin(binding.llLogo).anim(activity, Animation.FADE_IN_UP).duration(800).start();
//    }
//
//    @Override
//    public void startTextAnimation() {
//       //Sequent.origin(binding.llPMC).anim(activity, Animation.FADE_IN).delay(1500).duration(800).start();
//    }


    public void manageVersionsHistoryUpdates() {
        String oldVersion = Utilities.getSaveData(activity, Constants.OLD_VERSION);
        String newVersion = Utilities.getSaveData(activity, Constants.NEW_VERSION);
        if (TextUtils.isEmpty(oldVersion)) {
            Utilities.saveData(activity, Constants.OLD_VERSION, Utilities.getAppVersion(activity));
            Utilities.saveData(activity, Constants.NEW_VERSION, Utilities.getAppVersion(activity));
        } else {
            if (newVersion != null) {

                Version nVersion = new Version(newVersion);
                Version oVersion = new Version(oldVersion);

                if (!nVersion.equals(oVersion)) {

                    Utilities.saveData(activity, Constants.OLD_VERSION, newVersion);
                    Utilities.saveData(activity, Constants.NEW_VERSION, Utilities.getAppVersion(activity));

                    try {
                        MixPanelHelper.trackUpdateNowEvent(newVersion, Utilities.getAppVersion(activity));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        }


    }


    ////////////////////////////////////// TV METHODS //////////////////////////////////////

    @Override
    public void launchTvActivityAfterSometime() {

        getAllDataDBPopulate(activity, true);

    }

}
