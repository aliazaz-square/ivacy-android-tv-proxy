package com.ivacy.uiTV.plans

import android.app.Activity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ivacy.common.ResourceResult
import com.ivacy.data.retrofitResponses.PaymentPlanResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PaymentPlansTVViewModel @Inject constructor(
        private val repository: PaymentPlansTVRepository
) : ViewModel() {

    val amazonPaymentResponse: LiveData<ResourceResult<String>> = repository.amazonPaymentResponse
    val productPlansResponse: LiveData<ResourceResult<PaymentPlanResponse>> = repository.productPlansResponse


    fun getProductPlans() {
        repository.getProductPlans()
    }

    fun initAmazonPayment(activity: Activity, sSKU: String) {
        repository.initAmazonIAP(activity, sSKU)
    }


}