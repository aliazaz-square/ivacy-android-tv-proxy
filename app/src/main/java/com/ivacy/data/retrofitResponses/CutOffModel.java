package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class CutOffModel implements Parcelable {

    @Json(name = "pre_cutoff_datetime")
    @Expose
    private String preCutOffDateTime;

    @Json(name = "post_cutoff_datetime")
    @Expose
    private String postCutOffDateTime;

    @Json(name = "connection_count")
    @Expose
    private int connectionCount;

    @Json(name = "cutoff_interval")
    @Expose
    private int cutoffInterval;

    @Json(name = "member_area_url")
    @Expose
    private String memberAreaUrl;

    public CutOffModel(String preCutOffDateTime, String postCutOffDateTime, int connectionCount, int cutoffInterval, String memberAreaUrl) {
        this.preCutOffDateTime = preCutOffDateTime;
        this.postCutOffDateTime = postCutOffDateTime;
        this.connectionCount = connectionCount;
        this.cutoffInterval = cutoffInterval;
        this.memberAreaUrl = memberAreaUrl;
    }

    protected CutOffModel(Parcel in) {
        preCutOffDateTime = in.readString();
        postCutOffDateTime = in.readString();
        connectionCount = in.readInt();
        cutoffInterval = in.readInt();
        memberAreaUrl = in.readString();
    }

    public static final Creator<CutOffModel> CREATOR = new Creator<CutOffModel>() {
        @Override
        public CutOffModel createFromParcel(Parcel in) {
            return new CutOffModel(in);
        }

        @Override
        public CutOffModel[] newArray(int size) {
            return new CutOffModel[size];
        }
    };

    public String getPreCutOffDateTime() {
        return preCutOffDateTime;
    }

    public void setPreCutOffDateTime(String preCutOffDateTime) {
        this.preCutOffDateTime = preCutOffDateTime;
    }

    public String getPostCutOffDateTime() {
        return postCutOffDateTime;
    }

    public void setPostCutOffDateTime(String postCutOffDateTime) {
        this.postCutOffDateTime = postCutOffDateTime;
    }

    public int getConnectionCount() {
        return connectionCount;
    }

    public void setConnectionCount(int connectionCount) {
        this.connectionCount = connectionCount;
    }

    public int getCutoffInterval() {
        return cutoffInterval;
    }

    public void setCutoffInterval(int cutoffInterval) {
        this.cutoffInterval = cutoffInterval;
    }

    public String getMemberAreaUrl() {
        return memberAreaUrl;
    }

    public void setMemberAreaUrl(String memberAreaUrl) {
        this.memberAreaUrl = memberAreaUrl;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(preCutOffDateTime);
        dest.writeString(postCutOffDateTime);
        dest.writeInt(connectionCount);
        dest.writeInt(cutoffInterval);
        dest.writeString(memberAreaUrl);
    }
}
