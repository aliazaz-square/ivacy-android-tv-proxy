package com.ivacy.common;

import android.app.Activity;
import android.content.Context;

import com.google.android.gms.tagmanager.DataLayer;
import com.google.android.gms.tagmanager.TagManager;
import com.google.firebase.analytics.FirebaseAnalytics;

/**
 * Created by munib on 5/29/17.
 */

public class GTMUtils {

    private GTMUtils() {
    }

    /**
     * Push an "openScreen" event with the given screen name. Tags that match that event will fire.
     */
    public static void pushOpenScreenEvent(Context context, String screenName,String client_id) {
        DataLayer dataLayer = TagManager.getInstance(context).getDataLayer();
        dataLayer.pushEvent("openScreen", DataLayer.mapOf("screenName", screenName, "userId", client_id));
    }


    public static void pushOpenScreenEvent(Activity mActivity, Context context, String screenName) {
        DataLayer dataLayer = TagManager.getInstance(context).getDataLayer();
        dataLayer.pushEvent("openScreen", DataLayer.mapOf("screenName", screenName));


    FirebaseAnalytics firebaseAnalytics = FirebaseAnalytics.getInstance(mActivity);
//        firebaseAnalytics.setCurrentScreen(mActivity, screenName, null /* class override */);

//        Bundle params = new Bundle();
//        params.putString("screen_name", screenName);
//        firebaseAnalytics.logEvent("screenview", params);

//        Bundle bundle = new Bundle();
//        bundle.putString(FirebaseAnalytics.Param.ITEM_CATEGORY, "openScreen");
//        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, screenName);
//        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.VIEW_ITEM, bundle);
    }


    /**
     * Push a "closeScreen" event with the given screen name. Tags that match that event will fire.
     */
    public static void pushCloseScreenEvent(Context context, String screenName,String client_id) {
        DataLayer dataLayer = TagManager.getInstance(context).getDataLayer();
        dataLayer.pushEvent("closeScreen", DataLayer.mapOf("screenName", screenName, "userId", client_id));
    }


    public static void pushCloseScreenEvent(Context context, String screenName) {
        DataLayer dataLayer = TagManager.getInstance(context).getDataLayer();
        dataLayer.pushEvent("closeScreen", DataLayer.mapOf("screenName", screenName));
    }

}