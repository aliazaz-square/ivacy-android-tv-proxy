package com.ivacy.uiTV.authentication.signup;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.ivacy.R;
import com.ivacy.common.Common;
import com.ivacy.common.Utilities;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.ActivitySignUpBinding;
import com.ivacy.databinding.TvActivitySignupBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.uiTV.pricing.PricingTVActivity;

import org.json.JSONException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SignUpPresenter implements SignUpContract.Presenter {

    private final SignUpContract.View mView;
    SignUpActivity mActivity;

    TvActivitySignupBinding binding;
    IvacyRepository ivacyRepository;

    public SignUpPresenter(SignUpContract.View mView, SignUpActivity mActivity, IvacyRepository ivacyRepository, TvActivitySignupBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.ivacyRepository = ivacyRepository;
        this.binding = binding;
    }

    @Override
    public void start() {

    }

    @Override
    public void onClickProceedToPayment() {
        Intent intent = new Intent(mActivity, PricingTVActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        mActivity.setResult(Constants.LOGIN_RESULT_CODE, intent);
        mActivity.startActivity(intent);
        mActivity.finish();
    }

    //@Override
    public void RealonClickProceedToPayment() {
        mView.removeErrors();

        final String email = mView.getEmailAddress();
        final String password = mView.getPassword();
        final String confirmPassword = mView.getConfirmPassword();

        Utilities.hideKeyboard(mActivity);

        if(mView.getEmailAddress().trim().length() <= 0){
            mView.showEmailAddressError(R.string.field_required);
            return;
        }else if(!Utilities.isValidEmail(mView.getEmailAddress().trim())){
            mView.showEmailAddressError(R.string.invalid_email);
            return;
        }

        Pattern pattern;
        Matcher matcher;

        //final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@~!^*:;|`',./\"\\\\$%&#_()=+?»«<>£§€{}\\[\\]-])(?=\\S+$).{12,20}$";

        final String PASSWORD_PATTERN = "^.*(?=.{12,})(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%&^_+{}.,])^(?!.*(UNION)|.*(SELECT)|.*(INSERT)|.*(%0A)|.*(%0D)|.*(%00)|.*(1=1)|.*([<>?*()])).*$";

        pattern = Pattern.compile(PASSWORD_PATTERN);
        matcher = pattern.matcher(password);

        if(password.trim().length() > 0 &&
                password.trim().length() >= 12 &&
                //password.trim().length() <= 20 &&
                confirmPassword.trim().length() > 0 &&
                confirmPassword.equals(password) &&
                matcher.matches()){

            if (mActivity.binding.checkboxTerms.isChecked()) {
                if (!Utilities.connection(mActivity) || !Utilities.isNetworkConnected()) {
                    Utilities.toast(mActivity, mActivity.getString(R.string.connect_internet_message));
                    return;
                } else {
                    if (mActivity.progressDailog != null && !mActivity.isFinishing()) {
                        mActivity.progressDailog.show();
                    }
                }
                ivacyRepository.signUp(email, password, mActivity.progressDailog, new GeneralCallback<UserModel>() {
                    @Override
                    public void onSuccess(final UserModel responseObject) {

                        mView.removeErrors();

                        mView.clearEditTextFields();

                        Utilities.saveData(mActivity
                                , Constants.EMAIL_ID
                                , responseObject.getEmail());

                        Utilities.saveData(mActivity
                                , Constants.CLIENT_ID
                                , responseObject.getClientId());

                        Utilities.saveBoolean(mActivity
                                , Constants.LOGIN_CHK
                                , true);

                        Common.setUserProfile(mActivity, responseObject);

//                        ConnectionProfile.getConnectingProfile().setEmail(responseObject.getEmail());
//                        ConnectionProfile.getConnectingProfile().setClientId(responseObject.getClientId());
//                        ConnectionProfile.getConnectingProfile().setUuid(responseObject.getUuid());
//                        ConnectionProfile.getConnectingProfile().setUsername(responseObject.getUsername());
//                        ConnectionProfile.getConnectingProfile().setFirstname(responseObject.getFirstname());
//                        ConnectionProfile.getConnectingProfile().setLastname(responseObject.getLastname());
//                        ConnectionProfile.getConnectingProfile().setPlan(responseObject.getPlan());
//                        ConnectionProfile.getConnectingProfile().setExpiry(responseObject.getExpiry());
//                        ConnectionProfile.getConnectingProfile().setiIsPremium(responseObject.getiIsPremium());
//                        ConnectionProfile.getConnectingProfile().setGDPRStatus(responseObject.getiGDPRStatus());
//                        ConnectionProfile.getConnectingProfile().setsSKU(responseObject.getsSKU());
//                        ConnectionProfile.getConnectingProfile().setsGUID(responseObject.getsGUID());
//                        ConnectionProfile.getConnectingProfile().setIsTrialAvailable(responseObject.getiIsTrialAvailable());

                        String timeStamp = Utilities.getSaveData(mActivity, IvacyRepository.PRM_TIME_STAMP);

                        MainTVActivity.updateDrawerHeader(mActivity);

                        MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

                        try {
                            MixPanelHelper.trackSignUpEvent();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        try{

                            Bundle bundle = new Bundle();
                            bundle.putString("client_id", responseObject.getClientId());
                            bundle.putString("app_version", Utilities.getAppVersion(mActivity));
                            FirebaseAnalytics.getInstance(mActivity).logEvent("app_successful_signup", bundle);

                            /*Answers.getInstance().logCustom(new CustomEvent("app_successful_signup")
                                    .putCustomAttribute("client_id", responseObject.getClientId())
                                    .putCustomAttribute("app_version", Utilities.getAppVersion(mActivity)));*/

                        }catch (Exception e){

                        }

                        if (mActivity.progressDailog != null) {
                            if (mActivity.progressDailog.isShowing()) {
                                mActivity.progressDailog.dismiss();
                            }
                        }

                        Intent intent = new Intent(mActivity, PricingTVActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        mActivity.setResult(Constants.LOGIN_RESULT_CODE, intent);
                        mActivity.startActivity(intent);
                        mActivity.finish();

                    }

                    @Override
                    public void onError(String message) {
                        if (mActivity.progressDailog != null) {
                            if (mActivity.progressDailog.isShowing()) {
                                mActivity.progressDailog.dismiss();
                            }
                        }

                        mView.showResponseError(message);
                    }

                    @Override
                    public void onError(int code, String message) {

                    }

                    @Override
                    public void onNetworkError(String message) {
                        if (mActivity.progressDailog != null) {
                            if (mActivity.progressDailog.isShowing()) {
                                mActivity.progressDailog.dismiss();
                            }
                        }

                        mView.showNetworkError(mActivity.getString(R.string.connect_internet_message));
                    }
                });
            }else{
                Utilities.showSnackBarMultiline(mActivity, "In order to proceed, you must agree with Ivacy’s Terms Of Conditions and Privacy policies.");
            }
        } else {

            if(email.trim().length() <= 0){
                mView.showEmailAddressError(R.string.field_required);
                return;
            }

            if(password.trim().length() <= 0){
                mView.showPasswordError(R.string.field_required);
                return;
            }else if(password.trim().length() < 12 /*|| password.trim().length() > 20*/){
                mView.showPasswordError(R.string.password_error);
                return;
            }

            if(!matcher.matches()){
                mView.showPasswordPolicyError(R.string.invalid_password);
                return;
            }

            if(confirmPassword.trim().length() <= 0){
                mView.showConfirmPasswordError(R.string.field_required);
                return;
            }

            if(!password.equals(confirmPassword)){
                mView.showConfirmPasswordError(R.string.password_not_match);
                return;
            }



        }
    }

    @Override
    public void showHidePassOnClick() {
        if(binding.etPassword.getTag().equals(0)){
            binding.etPassword.setTag(1);
            binding.etPassword.setTransformationMethod(null);
            binding.ivPassView.setImageResource(R.drawable.ic_eye_show);

            if(!TextUtils.isEmpty(binding.etPassword.getText())){
                binding.etPassword.setSelection(binding.etPassword.getText().length());
            }

        } else if(binding.etPassword.getTag().equals(1)){
            binding.etPassword.setTag(0);
            binding.etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            binding.ivPassView.setImageResource(R.drawable.ic_eye_hide);

            if(!TextUtils.isEmpty(binding.etPassword.getText())){
                binding.etPassword.setSelection(binding.etPassword.getText().length());
            }
        }
    }

    @Override
    public void showHideConfirmPassOnClick() {
        if(binding.etConfirmPassword.getTag().equals(0)){
            binding.etConfirmPassword.setTag(1);
            binding.etConfirmPassword.setTransformationMethod(null);
            binding.ivConfirmPassView.setImageResource(R.drawable.ic_eye_show);

            if(!TextUtils.isEmpty(binding.etConfirmPassword.getText())){
                binding.etConfirmPassword.setSelection(binding.etConfirmPassword.getText().length());
            }

        } else if(binding.etConfirmPassword.getTag().equals(1)){
            binding.etConfirmPassword.setTag(0);
            binding.etConfirmPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            binding.ivConfirmPassView.setImageResource(R.drawable.ic_eye_hide);

            if(!TextUtils.isEmpty(binding.etConfirmPassword.getText())){
                binding.etConfirmPassword.setSelection(binding.etConfirmPassword.getText().length());
            }

        }
    }
}