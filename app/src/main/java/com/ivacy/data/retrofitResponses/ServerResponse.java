package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.Server;
import com.squareup.moshi.Json;

public class ServerResponse implements Parcelable {

    public final static Parcelable.Creator<ServerResponse> CREATOR = new Creator<ServerResponse>() {

        @SuppressWarnings({
                "unchecked"
        })
        public ServerResponse createFromParcel(Parcel in) {
            ServerResponse instance = new ServerResponse();
            instance.header = ((Header) in.readValue((Header.class.getClassLoader())));
            instance.body = ((Server) in.readValue((Server.class.getClassLoader())));
            return instance;
        }

        public ServerResponse[] newArray(int size) {
            return (new ServerResponse[size]);
        }

    };
    @Json(name = "header")
    @Expose
    private Header header;
    @Json(name = "body")
    @Expose
    private Server body;

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(header);
        dest.writeValue(body);
    }

    public int describeContents() {
        return 0;
    }

    public Server getServer() {
        return body;
    }
}