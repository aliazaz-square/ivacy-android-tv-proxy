package com.ivacy.core.INetwork

import com.ivacy.core.model.ProductPlansModel
import com.ivacy.core.model.Resource

interface IProductPlansNetwork : IBaseNetwork {
    suspend fun getProductPlans(): Resource<ProductPlansModel>

}