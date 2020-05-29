package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Header implements Parcelable {

    public final static Creator<Header> CREATOR = new Creator<Header>() {
        @SuppressWarnings({
                "unchecked"
        })
        public Header createFromParcel(Parcel in) {
            Header instance = new Header();
            instance.code = ((int) in.readValue((String.class.getClassLoader())));
            instance.message = ((String) in.readValue((String.class.getClassLoader())));
            return instance;
        }

        public Header[] newArray(int size) {
            return (new Header[size]);
        }

    };
    @Json(name = "code")
    @Expose
    private int code;
    @Json(name = "message")
    @Expose
    private String message;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(code);
        dest.writeValue(message);
    }

    public int describeContents() {
        return 0;
    }

}
