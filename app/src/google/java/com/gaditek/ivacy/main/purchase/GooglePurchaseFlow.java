package com.gaditek.ivacy.main.purchase;

import android.app.Activity;
import android.content.Intent;
import android.content.ServiceConnection;
import android.util.Log;

import com.android.vending.billing.IInAppBillingService;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.ui.pricing.PricingContract;
import com.ivacy.ui.pricing.PricingPresenter;
import com.ivacy.ui.pricing.purchase.IabListener;
import com.ivacy.ui.pricing.purchase.PurchaseFlow;

public class GooglePurchaseFlow extends PurchaseFlow {
    private static final String TAG = "GooglePurchase";

    private static final int REQUEST_CODE = 1001;

    // Connection to the service
    private IInAppBillingService mService;
    private ServiceConnection mServiceConn;

    private PricingPresenter pricingPresenter;

    public GooglePurchaseFlow(Activity activity, IabListener iabListener, PricingContract.View view, IvacyRepository ivacyRepository, UserModel mUser) {
        super(activity, iabListener, view,ivacyRepository,mUser);
        pricingPresenter = new PricingPresenter(activity, mUser,view,ivacyRepository);
    }

    @Override
    public void purchase(final String sku) {
        pricingPresenter.sendPayloadToServer(sku);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Log.d(TAG, "onActivityResult(" + requestCode + "," + resultCode + "," + data);
        if (pricingPresenter.getIabHelper() == null) return;
        if (!pricingPresenter.getIabHelper().handleActivityResult(requestCode, resultCode, data)) {
            super.onActivityResult(requestCode, resultCode, data);
        } else {
            Log.d(TAG, "onActivityResult handled by IABUtil.");
        }
    }




}
