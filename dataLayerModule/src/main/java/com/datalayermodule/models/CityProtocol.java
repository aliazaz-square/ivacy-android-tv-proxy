
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class CityProtocol implements Parcelable
{

    @Json(name = "id")
    @Expose
    private Integer id;
    @Json(name = "city_id")
    @Expose
    private Integer city_id;
    @Json(name = "protocol_id")
    @Expose
    private Integer protocol_id;
    @Json(name = "status")
    @Expose
    private Integer status;
    @Json(name = "is_deleted")
    @Expose
    private Integer is_deleted;
    @Json(name = "is_updated")
    @Expose
    private Integer is_updated;
    public final static Parcelable.Creator<CityProtocol> CREATOR = new Creator<CityProtocol>() {


        @SuppressWarnings({
            "unchecked"
        })
        public CityProtocol createFromParcel(Parcel in) {
            return new CityProtocol(in);
        }

        public CityProtocol[] newArray(int size) {
            return (new CityProtocol[size]);
        }

    }
    ;

    protected CityProtocol(Parcel in) {
        this.id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.city_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.protocol_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.status = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
    }

    public CityProtocol() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getCity_id() {
        return city_id;
    }

    public void setCity_id(Integer city_id) {
        this.city_id = city_id;
    }

    public Integer getProtocol_id() {
        return protocol_id;
    }

    public void setProtocol_id(Integer protocol_id) {
        this.protocol_id = protocol_id;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getIs_deleted() {
        return is_deleted;
    }

    public void setIs_deleted(Integer is_deleted) {
        this.is_deleted = is_deleted;
    }

    public Integer getIs_updated() {
        return is_updated;
    }

    public void setIs_updated(Integer is_updated) {
        this.is_updated = is_updated;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(id);
        dest.writeValue(city_id);
        dest.writeValue(protocol_id);
        dest.writeValue(status);
        dest.writeValue(is_deleted);
        dest.writeValue(is_updated);
    }

    public int describeContents() {
        return  0;
    }

}
