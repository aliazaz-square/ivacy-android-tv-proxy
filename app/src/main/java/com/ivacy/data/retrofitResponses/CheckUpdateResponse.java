package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.ivacy.data.models.CheckForUpdateBody;
import com.ivacy.data.models.Header;

/**
 * Created by munib on 3/28/17.
 */

public class CheckUpdateResponse implements Parcelable
{

    @SerializedName("header")
    @Expose
    private Header header;
    @SerializedName("body")
    @Expose
    private CheckForUpdateBody body;
    public final static Parcelable.Creator<CheckUpdateResponse> CREATOR = new Creator<CheckUpdateResponse>() {


        @SuppressWarnings({
                "unchecked"
        })
        public CheckUpdateResponse createFromParcel(Parcel in) {
            return new CheckUpdateResponse(in);
        }

        public CheckUpdateResponse[] newArray(int size) {
            return (new CheckUpdateResponse[size]);
        }

    };

    protected CheckUpdateResponse(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        this.body = ((CheckForUpdateBody) in.readValue((CheckForUpdateBody.class.getClassLoader())));
    }

    public CheckUpdateResponse() {
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public CheckForUpdateBody getBody() {
        return body;
    }

    public void setBody(CheckForUpdateBody body) {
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



