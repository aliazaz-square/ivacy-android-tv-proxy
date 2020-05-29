
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Purpose implements Parcelable
{

    @Json(name = "id")
    @Expose
    private Integer id;
    @Json(name = "title")
    @Expose
    private String title;
    @Json(name = "cta")
    @Expose
    private String cta;
    @Json(name = "icon_url")
    @Expose
    private String icon_url;
    @Json(name = "screen_template")
    @Expose
    private Integer screen_template;
    @Json(name = "description")
    @Expose
    private String description;
    @Json(name = "recommend_protocol")
    @Expose
    private Integer recommend_protocol;
    @Json(name = "status")
    @Expose
    private Integer status;
    @Json(name = "is_deleted")
    @Expose
    private Integer is_deleted;
    @Json(name = "is_updated")
    @Expose
    private Integer is_updated;
    public final static Parcelable.Creator<Purpose> CREATOR = new Creator<Purpose>() {


        @SuppressWarnings({
                "unchecked"
        })
        public Purpose createFromParcel(Parcel in) {
            return new Purpose(in);
        }

        public Purpose[] newArray(int size) {
            return (new Purpose[size]);
        }

    }
            ;

    protected Purpose(Parcel in) {
        this.id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.title = ((String) in.readValue((String.class.getClassLoader())));
        this.cta = ((String) in.readValue((String.class.getClassLoader())));
        this.icon_url = ((String) in.readValue((String.class.getClassLoader())));
        this.screen_template = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.description = ((String) in.readValue((String.class.getClassLoader())));
        this.recommend_protocol = ((Integer) in.readValue((String.class.getClassLoader())));
        this.status = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
    }

    public Purpose() {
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

    public String getCta() {
        return cta;
    }

    public void setCta(String cta) {
        this.cta = cta;
    }

    public String getIcon_url() {
        return icon_url;
    }

    public void setIcon_url(String icon_url) {
        this.icon_url = icon_url;
    }

    public Integer getScreen_template() {
        return screen_template;
    }

    public void setScreen_template(Integer screen_template) {
        this.screen_template = screen_template;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
        dest.writeValue(title);
        dest.writeValue(cta);
        dest.writeValue(icon_url);
        dest.writeValue(screen_template);
        dest.writeValue(description);
        dest.writeValue(recommend_protocol);
        dest.writeValue(status);
        dest.writeValue(is_deleted);
        dest.writeValue(is_updated);
    }

    public int describeContents() {
        return  0;
    }

}