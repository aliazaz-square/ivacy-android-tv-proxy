package com.ivacy.modules;

import android.content.Context;


import com.ivacy.R;
import com.ivacy.Singleton;

import javax.inject.Named;

import dagger.Module;
import dagger.Provides;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava.RxJavaCallAdapterFactory;
import retrofit2.converter.moshi.MoshiConverterFactory;


@Module(includes = IvacyNetworkModule.class)
public class DailerXNRetrofitModule {

    @Provides
    @Named("dailerxn")
    @Singleton
    Retrofit retrofit(Context context, OkHttpClient httpClient
            , MoshiConverterFactory moshiConverterFactory, RxJavaCallAdapterFactory rxJavaCallAdapterFactory) {

        return new Retrofit.Builder()
                .baseUrl(context.getString(R.string.dailerxn_base_url))
                .addCallAdapterFactory(rxJavaCallAdapterFactory)
                .addConverterFactory(moshiConverterFactory)
                .client(httpClient)
                .build();
    }
}