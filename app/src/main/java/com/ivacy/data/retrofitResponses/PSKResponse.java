package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.ivacy.data.models.Header;
import com.squareup.moshi.Json;

/**
 * Created by anas on 3/13/17.
 */

public class PSKResponse implements Parcelable {

    public final static Parcelable.Creator<PSKResponse> CREATOR = new Creator<PSKResponse>() {


        @SuppressWarnings({
                "unchecked"
        })
        public PSKResponse createFromParcel(Parcel in) {
            PSKResponse instance = new PSKResponse();
            instance.header = ((Header) in.readValue((Header.class.getClassLoader())));
            instance.body = ((PskModel) in.readValue((PskModel.class.getClassLoader())));
            return instance;
        }

        public PSKResponse[] newArray(int size) {
            return (new PSKResponse[size]);
        }

    };
    @Json(name = "header")
    @Expose
    private Header header;
    @Json(name = "body")
    @Expose
    private PskModel body;

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public PskModel getPsk() {
        return body;
    }

    public void setPskModel(PskModel pskModel) {
        this.body = body;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(header);
        dest.writeValue(body);
    }

    public int describeContents() {
        return 0;
    }

}