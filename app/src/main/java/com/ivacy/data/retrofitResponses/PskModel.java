package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

/**
 * Created by anas on 3/13/17.
 */

public class PskModel implements Parcelable {

    public final static Parcelable.Creator<PskModel> CREATOR = new Parcelable.Creator<PskModel>() {


        @SuppressWarnings({
                "unchecked"
        })
        public PskModel createFromParcel(Parcel in) {
            PskModel instance = new PskModel();
            instance.psk = ((String) in.readValue((String.class.getClassLoader())));
            instance.vpnUsername = ((String) in.readValue((String.class.getClassLoader())));
            instance.vpnPassword = ((String) in.readValue((String.class.getClassLoader())));

            return instance;
        }

        public PskModel[] newArray(int size) {
            return (new PskModel[size]);
        }

    };

    @Json(name = "psk")
    @Expose
    private String psk;

    @Json(name = "vpnPassword")
    @Expose
    private String vpnPassword;

    @Json(name = "vpnUsername")
    @Expose
    private String vpnUsername;

    public String getPsk() {
        return psk;
    }

    public void setPsk(String psk) {
        this.psk = psk;
    }


    public String getVpnPassword() {
        return vpnPassword;
    }

    public void setVpnPassword(String vpnPassword) {
        this.vpnPassword = vpnPassword;
    }

    public String getVpnUsername() {
        return vpnUsername;
    }

    public void setVpnUsername(String vpnUsername) {
        this.vpnUsername = vpnUsername;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(psk);
        dest.writeValue(vpnPassword);
        dest.writeValue(vpnUsername);
    }

    public int describeContents() {
        return 0;
    }



}