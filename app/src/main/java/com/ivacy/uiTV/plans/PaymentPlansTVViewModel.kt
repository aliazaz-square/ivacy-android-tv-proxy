package com.ivacy.uiTV.plans

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.ivacy.common.ResourceResult
import com.ivacy.data.retrofitResponses.PaymentPlanResponse

class PaymentPlansTVViewModel : ViewModel() {

    private val repository = PaymentPlansTVRepository()
    val amazonPaymentResponse: LiveData<ResourceResult<String>> = repository.amazonPaymentResponse
    val productPlansResponse : LiveData<ResourceResult<PaymentPlanResponse>> = repository.productPlansResponse
    var number : Int = 3



    fun getProductPlans(){
        repository.getProductPlans()
    }

    fun initAmazonPayment(sSKU: String) {
        repository.initAmazonIAP(sSKU)
    }


}