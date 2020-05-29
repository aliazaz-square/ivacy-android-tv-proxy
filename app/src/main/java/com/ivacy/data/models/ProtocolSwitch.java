package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.squareup.moshi.Json;

/**
 * Created by munib on 10/9/17.
 */

public class ProtocolSwitch implements Parcelable
{

    @Json(name = "protocol_number")
    @Expose
    private int protocol_number;
    @Json(name = "multiport")
    @Expose
    private int multiport;
    public final static Parcelable.Creator<ProtocolSwitch> CREATOR = new Creator<ProtocolSwitch>() {


        @SuppressWarnings({
                "unchecked"
        })
        public ProtocolSwitch createFromParcel(Parcel in) {
            return new ProtocolSwitch(in);
        }

        public ProtocolSwitch[] newArray(int size) {
            return (new ProtocolSwitch[size]);
        }

    };

    protected ProtocolSwitch(Parcel in) {
        this.protocol_number = ((int) in.readValue((int.class.getClassLoader())));
        this.multiport = ((int) in.readValue((int.class.getClassLoader())));
    }

    public ProtocolSwitch() {
    }

    public int getProtocolNumber() {
        return protocol_number;
    }

    public void setProtocolNumber(int protocolNumber) {
        this.protocol_number = protocolNumber;
    }

    public int getMultiport() {
        return multiport;
    }

    public void setMultiport(int multiport) {
        this.multiport = multiport;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(protocol_number);
        dest.writeValue(multiport);
    }

    public int describeContents() {
        return 0;
    }

}