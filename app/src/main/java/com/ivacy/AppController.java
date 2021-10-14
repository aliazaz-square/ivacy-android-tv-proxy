/*
 * Copyright (c) 2012-2015 Arne Schwabe
 * Distributed under the GNU GPL v2 with additional terms. For full terms see the file doc/LICENSE.txt
 */

package com.ivacy;

import static com.ivacy.core.helper.Constants.LIB_NAME;
import static org.koin.core.context.DefaultContextExtKt.startKoin;
import static org.koin.java.KoinJavaComponent.get;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;

import com.google.android.gms.analytics.GoogleAnalytics;
import com.google.android.gms.analytics.Tracker;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.ivacy.common.Utilities;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.core.IService.IApiUrlsService;
import com.ivacy.core.helper.StringValuesHelper;
import com.ivacy.core.model.ApiUrlsModel;
import com.ivacy.core.model.Resource;
import com.ivacy.data.models.daynamicUrls.ApiUrls;
import com.ivacy.data.retrofitResponses.FeedbackPolicyResponse;
import com.ivacy.data.source.ApiUrlRequest;
import com.ivacy.modules.koin.KoinModules;
import com.ivacy.service.ApiUrlsService;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.mixpanel.android.mpmetrics.MixpanelAPI;


import org.koin.android.java.KoinAndroidApplication;
import org.koin.core.KoinApplication;
import org.koin.java.KoinJavaComponent;

import dagger.hilt.android.HiltAndroidApp;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import timber.log.Timber;

@HiltAndroidApp
public class AppController extends MultiDexApplication {

    private static final String TAG = "AppController";
    public static AppController instance;
    //    private AppComponent component;
    private MixpanelAPI mixpanelAPI;


    private Tracker mTracker;


    synchronized public Tracker getDefaultTracker() {
        if (mTracker == null) {
            GoogleAnalytics analytics = GoogleAnalytics.getInstance(this);
            // Setting mTracker to Analytics Tracker declared in our xml Folder
            mTracker = analytics.newTracker(R.xml.analytics_tracker);
        }
        return mTracker;
    }

    public static AppController get(Activity activity) {
        return (AppController) activity.getApplication();
    }

    public static AppController get(Service service) {
        return (AppController) service.getApplication();
    }

    public static AppController getInstance() {
        return instance;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        try {
            mixpanelAPI = MixpanelAPI.getInstance(this, getMixpanelKey());
            MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());
        } catch (Exception ex) {
            Log.e("Exception", ex.getMessage());
        }

        instance = this;

        try {
            getDefaultTracker();

            ApiUrls mApiUrls = ApiUrls.getInstance(getApplicationContext());
            ApiUrls.setInstance(getApplicationContext(), mApiUrls);

//            component = DaggerAppComponent.builder()
//                    .applicationModule(new ApplicationModule(this))
//                    .ivacyNetworkModule(new IvacyNetworkModule(mApiUrls.getBaseUrl())).build();

            FirebaseApp.initializeApp(this);

            if (BuildConfig.DEBUG) {
                Timber.plant(new Timber.DebugTree());
            } else {
//                Fabric.with(this, new Crashlytics());
//
//                if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getEmail())) {
//                    Crashlytics.setUserEmail(ConnectionProfile.getConnectingProfile().getEmail());
//                }
//
//                if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNUserName())) {
//                    Crashlytics.setUserName(ConnectionProfile.getConnectingProfile().getsVPNUserName());
//                }
//
//                if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getClientId())) {
//                    Crashlytics.setUserIdentifier(ConnectionProfile.getConnectingProfile().getClientId());
//                }
            }

            try {
                FirebaseAnalytics.getInstance(this);

                if (!TextUtils.isEmpty(Utilities.getSaveData(this, Constants.CLIENT_ID))) {
                    FirebaseCrashlytics.getInstance().setUserId(Utilities.getSaveData(this, Constants.CLIENT_ID));
                }
            } catch (Exception ex) {
                Log.e("exception", ex.getMessage());
            }

//            new ApiUrlRequest().getApiUrls(new ApiUrlRequest.ApiRequestInterface() {
//                @Override
//                public void onStart() {
//                }
//
//                @Override
//                public void onSuccess(String response) {
//                    if (response != null) {
//                        try {
//                            ApiUrls apiUrls = Utilities.getObjectFromGSON(response, ApiUrls.class);
//
//                            ApiUrls.setInstance(getApplicationContext(), apiUrls);
//
//                            component = DaggerAppComponent.builder()
//                                    .applicationModule(new ApplicationModule(getApplicationContext()))
//                                    .ivacyNetworkModule(new IvacyNetworkModule(apiUrls.getBaseUrl())).build();
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                }
//
//                @Override
//                public void onFail(String error) {
//
//                }
//            });


            new ApiUrlRequest().getFeedbackPolicy(new ApiUrlRequest.ApiRequestInterface() {
                @Override
                public void onStart() {
                    Log.e("onstart", "onstart1");
                }

                @Override
                public void onSuccess(String response) {
                    if (response != null) {
                        try {
                            Utilities.saveData(getApplicationContext(), Constants.FEEDBACK_POLICY, response);
                            FeedbackPolicyResponse feedbackPolicyResponse = Utilities.getObjectFromGSON(response, FeedbackPolicyResponse.class);
                            FeedbackPolicyResponse.setInstance(getApplicationContext(), feedbackPolicyResponse);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                }

                @Override
                public void onFail(String error) {
                    Log.e("onerror", error + "1");
                }
            });


        } catch (Exception e) {
            //e.printStackTrace();
        }

        KoinApplication koin = KoinAndroidApplication.create(this)
                .modules(KoinModules.INSTANCE.getKoinModules(),
                        KoinModules.INSTANCE.getDataSourceModules(),
                        KoinModules.INSTANCE.getIvacyApiModule(),
                        KoinModules.INSTANCE.getPicassoModule());
        startKoin(koin);

        getApiUrls();

    }

    private void getApiUrls() {
        IApiUrlsService apiUrlsService = (ApiUrlsService) KoinJavaComponent.get(IApiUrlsService.class);

        apiUrlsService.getAllApiUrls(new Continuation<Resource<? extends ApiUrlsModel>>() {
            @NonNull
            @Override
            public CoroutineContext getContext() {
                return EmptyCoroutineContext.INSTANCE;
            }

            @Override
            public void resumeWith(@NonNull Object response) {
                if (response instanceof Resource.Success) {
                    Timber.i("API was successful");
                } else if (response instanceof Resource.Error) {
                    Timber.i("API Bucket failed");
                }

            }
        });
    }

    static {
        System.loadLibrary(LIB_NAME);
    }
//    public AppComponent getComponent() {
//        return component;
//    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(newBase);
        MultiDex.install(this);
    }

    public String getMixpanelKey() {

        return new StringValuesHelper().getMixpanelKeyProduction();
//        if (BuildConfig.DEBUG)
//            return StringsValues.getMixpanelKeyStaging();
//        else
//            return StringsValues.getMixpanelKeyProduction();
    }

    public MixpanelAPI getMixpanelAPI() {
        return mixpanelAPI;
    }

    public static String getApplicationName(Context context) {
        ApplicationInfo applicationInfo = context.getApplicationInfo();
        int stringId = applicationInfo.labelRes;
        return stringId == 0 ? applicationInfo.nonLocalizedLabel.toString() : context.getString(stringId);
    }

}