
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.Parcelable.Creator;
import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Properties implements Parcelable
{

    @Json(name = "sTimeStamp")
    @Expose
    private String sTimeStamp;
    public final static Creator<Properties> CREATOR = new Creator<Properties>() {


        @SuppressWarnings({
            "unchecked"
        })
        public Properties createFromParcel(Parcel in) {
            return new Properties(in);
        }

        public Properties[] newArray(int size) {
            return (new Properties[size]);
        }

    }
    ;

    protected Properties(Parcel in) {
        this.sTimeStamp = ((String) in.readValue((String.class.getClassLoader())));
    }

    public Properties() {
    }

    public String getSTimeStamp() {
        return sTimeStamp;
    }

    public void setSTimeStamp(String sTimeStamp) {
        this.sTimeStamp = sTimeStamp;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(sTimeStamp);
    }

    public int describeContents() {
        return  0;
    }

}
