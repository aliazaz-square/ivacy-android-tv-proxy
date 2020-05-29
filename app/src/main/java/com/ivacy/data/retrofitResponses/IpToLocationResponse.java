package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

/**
 * Created by munib on 4/13/17.
 */


public class IpToLocationResponse implements Parcelable {

    public final static Parcelable.Creator<IpToLocationResponse> CREATOR = new Creator<IpToLocationResponse>() {


        @SuppressWarnings({
                "unchecked"
        })
        public IpToLocationResponse createFromParcel(Parcel in) {
            IpToLocationResponse instance = new IpToLocationResponse();
            instance.success = ((boolean) in.readValue((boolean.class.getClassLoader())));
            instance.ip = ((String) in.readValue((String.class.getClassLoader())));
            instance.city = ((String) in.readValue((String.class.getClassLoader())));
            instance.country = ((String) in.readValue((String.class.getClassLoader())));
            instance.iso2 = ((String) in.readValue((String.class.getClassLoader())));
            instance.latitude = ((String) in.readValue((String.class.getClassLoader())));
            instance.longitude = ((String) in.readValue((String.class.getClassLoader())));
            instance.isp = ((String) in.readValue((String.class.getClassLoader())));
            return instance;
        }

        public IpToLocationResponse[] newArray(int size) {
            return (new IpToLocationResponse[size]);
        }

    };

    @Json(name ="success")
    @Expose
    private boolean success;
    @Json(name = "ip")
    @Expose
    private String ip;
    @Json(name = "city")
    @Expose
    private String city;
    @Json(name = "country")
    @Expose
    private String country;
    @Json(name = "iso2")
    @Expose
    private String iso2;
    @Json(name = "latitude")
    @Expose
    private String latitude;
    @Json(name = "longituge")
    @Expose
    private String longitude;
    @Json(name = "isp")
    @Expose
    private String isp;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getIso2() {
        return iso2;
    }

    public void setIso2(String iso2) {
        this.iso2 = iso2;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longituge) {
        this.longitude = longituge;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(success);
        dest.writeValue(ip);
        dest.writeValue(city);
        dest.writeValue(country);
        dest.writeValue(iso2);
        dest.writeValue(latitude);
        dest.writeValue(longitude);
        dest.writeValue(isp);

    }

    public int describeContents() {
        return 0;
    }

    public String getIsp() {
        return isp;
    }

    public void setIsp(String isp) {
        this.isp = isp;
    }
}



