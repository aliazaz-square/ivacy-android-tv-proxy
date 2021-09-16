package com.ivacy.modules

import com.ivacy.data.source.IvacyApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object IvacyApiModule {

    @Singleton
    @Provides
    fun apiHelper(@Named("ivacy") retrofit: Retrofit
    ): IvacyApi = retrofit.create(IvacyApi::class.java)
}