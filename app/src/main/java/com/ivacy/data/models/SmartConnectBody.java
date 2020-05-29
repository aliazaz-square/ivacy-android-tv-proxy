package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.squareup.moshi.Json;

import java.util.List;

/**
 * Created by munib on 10/9/17.
 */


public class SmartConnectBody implements Parcelable
{

    @Json (name = "smart_connect")
    @Expose
    private List<SmartConnect> smart_connect = null;
    public final static Parcelable.Creator<SmartConnectBody> CREATOR = new Creator<SmartConnectBody>() {


        @SuppressWarnings({
                "unchecked"
        })
        public SmartConnectBody createFromParcel(Parcel in) {
            return new SmartConnectBody(in);
        }

        public SmartConnectBody[] newArray(int size) {
            return (new SmartConnectBody[size]);
        }

    };

    protected SmartConnectBody(Parcel in) {
        in.readList(this.smart_connect, (SmartConnect.class.getClassLoader()));
    }

    public SmartConnectBody() {
    }

    public List<SmartConnect> getSmartConnect() {
        return smart_connect;
    }

    public void setSmartConnect(List<SmartConnect> smart_connect) {
        this.smart_connect = smart_connect;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(smart_connect);
    }

    public int describeContents() {
        return 0;
    }

}