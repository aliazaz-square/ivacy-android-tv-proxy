
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class DataCenter implements Parcelable
{

    @Json(name = "id")
    @Expose
    private Integer id;
    @Json(name = "name")
    @Expose
    private String name;
    @Json(name = "country_id")
    @Expose
    private Integer country_id;
    @Json(name = "city_id")
    @Expose
    private Integer city_id;
    @Json(name = "host_name")
    @Expose
    private String host_name;
    @Json(name = "ping_ip_address")
    @Expose
    private String ping_ip_address;
    @Json(name = "status")
    @Expose
    private Integer status;
    @Json(name = "is_deleted")
    @Expose
    private Integer is_deleted;
    @Json(name = "is_updated")
    @Expose
    private Integer is_updated;
    public final static Creator<DataCenter> CREATOR = new Creator<DataCenter>() {


        @SuppressWarnings({
            "unchecked"
        })
        public DataCenter createFromParcel(Parcel in) {
            return new DataCenter(in);
        }

        public DataCenter[] newArray(int size) {
            return (new DataCenter[size]);
        }

    }
    ;

    protected DataCenter(Parcel in) {
        this.id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.country_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.city_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.host_name = ((String) in.readValue((String.class.getClassLoader())));
        this.ping_ip_address = ((String) in.readValue((String.class.getClassLoader())));
        this.status = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
    }

    public DataCenter() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCountry_id() {
        return country_id;
    }

    public void setCountry_id(Integer country_id) {
        this.country_id = country_id;
    }

    public Integer getCity_id() {
        return city_id;
    }

    public void setCity_id(Integer city_id) {
        this.city_id = city_id;
    }

    public String getHost_name() {
        return host_name;
    }

    public void setHost_name(String host_name) {
        this.host_name = host_name;
    }

    public String getPing_ip_address() {
        return ping_ip_address;
    }

    public void setPing_ip_address(String ping_ip_address) {
        this.ping_ip_address = ping_ip_address;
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
        dest.writeValue(name);
        dest.writeValue(country_id);
        dest.writeValue(city_id);
        dest.writeValue(host_name);
        dest.writeValue(ping_ip_address);
        dest.writeValue(status);
        dest.writeValue(is_deleted);
        dest.writeValue(is_updated);
    }

    public int describeContents() {
        return  0;
    }

}
