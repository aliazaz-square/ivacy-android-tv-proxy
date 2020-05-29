package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.ivacy.data.models.Body;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.HelpBody;

/**
 * Created by munib on 10/7/17.
 */



public class HelpContentResponse implements Parcelable
{

    @SerializedName("header")
    @Expose
    private Header header;
    @SerializedName("body")
    @Expose
    private HelpBody body;
    public final static Parcelable.Creator<HelpContentResponse> CREATOR = new Creator<HelpContentResponse>() {


        @SuppressWarnings({
                "unchecked"
        })
        public HelpContentResponse createFromParcel(Parcel in) {
            return new HelpContentResponse(in);
        }

        public HelpContentResponse[] newArray(int size) {
            return (new HelpContentResponse[size]);
        }

    };

    protected HelpContentResponse(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        this.body = ((HelpBody) in.readValue((HelpBody.class.getClassLoader())));
    }

    public HelpContentResponse() {
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public HelpBody getBody() {
        return body;
    }

    public void setBody(HelpBody body) {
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