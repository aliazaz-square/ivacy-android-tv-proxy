/*
 * Copyrights © 2018 Atom | All Rights Reserved.
 *
 * Last modified 4/3/18 3:27 PM
 */

package com.ivacy.data.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.squareup.moshi.Json;

/**
 * AccessToken
 */

public class AccessToken {

    private static AccessToken instance;
    @SerializedName("access_token")
    @Json(name = "access_token")
    @Expose
    private String access_token;
    @SerializedName("refresh_token")
    @Json(name = "refresh_token")
    @Expose
    private String refresh_token;
    @SerializedName("expires_in")
    @Json(name = "expires_in")
    @Expose
    private int expires_in;
    @SerializedName("token_type")
    @Json(name = "token_type")
    @Expose
    private String token_type;
    @Json(name = "scope")
    @Expose
    private String scope;

    private AccessToken() {
    }

    public static AccessToken getInstance() {
        return instance;
    }

    public static void setInstance(AccessToken instance) {
        AccessToken.instance = instance;
    }

    public String getAccessToken() {
        return access_token;
    }

    public String getRefreshToken() {
        return refresh_token;
    }

    public int getExpiry() {
        return expires_in;
    }

    public String getTokenType() {
        return token_type;
    }

    public String getScope() {
        return scope;
    }
}