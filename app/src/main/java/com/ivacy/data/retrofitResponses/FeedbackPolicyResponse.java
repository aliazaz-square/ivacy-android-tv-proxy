package com.ivacy.data.retrofitResponses;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Parcel;
import android.os.Parcelable;
import android.preference.PreferenceManager;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.ivacy.common.Utilities;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.PolicyBody;
import com.ivacy.ui.Constants;
import com.squareup.moshi.Json;

/**
 * Created by munib on 12/8/17.
 */

public class FeedbackPolicyResponse
{

    @Json(name ="header")
    @Expose
    private Header header;
    @Json(name ="body")
    @Expose
    private PolicyBody body;


    private static FeedbackPolicyResponse instance;

    public static FeedbackPolicyResponse getInstance(Context context) {
        if (instance == null) {
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
            instance = Utilities.getObjectFromGSON(preferences.getString(Constants.FEEDBACK_POLICY, null), FeedbackPolicyResponse.class);
        }
        if (instance == null)
            instance = new FeedbackPolicyResponse();
        return instance;
    }

    public static void setInstance(Context context, FeedbackPolicyResponse instance) {
        FeedbackPolicyResponse.instance = instance;
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(Constants.FEEDBACK_POLICY, Utilities.getJSON(instance));
        editor.apply();
    }
    public FeedbackPolicyResponse() {
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public PolicyBody getBody() {
        return body;
    }

    public void setBody(PolicyBody body) {
        this.body = body;
    }


}