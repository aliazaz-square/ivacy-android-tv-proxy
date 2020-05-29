package com.ivacy.ui.pricing.purchase;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.ui.pricing.PricingContract;

public abstract class PurchaseFlow {
    protected Activity mActivity;
    protected IabListener mIabListener;
    protected UserModel mUser;
    protected PricingContract.View mView;
    protected IvacyRepository mIvacyRepository;

    public PurchaseFlow(Activity activity, IabListener iabListener, PricingContract.View view, IvacyRepository ivacyRepository, UserModel user) {
        mActivity = activity;
        mIabListener = iabListener;
        mUser = user;
        mView = view;
        mIvacyRepository = ivacyRepository;
    }

    public void onActivityCreate(Context context) {
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
    }

    public abstract void purchase(String sku);
}
