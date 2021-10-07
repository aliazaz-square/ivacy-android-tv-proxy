package com.ivacy.network

import com.ivacy.core.INetwork.IProductPlansNetwork
import com.ivacy.core.helper.ApiUrls.allProducts
import com.ivacy.core.helper.Constants.apiDataMessage
import com.ivacy.core.model.ApiEnvelope
import com.ivacy.core.model.ProductPlansModel
import com.ivacy.core.model.Resource
import com.squareup.moshi.Types

class ProductPlansNetworkImpl : BaseNetworkImpl(), IProductPlansNetwork {

    override val apiSuccessCode: Int
        get() = 1

    override suspend fun getProductPlans(): Resource<ProductPlansModel> {
        val parameterizedType =
            Types.newParameterizedType(ApiEnvelope::class.java, ProductPlansModel::class.java)

        val response = getWithAuth(
            "",
            allProducts,
            HashMap(),
            HashMap(),
            ApiEnvelope<ProductPlansModel>(),
            parameterizedType,
            false
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.body ?: error(apiDataMessage))
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }
    }

}