
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class CountryProtocol implements Parcelable
{

    @Json(name = "id")
    @Expose
    private Integer id;
    @Json(name = "country_id")
    @Expose
    private Integer country_id;
    @Json(name = "protocol_id")
    @Expose
    private Integer protocol_id;
    @Json(name = "is_updated")
    @Expose
    private Integer is_updated;
    @Json(name = "is_deleted")
    @Expose
    private Integer is_deleted;
    @Json(name = "status")
    @Expose
    private Integer status;
    public final static Parcelable.Creator<CountryProtocol> CREATOR = new Creator<CountryProtocol>() {


        @SuppressWarnings({
            "unchecked"
        })
        public CountryProtocol createFromParcel(Parcel in) {
            return new CountryProtocol(in);
        }

        public CountryProtocol[] newArray(int size) {
            return (new CountryProtocol[size]);
        }

    }
    ;

    protected CountryProtocol(Parcel in) {
        this.id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.country_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.protocol_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.status = ((Integer) in.readValue((Integer.class.getClassLoader())));
    }

    public CountryProtocol() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getCountry_id() {
        return country_id;
    }

    public void setCountry_id(Integer country_id) {
        this.country_id = country_id;
    }

    public Integer getProtocol_id() {
        return protocol_id;
    }

    public void setProtocol_id(Integer protocol_id) {
        this.protocol_id = protocol_id;
    }

    public Integer getIs_updated() {
        return is_updated;
    }

    public void setIs_updated(Integer is_updated) {
        this.is_updated = is_updated;
    }

    public Integer getIs_deleted() {
        return is_deleted;
    }

    public void setIs_deleted(Integer is_deleted) {
        this.is_deleted = is_deleted;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(id);
        dest.writeValue(country_id);
        dest.writeValue(protocol_id);
        dest.writeValue(is_updated);
        dest.writeValue(is_deleted);
        dest.writeValue(status);
    }

    public int describeContents() {
        return  0;
    }

}
