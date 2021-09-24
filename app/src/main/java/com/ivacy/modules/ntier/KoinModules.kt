package com.ivacy.modules.ntier

import com.ivacy.core.INetwork.INetworkApi
import com.ivacy.core.INetwork.IProductPlansNetwork
import com.ivacy.core.IService.IProductPlansService
import com.ivacy.core.helper.WebRequestHelper
import com.ivacy.network.ProductPlansNetworkImpl
import com.ivacy.service.ProductPlansServiceImpl
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import okhttp3.OkHttpClient
import org.koin.dsl.module.module
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object KoinModules {


    val koinModules = module     {
        single { makeRetrofitService() }
        single { WebRequestHelper() }
        factory<IProductPlansNetwork> {  ProductPlansNetworkImpl() }
        factory<IProductPlansService> {  ProductPlansServiceImpl() }
    }

    private fun makeRetrofitService(): INetworkApi {
        val okHttpClient = OkHttpClient().newBuilder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .cache(null)
            .build()
        return Retrofit.Builder()
            .baseUrl(com.ivacy.core.helper.ApiUrls.BASE_URL)
            .addCallAdapterFactory(CoroutineCallAdapterFactory())
            .client(okHttpClient)
            .build().create(INetworkApi::class.java)
    }
}