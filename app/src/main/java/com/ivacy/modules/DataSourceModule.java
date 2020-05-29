package com.ivacy.modules;

import android.content.Context;


import com.datalayermodule.db.dataLayer.LocalDataSource;
import com.ivacy.Singleton;
import com.ivacy.data.source.DailerXNApi;
import com.ivacy.data.source.IvacyApi;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.remote.RemoteDataSource;

import dagger.Module;
import dagger.Provides;

@Module(includes = {IvacyApiModule.class,DailerXNApiModule.class, ApplicationModule.class})
public class DataSourceModule {

    @Provides
    @Singleton
    RemoteDataSource remoteDataSource(Context context, IvacyApi apiInterface, DailerXNApi dailerxnApiInterface) {
        return new RemoteDataSource(context, apiInterface,dailerxnApiInterface);
    }

    @Provides
    @Singleton
    LocalDataSource localDataSource(Context context) {
        return new LocalDataSource(context);
    }

    @Provides
    @Singleton
    IvacyRepository ivacyRepository(RemoteDataSource tasksRemoteDataSource, LocalDataSource taskslocalDataSource) {
        return new IvacyRepository(tasksRemoteDataSource, taskslocalDataSource);
    }



}
