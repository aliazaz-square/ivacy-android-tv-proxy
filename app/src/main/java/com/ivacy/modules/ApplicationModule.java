package com.ivacy.modules;

import android.app.Application;
import android.content.Context;


import com.ivacy.Singleton;

import dagger.Module;
import dagger.Provides;
import timber.log.Timber;

@Module
public class ApplicationModule {

    private final Context context;

    public ApplicationModule(Context context) {
        this.context = context;
    }

    @Provides
    @Singleton
    Context getContext() {
        return context;
    }

    @Provides
    @Singleton
    Application getApplication() {
        return (Application) context;
    }

}
