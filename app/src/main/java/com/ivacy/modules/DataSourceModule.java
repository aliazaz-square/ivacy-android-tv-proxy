package com.ivacy.modules;

import android.content.Context;


import com.datalayermodule.db.dataLayer.LocalDataSource;
import com.ivacy.Singleton;
import com.ivacy.data.source.IvacyApi;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.remote.RemoteDataSource;

import dagger.Module;
import dagger.Provides;

@Module(includes = {IvacyApiModule.class, ApplicationModule.class})
public class DataSourceModule {

    @Provides
    @Singleton
    RemoteDataSource remoteDataSource(Context context, IvacyApi ivacyApi) {
        return new RemoteDataSource(context, ivacyApi);
    }

    @Provides
    @Singleton
    LocalDataSource localDataSource(Context context) {
        return new LocalDataSource(context);
    }

    @Provides
    @Singleton
    IvacyRepository ivacyRepository(RemoteDataSource tasksRemoteDataSource, LocalDataSource taskslocalDataSource, Context context) {
        return new IvacyRepository(tasksRemoteDataSource, taskslocalDataSource, context);
    }



}
