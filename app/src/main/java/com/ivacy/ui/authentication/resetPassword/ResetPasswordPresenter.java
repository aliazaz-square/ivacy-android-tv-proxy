package com.ivacy.ui.authentication.resetPassword;

import android.content.Intent;

import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.models.Header;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.ActivityResetPasswordBinding;
import com.ivacy.databinding.TvActivityResetPasswordBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.uiTV.authentication.resetpassword.ResetPasswordTVActivity;
import com.nispok.snackbar.Snackbar;
import com.nispok.snackbar.listeners.ActionClickListener;

/**
 * Created by asad on 9/11/17.
 */

public class ResetPasswordPresenter implements ResetPasswordContract.Presenter {

    private final ResetPasswordContract.View mView;
    BaseActionBarActivity mActivity;

    ActivityResetPasswordBinding binding;
    IvacyRepository ivacyRepository;
    TvActivityResetPasswordBinding tvBinding;

    public ResetPasswordPresenter(ResetPasswordContract.View mView, ResetPasswordActivity mActivity, IvacyRepository ivacyRepository, ActivityResetPasswordBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.ivacyRepository = ivacyRepository;
        this.binding = binding;
    }

    public ResetPasswordPresenter(ResetPasswordContract.View mView, ResetPasswordTVActivity mActivity, IvacyRepository ivacyRepository, TvActivityResetPasswordBinding tvBinding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.ivacyRepository = ivacyRepository;
        this.tvBinding = tvBinding;
    }

    @Override
    public void start() {

    }

    @Override
    public void onClickResetPassword() {
        mView.resetEdittextBottomView();

        Utilities.hideKeyboard(mActivity);

        if(mView.getEmailAddress().trim().length() > 0
                && Utilities.isValidEmail(mView.getEmailAddress())){

            if (!Utilities.connection(mActivity) || !Utilities.isNetworkConnected()) {
                Utilities.toast(mActivity, mActivity.getString(R.string.connect_internet_message));
                return;
            }else {
                if (mActivity.progressDailog != null && !mActivity.isFinishing()) {
                    mActivity.progressDailog.show();
                }
            }

            ivacyRepository.forgotPassword(mView.getEmailAddress(), mActivity.progressDailog, new GeneralCallback<Header>() {
                @Override
                public void onSuccess(Header responseObject) {
                    mView.resetEmailAddress();
                    Utilities.hideKeyboard(mActivity);
                    Utilities.showSnackBarMultiline(mActivity, responseObject.getMessage());
                }

                @Override
                public void onError (String message){
                    Utilities.showSnackBarMultiline(mActivity, message);
                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError (String message){
                    Utilities.showSnackBarMultiline(mActivity, mActivity.getString(R.string.connect_internet_message));
                }
            });
        } else {
            if(mView.getEmailAddress().trim().length() <= 0){
                mView.showEmailAddressError(R.string.field_required);
            }else if(!Utilities.isValidEmail(mView.getEmailAddress())){
                mView.showEmailAddressError(R.string.invalid_email);
            }
        }
    }


}
