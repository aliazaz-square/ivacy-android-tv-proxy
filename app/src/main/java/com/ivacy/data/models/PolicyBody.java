package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.squareup.moshi.Json;

import java.io.Serializable;
import java.util.List;

/**
 * Created by munib on 12/8/17.
 */


public class PolicyBody
{

    @Json(name= "version")
    @Expose
    private String version;

    @Json(name= "policy")
    @Expose
    private List<Policy> policy = null;

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public List<Policy> getPolicy() {
        return policy;
    }

    public void setPolicy(List<Policy> policy) {
        this.policy = policy;
    }


}