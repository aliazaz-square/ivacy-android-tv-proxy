package com.gaditek.ivacy.main.purchase;

import android.app.Activity;

import com.ivacy.data.models.UserModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.ui.pricing.PricingContract;
import com.ivacy.ui.pricing.purchase.IabListener;
import com.ivacy.ui.pricing.purchase.PurchaseFlow;


public class PurchaseFlowFactory {
    public static PurchaseFlow createPurchaseFlow(Activity activity, IabListener iabListener, PricingContract.View view, IvacyRepository ivacyRepository, UserModel mUser) {
        return new GooglePurchaseFlow(activity, iabListener, view,ivacyRepository,mUser);
    }
}
