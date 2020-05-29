package com.ivacy.ui.forceupdate;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by munib on 10/14/17.
 */



public class ForceUpdateContract {
    public interface View extends BaseView<ForceUpdateContract.Presenter> {
        void onClickInit();
        void initView();
    }

    public interface Presenter extends BasePresenter {
        void onClickUpdate();
        void onClickNoThanks();
    }
}
