package com.ivacy.core.IService

import com.ivacy.core.model.ApiUrlsModel
import com.ivacy.core.model.Resource

interface IApiUrlsService {
    suspend fun getAllApiUrls(): Resource<ApiUrlsModel>

}