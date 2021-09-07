package com.ivacy.uiTV.pricing

import android.content.Intent
import com.ivacy.R
import com.ivacy.common.Utilities
import com.ivacy.common.fragments.DialogListener
import com.ivacy.common.mixpanel.MixPanelHelper
import com.ivacy.data.models.APackage
import com.ivacy.data.retrofitResponses.ProductPlanResponse
import com.ivacy.data.source.IvacyRepository
import com.ivacy.data.source.callbacks.GeneralCallback
import com.ivacy.databinding.TvActivityPricingBinding
import com.ivacy.ui.ConnectionProfile
import com.ivacy.ui.Constants
import com.ivacy.uiTV.authentication.login.LoginTVActivity
import com.ivacy.uiTV.pricing.pricingListBinder.PricingBinderList
import java.util.*


class PricingPresenter(val mView: PricingContract.View, val mActivity: PricingTVActivity, val binding: TvActivityPricingBinding, val ivacyRepository: IvacyRepository) : PricingContract.Presenter {

    private var mUpdateListener: UpdateListener? = null

    private val mIsItemPurchased: Boolean = false

    init {
        mUpdateListener = UpdateListener()
    }

    override fun loadProducts(currency: String) {
        val clientId = Utilities.getSaveData(mActivity, Constants.CLIENT_ID)
        //eventCount = 0
        if (!Utilities.connection(mActivity) || !Utilities.isNetworkConnected()) {
            Utilities.toast(mActivity, mActivity.getString(R.string.connect_internet_message))
            return
        } else {
            if (mActivity.progressDailog != null && !mActivity.isFinishing) {
                mActivity.progressDailog.show()
            }
        }

        Utilities.toast(mActivity, "getting ProductPlans")
        ivacyRepository.getProductPlans(clientId, currency, ConnectionProfile.getConnectingProfile().isTrialAvailable.toString(), mActivity.progressDailog, object : GeneralCallback<ProductPlanResponse> {
            override fun onSuccess(responseObject: ProductPlanResponse) {

                Utilities.toast(mActivity, "onSuccess getting ProductPlans")
                PricingTVActivity.plansList = mutableListOf<APackage>()

                var trialPeriod = 0

                if (responseObject.body.products != null) {
                    Utilities.toast(mActivity, "responseObject.body.products.count ${responseObject.body.products!!.size}")

                    for(i in responseObject.body?.products?.indices!!){
                        if(responseObject.body.products!![i] != null
                            && responseObject.body.products!![i]?.aPackages != null){

                            for(j in responseObject.body.products!![i]?.aPackages?.indices!!){
                                responseObject.body.products!![i]?.aPackages?.get(j)?.iProductId =
                                    responseObject.body.products!![i]?.iProductId!!;

                                responseObject.body.products!![i]?.aPackages?.get(j)?.let {
                                    PricingTVActivity.plansList!!.add(
                                        it
                                    )
                                }
                            }

                            trialPeriod = responseObject.body.products!![i]?.iTrialPeriod!!
                        }
                    }

                    PricingTVActivity.plansList!!.sortWith(Comparator { p1, p2 ->
                        p1.getiSortOrder() - p2.getiSortOrder() // Ascending
                    })

                    mView.initUiView(trialPeriod)

                    listViewInit()

                    try {
                        MixPanelHelper.trackViewPaymentEvent()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    //val packagesAdapter = PackagesAdapter(mActivity, mActivity, responseObject.body.aPackages)
                    //mActivity.binding.packages.setAdapter(packagesAdapter)

                }
            }

            override fun onError(message: String) {
                //Log.e("message", message)
                Utilities.toast(mActivity, "onError getting ProductPlans")
                showErrorDialog(message)
                //Utilities.showSnackBarMultiline(AppController.getInstance(), message)
            }

            override fun onError(code: Int, message: String) {
                Utilities.toast(mActivity, "onError getting ProductPlans")
            }

            override fun onNetworkError(message: String) {
                Utilities.toast(mActivity, "onNetworkError getting ProductPlans")
                showErrorDialog(mActivity.getString(R.string.connect_internet_message))
                //Utilities.showSnackBarMultiline(AppController.getInstance(), mActivity.getString(R.string.connect_internet_message))
            }
        })
    }

    private fun showErrorDialog(message: String) {

        mActivity.showDialog(mActivity.getString(R.string.network_error), message, mActivity.getString(R.string.ok), "", object : DialogListener {
            override fun onPositiveButtonClick() {
                mActivity.finish()
            }

            override fun onNegativeButtonClick() {

            }
        })

    }

    override fun listViewInit() {
        val list = PricingBinderList(mActivity)
        //binding.context = mActivity
        binding.pricingList = list
    }

    override fun gotoLoginActivity() {
        val intent = Intent(mActivity, LoginTVActivity::class.java)
        mActivity.startActivity(intent)
        mActivity.overridePendingTransition(R.anim.enter, R.anim.exit)
    }

    override fun start() {

    }

    override fun getUpdateListener(): UpdateListener? {
        return mUpdateListener
    }

    override fun isItemPurchased(): Boolean {
        return mIsItemPurchased
    }

    inner class UpdateListener {

    }

//    /**
//     * Handler to billing updates
//     */
//    inner class UpdateListener : BillingManager.BillingUpdatesListener {
//
//        override fun onBillingClientSetupFinished() {
//
//        }
//
//        override fun onPurchasesUpdated(result: Boolean, resultCode: Int, purchases:  List<Purchase>) {
//
//            if (!result) {
//                try {
//                    MixPanelHelper.trackSuccessfulGooglePaymentEvent(purchases[0]
//                        , PricingTVActivity.plansList!![PricingTVActivity.position].iPackagePeriod
//                        , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageBilledPrice.toDouble()
//                        , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency
//                        , PricingTVActivity.plansList!![PricingTVActivity.position].isbShowTrialProduct()
//                        , "Failed", resultCode, "Purchase Failure")
//                }catch (e : Exception){
//
//                }
//                return
//            }
//
//            if(purchases.isNotEmpty() && result && resultCode == BillingClient.BillingResponseCode.OK){
//
//                try {
//                    MixPanelHelper.trackSuccessfulGooglePaymentEvent(purchases[0]
//                        , PricingTVActivity.plansList!![PricingTVActivity.position].iPackagePeriod
//                        , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageBilledPrice.toDouble()
//                        , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency
//                        , PricingTVActivity.plansList!![PricingTVActivity.position].isbShowTrialProduct()
//                        , "Success", resultCode, "In-App Payment Successful")
//                }catch (e : Exception){
//
//                }
//
//                try{
//
//                    val currency = PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency.toUpperCase()
//
//                    FirebaseAnalytics.getInstance(mActivity).logEvent("store_successful_purchase", FabricParamsBuilder.getParamsBundle(purchases[0].sku, purchases[0].sku, currency, PricingTVActivity.plansList!![PricingTVActivity.position], Bundle(), true))
//
//                }catch (e : Exception){
//
//                }
//
//                addPayment(purchases[0])
//
//            }
//
//        }
//    }
//
//
//    private fun addPayment(purchase: Purchase) {
//
//        //Log.e("Payment Original Json",purchase.getOriginalJson());
//        var version = ""
//        //eventCount++
//        try {
//            val manager = mActivity.packageManager
//            val info = manager.getPackageInfo(
//                mActivity.packageName, 0)
//            version = info.versionName
//        } catch (e: PackageManager.NameNotFoundException) {
//            e.printStackTrace()
//        }
//
//        //PricingActivity.payChk = true
//        //repository.sendInAppResponse(hashCode, sku, price, billingCycle, purchaseJson, signature);
//
//        if (mActivity.progressDailog != null && !mActivity.isFinishing) {
//            mActivity.progressDailog.show()
//        }
//
//        try {
//            Utilities.saveObjectEncrypted(mActivity, Constants.POMIVC, purchase)
//            Utilities.saveInt(mActivity, Constants.PIDIVC, PricingTVActivity.plansList!![PricingTVActivity.position].getiProductId())
//            Utilities.saveObjectEncrypted(mActivity, Constants.APOMIVC, PricingTVActivity.plansList!![PricingTVActivity.position])
//        } catch (e: Exception) {}
//
//        ivacyRepository.addPaymentv2(
//            Utilities.getSaveData(mActivity, Constants.CLIENT_ID)
//            , PricingTVActivity.plansList!![PricingTVActivity.position].iPackagePeriod//iPackagePeriod
//            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageBilledPrice.toDouble()//dPackagePrice
//            , PricingTVActivity.plansList!![PricingTVActivity.position].getiProductId()//iProductId
//            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency//sPackageCurrency
//            , purchase.orderId//sTransactionId
//            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageBilledPrice.toDouble()//dTransactionPrice
//            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency//sTransactionCurrency
//            , purchase.signature//sPaymentSignature
//            , ""//sPayloaderHash
//            , purchase.originalJson//sDumpData
//            , version//sVersion
//            , PricingTVActivity.plansList!![PricingTVActivity.position].ssku
//            , PricingTVActivity.plansList!![PricingTVActivity.position].iIsSubscription
//            , ConnectionProfile.getConnectingProfile().isTrialAvailable
//            , PricingTVActivity.plansList!![PricingTVActivity.position].isbShowTrialProduct()
//            , mActivity.progressDailog//progress
//            , object : GeneralCallback<UserResponse> {
//                override fun onSuccess(userResponseObject: UserResponse) {
//
//                    removeSavedData()
//
//                    ConnectionProfile.getConnectingProfile().email = userResponseObject.userModel.email
//                    ConnectionProfile.getConnectingProfile().clientId = userResponseObject.userModel.clientId
//                    ConnectionProfile.getConnectingProfile().uuid = userResponseObject.userModel.uuid
//                    ConnectionProfile.getConnectingProfile().username = userResponseObject.userModel.username
//                    ConnectionProfile.getConnectingProfile().firstname = userResponseObject.userModel.firstname
//                    ConnectionProfile.getConnectingProfile().lastname = userResponseObject.userModel.lastname
//                    ConnectionProfile.getConnectingProfile().plan = userResponseObject.userModel.plan
//                    ConnectionProfile.getConnectingProfile().expiry = userResponseObject.userModel.expiry
//                    ConnectionProfile.getConnectingProfile().setiIsPremium(userResponseObject.userModel.getiIsPremium())
//                    ConnectionProfile.getConnectingProfile().setsVPNUserName(userResponseObject.userModel.getsVPNUserName())
//                    ConnectionProfile.getConnectingProfile().setsVPNPassword(userResponseObject.userModel.getsVPNPassword())
//                    ConnectionProfile.getConnectingProfile().setsSKU(userResponseObject.userModel.getsSKU())
//                    ConnectionProfile.getConnectingProfile().setsGUID(userResponseObject.userModel.getsGUID())
//                    ConnectionProfile.getConnectingProfile().isTrialAvailable = userResponseObject.userModel.getiIsTrialAvailable()
//
//                    Utilities.saveBoolean(mActivity, Constants.DIALED_WITH_DEFAULT_ACCOUNT_CHK, false)
//
//                    try {
//                        MixPanelHelper.trackAddPaymentEvent(purchase, PricingTVActivity.plansList!![PricingTVActivity.position].iPackagePeriod
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageBilledPrice.toDouble()
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].isbShowTrialProduct()
//                            , "Success", 0, 200, "OK", "Add Payment Successful", false)
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
//
//                    try {
//
//                        val currency = PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency.toUpperCase()
//
//                        FirebaseAnalytics.getInstance(mActivity).logEvent("app_inapp_purchase", FabricParamsBuilder.getParamsBundle(userResponseObject.userModel.plan, purchase.sku, currency, PricingTVActivity.plansList!![PricingTVActivity.position], Bundle(), true))
//
//
//                    } catch (e: Exception) {
//
//                    }
//
//                    try {
//                        val currency = PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency.toUpperCase()
//
//                        val bundle = Bundle()
//                        bundle.putDouble(FirebaseAnalytics.Param.VALUE, PricingTVActivity.plansList!![PricingTVActivity.position].sPackageBilledPrice.toDouble())
//                        bundle.putString(FirebaseAnalytics.Param.CURRENCY, currency.toUpperCase())
//                        FirebaseAnalytics.getInstance(mActivity).logEvent(FirebaseAnalytics.Event.ECOMMERCE_PURCHASE, FabricParamsBuilder.getParamsBundle(userResponseObject.userModel.plan, purchase.sku, currency, PricingTVActivity.plansList!![PricingTVActivity.position], bundle, false))
//
//
//                    } catch (e: Exception) {
//
//                    }
//
//                    val intent = Intent(mActivity, MainTVActivity::class.java)
//                    mActivity.startActivity(intent)
//                }
//
//                override fun onError(message: String) {
//                    //addPayment(purchase);
//                    Utilities.saveBoolean(mActivity, Constants.DIALED_WITH_DEFAULT_ACCOUNT_CHK, true)
//                    //if(eventCount <= 4){
//                    try {
//                        MixPanelHelper.trackAddPaymentEvent(purchase, PricingTVActivity.plansList!![PricingTVActivity.position].iPackagePeriod
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageBilledPrice.toDouble()
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].isbShowTrialProduct(), "Failure", -2, -2, message, message, false)
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
//
//                    try {
//
//                        val currency = PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency.toUpperCase()
//
//                        val params = Bundle()
//                        params.putString(FabricParamsBuilder.PRM_FAILOVER_CODE, "-1")
//                        params.putString(FabricParamsBuilder.PRM_FAILOVER_MESSAGE, message)
//                        FirebaseAnalytics.getInstance(mActivity).logEvent("app_inapp_purchase_failure", FabricParamsBuilder.getParamsBundle(purchase.sku, purchase.sku, currency, PricingTVActivity.plansList!![PricingTVActivity.position], params, true))
//
//
//                    } catch (e: Exception) {
//
//                    }
//
//                    //}
//
//                }
//
//                override fun onError(code: Int, message: String) {
//                    //addPayment(purchase);
//                    if(code != IvacyErrors._221 && code != IvacyErrors._227)
//                        Utilities.saveBoolean(mActivity, Constants.DIALED_WITH_DEFAULT_ACCOUNT_CHK, true)
//                    //if(eventCount <= 4){
//
//                    val messageParts = message.split("|")
//
//                    var httpCode = if(messageParts[0] == "OK") {
//                        200
//                    } else {
//                        code
//                    }
//
//                    try {
//                        MixPanelHelper.trackAddPaymentEvent(purchase, PricingTVActivity.plansList!![PricingTVActivity.position].iPackagePeriod
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageBilledPrice.toDouble()
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].isbShowTrialProduct(), "Failure", code, httpCode, messageParts[0], messageParts[1], false)
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
//
//                    try {
//
//                        val currency = PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency.toUpperCase()
//
//                        val params = Bundle()
//                        params.putString(FabricParamsBuilder.PRM_FAILOVER_CODE, code.toString() + "")
//                        params.putString(FabricParamsBuilder.PRM_FAILOVER_MESSAGE, messageParts[1])
//                        FirebaseAnalytics.getInstance(mActivity).logEvent("app_inapp_purchase_failure", FabricParamsBuilder.getParamsBundle(purchase.sku, purchase.sku, currency, PricingTVActivity.plansList!![PricingTVActivity.position], params, true))
//
//
//                    } catch (e: Exception) {
//
//                    }
//
//                    //}
//
//                }
//
//                override fun onNetworkError(message: String) {
//                    //addPayment(purchase);
//                    Utilities.saveBoolean(mActivity, Constants.DIALED_WITH_DEFAULT_ACCOUNT_CHK, true)
//                    //if(eventCount <= 4){
//
//                    val messageParts = message.split("|")
//
//                    try {
//                        MixPanelHelper.trackAddPaymentEvent(purchase, PricingTVActivity.plansList!![PricingTVActivity.position].iPackagePeriod
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageBilledPrice.toDouble()
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency
//                            , PricingTVActivity.plansList!![PricingTVActivity.position].isbShowTrialProduct(), "Failure", -1, -1, messageParts[0], messageParts[1], false)
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
//
//                    try {
//
//                        val currency = PricingTVActivity.plansList!![PricingTVActivity.position].sPackageCurrency.toUpperCase()
//
//                        val bundle = Bundle()
//                        bundle.putString(FabricParamsBuilder.PRM_FAILOVER_CODE, "-1")
//                        bundle.putString(FabricParamsBuilder.PRM_FAILOVER_MESSAGE, messageParts[1])
//                        FirebaseAnalytics.getInstance(mActivity).logEvent("app_inapp_purchase_failure", FabricParamsBuilder.getParamsBundle(purchase.sku, purchase.sku, currency, PricingTVActivity.plansList!![PricingTVActivity.position], bundle, true))
//
//
//                    } catch (e: Exception) {
//
//                    }
//
//                    //}
//
//                }
//            })
//    }
//
//    private fun removeSavedData() {
//        try {
//            val sp = mActivity.getSharedPreferences(mActivity.getPackageName(),
//                Context.MODE_PRIVATE)
//            if (sp.contains(Constants.POMIVC)) {
//                sp.edit().remove(Constants.POMIVC).apply()
//            }
//        } catch (ex: Exception) {
//        }
//
//        try {
//            val sp = mActivity.getSharedPreferences(mActivity.getPackageName(),
//                Context.MODE_PRIVATE)
//            if (sp.contains(Constants.APOMIVC)) {
//                sp.edit().remove(Constants.APOMIVC).apply()
//            }
//        } catch (ex: Exception) {
//        }
//
//        try {
//            val sp = mActivity.getSharedPreferences(mActivity.getPackageName(),
//                Context.MODE_PRIVATE)
//            if (sp.contains(Constants.PIDIVC)) {
//                sp.edit().remove(Constants.PIDIVC).apply()
//            }
//        } catch (ex: Exception) {
//        }
//    }

}