
package com.datalayermodule.models.failovers;

import android.os.Parcel;
import android.os.Parcelable;

import com.squareup.moshi.Json;

public class AvfFailover implements Parcelable
{

    @Json(name = "id")
    private Integer id;
    @Json(name = "advance_feature_id")
    private Integer advance_feature_id;
    @Json(name = "failover_id")
    private Integer failover_id;
    @Json(name = "is_updated")
    private Integer is_updated;
    @Json(name = "is_deleted")
    private Integer is_deleted;
    public final static Creator<AvfFailover> CREATOR = new Creator<AvfFailover>() {


        @SuppressWarnings({
            "unchecked"
        })
        public AvfFailover createFromParcel(Parcel in) {
            return new AvfFailover(in);
        }

        public AvfFailover[] newArray(int size) {
            return (new AvfFailover[size]);
        }

    }
    ;

    protected AvfFailover(Parcel in) {
        this.id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.advance_feature_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.failover_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
    }

    /**
     * No args constructor for use in serialization
     * 
     */
    public AvfFailover() {
    }

    /**
     * 
     * @param id
     * @param advance_feature_id
     * @param is_updated
     * @param is_deleted
     * @param failover_id
     */
    public AvfFailover(Integer id, Integer advance_feature_id, Integer failover_id, Integer is_updated, Integer is_deleted) {
        super();
        this.id = id;
        this.advance_feature_id = advance_feature_id;
        this.failover_id = failover_id;
        this.is_updated = is_updated;
        this.is_deleted = is_deleted;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getAdvance_feature_id() {
        return advance_feature_id;
    }

    public void setAdvance_feature_id(Integer advance_feature_id) {
        this.advance_feature_id = advance_feature_id;
    }

    public Integer getFailover_id() {
        return failover_id;
    }

    public void setFailover_id(Integer failover_id) {
        this.failover_id = failover_id;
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

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(id);
        dest.writeValue(advance_feature_id);
        dest.writeValue(failover_id);
        dest.writeValue(is_updated);
        dest.writeValue(is_deleted);
    }

    public int describeContents() {
        return  0;
    }

}
