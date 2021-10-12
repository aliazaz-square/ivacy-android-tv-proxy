package com.ivacy.network

import com.ivacy.core.INetwork.IProductPlansNetwork
import com.ivacy.core.helper.ApiUrls
import com.ivacy.core.helper.ApiUrls.allProducts
import com.ivacy.core.helper.Constants.CLIENT_ID
import com.ivacy.core.helper.Constants.PRM_CLIENT_ID
import com.ivacy.core.helper.Constants.PRM_CURRENCY
import com.ivacy.core.helper.Constants.PRM_FTTP_UUID
import com.ivacy.core.helper.Constants.apiDataErrorMessage
import com.ivacy.core.helper.Utilities
import com.ivacy.core.model.ApiEnvelope
import com.ivacy.core.model.ProductPlansModel
import com.ivacy.core.model.Resource
import com.squareup.moshi.Types

class ProductPlansNetworkImpl : BaseNetworkImpl(), IProductPlansNetwork {

    override val apiSuccessCode: Int
        get() = 1

    override suspend fun getProductPlans(
        currency: String
    ): Resource<ProductPlansModel> {

        val params = HashMap<String, String>()
        params[PRM_CLIENT_ID] = Utilities.getSaveData(context, CLIENT_ID) ?: ""
        params[PRM_CURRENCY] = currency
        params[PRM_FTTP_UUID] = Utilities.md5(Utilities.getDeviceId(context))

        val domainUrl = Utilities.getDomainUrl(context)

        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, ProductPlansModel::class.java)

        val response = getWithAuth(
            baseUrl = domainUrl,
            endPoint = ApiUrls.product_getProductPlans,
            params = params,
            headers = getGeneralParamsMap(
                params = params,
                sPEChk = false,
                sPEntChk = false
            ),
            ApiEnvelope<ProductPlansModel>(),
            parameterizedType,
            true
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.body ?: error(apiDataErrorMessage))
            }
            is Resource.Error -> getProductPlansFromS3()

        }
    }

    private suspend fun getProductPlansFromS3(): Resource<ProductPlansModel> {

        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, ProductPlansModel::class.java)

        val response = get(
            allProducts,
            "",
            HashMap(),
            HashMap(),
            ApiEnvelope<ProductPlansModel>(),
            parameterizedType,
            false
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.body ?: error(apiDataErrorMessage))
            }
            is Resource.Error -> Resource.Error(response.exception)
        }
    }

}