
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Protocol implements Parcelable
{

    @Json(name = "id")
    @Expose
    private Integer id;
    @Json(name = "name")
    @Expose
    private String name;
    @Json(name = "number")
    @Expose
    private Integer number;
    @Json(name = "description")
    @Expose
    private String description;
    @Json(name = "speed")
    @Expose
    private Integer speed;
    @Json(name = "security")
    @Expose
    private Integer security;
    @Json(name = "is_updated")
    @Expose
    private Integer is_updated;
    @Json(name = "is_deleted")
    @Expose
    private Integer is_deleted;
    @Json(name = "is_default")
    @Expose
    private Integer is_default;
    public final static Creator<Protocol> CREATOR = new Creator<Protocol>() {


        @SuppressWarnings({
            "unchecked"
        })
        public Protocol createFromParcel(Parcel in) {
            return new Protocol(in);
        }

        public Protocol[] newArray(int size) {
            return (new Protocol[size]);
        }

    }
    ;

    protected Protocol(Parcel in) {
        this.id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.number = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.description = ((String) in.readValue((String.class.getClassLoader())));
        this.speed = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.security = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_default = ((Integer) in.readValue((Integer.class.getClassLoader())));
    }

    public Protocol() {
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

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSpeed() {
        return speed;
    }

    public void setSpeed(Integer speed) {
        this.speed = speed;
    }

    public Integer getSecurity() {
        return security;
    }

    public void setSecurity(Integer security) {
        this.security = security;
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

    public Integer getIs_default() {
        return is_default;
    }

    public void setIs_default(Integer is_default) {
        this.is_default = is_default;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(id);
        dest.writeValue(name);
        dest.writeValue(number);
        dest.writeValue(description);
        dest.writeValue(speed);
        dest.writeValue(security);
        dest.writeValue(is_updated);
        dest.writeValue(is_deleted);
        dest.writeValue(is_default);
    }

    public int describeContents() {
        return  0;
    }

}
