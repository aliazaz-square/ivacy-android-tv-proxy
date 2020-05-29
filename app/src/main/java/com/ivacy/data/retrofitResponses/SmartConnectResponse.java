package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.ivacy.data.models.Body;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.HelpBody;
import com.ivacy.data.models.SmartConnectBody;
import com.squareup.moshi.Json;

/**
 * Created by munib on 10/9/17.
 */



public class SmartConnectResponse implements Parcelable
{

    @Json ( name = "header")
    @Expose
    private Header header;
    @Json ( name = "body")
    @Expose
    private SmartConnectBody body;
    public final static Parcelable.Creator<SmartConnectResponse> CREATOR = new Creator<SmartConnectResponse>() {


        @SuppressWarnings({
                "unchecked"
        })
        public SmartConnectResponse createFromParcel(Parcel in) {
            return new SmartConnectResponse(in);
        }

        public SmartConnectResponse[] newArray(int size) {
            return (new SmartConnectResponse[size]);
        }

    };

    protected SmartConnectResponse(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        this.body = ((SmartConnectBody) in.readValue((SmartConnectBody.class.getClassLoader())));
    }

    public SmartConnectResponse() {
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public SmartConnectBody getBody() {
        return body;
    }

    public void setBody(SmartConnectBody body) {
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