package com.ivacy.uiTV.plans

import androidx.lifecycle.MutableLiveData
import com.ivacy.AppController
import com.ivacy.common.ResourceResult
import com.ivacy.data.retrofitResponses.PaymentPlanResponse
import com.ivacy.data.source.IvacyRepository
import com.ivacy.data.source.callbacks.GeneralCallback
import javax.inject.Inject

class PaymentPlansTVRepository {

    @Inject
    lateinit var ivacyRepository: IvacyRepository



    init {
        AppController.getInstance().component.injectPaymentPlansRepository(this)
    }


    val amazonPaymentResponse: MutableLiveData<ResourceResult<String>> = MutableLiveData()
    val productPlansResponse: MutableLiveData<ResourceResult<PaymentPlanResponse>> = MutableLiveData()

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

    fun initAmazonIAP(sSKU: String) {

    }
}