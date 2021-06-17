package com.ivacy.uiTV.authentication.signup;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

public class SignUpContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
        String getEmailAddress();
        String getPassword();
        String getConfirmPassword();
        void enableDisableButton();
        void showEmailAddressError(int resId);
        void showPasswordError(int resId);
        void showConfirmPasswordError(int resId);
        void showPasswordPolicyError(int resId);
        void resetEdittextBottomView();
        void showResponseError(String message);
        void showNetworkError(String message);
        void removeErrors();
        void clearEditTextFields();
    }

    public interface Presenter extends BasePresenter {
        void onClickProceedToPayment();
        void showHidePassOnClick();
        void showHideConfirmPassOnClick();
    }
}
