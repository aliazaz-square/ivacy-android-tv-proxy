
package com.datalayermodule.models.failovers;

import android.os.Parcel;
import android.os.Parcelable;

import com.squareup.moshi.Json;

public class Failover implements Parcelable
{

    @Json(name = "failover")
    private String failover;
    @Json(name = "failover_id")
    private Integer failover_id;
    @Json(name = "is_updated")
    private Integer is_updated;
    @Json(name = "is_deleted")
    private Integer is_deleted;
    public final static Creator<Failover> CREATOR = new Creator<Failover>() {


        @SuppressWarnings({
            "unchecked"
        })
        public Failover createFromParcel(Parcel in) {
            return new Failover(in);
        }

        public Failover[] newArray(int size) {
            return (new Failover[size]);
        }

    }
    ;

    protected Failover(Parcel in) {
        this.failover = ((String) in.readValue((String.class.getClassLoader())));
        this.failover_id = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_updated = ((Integer) in.readValue((Integer.class.getClassLoader())));
        this.is_deleted = ((Integer) in.readValue((Integer.class.getClassLoader())));
    }

    /**
     * No args constructor for use in serialization
     * 
     */
    public Failover() {
    }

    /**
     * 
     * @param is_updated
     * @param failover
     * @param is_deleted
     * @param failover_id
     */
    public Failover(String failover, Integer failover_id, Integer is_updated, Integer is_deleted) {
        super();
        this.failover = failover;
        this.failover_id = failover_id;
        this.is_updated = is_updated;
        this.is_deleted = is_deleted;
    }

    public String getFailover() {
        return failover;
    }

    public void setFailover(String failover) {
        this.failover = failover;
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
        dest.writeValue(failover);
        dest.writeValue(failover_id);
        dest.writeValue(is_updated);
        dest.writeValue(is_deleted);
    }

    public int describeContents() {
        return  0;
    }

}
