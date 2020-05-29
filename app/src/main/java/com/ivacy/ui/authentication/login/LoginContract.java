package com.ivacy.ui.authentication.login;

import android.graphics.Bitmap;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/11/17.
 */

public class LoginContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
        String getUsername();
        String getPassword();
        void showUsernameError(int resId);
        void showPasswordError(int resId);
        void resetEdittextBottomView();
        void removeErrors();
        void showLoginError(String message);
        void showNetworkError(String message);

        ////////////////////////////////////// TV METHODS //////////////////////////////////////
        void setQRImageToImageView(Bitmap bitmap);
    }

    public interface Presenter extends BasePresenter {
        void onClickSignIn();
        void onClickForgotPass();
        void onClickBuyNow();

        ////////////////////////////////////// TV METHODS //////////////////////////////////////

        void onClickTvSignIn();
        void onClickTvForgotPass();
        void generateQRCode();
        void getQRCodeVerificationToLogin();
    }
}
