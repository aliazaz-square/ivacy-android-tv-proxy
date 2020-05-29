package com.ivacy.ui.pricing.purchase;

public interface IabListener {
    void onServiceUnavailable();
    void onPurchaseFinished();
    void onPurchaseFailed();
}
