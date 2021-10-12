package com.ivacy.core.IService

import com.ivacy.core.model.ProductPlansModel
import com.ivacy.core.model.Resource

interface IProductPlansService {
    suspend fun getProductPlans(currency:String): Resource<ProductPlansModel>
}