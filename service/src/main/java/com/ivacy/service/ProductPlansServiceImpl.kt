package com.ivacy.service

import com.ivacy.core.INetwork.IProductPlansNetwork
import com.ivacy.core.IService.IProductPlansService
import com.ivacy.core.model.ProductPlansModel
import com.ivacy.core.model.Resource
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.lang.Exception

class ProductPlansServiceImpl: IProductPlansService, KoinComponent {

    private val productPlansNetwork: IProductPlansNetwork by inject()

    override suspend fun getProductPlans(): Resource<ProductPlansModel> {
        return when (val response = productPlansNetwork.getProductPlans()) {
            is Resource.Success -> {
                Resource.Success(response.data)
            }
            is Resource.Error -> {
                Resource.Error(response.exception)
            }
        }
    }
}