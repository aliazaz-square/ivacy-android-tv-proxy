package com.datalayermodule.models;


import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

import java.util.List;

public class ChannelsBean implements Parcelable {

    public final static Creator<ChannelsBean> CREATOR = new Creator<ChannelsBean>() {


        @SuppressWarnings({
                "unchecked"
        })
        public ChannelsBean createFromParcel(Parcel in) {
            return new ChannelsBean(in);
        }

        public ChannelsBean[] newArray(int size) {
            return (new ChannelsBean[size]);
        }

    };
    @Json(name = "header")
    @Expose
    private Header header;
    @Json(name = "body")
    @Expose
    private List<Channel> body;

    private ChannelsBean(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        in.readList(this.body, (Channel.class.getClassLoader()));
    }

    public ChannelsBean() {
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

    public List<Channel> getChannels() {
        return body;
    }


}
