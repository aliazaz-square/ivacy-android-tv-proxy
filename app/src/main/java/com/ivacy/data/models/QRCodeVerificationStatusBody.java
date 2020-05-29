
package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.Parcelable.Creator;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class QRCodeVerificationStatusBody implements Parcelable
{

    @SerializedName("iVerificationStatus")
    @Expose
    private Integer iVerificationStatus;
    @SerializedName("iClientId")
    @Expose
    private Integer iClientId;
    @SerializedName("sUuid")
    @Expose
    private String sUuid;
    @SerializedName("sUserName")
    @Expose
    private String sUserName;
    @SerializedName("sEmail")
    @Expose
    private String sEmail;
    @SerializedName("sFirstName")
    @Expose
    private String sFirstName;
    @SerializedName("sLastName")
    @Expose
    private String sLastName;
    @SerializedName("sExpiry")
    @Expose
    private String sExpiry;
    @SerializedName("sPlan")
    @Expose
    private String sPlan;
    @SerializedName("iIsPremium")
    @Expose
    private Integer iIsPremium;
    @SerializedName("sVPNUserName")
    @Expose
    private String sVPNUserName;
    @SerializedName("sVPNPassword")
    @Expose
    private String sVPNPassword;
    @SerializedName("sGUID")
    @Expose
    private String sGUID;
    @SerializedName("sSKU")
    @Expose
    private String sSKU;
    public final static Creator<Body> CREATOR = new Creator<Body>() {


        @SuppressWarnings({
            "unchecked"
        })
        public Body createFromParcel(Parcel in) {
            return new Body(in);
        }

        public Body[] newArray(int size) {
            return (new Body[size]);
        }

    }
    ;

    protected QRCodeVerificationStatusBody(Parcel in) {
        this.iVerificationStatus = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.iClientId = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.sUuid = ((String) in.readValue((String.class.getClassLoader())));
        this.sUserName = ((String) in.readValue((String.class.getClassLoader())));
        this.sEmail = ((String) in.readValue((String.class.getClassLoader())));
        this.sFirstName = ((String) in.readValue((String.class.getClassLoader())));
        this.sLastName = ((String) in.readValue((String.class.getClassLoader())));
        this.sExpiry = ((String) in.readValue((String.class.getClassLoader())));
        this.sPlan = ((String) in.readValue((String.class.getClassLoader())));
        this.iIsPremium = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.sVPNUserName = ((String) in.readValue((String.class.getClassLoader())));
        this.sVPNPassword = ((String) in.readValue((String.class.getClassLoader())));
        this.sGUID = ((String) in.readValue((String.class.getClassLoader())));
        this.sSKU = ((String) in.readValue((String.class.getClassLoader())));
    }

    public QRCodeVerificationStatusBody() {
    }

    public Integer getIVerificationStatus() {
        return iVerificationStatus;
    }

    public void setIVerificationStatus(Integer iVerificationStatus) {
        this.iVerificationStatus = iVerificationStatus;
    }

    public Integer getIClientId() {
        return iClientId;
    }

    public void setIClientId(Integer iClientId) {
        this.iClientId = iClientId;
    }

    public String getSUuid() {
        return sUuid;
    }

    public void setSUuid(String sUuid) {
        this.sUuid = sUuid;
    }

    public String getSUserName() {
        return sUserName;
    }

    public void setSUserName(String sUserName) {
        this.sUserName = sUserName;
    }

    public String getSEmail() {
        return sEmail;
    }

    public void setSEmail(String sEmail) {
        this.sEmail = sEmail;
    }

    public String getSFirstName() {
        return sFirstName;
    }

    public void setSFirstName(String sFirstName) {
        this.sFirstName = sFirstName;
    }

    public String getSLastName() {
        return sLastName;
    }

    public void setSLastName(String sLastName) {
        this.sLastName = sLastName;
    }

    public String getSExpiry() {
        return sExpiry;
    }

    public void setSExpiry(String sExpiry) {
        this.sExpiry = sExpiry;
    }

    public String getSPlan() {
        return sPlan;
    }

    public void setSPlan(String sPlan) {
        this.sPlan = sPlan;
    }

    public Integer getIIsPremium() {
        return iIsPremium;
    }

    public void setIIsPremium(Integer iIsPremium) {
        this.iIsPremium = iIsPremium;
    }

    public String getSVPNUserName() {
        return sVPNUserName;
    }

    public void setSVPNUserName(String sVPNUserName) {
        this.sVPNUserName = sVPNUserName;
    }

    public String getSVPNPassword() {
        return sVPNPassword;
    }

    public void setSVPNPassword(String sVPNPassword) {
        this.sVPNPassword = sVPNPassword;
    }

    public String getSGUID() {
        return sGUID;
    }

    public void setSGUID(String sGUID) {
        this.sGUID = sGUID;
    }

    public String getSSKU() {
        return sSKU;
    }

    public void setSSKU(String sSKU) {
        this.sSKU = sSKU;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(iVerificationStatus);
        dest.writeValue(iClientId);
        dest.writeValue(sUuid);
        dest.writeValue(sUserName);
        dest.writeValue(sEmail);
        dest.writeValue(sFirstName);
        dest.writeValue(sLastName);
        dest.writeValue(sExpiry);
        dest.writeValue(sPlan);
        dest.writeValue(iIsPremium);
        dest.writeValue(sVPNUserName);
        dest.writeValue(sVPNPassword);
        dest.writeValue(sGUID);
        dest.writeValue(sSKU);
    }

    public int describeContents() {
        return  0;
    }

}
