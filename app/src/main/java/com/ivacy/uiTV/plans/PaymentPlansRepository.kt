package com.ivacy.uiTV.plans

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.ivacy.AppController
import com.ivacy.billing.IAPManager
import com.ivacy.billing.SubscriptionServiceListener
import com.ivacy.common.ResourceResult
import com.ivacy.common.logger.Log
import com.ivacy.data.models.UserModel
import javax.inject.Inject

class PaymentPlansRepository {

    val amazonPaymentResponse: MutableLiveData<ResourceResult<String>> = MutableLiveData()



    fun initAmazonIAP() {
        IAPManager.build(AppController.instance, ArrayList(), ArrayList())
        IAPManager.addSubscriptionListener(object : SubscriptionServiceListener {
            override fun onSubscriptionRestored(sku: String?) {
                amazonPaymentResponse.postValue(ResourceResult.Success(sku?:""))
            }

            override fun onSubscriptionPurchased(sku: String?) {
                amazonPaymentResponse.postValue(ResourceResult.Success(sku?:""))
            }

            override fun onPricesUpdated(iapKeyPrices: Map<String, String>) {
                amazonPaymentResponse.postValue(ResourceResult.Success("Pricess Updated"))
            }

        })

        IAPManager.init(enableLogging = true)
    }
}