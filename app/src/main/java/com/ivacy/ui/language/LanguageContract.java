package com.ivacy.ui.language;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 8/30/17.
 */

public class LanguageContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
    }

    public interface Presenter extends BasePresenter {
        void listViewInit();
        void listItemClick();
    }
}
