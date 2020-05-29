package com.ivacy.modules;

import android.content.Context;

import com.ivacy.Singleton;
import com.jakewharton.picasso.OkHttp3Downloader;
import com.squareup.picasso.Picasso;

import dagger.Module;
import dagger.Provides;
import okhttp3.OkHttpClient;


@Module(includes = {ApplicationModule.class, IvacyNetworkModule.class})
public class PicassoModule {
    @Provides
    @Singleton
    Picasso picasso(Context context, OkHttp3Downloader okHttpDownloader) {
        return new Picasso.Builder(context)
                .downloader(okHttpDownloader)
                .build();
    }

    @Provides
    @Singleton
    OkHttp3Downloader okHttpDownloader(OkHttpClient okHttpClient) {
        return new OkHttp3Downloader(okHttpClient);
    }
}
