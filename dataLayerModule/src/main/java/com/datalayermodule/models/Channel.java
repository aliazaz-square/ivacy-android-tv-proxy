
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Channel implements Parcelable
{

    @Json(name = "id")
    @Expose
    private Integer id;
    @Json(name = "title")
    @Expose
    private String title;
    @Json(name = "purpose_id")
    @Expose
    private Integer purpose_id;
    @Json(name = "recommend_protocol")
    @Expose
    private Integer recommend_protocol;
    @Json(name = "is_updated")
    @Expose
    private Integer is_updated;
    @Json(name = "is_deleted")
    @Expose
    private Integer is_deleted;
    @Json(name = "status")
    @Expose
    private Integer status;
    public final static Creator<Channel> CREATOR = new Creator<Channel>() {


        @SuppressWarnings({
            "unchecked"
        })
        public Channel createFromParcel(Parcel in) {
            return new Channel(in);
        }

        public Channel[] newArray(int size) {
            return (new Channel[size]);
        }

    }
    ;

    protected Channel(Parcel in) {
        this.id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.title = ((String) in.readValue((String.class.getClassLoader())));
        this.purpose_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.recommend_protocol = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.status = ((Integer) in.readValue((Integer.class.getClassLoader())));

    }

    public Channel() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getPurpose_id() {
        return purpose_id;
    }

    public void setPurpose_id(Integer purpose_id) {
        this.purpose_id = purpose_id;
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

    public Integer getRecommend_protocol() {
        return recommend_protocol;
    }

    public void setRecommend_protocol(Integer recommend_protocol) {
        this.recommend_protocol = recommend_protocol;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(id);
        dest.writeValue(title);
        dest.writeValue(purpose_id);
        dest.writeValue(recommend_protocol);
        dest.writeValue(is_updated);
        dest.writeValue(is_deleted);
        dest.writeValue(status);

    }

    public int describeContents() {
        return  0;
    }

}
