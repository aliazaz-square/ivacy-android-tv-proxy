package com.ivacy.service

import com.ivacy.core.INetwork.IApiUrlsNetwork
import com.ivacy.core.IService.IApiUrlsService
import com.ivacy.core.helper.ApiUrls
import com.ivacy.core.helper.Constants.API_URLS
import com.ivacy.core.helper.Utilities
import com.ivacy.core.model.ApiUrlsModel
import com.ivacy.core.model.Resource
import org.koin.core.component.inject

class ApiUrlsService : BaseService(), IApiUrlsService {

    private val apiUrlsNetwork: IApiUrlsNetwork by inject()

    override suspend fun getAllApiUrls(): Resource<ApiUrlsModel> {
        return when (val response = apiUrlsNetwork.getAllApiUrls()) {
            is Resource.Error -> Resource.Error(response.exception)
            is Resource.Success -> {
                saveUrlsToPref(response.data)
                Resource.Success(response.data)
            }
        }
    }

    private fun saveUrlsToPref(data: ApiUrlsModel) {
        ApiUrls.setDynamicUrls(data)
        val apiUrlsString = Utilities.getJSON(data)
        Utilities.saveData(context, API_URLS, apiUrlsString)
    }
}