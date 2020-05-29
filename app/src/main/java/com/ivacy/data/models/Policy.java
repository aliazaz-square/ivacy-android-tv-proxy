package com.ivacy.data.models;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.squareup.moshi.Json;

/**
 * Created by munib on 12/8/17.
 */


public class Policy
{
    @Json(name ="id")
    @Expose
    private int id;

    @Json(name ="event")
    @Expose
    private String event;

    @Json(name ="duration")
    @Expose
    private int duration;

    @Json(name ="time_in_minutes")
    @Expose
    private int time_in_minutes;

    @Json(name ="expiry_in_minutes")
    @Expose
    private int expiry_in_minutes;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public int getTime_in_minutes() {
        return time_in_minutes;
    }

    public void setTime_in_minutes(int time_in_minutes) {
        this.time_in_minutes = time_in_minutes;
    }

    public int getExpiry_in_minutes() {
        return expiry_in_minutes;
    }

    public void setExpiry_in_minutes(int expiry_in_minutes) {
        this.expiry_in_minutes = expiry_in_minutes;
    }


}