package com.ivacy.modules

import android.content.Context
import com.datalayermodule.db.dataLayer.LocalDataSource
import com.ivacy.data.source.IvacyApi
import com.ivacy.data.source.IvacyRepository
import com.ivacy.data.source.remote.RemoteDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object DataSourceModule {

    @Singleton
    @Provides
    fun remoteDataSource(@ApplicationContext context: Context,
                         ivacyApi: IvacyApi
    ): RemoteDataSource = RemoteDataSource(context, ivacyApi)

    @Singleton
    @Provides
    fun localDataSource(@ApplicationContext context: Context
    ): LocalDataSource = LocalDataSource(context)


    @Singleton
    @Provides
    fun ivacyRepository(@ApplicationContext context: Context,
                        remoteDataSource: RemoteDataSource,
                        localDataSource: LocalDataSource
    ): IvacyRepository = IvacyRepository(remoteDataSource,localDataSource,context)
}