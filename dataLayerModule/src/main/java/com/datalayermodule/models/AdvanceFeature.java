
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class AdvanceFeature implements Parcelable
{

    @Json(name = "id")
    @Expose
    private Integer id;
    @Json(name = "status")
    @Expose
    private Integer status;
    @Json(name = "slug")
    @Expose
    private String slug;
    @Json(name = "is_deleted")
    @Expose
    private Integer is_deleted;
    @Json(name = "is_updated")
    @Expose
    private Integer is_updated;
    @Json(name = "name")
    @Expose
    private String name;
    @Json(name = "created_at")
    @Expose
    private String created_at;
    @Json(name = "updated_at")
    @Expose
    private String updated_at;
    public final static Creator<AdvanceFeature> CREATOR = new Creator<AdvanceFeature>() {

        @SuppressWarnings({
            "unchecked"
        })
        public AdvanceFeature createFromParcel(Parcel in) {
            return new AdvanceFeature(in);
        }

        public AdvanceFeature[] newArray(int size) {
            return (new AdvanceFeature[size]);
        }

    }
    ;

    protected AdvanceFeature(Parcel in) {
        this.id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.status = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.created_at = ((String) in.readValue((String.class.getClassLoader())));
        this.slug = ((String) in.readValue((String.class.getClassLoader())));
        this.updated_at = ((String) in.readValue((String.class.getClassLoader())));
    }

    public AdvanceFeature() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public String getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(String updated_at) {
        this.updated_at = updated_at;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(id);
        dest.writeValue(status);
        dest.writeValue(is_deleted);
        dest.writeValue(is_updated);
        dest.writeValue(name);
        dest.writeValue(created_at);
        dest.writeValue(slug);
        dest.writeValue(updated_at);
    }

    public int describeContents() {
        return  0;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }
}
