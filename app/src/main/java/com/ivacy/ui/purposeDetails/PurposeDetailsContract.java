package com.ivacy.ui.purposeDetails;

import android.view.View;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/7/17.
 */

public class PurposeDetailsContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
        void initView();
    }

    public interface Presenter extends BasePresenter {
        void listViewInit(String purposeId, String actionType);
        void listItemClick(int pos);
        void onClickHeading();
        void initPopularChannelView();
        void initTorrentingView();
        void initUnblockingView();
    }
}
