package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.ivacy.data.models.Header;
import com.squareup.moshi.Json;

/**
 * Created by anas on 3/9/17.
 */

public class MessageResponse implements Parcelable {

    public final static Parcelable.Creator<MessageResponse> CREATOR = new Parcelable.Creator<MessageResponse>() {
        @SuppressWarnings({
                "unchecked"
        })
        public MessageResponse createFromParcel(Parcel in) {
            MessageResponse instance = new MessageResponse();
            instance.header = ((Header) in.readValue((Header.class.getClassLoader())));
            return instance;
        }

        public MessageResponse[] newArray(int size) {
            return (new MessageResponse[size]);
        }
    };

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    @Json(name = "header")
    @Expose
    private Header header;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(header);
    }
}
