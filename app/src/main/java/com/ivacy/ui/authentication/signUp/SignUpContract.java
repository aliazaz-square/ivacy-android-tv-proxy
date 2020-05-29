package com.ivacy.ui.authentication.signUp;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/11/17.
 */

public class SignUpContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
        String getEmailAddress();
        String getPassword();
        String getConfirmPassword();
        void showEmailAddressError(int resId);
        void showPasswordError(int resId);
        void showConfirmPasswordError(int resId);
        void resetEdittextBottomView();
        void showResponseError(String message);
        void showNetworkError(String message);
        void removeErrors();
        void clearEditTextFields();
    }

    public interface Presenter extends BasePresenter {
        void onClickProceedToPayment();
    }
}
