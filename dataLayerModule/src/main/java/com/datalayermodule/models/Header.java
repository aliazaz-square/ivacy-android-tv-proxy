
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.Parcelable.Creator;
import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Header implements Parcelable
{

    @Json(name = "code")
    @Expose
    private Integer code;
    @Json(name = "message")
    @Expose
    private String message;
    @Json(name = "response_code")
    @Expose
    private Integer responseCode;

    public final static Creator<Header> CREATOR = new Creator<Header>() {


        @SuppressWarnings({
            "unchecked"
        })
        public Header createFromParcel(Parcel in) {
            return new Header(in);
        }

        public Header[] newArray(int size) {
            return (new Header[size]);
        }

    }
    ;

    protected Header(Parcel in) {
        this.code = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.message = ((String) in.readValue((String.class.getClassLoader())));
        this.responseCode = ((Integer) in.readValue((Integer.class.getClassLoader())));

    }

    public Header() {
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(Integer responseCode) {
        this.responseCode = responseCode;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(code);
        dest.writeValue(message);
        dest.writeValue(responseCode);
    }

    public int describeContents() {
        return  0;
    }

}
