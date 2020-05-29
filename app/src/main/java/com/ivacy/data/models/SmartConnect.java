package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.squareup.moshi.Json;


/**
 * Created by munib on 10/9/17.
 */



public class SmartConnect implements Parcelable
{

    @Json(name = "protocol_number")
    @Expose
    private int protocol_number;
    @Json(name = "dns")
    @Expose
    private String dns;
    @Json(name = "server_type")
    @Expose
    private String server_type;
    @Json(name = "multiport")
    @Expose
    private int multiport;
    @Json(name = "protocol_switch")
    @Expose
    private ProtocolSwitch protocol_switch;

    public final static Parcelable.Creator<SmartConnect> CREATOR = new Creator<SmartConnect>() {

        @SuppressWarnings({
                "unchecked"
        })
        public SmartConnect createFromParcel(Parcel in) {
            return new SmartConnect(in);
        }

        public SmartConnect[] newArray(int size) {
            return (new SmartConnect[size]);
        }

    };

    protected SmartConnect(Parcel in) {
        this.protocol_number = ((int) in.readValue((int.class.getClassLoader())));
        this.dns = ((String) in.readValue((String.class.getClassLoader())));
        this.protocol_number = ((int) in.readValue((int.class.getClassLoader())));
        this.multiport = ((int) in.readValue((int.class.getClassLoader())));
        this.protocol_switch = ((ProtocolSwitch) in.readValue((ProtocolSwitch.class.getClassLoader())));
    }

    public SmartConnect() {
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(protocol_number);
        dest.writeValue(dns);
        dest.writeValue(server_type);
        dest.writeValue(multiport);
        dest.writeValue(protocol_switch);
    }

    public int describeContents() {
        return 0;
    }

    public int getProtocol_number() {
        return protocol_number;
    }

    public void setProtocol_number(int protocol_number) {
        this.protocol_number = protocol_number;
    }

    public String getDns() {
        return dns;
    }

    public void setDns(String dns) {
        this.dns = dns;
    }

    public String getServer_type() {
        return server_type;
    }

    public void setServer_type(String server_type) {
        this.server_type = server_type;
    }

    public ProtocolSwitch getProtocol_switch() {
        return protocol_switch;
    }

    public void setProtocol_switch(ProtocolSwitch protocol_switch) {
        this.protocol_switch = protocol_switch;
    }

    public int getMultiport() {
        return multiport;
    }

    public void setMultiport(int multiport) {
        this.multiport = multiport;
    }
}