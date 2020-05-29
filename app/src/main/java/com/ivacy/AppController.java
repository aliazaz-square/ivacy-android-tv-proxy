/*
 * Copyright (c) 2012-2015 Arne Schwabe
 * Distributed under the GNU GPL v2 with additional terms. For full terms see the file doc/LICENSE.txt
 */

package com.ivacy;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.text.TextUtils;
import android.util.Log;

import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;

import com.atom.core.models.AtomConfiguration;
import com.atom.sdk.android.AtomManager;
import com.atom.sdk.android.exceptions.AtomValidationException;
import com.crashlytics.android.Crashlytics;
import com.google.android.gms.analytics.GoogleAnalytics;
import com.google.android.gms.analytics.Tracker;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.ivacy.common.Utilities;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.daynamicUrls.ApiUrls;
import com.ivacy.data.retrofitResponses.FeedbackPolicyResponse;
import com.ivacy.data.source.ApiUrlRequest;
import com.ivacy.modules.ApplicationModule;
import com.ivacy.modules.IvacyNetworkModule;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.mixpanel.android.mpmetrics.MixpanelAPI;

import io.fabric.sdk.android.Fabric;
import io.realm.Realm;
import io.realm.RealmConfiguration;


public class AppController extends MultiDexApplication {

    private static final String TAG = "AppController";
    public static AppController instance;
    private AppComponent component;
    public AtomManager atomManager;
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
        return (AppController)service.getApplication();
    }

    public static AppController getInstance() {
        return instance;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        instance = this;

        try {


            getDefaultTracker();

            ApiUrls mApiUrls = ApiUrls.getInstance(getApplicationContext());
            ApiUrls.setInstance(getApplicationContext(), mApiUrls);

            component = DaggerAppComponent.builder()
                    .applicationModule(new ApplicationModule(this))
                    .ivacyNetworkModule(new IvacyNetworkModule(mApiUrls.getBase_url())).build();

            mixpanelAPI = MixpanelAPI.getInstance(this, getMixpanelKey());
            MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

            // configure the Atom SDK
            AtomConfiguration.Builder atomConfigurationBuilder = new AtomConfiguration.Builder(StringsValues.getVPNSDKSecret());
            AtomConfiguration atomConfiguration=null;

            atomConfigurationBuilder.setVpnInterfaceName(getApplicationName(this));
            atomConfiguration = atomConfigurationBuilder.build();

            try {
                AtomManager.initialize(this, atomConfiguration, new AtomManager.InitializeCallback() {
                    @Override
                    public void onInitialized(AtomManager mAtomManager) {
                        atomManager = mAtomManager;
                    }
                });
            } catch (AtomValidationException e) {
                e.printStackTrace();
            }

            FirebaseApp.initializeApp(this);

            Realm.init(this);

            Realm.setDefaultConfiguration(new RealmConfiguration.Builder()
                    .deleteRealmIfMigrationNeeded()
                    .build());

            /*Stetho.initialize(
                    Stetho.newInitializerBuilder(this)
                            .enableDumpapp(Stetho.defaultDumperPluginsProvider(this))
                            .enableWebKitInspector(RealmInspectorModulesProvider.builder(this).build())
                            .build());*/


//            if (BuildConfig.DEBUG) {
//                Timber.plant(new Timber.DebugTree());
//            }else{
                Fabric.with(this, new Crashlytics());

                if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getEmail())) {
                    Crashlytics.setUserEmail(ConnectionProfile.getConnectingProfile().getEmail());
                }

                if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsVPNUserName())) {
                    Crashlytics.setUserName(ConnectionProfile.getConnectingProfile().getsVPNUserName());
                }

                if(!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getClientId())) {
                    Crashlytics.setUserIdentifier(ConnectionProfile.getConnectingProfile().getClientId());
                }
           // }

            FirebaseAnalytics.getInstance(this);

            new ApiUrlRequest().getApiUrls(new ApiUrlRequest.ApiRequestInterface() {
                @Override
                public void onStart() {
                }

                @Override
                public void onSuccess(String response) {
                    if(response!=null) {
                        try {
                            ApiUrls apiUrls = Utilities.getObjectFromGSON(response, ApiUrls.class);
                            ApiUrls.setInstance(getApplicationContext(), apiUrls);

                            component = DaggerAppComponent.builder()
                                    .applicationModule(new ApplicationModule(getApplicationContext()))
                                    .ivacyNetworkModule(new IvacyNetworkModule(apiUrls.getBase_url())).build();
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }

                }

                @Override
                public void onFail(String error) {

                }
            });


            new ApiUrlRequest().getFeedbackPolicy(new ApiUrlRequest.ApiRequestInterface() {
                @Override
                public void onStart() {
                    Log.e("onstart","onstart1");
                }

                @Override
                public void onSuccess(String response) {
                    if(response!=null) {
                        try{
                            Utilities.saveData(getApplicationContext(), Constants.FEEDBACK_POLICY, response);
                            FeedbackPolicyResponse feedbackPolicyResponse = Utilities.getObjectFromGSON(response, FeedbackPolicyResponse.class);
                            FeedbackPolicyResponse.setInstance(getApplicationContext(),feedbackPolicyResponse);
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }

                }

                @Override
                public void onFail(String error) {
                    Log.e("onerror",error+"1");
                }
            });



        }catch (Exception  e){
            e.printStackTrace();
        }

    }

    static {
        System.loadLibrary(Utilities.LIB_NAME);
    }

    public AppComponent getComponent() {
        return component;
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(newBase);
        MultiDex.install(this);
    }

    public AtomManager getAtomManager() {
        return atomManager;
    }

    public String getMixpanelKey() {
        if (BuildConfig.DEBUG)
            return StringsValues.getMixpanelKeyStaging();
        else
            return StringsValues.getMixpanelKeyProduction();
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