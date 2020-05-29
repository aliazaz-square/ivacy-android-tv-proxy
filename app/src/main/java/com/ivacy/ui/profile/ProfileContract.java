package com.ivacy.ui.profile;

import android.content.Context;

import com.ivacy.data.models.UserModel;
import com.ivacy.databinding.ActivityProfileBinding;
import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/6/17.
 */

public class ProfileContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
        void initProfileActivity(UserModel userModel);
        void showResponseError(String message);
        void showNetworkError(String message);
    }

    public interface Presenter extends BasePresenter {
        void showHideOnClick();
        void upgAccountOnClick();
        void initProfileAccount();
        void logOutUserOnClick();
    }
}
