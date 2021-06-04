package com.ivacy.modules;

import com.ivacy.Singleton;
import com.ivacy.data.source.ApiHelper;
import com.ivacy.data.source.IvacyApi;

import javax.inject.Named;

import dagger.Module;
import dagger.Provides;
import retrofit2.Retrofit;

@Module(includes = {ApplicationModule.class, IvacyNetworkModule.class})
public class IvacyApiModule {

    @Provides
    @Singleton
    IvacyApi ivacyApiInterface(@Named("ivacy") Retrofit retrofit) {
        return retrofit.create(IvacyApi.class);
    }

    @Provides
    @Singleton
    ApiHelper apiHelper(@Named("ivacy") Retrofit retrofit) {
        return retrofit.create(ApiHelper.class);
    }

}
