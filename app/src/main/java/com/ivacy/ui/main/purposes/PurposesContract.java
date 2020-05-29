package com.ivacy.ui.main.purposes;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;
import com.ivacy.ui.main.quickConnect.QuickConnectContract;
import com.squareup.picasso.Picasso;

/**
 * Created by asad on 8/24/17.
 */

public class PurposesContract {
    public interface View extends BaseView<QuickConnectContract.Presenter> {
        void onClickInit();
    }

    public interface Presenter extends BasePresenter {
        void listViewInit(Picasso picasso);
        void listItemClick(String purposeAction, String purposeId,String recommendedProtocolId);
    }
}
