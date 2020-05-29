package com.ivacy.ui.pricing;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;

import com.crashlytics.android.answers.Answers;
import com.crashlytics.android.answers.PurchaseEvent;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.logger.Log;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.APackage;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.retrofitResponses.ProductPlanResponse;
import com.ivacy.data.retrofitResponses.UserResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.ActivityPricingBinding;
import com.ivacy.inappUtils.IabHelper;
import com.ivacy.inappUtils.IabResult;
import com.ivacy.inappUtils.Inventory;
import com.ivacy.inappUtils.Purchase;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.pricing.packagesListBinder.PackagesAdapter;
import com.ivacy.ui.pricing.packagesListBinder.PackagesList;

import org.json.JSONException;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;

import static android.content.ContentValues.TAG;
import static com.ivacy.ui.pricing.PricingActivity.RC_REQUEST;

/**
 * Created by asad on 9/12/17.
 */

public class PricingPresenter implements PricingContract.Presenter {

    private final PricingContract.View mView;
    PricingActivity mActivity;
    ActivityPricingBinding binding;
    IvacyRepository repository;
    public IabHelper mHelper;
    public String mHashCode;
    static String mBase64EncodedSignature = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAgOBcHfGu1xLUial3+aDRy82JmTXT75afbkK2ctKg9L25FsZ7IV2GdLmyzVsHrEtvVuAXzHhPbProcn9PjLV/LoZDiG031pMmFaNhs/gog83aMxKuHfWwfWSt0NEWczlx5N1oKJD3i0qcN67/UecY3WS+wrzNQaydNdHzwPPjGT/j1FHIAGzlH+9lY5F2q5Y4xHfSRtKVVxNdEss63KGi2EawXQJifjN1drevA2sdDuCoipGjc8/SbRAQrdn6RaXDeYjRImbDpBZEDQ5s34VEPwsxxoRE6OeOK2hoQ39z0kdutakpWKEWvyP2vqhSKMdzoME8tKM6sOhm40HDht12EQIDAQAB";

    public PricingPresenter(Activity mActivity, UserModel userModel, PricingContract.View mView, IvacyRepository repository) {
        this.mView = mView;
        this.mActivity = (PricingActivity) mActivity;
        this.repository = repository;
        this.binding = this.mActivity.binding;
        initInApp();
    }

    private void initInApp() {
        // Create the helper, passing it our context and the public key to verify signatures with
        Log.d(TAG, "Creating IAB helper.");
        mHelper = new IabHelper(mActivity, mBase64EncodedSignature);

        // enable debug logging (for a production application, you should set this to false).
        mHelper.enableDebugLogging(true);

        // Start setup. This is asynchronous and the specified listener
        // will be called once setup completes.
        Log.d(TAG, "Starting setup.");
        mHelper.startSetup(new IabHelper.OnIabSetupFinishedListener() {
            public void onIabSetupFinished(IabResult result) {
                Log.d(TAG, "Setup finished.");
                if (!result.isSuccess()) {
                    // Oh noes, there was a problem.
                    complain("Problem setting up in-app billing: " + result);
                    return;
                }

                // Have we been disposed of in the meantime? If so, quit.
                if (mHelper == null) return;

                // IAB is fully set up. Now, let's get an inventory of stuff we own.
            }
        });
    }

    @Override
    public void start() {

    }

    @Override
    public void listViewInit() {
        PackagesList list = new PackagesList(mActivity);
        this.mActivity = mActivity;
    }

    @Override
    public void getProductPlan(String currency) {
        String clientId = Utilities.getSaveData(mActivity, Constants.CLIENT_ID);

        if (!Utilities.connection(mActivity) || !Utilities.isNetworkConnected()) {
            Utilities.toast(mActivity, mActivity.getString(R.string.connect_internet_message));
        }else {
            if (mActivity.progressDailog != null && !mActivity.isFinishing()) {
                mActivity.progressDailog.show();
            }
        }

        repository.getProductPlans(clientId, currency, mActivity.progressDailog, new GeneralCallback<ProductPlanResponse>() {
            @Override
            public void onSuccess(ProductPlanResponse responseObject) {

                if (responseObject.getBody().getAPackages() != null) {
                    PricingActivity.product_id = responseObject.getBody().getIProductId();
                    Collections.sort(responseObject.getBody().getAPackages(), new Comparator<APackage>() {
                        @Override
                        public int compare(APackage p1, APackage p2) {
                            return p1.getiSortOrder() - p2.getiSortOrder(); // Ascending
                        }
                    });
                    final PackagesAdapter packagesAdapter = new PackagesAdapter(mActivity, mActivity, responseObject.getBody().getAPackages());
                    mActivity.binding.packages.setAdapter(packagesAdapter);

                }
            }

            @Override
            public void onError(String message) {
                Log.e("message", message);
                Utilities.showSnackBarMultiline(mActivity, message);
            }

            @Override
            public void onError(int code, String message) {

            }

            @Override
            public void onNetworkError(String message) {
                Utilities.showSnackBarMultiline(mActivity, mActivity.getString(R.string.connect_internet_message));
            }
        });
    }

    @Override
    public void sendPayloadToServer(String sku) {
        // TODO: 10/12/17
    }

    @Override
    public IabHelper getIabHelper() {
        return mHelper;
    }

    private IabHelper.OnIabPurchaseFinishedListener mPurchaseFinishedListener = new IabHelper.OnIabPurchaseFinishedListener() {
        public void onIabPurchaseFinished(IabResult result,final  Purchase purchase) {
            Log.d(TAG, "Purchase finished: " + result + ", purchase: " + purchase);

            // if we were disposed of in the meantime, quit.
            if (mHelper == null) return;

            if (result.isFailure()) {
                if (!TextUtils.equals("IabResult: User canceled. (response: -1005:User cancelled)", result.toString())) {
                    complain("Error purchasing: " + result);
                    try {
                        MixPanelHelper.trackSuccessfulGooglePaymentEvent(purchase, PricingActivity.package_period, PricingActivity.price, PricingActivity.currency, "Failed", result.getResponse(), result.getMessage());
                    }catch (Exception e){

                    }
                    return;
                }
            }

            if(purchase != null){
                if (!verifyDeveloperPayload(purchase)) {
                    complain("Error purchasing. Authenticity verification failed.");
                    try {
                        MixPanelHelper.trackSuccessfulGooglePaymentEvent(purchase, PricingActivity.package_period, PricingActivity.price, PricingActivity.currency, "Failed", result.getResponse(), "Error purchasing. Authenticity verification failed.");
                    }catch (Exception e){

                    }
                    return;
                }
            }

            if(purchase != null){

                try {
                    MixPanelHelper.trackSuccessfulGooglePaymentEvent(purchase, PricingActivity.package_period, PricingActivity.price, PricingActivity.currency, "Success", result.getResponse(), "In-App Payment Successful");
                }catch (Exception e){

                }

                addPayment(purchase);

            }


        }
    };


    private void addPayment(final Purchase purchase) {

        Log.e("Payment Original Json",purchase.getOriginalJson());
        String version = "";
        try {
            PackageManager manager = mActivity.getPackageManager();
            PackageInfo info = manager.getPackageInfo(
                    mActivity.getPackageName(), 0);
            version = info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        PricingActivity.payChk = true;
        //repository.sendInAppResponse(hashCode, sku, price, billingCycle, purchaseJson, signature);
        repository.addPayment(
                Utilities.getSaveData(mActivity, Constants.CLIENT_ID)
                , PricingActivity.package_period//iPackagePeriod
                , PricingActivity.price//dPackagePrice
                , PricingActivity.product_id//iProductId
                , PricingActivity.currency//sPackageCurrency
                , purchase.getOrderId()//sTransactionId
                , PricingActivity.price//dTransactionPrice
                , PricingActivity.currency//sTransactionCurrency
                , purchase.getSignature()//sPaymentSignature
                , PricingActivity.hashSku//sPayloaderHash
                , purchase.getOriginalJson()//sDumpData
                , version//sVersion
                , PricingActivity.ssku
                , mActivity.progressDailog//progress
                , new GeneralCallback<UserResponse>() {
                    @Override
                    public void onSuccess(UserResponse userResponseObject) {

                        ConnectionProfile.getConnectingProfile().setEmail(userResponseObject.getUserModel().getEmail());
                        ConnectionProfile.getConnectingProfile().setClientId(userResponseObject.getUserModel().getClientId());
                        ConnectionProfile.getConnectingProfile().setUuid(userResponseObject.getUserModel().getUuid());
                        ConnectionProfile.getConnectingProfile().setUsername(userResponseObject.getUserModel().getUsername());
                        ConnectionProfile.getConnectingProfile().setFirstname(userResponseObject.getUserModel().getFirstname());
                        ConnectionProfile.getConnectingProfile().setLastname(userResponseObject.getUserModel().getLastname());
                        ConnectionProfile.getConnectingProfile().setPlan(userResponseObject.getUserModel().getPlan());
                        ConnectionProfile.getConnectingProfile().setExpiry(userResponseObject.getUserModel().getExpiry());
                        ConnectionProfile.getConnectingProfile().setiIsPremium(userResponseObject.getUserModel().getiIsPremium());
                        ConnectionProfile.getConnectingProfile().setsVPNUserName(userResponseObject.getUserModel().getsVPNUserName());
                        ConnectionProfile.getConnectingProfile().setsVPNPassword(userResponseObject.getUserModel().getsVPNPassword());
                        ConnectionProfile.getConnectingProfile().setsSKU(userResponseObject.getUserModel().getsSKU());
                        ConnectionProfile.getConnectingProfile().setsGUID(userResponseObject.getUserModel().getsGUID());

                        try {
                            MixPanelHelper.trackAddPaymentEvent(purchase, PricingActivity.package_period, PricingActivity.price, PricingActivity.currency, "Success", 0, "Add Payment Successful");
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        try{

                            String currency = PricingActivity.currency.toUpperCase();
                            Bundle params = new Bundle();
                            params.putString("item_name",userResponseObject.getUserModel().getPlan());
                            params.putString("item_id",purchase.getSku());
                            params.putString("item_type",String.valueOf(PricingActivity.package_period));
                            params.putString("price",String.valueOf(PricingActivity.price));
                            params.putString("currency",currency);
                            FirebaseAnalytics.getInstance(mActivity).logEvent("app_inapp_purchase", params);

                        }catch (Exception e){

                        }

                        try{
                            String currency = PricingActivity.currency.toUpperCase();
                            Answers.getInstance().logPurchase(new PurchaseEvent()
                                    .putItemPrice(BigDecimal.valueOf(PricingActivity.price))
                                    .putCurrency(Currency.getInstance(currency))
                                    .putItemName(userResponseObject.getUserModel().getPlan())
                                    .putItemType(String.valueOf(PricingActivity.package_period))
                                    .putItemId(userResponseObject.getUserModel().getsSKU())
                                    .putSuccess(true));
                        }catch (Exception e){

                        }

                        Intent intent = new Intent(mActivity, MainActivity.class);
                        mActivity.startActivity(intent);
                    }

                    @Override
                    public void onError(String message) {
                        addPayment(purchase);
                    }

                    @Override
                    public void onError(int code, String message) {

                    }

                    @Override
                    public void onNetworkError(String message) {
                        addPayment(purchase);
                    }
                });
    }

    /**
     * Verifies the developer payload of a purchase.
     */
    private boolean verifyDeveloperPayload(Purchase p) {
        String payload = p.getDeveloperPayload();
        return TextUtils.equals(payload, mHashCode);
    }

    private void complain(String message) {
        Log.e(TAG, "" + message);
        alert("Error: " + message);
    }

    private void alert(String message) {
        AlertDialog.Builder bld = new AlertDialog.Builder(mActivity);
        bld.setMessage(message);
        bld.setNeutralButton("OK", null);
        Log.d(TAG, "Showing alert dialog: " + message);
        try {
            if(mActivity!=null && !mActivity.isFinishing()) {
                bld.create().show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void showGoogleByPopup(String sku, String hashCode) {
        if (mHelper != null) {
            mHelper.flagEndAsync();
            mHashCode = hashCode;
            mHelper.launchSubscriptionPurchaseFlow(mActivity, sku, RC_REQUEST, mPurchaseFinishedListener, mHashCode);
        }
    }

}
