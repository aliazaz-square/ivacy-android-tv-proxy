package com.ivacy.core.INetwork

import com.ivacy.core.model.ApiUrlsModel
import com.ivacy.core.model.Resource

interface IApiUrlsNetwork {
    suspend fun getAllApiUrls(): Resource<ApiUrlsModel>
}