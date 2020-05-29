package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.ivacy.data.models.Body;
import com.ivacy.data.models.GuidBody;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.HelpBody;

/**
 * Created by munib on 10/7/17.
 */



public class GuidResponse implements Parcelable
{

    @SerializedName("header")
    @Expose
    private Header header;
    @SerializedName("body")
    @Expose
    private GuidBody body;
    public final static Parcelable.Creator<GuidResponse> CREATOR = new Creator<GuidResponse>() {


        @SuppressWarnings({
                "unchecked"
        })
        public GuidResponse createFromParcel(Parcel in) {
            return new GuidResponse(in);
        }

        public GuidResponse[] newArray(int size) {
            return (new GuidResponse[size]);
        }

    };

    protected GuidResponse(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        this.body = ((GuidBody) in.readValue((GuidBody.class.getClassLoader())));
    }

    public GuidResponse() {
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public GuidBody getBody() {
        return body;
    }

    public void setBody(GuidBody body) {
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