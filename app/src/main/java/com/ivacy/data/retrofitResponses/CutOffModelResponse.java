package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.datalayermodule.models.Header;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.squareup.moshi.Json;

public class CutOffModelResponse implements Parcelable {

    @Json(name = "body")
    @Expose
    private CutOffModel body;

    @Json(name = "header")
    @Expose
    private Header header;

    public CutOffModelResponse(CutOffModel body, Header header) {
        this.body = body;
        this.header = header;
    }

    protected CutOffModelResponse(Parcel in) {
        body = in.readParcelable(CutOffModel.class.getClassLoader());
        header = in.readParcelable(Header.class.getClassLoader());
    }

    public static final Creator<CutOffModelResponse> CREATOR = new Creator<CutOffModelResponse>() {
        @Override
        public CutOffModelResponse createFromParcel(Parcel in) {
            return new CutOffModelResponse(in);
        }

        @Override
        public CutOffModelResponse[] newArray(int size) {
            return new CutOffModelResponse[size];
        }
    };

    public CutOffModel getBody() {
        return body;
    }

    public void setBody(CutOffModel body) {
        this.body = body;
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(body, flags);
        dest.writeParcelable(header, flags);
    }
}

