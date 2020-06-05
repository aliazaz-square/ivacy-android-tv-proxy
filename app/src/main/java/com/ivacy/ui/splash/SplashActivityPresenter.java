package com.ivacy.ui.splash;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;

import com.atom.sdk.android.AtomManager;
import com.atom.sdk.android.common.Common;
import com.datalayermodule.models.AllJsonModel;
import com.datalayermodule.models.failovers.FailoverModel;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.Version;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.retrofitResponses.CheckUpdateResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.ActivitySplashBinding;
import com.ivacy.databinding.TvActivitySplashBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.forceupdate.ForceUpdateActivity;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.uiTV.splash.SplashTVActivity;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import de.blinkt.openvpn.core.VpnStatus;


/**
 * Created by asad on 8/23/17.
 */

public class SplashActivityPresenter implements SplashActivityContract.Presenter {

    public enum LOCAL_FILENAME {
        CHANNELS("channels.json"),
        COUNTRIES("countries.json");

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

    }

    @Override
    public AllJsonModel loadJSONFromAsset(Context context, String fileName) {
        String json = null;
        try {
            InputStream is = context.getAssets().open("json" + "/" + fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
            Log.e("json", json);

            Gson gson = new GsonBuilder().serializeNulls().create();

            AllJsonModel response = gson.fromJson(json, AllJsonModel.class);

            if (response != null) {
                return response;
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

        ivacyRepository.getAllCountries(new GeneralCallback<AllJsonModel>() {
            @Override
            public void onSuccess(final AllJsonModel responseObject) {

                baseActivity.runOnUiThread(new Thread(new Runnable() {
                    public void run() {
                        ivacyRepository.refreshLocalDataSource(LOCAL_FILENAME.COUNTRIES.getName(), responseObject);
                    }
                }));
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


        ivacyRepository.getAllChannels(new GeneralCallback<AllJsonModel>() {
            @Override
            public void onSuccess(final AllJsonModel responseObject) {

                baseActivity.runOnUiThread(new Thread(new Runnable() {
                    public void run() {
                        ivacyRepository.refreshLocalDataSource(LOCAL_FILENAME.CHANNELS.getName(), responseObject);
                    }
                }));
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
    public void copyAssetFileIfExist(Context context, String fileName) {

        try {
            boolean isFileExistInApp = isLocalFileExistInApp(context, fileName);
            if (!isFileExistInApp) {
                AllJsonModel jsonModel = loadJSONFromAsset(context, fileName);
                if(jsonModel!=null)
                    ivacyRepository.refreshLocalDataSource(fileName, jsonModel);
            }
        } catch (Exception ignored) {

        }
    }

    boolean isLocalFileExistInApp(Context mContext, String fileName) {
        try {
            File myFile = new File(mContext.getFilesDir(), fileName);
            return myFile.exists();
        }catch (Exception e){
            return false;
        }
    }

    private boolean isLocalFileExist(Context mContext, String fileName) {

        AssetManager mg = null;
        if (!Common.isJUnitTest()) {
            mg = mContext.getAssets();
        }
        InputStream is = null;
        boolean isFileExist;

        try {
            if (!Common.isJUnitTest()) {
                is = mg.open(fileName);
            } else {
                is = this.getClass().getClassLoader().getResourceAsStream(fileName);
            }

            isFileExist = true;
            //File exists so do something with it
        } catch (Exception ex) {
            //file does not exist
            isFileExist = false;
        } finally {
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    // e.printStackTrace();
                }
            }
        }
        return isFileExist;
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

        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.KEY_USER_PROTOCOL))) {
            Utilities.saveData(context
                    , Constants.KEY_USER_PROTOCOL, Utilities.getSaveData(context, Constants.KEY_USER_PROTOCOL));

            String user_protocol = Utilities.getSaveData(context, Constants.KEY_USER_PROTOCOL);
            if (user_protocol != null) {
                if (user_protocol.contains("tcp")) {
                    ConnectionProfile.getConnectingProfile().setProtocolId(2);
                    ConnectionProfile.getConnectingProfile().setProtocolNumber1(8);

                } else if (user_protocol.contains("udp")) {
                    ConnectionProfile.getConnectingProfile().setProtocolId(3);
                    ConnectionProfile.getConnectingProfile().setProtocolNumber1(9);
                }
            }
        }


        if (!TextUtils.isEmpty(Utilities.getSaveData(context, Constants.KEY_CUSTOM_PORT))) {
            Utilities.saveData(context
                    , Constants.KEY_CUSTOM_PORT, Utilities.getSaveData(context, Constants.KEY_CUSTOM_PORT));
        }

        ConnectionProfile.getConnectingProfile().setSplitTunnelingEnabled(Utilities.getSavedBoolean(context, Constants.KEY_SPLIT_TUNNELING));
        ConnectionProfile.getConnectingProfile().setIKSEnabled(Utilities.getSavedBoolean(context, Constants.KEY_IKS));
        ConnectionProfile.getConnectingProfile().setMultiPortEnabled(Utilities.getSavedBoolean(context, Constants.KEY_MULTI_PORT));
        ConnectionProfile.getConnectingProfile().setAutomaticPortEnabled(Utilities.getSavedBoolean(context, Constants.KEY_AUTOMATIC_PORT));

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
                        ConnectionProfile.getConnectingProfile().setFirstname(userResponseObject.getFirstname());
                        ConnectionProfile.getConnectingProfile().setLastname(userResponseObject.getLastname());
                        ConnectionProfile.getConnectingProfile().setPlan(userResponseObject.getPlan());
                        ConnectionProfile.getConnectingProfile().setExpiry(userResponseObject.getExpiry());
                        ConnectionProfile.getConnectingProfile().setiIsPremium(userResponseObject.getiIsPremium());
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

                Version currentVersion = new Version(Utilities.getAppVersion(activity));
                Version newerVersion = new Version(responseObject.getBody().getVersion());


                if (newerVersion.compareTo(currentVersion) == 1) {

                    if (AppController.get(activity).getAtomManager().getCurrentVpnStatus(activity) != null && AppController.get(activity).getAtomManager().getCurrentVpnStatus(activity).equalsIgnoreCase(AtomManager.VPNStatus.CONNECTED)) {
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


                Utilities.saveInt(activity, Constants.SUCCESSFUL_CONNCTED_COUNT, 0);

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

    public String getConnectedIp() {
        String status = VpnStatus.getLastCleanLogMessage(activity);
        Log.e("status", status);
        if (status != null && !TextUtils.isEmpty(status)) {
            String statusArray[] = status.split(":");
            if (statusArray.length > 1) {
                String ipArray[] = statusArray[1].split(",");

                if (ipArray.length > 2) {

                    return ipArray[2];

                }

                if (ipArray.length > 1) {

                    return ipArray[1];

                }
            }

        }

        return "-----------";
    }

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
        if (!Utilities.isVPNConnecting(activity)
                && !Utilities.isVPNConnected(activity)) {
            getAllDataDBPopulate(activity, true);
        } else {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {

                    if (Utilities.getSavedBoolean(activity, Constants.LOGIN_CHK)) {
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
            }, 4000);
        }

    }

}
