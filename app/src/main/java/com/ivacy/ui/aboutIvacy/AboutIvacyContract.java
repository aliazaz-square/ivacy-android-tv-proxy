package com.ivacy.ui.aboutIvacy;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/5/17.
 */

public class AboutIvacyContract {
    public interface View extends BaseView<AboutIvacyContract.Presenter> {
        void onClickInit();
    }

    public interface Presenter extends BasePresenter {
        void onClickTermsAndCondition();
        void onClickPrivacyAndPolicy();
    }
}
