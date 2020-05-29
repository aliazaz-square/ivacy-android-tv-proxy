package com.ivacy.modules;


import com.ivacy.Singleton;
import com.ivacy.data.source.DailerXNApi;

import javax.inject.Named;

import dagger.Module;
import dagger.Provides;
import retrofit2.Retrofit;


@Module(includes = DailerXNRetrofitModule.class)
public class DailerXNApiModule {

    @Provides
    @Singleton
    DailerXNApi dailerXNApiInterface(@Named("dailerxn") Retrofit retrofit) {
        return retrofit.create(DailerXNApi.class);
    }

}
