
package com.datalayermodule.models;

import java.util.List;
import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Body implements Parcelable {

    @Json(name = "country")
    @Expose
    private List<Country> country = null;

    @Json(name = "channel")
    @Expose
    private List<Channel> channel = null;

    public final static Parcelable.Creator<Body> CREATOR = new Creator<Body>() {


        @SuppressWarnings({
                "unchecked"
        })
        public Body createFromParcel(Parcel in) {
            return new Body(in);
        }

        public Body[] newArray(int size) {
            return (new Body[size]);
        }

    }
            ;

    protected Body(Parcel in) {
        in.readList(this.country, (com.datalayermodule.models.Country.class.getClassLoader()));
        in.readList(this.channel, (com.datalayermodule.models.Channel.class.getClassLoader()));
    }

    public Body() {
    }

    public List<Country> getCountry() {
        return country;
    }

    public void setCountry(List<Country> country) {
        this.country = country;
    }

    public List<Channel> getChannel() {
        return channel;
    }

    public void setChannel(List<Channel> channel) {
        this.channel = channel;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(country);
        dest.writeList(channel);

    }

    public int describeContents() {
        return  0;
    }



}