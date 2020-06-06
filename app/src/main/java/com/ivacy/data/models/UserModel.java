package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

/**
 * Created by anas on 1/24/17.
 */

public class UserModel implements Parcelable {
    public final static Creator<UserModel> CREATOR = new Creator<UserModel>() {
        @SuppressWarnings({"unchecked"})
        public UserModel createFromParcel(Parcel in) {
            UserModel instance = new UserModel();
            instance.email = ((String) in.readValue((String.class.getClassLoader())));
            instance.clientId = ((String) in.readValue((String.class.getClassLoader())));

            return instance;
        }

        public UserModel[] newArray(int size) {
            return (new UserModel[size]);
        }

    };

    @Json(name = "sEmail")
    @Expose
    private String email;
    @Json(name = "iClientId")
    @Expose
    private String clientId;
    @Json(name = "sUuid")
    @Expose
    private String uuid;
    @Json(name = "sFirstName")
    @Expose
    private String sFirstName;
    @Json(name = "sLastName")
    @Expose
    private String sLastName;
    @Json(name = "sUserName")
    @Expose
    private String username;
    @Json(name = "sPlan")
    @Expose
    private String plan;
    @Json(name = "sExpiry")
    @Expose
    private String expiry;
    @Json(name = "iIsPremium")
    @Expose
    private int iIsPremium;
    @Json(name = "sVPNUserName")
    @Expose
    private String sVPNUserName;
    @Json(name = "sVPNPassword")
    @Expose
    private String sVPNPassword;
    @Json(name = "sGUID")
    @Expose
    private String sGUID;
    @Json(name = "sSKU")
    @Expose
    private String sSKU;
    @Json(name = "sAccessToken")
    @Expose
    private String sAccessToken;
    @Json(name = "sRefreshToken")
    @Expose
    private String sRefreshToken;
    @Json(name = "iSubscriberId")
    @Expose
    private int iSubscriberId;

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(email);
        dest.writeValue(clientId);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public int describeContents() {
        return 0;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public String getExpiry() {
        return expiry;
    }

    public void setExpiry(String expiry) {
        this.expiry = expiry;
    }

    public int getIsPremium() {
        return iIsPremium;
    }

    public void setIsPremium(int iIsPremium) {
        this.iIsPremium = iIsPremium;
    }

    public String getsVPNUserName() {
        return sVPNUserName;
    }

    public void setsVPNUserName(String sVPNUserName) {
        this.sVPNUserName = sVPNUserName;
    }

    public String getsVPNPassword() {
        return sVPNPassword;
    }

    public void setsVPNPassword(String sVPNPassword) {
        this.sVPNPassword = sVPNPassword;
    }

    public String getsGUID() {
        return sGUID;
    }

    public void setsGUID(String sGUID) {
        this.sGUID = sGUID;
    }

    public String getsSKU() {
        return sSKU;
    }

    public void setsSKU(String sSKU) {
        this.sSKU = sSKU;
    }

    public int getSubscriberId() {
        return iSubscriberId;
    }

    public void setSubscriberId(int iSubscriberId) {
        this.iSubscriberId = iSubscriberId;
    }

    public String getLastName() {
        return sLastName;
    }

    public void setLastName(String sLastName) {
        this.sLastName = sLastName;
    }

    public String getFirstName() {
        return sFirstName;
    }

    public void setFirstName(String sFirstName) {
        this.sFirstName = sFirstName;
    }
}
