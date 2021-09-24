package com.ivacy.network

import com.ivacy.core.INetwork.IProductPlansNetwork
import com.ivacy.core.helper.ApiUrls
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

        val response = get(
            "https://apps-ivacy.s3.amazonaws.com/android/premium/products/product-plans.json",
            HashMap(),
            HashMap(),
            ApiEnvelope<ProductPlansModel>(),
            parameterizedType
        )

        return when (response) {
            is Resource.Success -> {
                Resource.Success(response.data.body?:ProductPlansModel())
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
            is Resource.Loading -> Resource.Loading
        }
    }

}