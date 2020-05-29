package com.ivacy.ui.multiPort;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 8/30/17.
 */

public class MultiPortContract {
    public interface View extends BaseView<MultiPortContract.Presenter> {
        void onClickInit();
    }

    public interface Presenter extends BasePresenter {

    }
}
