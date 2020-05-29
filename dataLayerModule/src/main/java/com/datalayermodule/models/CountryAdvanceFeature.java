
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class CountryAdvanceFeature implements Parcelable
{

    @Json(name = "id")
    @Expose
    private Integer id;
    @Json(name = "country_id")
    @Expose
    private Integer country_id;
    @Json(name = "advance_feature_id")
    @Expose
    private Integer advance_feature_id;
    @Json(name = "purpose_id")
    @Expose
    private Integer purpose_id;
    @Json(name = "status")
    @Expose
    private Integer status;
    @Json(name = "is_deleted")
    @Expose
    private Integer is_deleted;
    @Json(name = "is_updated")
    @Expose
    private Integer is_updated;
    public final static Parcelable.Creator<CountryAdvanceFeature> CREATOR = new Creator<CountryAdvanceFeature>() {


        @SuppressWarnings({
            "unchecked"
        })
        public CountryAdvanceFeature createFromParcel(Parcel in) {
            return new CountryAdvanceFeature(in);
        }

        public CountryAdvanceFeature[] newArray(int size) {
            return (new CountryAdvanceFeature[size]);
        }

    }
    ;

    protected CountryAdvanceFeature(Parcel in) {
        this.id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.country_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.advance_feature_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.purpose_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.status = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
    }

    public CountryAdvanceFeature() {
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

    public Integer getAdvance_feature_id() {
        return advance_feature_id;
    }

    public void setAdvance_feature_id(Integer advance_feature_id) {
        this.advance_feature_id = advance_feature_id;
    }

    public Integer getPurpose_id() {
        return purpose_id;
    }

    public void setPurpose_id(Integer purpose_id) {
        this.purpose_id = purpose_id;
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
        dest.writeValue(country_id);
        dest.writeValue(advance_feature_id);
        dest.writeValue(purpose_id);
        dest.writeValue(status);
        dest.writeValue(is_deleted);
        dest.writeValue(is_updated);
    }

    public int describeContents() {
        return  0;
    }

}
