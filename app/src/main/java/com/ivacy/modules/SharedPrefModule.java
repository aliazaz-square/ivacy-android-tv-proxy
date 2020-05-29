package com.ivacy.modules;


import android.app.Application;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;


import com.ivacy.Singleton;
import com.ivacy.common.DefaultPreference;

import dagger.Module;
import dagger.Provides;


@Module(includes = ApplicationModule.class)
public class SharedPrefModule {

    @Provides
    @Singleton
    DefaultPreference stringPreference(SharedPreferences prefs) {
        return new DefaultPreference(prefs);
    }

    @Provides
    @Singleton
    SharedPreferences sharedPreferences(Application app) {
        return PreferenceManager.getDefaultSharedPreferences(app);
    }


}

