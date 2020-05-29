package com.ivacy.ui.authentication.signUp;

import android.content.Intent;

import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.logger.Log;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.retrofitResponses.UserResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.databinding.ActivitySignUpBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.MainActivity;

/**
 * Created by asad on 9/11/17.
 */

public class SignUpPresenter implements SignUpContract.Presenter {

    private final SignUpContract.View mView;
    SignUpActivity mActivity;

    ActivitySignUpBinding binding;
    IvacyRepository ivacyRepository;

    public SignUpPresenter(SignUpContract.View mView, SignUpActivity mActivity, IvacyRepository ivacyRepository, ActivitySignUpBinding binding) {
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

        final String email = mView.getEmailAddress();
        final String password = mView.getPassword();
        final String confirmPassword = mView.getConfirmPassword();

        Utilities.hideKeyboard(mActivity);

        if(email.trim().length() > 0 &&
                password.trim().length() > 0 &&
                password.trim().length() >= 8 &&
                confirmPassword.trim().length() > 0 &&
                confirmPassword.equals(password)){


            if (!Utilities.connection(mActivity) || !Utilities.isNetworkConnected()) {
                Utilities.toast(mActivity, mActivity.getString(R.string.connect_internet_message));
            }else {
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
                            , email);

                    Utilities.saveData(mActivity
                            , Constants.PASSWORD
                            , password);

                    Utilities.saveData(mActivity
                            , Constants.CLIENT_ID
                            , responseObject.getClientId());

                    Utilities.saveData(mActivity
                            , Constants.SIGN_UP_RESPONSE
                            , Utilities.getJSON(responseObject));

                    Utilities.saveBoolean(mActivity
                            , Constants.LOGIN_CHK
                            , true);

                    ConnectionProfile.getConnectingProfile().setEmail(responseObject.getEmail());
                    ConnectionProfile.getConnectingProfile().setClientId(responseObject.getClientId());
                    ConnectionProfile.getConnectingProfile().setUuid(responseObject.getUuid());
                    ConnectionProfile.getConnectingProfile().setUsername(responseObject.getUsername());
                    ConnectionProfile.getConnectingProfile().setFirstname(responseObject.getFirstname());
                    ConnectionProfile.getConnectingProfile().setLastname(responseObject.getLastname());
                    ConnectionProfile.getConnectingProfile().setPlan(responseObject.getPlan());
                    ConnectionProfile.getConnectingProfile().setExpiry(responseObject.getExpiry());
                    ConnectionProfile.getConnectingProfile().setiIsPremium(responseObject.getiIsPremium());

                    String timeStamp =  Utilities.getSaveData(mActivity, RemoteDataSource.PRM_TIME_STAMP);

                    MainActivity.updateDrawerHeader(mActivity);

                    MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

                    if (mActivity.progressDailog != null) {
                        if (mActivity.progressDailog.isShowing()) {
                            mActivity.progressDailog.dismiss();
                        }
                    }
                    
                    Intent intent = new Intent();
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    mActivity.setResult(Constants.LOGIN_RESULT_CODE, intent);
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
        } else {
            if(email.trim().length() <= 0){
                mView.showEmailAddressError(R.string.field_required);
            }

            if(confirmPassword.trim().length() <= 0){
                mView.showConfirmPasswordError(R.string.field_required);
            }

            if(password.trim().length() <= 0){
                mView.showPasswordError(R.string.field_required);
            }else if(password.trim().length() < 8){
                mView.showPasswordError(R.string.password_error);
            }

            if(!password.equals(confirmPassword)){
                mView.showConfirmPasswordError(R.string.password_not_match);
            }
        }
    }
}
