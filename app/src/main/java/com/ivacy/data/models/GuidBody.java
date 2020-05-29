package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by munib on 10/7/17.
 */

public class GuidBody implements Parcelable
{

    @SerializedName("verified")
    @Expose
    private boolean verified;
    public final static Parcelable.Creator<GuidBody> CREATOR = new Creator<GuidBody>() {

        @SuppressWarnings({
                "unchecked"
        })
        public GuidBody createFromParcel(Parcel in) {
            return new GuidBody(in);
        }

        public GuidBody[] newArray(int size) {
            return (new GuidBody[size]);
        }

    };

    protected GuidBody(Parcel in) {
        this.verified = ((boolean) in.readValue((boolean.class.getClassLoader())));
    }

    public GuidBody() {
    }

    public boolean getVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(verified);
    }

    public int describeContents() {
        return 0;
    }

}