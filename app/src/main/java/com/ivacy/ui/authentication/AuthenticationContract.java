package com.ivacy.ui.authentication;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/11/17.
 */

public class AuthenticationContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
    }

    public interface Presenter extends BasePresenter {
        void onClickLoginNow();
        void onClickX();
        void onClickBuyNow();
    }
}
