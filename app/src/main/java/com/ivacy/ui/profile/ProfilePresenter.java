package com.ivacy.ui.profile;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.view.View;

import com.google.gson.Gson;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.databinding.ActivityProfileBinding;
import com.ivacy.databinding.TvActivityProfileBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.uiTV.profile.ProfileTVActivity;
import com.ivacy.uiTV.splash.SplashTVActivity;

/**
 * Created by asad on 9/6/17.
 */

public class ProfilePresenter implements ProfileContract.Presenter {

    private final ProfileContract.View mView;
    BaseActionBarActivity mActivity;

    ActivityProfileBinding binding;
    TvActivityProfileBinding tvBinding;
    IvacyRepository repository;


    public ProfilePresenter(ProfileContract.View mView, ProfileActivity mActivity, IvacyRepository repository,  ActivityProfileBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.repository = repository;
        this.binding = binding;
    }

    public ProfilePresenter(ProfileContract.View mView, ProfileTVActivity mActivity, IvacyRepository repository,  TvActivityProfileBinding tvBinding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.repository = repository;
        this.tvBinding = tvBinding;
    }

    @Override
    public void start() {

    }

    @Override
    public void showHideOnClick() {
        if(binding.tvPass.getTag().equals(0)){
            binding.tvPass.setTag(1);
            binding.tvPass.setTransformationMethod(null);
            binding.tvShowHide.setText(mActivity.getString(R.string.hide));
        } else if(binding.tvPass.getTag().equals(1)){
            binding.tvPass.setTag(0);
            binding.tvPass.setTransformationMethod(PasswordTransformationMethod.getInstance());
            binding.tvShowHide.setText(mActivity.getString(R.string.show));
        }
    }

    @Override
    public void upgAccountOnClick() {
            Intent intent = new Intent(mActivity, PricingActivity.class);
            mActivity.startActivity(intent);
            mActivity.overridePendingTransition(R.anim.enter, R.anim.exit);

    }

    @Override
    public void initProfileAccount() {
        String clientId = Utilities.getSaveData(mActivity, Constants.CLIENT_ID);

        if (!Utilities.connection(mActivity) || !Utilities.isNetworkConnected()) {
            Utilities.toast(mActivity, mActivity.getString(R.string.connect_internet_message));
            return;
        }else {
            //if (mActivity.progressDailog != null && !mActivity.isFinishing()) {
            //    mActivity.progressDailog.show();
            //}
        }

        repository.getProfile(clientId, mActivity.progressDailog, new GeneralCallback<UserModel>() {
            @Override
            public void onSuccess(UserModel userResponseObject) {

                Utilities.saveData(mActivity
                        , Constants.PROFILE_RESPONSE
                        , Utilities.getJSON(userResponseObject));

                Utilities.saveData(mActivity
                        , Constants.LOGIN_RESPONSE
                        , Utilities.getJSON(userResponseObject));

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

                mView.initProfileActivity(userResponseObject);

            }

            @Override
            public void onError(String message) {
                Gson gson = new Gson();
                UserModel userModel = gson.fromJson(Utilities.getSaveData(mActivity, Constants.PROFILE_RESPONSE), UserModel.class);
                mView.initProfileActivity(userModel);
            }

            @Override
            public void onError(int code, String message) {

            }

            @Override
            public void onNetworkError(String message) {
                Gson gson = new Gson();
                UserModel userModel = gson.fromJson(Utilities.getSaveData(mActivity, Constants.PROFILE_RESPONSE), UserModel.class);
                mView.initProfileActivity(userModel);
            }
        });
    }

    @Override
    public void logOutUserOnClick() {
        Utilities.saveBoolean(mActivity
                , Constants.LOG_OUT_USER_FROM_APP
                , false);

        Utilities.saveBoolean(mActivity
                , Constants.LOGIN_CHK
                , false);

        try {
            SharedPreferences sp = mActivity.getSharedPreferences(mActivity.getPackageName(),
                    Context.MODE_PRIVATE);
            sp.edit().remove(Constants.CLIENT_ID).apply();
            sp.edit().remove(RemoteDataSource.PRM_TIME_STAMP).apply();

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
            ConnectionProfile.getConnectingProfile().setSelectedServerType("Smart Connect");

        } catch (Exception e) {
            com.ivacy.common.logger.Log.e("exception", e.toString());
        }

        Intent login = new Intent(mActivity, SplashTVActivity.class);
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        mActivity.startActivity(login);
    }
}
