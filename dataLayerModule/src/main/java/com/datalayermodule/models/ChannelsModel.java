package com.datalayermodule.models;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

import java.util.List;


public class ChannelsModel {

    @Json(name = "header")
    @Expose
    private Header header;
    @Json(name = "body")
    @Expose
    private List<Country> countries;

}