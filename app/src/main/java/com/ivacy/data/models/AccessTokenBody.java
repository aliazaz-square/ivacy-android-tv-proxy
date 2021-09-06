package com.ivacy.data.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.squareup.moshi.Json;

public class AccessTokenBody {

    @SerializedName("data")
    @Json(name = "data")
    @Expose
    private String data;

    public AccessTokenBody() {
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

}
