package com.ivacy.ui.authentication.login;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import com.crashlytics.android.Crashlytics;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.ivacy.BuildConfig;
import com.ivacy.R;
import com.ivacy.StringsValues;
import com.ivacy.common.Utilities;
import com.ivacy.common.Version;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.logger.Log;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.retrofitResponses.QRCodeVerificationStatusResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.databinding.ActivityLoginBinding;
import com.ivacy.databinding.TvActivityLoginBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.resetPassword.ResetPasswordActivity;
import com.ivacy.ui.authentication.signUp.SignUpActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.uiTV.authentication.resetpassword.ResetPasswordTVActivity;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;

import org.json.JSONException;

import java.io.File;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import io.fabric.sdk.android.Fabric;
import jp.wasabeef.blurry.Blurry;
import timber.log.Timber;

import static com.ivacy.data.source.remote.RemoteDataSource.getDateTime;

/**
 * Created by asad on 9/11/17.
 */

public class LoginPresenter implements LoginContract.Presenter {

    private final LoginContract.View mView;
    LoginActivity mActivity;
    LoginTVActivity mTvActivity;
    ActivityLoginBinding binding;
    IvacyRepository ivacyRepository;
    TvActivityLoginBinding tvBinding;

    String prefix = "IVACYAPP_";


    String qrCode = "";
    private int qrCOdeVerficationCount = 0;

    String MODELNAME = android.os.Build.MODEL;
    boolean isAmazonDevice = Build.MANUFACTURER.equalsIgnoreCase("amazon");
    boolean ISFIRETVSTICK = MODELNAME.equalsIgnoreCase("AFTM");
    boolean ISSONY = MODELNAME.equalsIgnoreCase("BRAVIA*");

    private boolean successfulLogin = false;

    public LoginPresenter(LoginContract.View mView, LoginActivity mActivity, IvacyRepository ivacyRepository, ActivityLoginBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.ivacyRepository = ivacyRepository;
        this.binding = binding;
    }

    public LoginPresenter(LoginContract.View mView, LoginTVActivity mTvActivity, IvacyRepository ivacyRepository, TvActivityLoginBinding tvBinding) {
        this.mView = mView;
        this.mTvActivity = mTvActivity;
        this.ivacyRepository = ivacyRepository;
        this.tvBinding = tvBinding;
    }

    @Override
    public void start() {

    }

    @Override
    public void onClickSignIn() {
        mView.resetEdittextBottomView();

        Utilities.hideKeyboard(mActivity);

        final String email = mView.getUsername();
        final String password = mView.getPassword();

        if (email.trim().length() > 0 &&
                password.trim().length() > 0) {

            mView.removeErrors();

            if (!Utilities.connection(mActivity) || !Utilities.isNetworkConnected()) {
                Utilities.toast(mActivity, mActivity.getString(R.string.connect_internet_message));
                return;
            }else {
                if (mActivity.progressDailog != null && !mActivity.isFinishing()) {
                    mActivity.progressDailog.show();
                }
            }

            ivacyRepository.login(email, password, mActivity.progressDailog, new GeneralCallback<UserModel>() {
                @Override
                public void onSuccess(final UserModel userResponseObject) {

                    Utilities.saveData(mActivity
                            , Constants.EMAIL_ID
                            , email);

                    Utilities.saveData(mActivity
                            , Constants.PASSWORD
                            , password);

                    if(userResponseObject!=null) {
                        Utilities.saveData(mActivity
                                , Constants.CLIENT_ID
                                , userResponseObject.getClientId());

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

                        registerUserDevice(userResponseObject.getClientId(), mActivity.getApplicationContext());

                    }
                    Utilities.saveBoolean(mActivity
                            , Constants.LOGIN_CHK
                            , true);


                    MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

                    try {
                        MixPanelHelper.trackLoginEvent(qrCode, false);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    if (mActivity.progressDailog != null) {
                        if (mActivity.progressDailog.isShowing()) {
                            mActivity.progressDailog.dismiss();
                        }
                    }


                    Intent intent = new Intent(mActivity, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    mActivity.startActivity(intent);
                    mActivity.overridePendingTransition(R.anim.enter, R.anim.exit);
                    MainActivity.updateDrawerHeader(mActivity);

                }

                @Override
                public void onError(String message) {
                    if (mActivity.progressDailog.isShowing()) {
                        mActivity.progressDailog.dismiss();
                    }
                    mView.showLoginError(message);
                    MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

                    try {
                        MixPanelHelper.trackLoginFailedEvent(message, email, qrCode, false);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError(String message) {
                    if (mActivity.progressDailog.isShowing()) {
                        mActivity.progressDailog.dismiss();
                    }
                    mView.showNetworkError(mActivity.getString(R.string.connect_internet_message));
                    MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

                    try {
                        MixPanelHelper.trackLoginFailedEvent(message, email, qrCode, false);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

        } else {
            if (email.trim().length() <= 0) {
                mView.showUsernameError(R.string.field_required);
            }

            if (password.trim().length() <= 0) {
                mView.showPasswordError(R.string.field_required);
            } else if (password.trim().length() < 8) {
                mView.showPasswordError(R.string.password_error);
            }
        }
    }

    private void registerUserDevice(final String ClientId, final Context context) {
        ivacyRepository.registerDevice(Utilities.getSaveData(context, Constants.DEVICE_TOKEN), ClientId, null, new GeneralCallback<Header>() {
            @Override
            public void onSuccess(Header responseObject) {

            }

            @Override
            public void onError(String message) {
                registerUserDevice(ClientId, context);
            }

            @Override
            public void onError(int code, String message) {

            }

            @Override
            public void onNetworkError(String message) {
                registerUserDevice(ClientId, context);
            }
        });
    }

    @Override
    public void onClickForgotPass() {
        Intent intent = new Intent(mActivity, ResetPasswordActivity.class);
        mActivity.startActivity(intent);
        mActivity.overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void onClickBuyNow() {
        Intent intent = new Intent(mActivity, PricingActivity.class);
        mActivity.startActivity(intent);
        mActivity.overridePendingTransition(R.anim.enter, R.anim.exit);
    }



    ////////////////////////////////////// TV METHODS //////////////////////////////////////

    @Override
    public void onClickTvSignIn() {

        Utilities.hideKeyboard(mTvActivity);

        final String email = mView.getUsername();
        final String password = mView.getPassword();

        if (email.trim().length() > 0 &&
                password.trim().length() > 0) {

            mView.removeErrors();

            if (!Utilities.connection(mTvActivity) || !Utilities.isNetworkConnected()) {
                Utilities.toast(mTvActivity, mTvActivity.getString(R.string.connect_internet_message));
                return;
            }else {
                if (mTvActivity.progressDailog != null && !mTvActivity.isFinishing()) {
                    mTvActivity.progressDailog.show();
                }
            }

            ivacyRepository.login(email, password, mTvActivity.progressDailog, new GeneralCallback<UserModel>() {
                @Override
                public void onSuccess(final UserModel userResponseObject) {


                    if (userResponseObject.getiIsPremium() == 1) {

                        Utilities.saveData(mTvActivity
                                , Constants.EMAIL_ID
                                , email);

                        Utilities.saveData(mTvActivity
                                , Constants.PASSWORD
                                , password);

                        Utilities.saveData(mTvActivity
                                , Constants.CLIENT_ID
                                , userResponseObject.getClientId());

                        Utilities.saveData(mTvActivity
                                , Constants.LOGIN_RESPONSE
                                , Utilities.getJSON(userResponseObject));

                        Utilities.saveData(mTvActivity
                                , Constants.PROFILE_RESPONSE
                                , Utilities.getJSON(userResponseObject));

                        Utilities.saveBoolean(mTvActivity
                                , Constants.LOGIN_CHK
                                , true);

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

                        MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

                        if (BuildConfig.DEBUG) {

                        }else{
                            if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getEmail())) {
                                Crashlytics.setUserEmail(ConnectionProfile.getConnectingProfile().getEmail());
                            }

                            if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNUserName())) {
                                Crashlytics.setUserName(ConnectionProfile.getConnectingProfile().getsVPNUserName());
                            }

                            if(!TextUtils.isEmpty(userResponseObject.getClientId())) {
                                Crashlytics.setUserIdentifier(userResponseObject.getClientId());
                            }
                        }

                        String timeStamp = Utilities.getSaveData(mTvActivity, RemoteDataSource.PRM_TIME_STAMP);


                        new Handler().postDelayed(new Runnable() {
                            public void run() {
                                try {
                                    MixPanelHelper.trackLoginEvent(qrCode, false);
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                        }, 1000);




                        if (mTvActivity.progressDailog != null) {
                            if (mTvActivity.progressDailog.isShowing()) {
                                mTvActivity.progressDailog.dismiss();
                            }
                        }

                        registerUserDevice(userResponseObject.getClientId(), mTvActivity.getApplicationContext());

                        Intent intent = new Intent(mTvActivity, MainTVActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        mTvActivity.startActivity(intent);
                        mTvActivity.overridePendingTransition(R.anim.enter, R.anim.exit);
                        mTvActivity.finish();
                    }else{
                        if (mTvActivity.progressDailog != null) {
                            if (mTvActivity.progressDailog.isShowing()) {
                                mTvActivity.progressDailog.dismiss();
                            }
                        }
                        Utilities.showSnackBarMultiline(mTvActivity, mTvActivity.getString(R.string.non_premium_user_message));
                    }

                }

                @Override
                public void onError(String message) {
                    if (mTvActivity.progressDailog.isShowing()) {
                        mTvActivity.progressDailog.dismiss();
                    }
                    mView.showLoginError(message);
                    MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

                    try {
                        MixPanelHelper.trackLoginFailedEvent(message, email, qrCode, false);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError(String message) {
                    if (mTvActivity.progressDailog.isShowing()) {
                        mTvActivity.progressDailog.dismiss();
                    }
                    mView.showNetworkError(mTvActivity.getString(R.string.connect_internet_message));
                    MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

                    try {
                        MixPanelHelper.trackLoginFailedEvent(message, email, qrCode, false);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

        } else {
            if (email.trim().length() <= 0) {
                mView.showUsernameError(R.string.field_required);
            }

            if (password.trim().length() <= 0) {
                mView.showPasswordError(R.string.field_required);
            } else if (password.trim().length() < 8) {
                mView.showPasswordError(R.string.password_error);
            }
        }
    }

    @Override
    public void onClickTvForgotPass() {
        Intent intent = new Intent(mTvActivity, ResetPasswordTVActivity.class);
        mTvActivity.startActivity(intent);
        mTvActivity.overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void generateQRCode() {
        tvBinding.tvRegenerate.setVisibility(View.GONE);
        String dateTime = getDateTime();
        double randSeed = Math.random() * 1000;
        try {
            qrCode = prefix + getQrCode(dateTime, String.valueOf(randSeed));
            Version currentVersion = new Version(Utilities.getAppVersion(mTvActivity));
            mView.setQRImageToImageView(TextToImageEncode(qrCode));
            sendQrCodeToServer(currentVersion.get());
            qrCOdeVerficationCount = 0;
            successfulLogin = false;
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void getQRCodeVerificationToLogin() {
        try{
            if (!Utilities.connection(mTvActivity) || !Utilities.isNetworkConnected()) {
                Utilities.toast(mTvActivity, mTvActivity.getString(R.string.connect_internet_message));
                return;
            }
            if(qrCOdeVerficationCount < 6 && !successfulLogin){
                qrCOdeVerficationCount++;

                ivacyRepository.getQRCodeVerificationStatus(qrCode, new GeneralCallback<QRCodeVerificationStatusResponse>() {
                    @Override
                    public void onSuccess(QRCodeVerificationStatusResponse responseObject) {
                        if (responseObject.getBody().getIVerificationStatus() == 1) {

                            if (responseObject.getBody().getIIsPremium() == 1) {

                                successfulLogin = true;

                                UserModel userResponseObject = new UserModel();

                                userResponseObject.setEmail(responseObject.getBody().getSEmail());
                                userResponseObject.setClientId(responseObject.getBody().getIClientId()+"");
                                userResponseObject.setUuid(responseObject.getBody().getSUuid());
                                userResponseObject.setFirstname(responseObject.getBody().getSFirstName());
                                userResponseObject.setLastname(responseObject.getBody().getSLastName());
                                userResponseObject.setUsername(responseObject.getBody().getSUserName());
                                userResponseObject.setPlan(responseObject.getBody().getSPlan());
                                userResponseObject.setExpiry(responseObject.getBody().getSExpiry());
                                userResponseObject.setiIsPremium(responseObject.getBody().getIIsPremium());
                                userResponseObject.setsVPNUserName(responseObject.getBody().getSVPNUserName());
                                userResponseObject.setsVPNPassword(responseObject.getBody().getSVPNPassword());
                                userResponseObject.setsGUID(responseObject.getBody().getSGUID());
                                userResponseObject.setsSKU(responseObject.getBody().getSSKU());


                                Utilities.saveData(mTvActivity
                                        , Constants.EMAIL_ID
                                        , userResponseObject.getEmail());

                                Utilities.saveData(mTvActivity
                                        , Constants.CLIENT_ID
                                        , userResponseObject.getClientId());

                                Utilities.saveData(mTvActivity
                                        , Constants.LOGIN_RESPONSE
                                        , Utilities.getJSON(userResponseObject));

                                Utilities.saveData(mTvActivity
                                        , Constants.PROFILE_RESPONSE
                                        , Utilities.getJSON(userResponseObject));

                                Utilities.saveBoolean(mTvActivity
                                        , Constants.LOGIN_CHK
                                        , true);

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

                                MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

                                String timeStamp = Utilities.getSaveData(mTvActivity, RemoteDataSource.PRM_TIME_STAMP);

                                if (BuildConfig.DEBUG) {

                                }else{
                                    if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getEmail())) {
                                        Crashlytics.setUserEmail(ConnectionProfile.getConnectingProfile().getEmail());
                                    }

                                    if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNUserName())) {
                                        Crashlytics.setUserName(ConnectionProfile.getConnectingProfile().getsVPNUserName());
                                    }

                                    if(!TextUtils.isEmpty(userResponseObject.getClientId())) {
                                        Crashlytics.setUserIdentifier(userResponseObject.getClientId());
                                    }
                                }

                                new Handler().postDelayed(new Runnable() {
                                    public void run() {
                                        try {
                                            MixPanelHelper.trackLoginEvent(qrCode, true);
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                }, 1000);


                                registerUserDevice(userResponseObject.getClientId(), mTvActivity.getApplicationContext());

                                Intent intent = new Intent(mTvActivity, MainTVActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                mTvActivity.startActivity(intent);
                                mTvActivity.overridePendingTransition(R.anim.enter, R.anim.exit);
                                mTvActivity.finish();
                            }else{
                                Utilities.showSnackBarMultiline(mTvActivity, mTvActivity.getString(R.string.non_premium_user_message));
                                new Handler().postDelayed(new Runnable() {
                                    public void run() {
                                        generateQRCode();
                                    }
                                }, 5000);
                            }
                        }else{
                            new Handler().postDelayed(new Runnable() {
                                public void run() {
                                    getQRCodeVerificationToLogin();
                                }
                            }, 10000);
                        }
                    }

                    @Override
                    public void onError(String message) {
                        new Handler().postDelayed(new Runnable() {
                            public void run() {
                                getQRCodeVerificationToLogin();
                            }
                        }, 10000);
                    }

                    @Override
                    public void onError(int code, String message) {

                    }

                    @Override
                    public void onNetworkError(String message) {
                        new Handler().postDelayed(new Runnable() {
                            public void run() {
                                getQRCodeVerificationToLogin();
                            }
                        }, 10000);
                    }
                });

            }else{
                try{
                    Bitmap bitmap = ((BitmapDrawable)tvBinding.ivQrCode.getDrawable()).getBitmap();
                    Blurry.with(mTvActivity).radius(10).from(bitmap).into(tvBinding.ivQrCode);
                }catch (Exception ex){
                    try{
                        tvBinding.ivQrCode.setImageResource(R.drawable.blur_qrcode);
                    }catch (Exception exp){}
                }
                tvBinding.tvRegenerate.setVisibility(View.VISIBLE);
            }

        }catch (Exception ex){}

    }

    private void sendQrCodeToServer(final String version){
        if (!Utilities.connection(mTvActivity) || !Utilities.isNetworkConnected()) {
            Utilities.toast(mTvActivity, mTvActivity.getString(R.string.connect_internet_message));
            tvBinding.pbQrCode.setVisibility(View.GONE);
            //sendQrCodeToServer(version);
            try{
                Bitmap bitmap = ((BitmapDrawable)tvBinding.ivQrCode.getDrawable()).getBitmap();
                Blurry.with(mTvActivity).radius(10).from(bitmap).into(tvBinding.ivQrCode);
            }catch (Exception ex){
                try{
                    tvBinding.ivQrCode.setImageResource(R.drawable.blur_qrcode);
                }catch (Exception exp){}
            }
            tvBinding.tvRegenerate.setVisibility(View.VISIBLE);
            return;
        }else {
            /*if (mTvActivity.progressDailog != null && !mTvActivity.isFinishing()) {
                if(!mTvActivity.progressDailog.isShowing()){
                    mTvActivity.progressDailog.show();
                }
            }*/
            tvBinding.pbQrCode.setVisibility(View.VISIBLE);
            tvBinding.ivQrCode.setVisibility(View.GONE);

        }
        ivacyRepository.captureQRCode(qrCode, version, Utilities.getSaveData(mTvActivity, Constants.DEVICE_TOKEN), null, new GeneralCallback<Header>() {
            @Override
            public void onSuccess(Header responseObject) {
                tvBinding.pbQrCode.setVisibility(View.GONE);
                tvBinding.ivQrCode.setVisibility(View.VISIBLE);
                try {
                    MixPanelHelper.trackQRCodeGeneratedEvent(qrCode);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                new Handler().postDelayed(new Runnable() {
                    public void run() {
                        getQRCodeVerificationToLogin();
                    }
                }, 10000);
            }

            @Override
            public void onError(String message) {
                tvBinding.pbQrCode.setVisibility(View.GONE);
                //sendQrCodeToServer(version);
                try{
                    Bitmap bitmap = ((BitmapDrawable)tvBinding.ivQrCode.getDrawable()).getBitmap();
                    Blurry.with(mTvActivity).radius(10).from(bitmap).into(tvBinding.ivQrCode);
                }catch (Exception ex){
                    try{
                        tvBinding.ivQrCode.setImageResource(R.drawable.blur_qrcode);
                    }catch (Exception exp){}
                }
                tvBinding.tvRegenerate.setVisibility(View.VISIBLE);
            }

            @Override
            public void onError(int code, String message) {
                tvBinding.pbQrCode.setVisibility(View.GONE);
                //sendQrCodeToServer(version);
                try{
                    Bitmap bitmap = ((BitmapDrawable)tvBinding.ivQrCode.getDrawable()).getBitmap();
                    Blurry.with(mTvActivity).radius(10).from(bitmap).into(tvBinding.ivQrCode);
                }catch (Exception ex){
                    try{
                        tvBinding.ivQrCode.setImageResource(R.drawable.blur_qrcode);
                    }catch (Exception exp){}
                }
                tvBinding.tvRegenerate.setVisibility(View.VISIBLE);
            }

            @Override
            public void onNetworkError(String message) {
                tvBinding.pbQrCode.setVisibility(View.GONE);
                //sendQrCodeToServer(version);
                try{
                    Bitmap bitmap = ((BitmapDrawable)tvBinding.ivQrCode.getDrawable()).getBitmap();
                    Blurry.with(mTvActivity).radius(10).from(bitmap).into(tvBinding.ivQrCode);
                }catch (Exception ex){
                    try{
                        tvBinding.ivQrCode.setImageResource(R.drawable.blur_qrcode);
                    }catch (Exception exp){}
                }
                tvBinding.tvRegenerate.setVisibility(View.VISIBLE);
            }
        });
    }

    public static String getQrCode(String dateTime,String code) {
        return md5(dateTime + code + StringsValues.getSignatureSalt());
    }

    public static String md5(String s) {
        try {
            // Create MD5 Hash
            MessageDigest digest = java.security.MessageDigest.getInstance("MD5");
            digest.update(s.getBytes());
            byte messageDigest[] = digest.digest();

            // Create Hex String
            StringBuilder hexString = new StringBuilder();
            for (byte aMessageDigest : messageDigest) {
                String h = Integer.toHexString(0xFF & aMessageDigest);
                while (h.length() < 2)
                    h = "0" + h;
                hexString.append(h);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "";
    }

    public final static int QRcodeWidth = 500 ;

    private Bitmap TextToImageEncode(String Value) throws WriterException {
        BitMatrix bitMatrix;
        try {
            bitMatrix = new MultiFormatWriter().encode(
                    Value,
                    BarcodeFormat.DATA_MATRIX.QR_CODE,
                    QRcodeWidth, QRcodeWidth, null
            );

        } catch (IllegalArgumentException Illegalargumentexception) {

            return null;
        }
        int bitMatrixWidth = bitMatrix.getWidth();

        int bitMatrixHeight = bitMatrix.getHeight();

        int[] pixels = new int[bitMatrixWidth * bitMatrixHeight];

        for (int y = 0; y < bitMatrixHeight; y++) {
            int offset = y * bitMatrixWidth;

            for (int x = 0; x < bitMatrixWidth; x++) {

                pixels[offset + x] = bitMatrix.get(x, y) ?
                        mTvActivity.getResources().getColor(R.color.black):mTvActivity.getResources().getColor(R.color.white);
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(bitMatrixWidth, bitMatrixHeight, Bitmap.Config.ARGB_4444);

        bitmap.setPixels(pixels, 0, 500, 0, 0, bitMatrixWidth, bitMatrixHeight);
        return bitmap;
    }
}
