package com.ivacy.uiTV.products

import android.app.Activity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivacy.AppController
import com.ivacy.billing.IAPManager
import com.ivacy.billing.SubscriptionServiceListener
import com.ivacy.common.ResourceResult
import com.ivacy.core.IService.IProductPlansService
import com.ivacy.core.helper.WebRequestHelper
import com.ivacy.core.model.ProductPlansModel
import com.ivacy.core.model.Resource
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class PaymentPlansTVViewModel : ViewModel(), KoinComponent {

    private val productPlansService: IProductPlansService by inject()
    val productPlansResponse: MutableLiveData<Resource<ProductPlansModel>> = MutableLiveData()
    val amazonPaymentResponse: MutableLiveData<ResourceResult<String>> = MutableLiveData()

    fun getProductPlans() = viewModelScope.launch {
        when (val response = productPlansService.getProductPlans("USD")) {
            is Resource.Success -> {
                productPlansResponse.postValue(response)
            }
            is Resource.Error -> {
                productPlansResponse.postValue(Resource.Error(response.exception))
            }
        }
    }

    fun initAmazonPayment(activity: Activity, sSKU: String) {

        WebRequestHelper()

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