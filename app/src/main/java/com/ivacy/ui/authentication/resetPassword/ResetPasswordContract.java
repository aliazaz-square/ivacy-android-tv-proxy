package com.ivacy.ui.authentication.resetPassword;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/11/17.
 */

public class ResetPasswordContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
        String getEmailAddress();
        void showEmailAddressError(int resId);
        void resetEdittextBottomView();
        void removeErrors();
        void showResetError(String message);
        void showNetworkError(String message);
        void resetEmailAddress();
    }

    public interface Presenter extends BasePresenter {
        void onClickResetPassword();
    }
}
