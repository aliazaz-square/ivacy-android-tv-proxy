package com.ivacy.uiTV.supportTicket

import android.app.Activity
import android.app.Service
import android.content.Context
import android.text.TextUtils
import android.util.Log
import androidx.multidex.MultiDex
import androidx.multidex.MultiDexApplication
import com.google.android.gms.analytics.GoogleAnalytics
import com.google.android.gms.analytics.Tracker
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.ivacy.AppController
import com.ivacy.BuildConfig
import com.ivacy.R
import com.ivacy.StringsValues
import com.ivacy.common.Utilities
import com.ivacy.common.mixpanel.MixPanelHelper
import com.ivacy.data.models.daynamicUrls.ApiUrls
import com.ivacy.data.retrofitResponses.FeedbackPolicyResponse
import com.ivacy.data.source.ApiUrlRequest
import com.ivacy.data.source.ApiUrlRequest.ApiRequestInterface
import com.ivacy.modules.ntier.KoinModules
import com.ivacy.modules.ntier.KoinModules.koinModules
import com.ivacy.ui.ConnectionProfile
import com.ivacy.ui.Constants
import com.mixpanel.android.mpmetrics.MixpanelAPI
import org.koin.android.ext.android.startKoin
import org.koin.android.logger.AndroidLogger
import org.koin.core.KoinContext
import org.koin.dsl.context.ModuleDefinition
import timber.log.Timber
import timber.log.Timber.DebugTree
import java.lang.Exception
import java.util.ArrayList
import java.util.HashMap
import kotlin.jvm.functions.Function1

class IvacyTVApp : MultiDexApplication() {

    private val TAG = "AppController"
    companion object{
        var instance: IvacyTVApp? = null
    }

    //    private AppComponent component;
    private var mixpanelAPI: MixpanelAPI? = null


    private var mTracker: Tracker? = null

    init {
        System.loadLibrary(Utilities.LIB_NAME)
    }
    @Synchronized
    fun getDefaultTracker(): Tracker? {
        if (mTracker == null) {
            val analytics = GoogleAnalytics.getInstance(this)
            // Setting mTracker to Analytics Tracker declared in our xml Folder
            mTracker = analytics.newTracker(R.xml.analytics_tracker)
        }
        return mTracker
    }

    fun get(activity: Activity): IvacyTVApp {
        return activity.application as IvacyTVApp
    }

    fun get(service: Service): IvacyTVApp {
        return service.application as IvacyTVApp
    }



    override fun onCreate() {
        super.onCreate()

        try {
            mixpanelAPI = MixpanelAPI.getInstance(this, getMixpanelKey())
            MixPanelHelper.identify(ConnectionProfile.getConnectingProfile())
        } catch (ex: Exception) {
            Log.e("Exception", ex.message)
        }
        instance = this
        try {
            getDefaultTracker()
            val mApiUrls = ApiUrls.getInstance(getApplicationContext())
            ApiUrls.setInstance(getApplicationContext(), mApiUrls)

//            component = DaggerAppComponent.builder()
//                    .applicationModule(new ApplicationModule(this))
//                    .ivacyNetworkModule(new IvacyNetworkModule(mApiUrls.getBaseUrl())).build();
            FirebaseApp.initializeApp(this)
            if (BuildConfig.DEBUG) {
                Timber.plant(DebugTree())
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
                FirebaseAnalytics.getInstance(this)
                if (!TextUtils.isEmpty(Utilities.getSaveData(this, Constants.CLIENT_ID))) {
                    FirebaseCrashlytics.getInstance()
                        .setUserId(Utilities.getSaveData(this, Constants.CLIENT_ID))
                }
            } catch (ex: Exception) {
                Log.e("exception", ex.message)
            }

            ApiUrlRequest().getFeedbackPolicy(object : ApiRequestInterface {
                override fun onStart() {
                    Log.e("onstart", "onstart1")
                }

                override fun onSuccess(response: String) {
                    if (response != null) {
                        try {
                            Utilities.saveData(
                                getApplicationContext(),
                                Constants.FEEDBACK_POLICY,
                                response
                            )
                            val feedbackPolicyResponse = Utilities.getObjectFromGSON(
                                response,
                                FeedbackPolicyResponse::class.java
                            )
                            FeedbackPolicyResponse.setInstance(
                                getApplicationContext(),
                                feedbackPolicyResponse
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                override fun onFail(error: String) {
                    Log.e("onerror", error + "1")
                }
            })
        } catch (e: Exception) {
            //e.printStackTrace();
        }
        //initialising koin
        startKoin(this, listOf(koinModules))
    }

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(newBase)
        MultiDex.install(this)
    }

    fun getMixpanelKey(): String? {
        return StringsValues.getMixpanelKeyProduction()
    }

    fun getMixpanelAPI(): MixpanelAPI? {
        return mixpanelAPI
    }

    fun getApplicationName(context: Context): String? {
        val applicationInfo = context.applicationInfo
        val stringId = applicationInfo.labelRes
        return if (stringId == 0) applicationInfo.nonLocalizedLabel.toString() else context.getString(
            stringId
        )
    }
}