package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

import java.util.List;


public class EventsBean implements Parcelable {

    public final static Creator<EventsBean> CREATOR = new Creator<EventsBean>() {


        @SuppressWarnings({
                "unchecked"
        })
        public EventsBean createFromParcel(Parcel in) {
            return new EventsBean(in);
        }

        public EventsBean[] newArray(int size) {
            return (new EventsBean[size]);
        }

    };
    @Json(name = "header")
    @Expose
    private Header header;
    @Json(name = "body")
    @Expose
    private List<String> body;

    private EventsBean(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        in.readList(this.body, (String.class.getClassLoader()));
    }

    public EventsBean() {
    }

    public Header getHeader() {
        return header;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(header);
        dest.writeList(body);
    }

    public int describeContents() {
        return 0;
    }

    public List<String> getEvents() {
        return body;
    }


}
