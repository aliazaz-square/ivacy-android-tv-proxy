package com.ivacy.ui.popularChannels;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/8/17.
 */

public class PopularChannelsContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
    }

    public interface Presenter extends BasePresenter {
        void listViewInit();
        void listItemClick(int pos);
        void onClickRequestChannel();
    }
}
