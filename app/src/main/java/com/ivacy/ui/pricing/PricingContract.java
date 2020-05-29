package com.ivacy.ui.pricing;

import com.ivacy.inappUtils.IabHelper;
import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/12/17.
 */

public class PricingContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
    }

    public interface Presenter extends BasePresenter {
        void listViewInit();
        IabHelper getIabHelper();
        void getProductPlan(String currency);
        void sendPayloadToServer(String sku);
        void showGoogleByPopup(String sku, String hashCode);
    }
}
