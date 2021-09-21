package com.ivacy.uiTV.plans

import android.app.Activity
import androidx.lifecycle.MutableLiveData
import com.ivacy.AppController
import com.ivacy.billing.IAPManager
import com.ivacy.billing.SubscriptionServiceListener
import com.ivacy.common.ResourceResult
import com.ivacy.data.retrofitResponses.PaymentPlanResponse
import com.ivacy.data.source.IvacyRepository
import com.ivacy.data.source.callbacks.GeneralCallback

class PaymentPlansTVRepository constructor(
    private val ivacyRepository: IvacyRepository
) {

    val amazonPaymentResponse: MutableLiveData<ResourceResult<String>> = MutableLiveData()
    val productPlansResponse: MutableLiveData<ResourceResult<PaymentPlanResponse>> =
        MutableLiveData()

    fun getProductPlans() {

        productPlansResponse.postValue(ResourceResult.Loading())
        ivacyRepository.loadProductsFromS3(null, object : GeneralCallback<PaymentPlanResponse> {

            override fun onSuccess(responseObject: PaymentPlanResponse) {
                productPlansResponse.postValue(ResourceResult.Success(responseObject))
            }

            override fun onError(message: String) {
                productPlansResponse.postValue(ResourceResult.Error(message, null))
            }

            override fun onError(code: Int, message: String) {
                productPlansResponse.postValue(ResourceResult.Error(message, null))
            }

            override fun onNetworkError(message: String) {
                productPlansResponse.postValue(ResourceResult.Error(message, null))
            }
        })
    }

    fun initAmazonIAP(activity: Activity, sSKU: String) {
        IAPManager.build(AppController.instance, arrayListOf(sSKU), ArrayList())

        IAPManager.addSubscriptionListener(object : SubscriptionServiceListener {
            override fun onSubscriptionRestored(sku: String) {
                amazonPaymentResponse.postValue(ResourceResult.Success(sku))
            }

            override fun onSubscriptionPurchased(sku: String) {
                amazonPaymentResponse.postValue(ResourceResult.Success(sku))
            }

            override fun onPricesUpdated(iapKeyPrices: Map<String, String>) {
                print("on price updated")
            }
        })
        IAPManager.init(enableLogging = true)

        IAPManager.subscribe(activity, sSKU)
    }
}