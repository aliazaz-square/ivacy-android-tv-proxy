
package com.ivacy.data.models;

import java.util.List;
import android.os.Parcel;
import android.os.Parcelable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Body implements Parcelable
{

    @SerializedName("iProductId")
    @Expose
    private Integer iProductId;
    @SerializedName("aPackages")
    @Expose
    private List<APackage> aPackages = null;
    public final static Creator<Body> CREATOR = new Creator<Body>() {

        @SuppressWarnings({
            "unchecked"
        })
        public Body createFromParcel(Parcel in) {
            return new Body(in);
        }

        public Body[] newArray(int size) {
            return (new Body[size]);
        }

    };

    protected Body(Parcel in) {
        this.iProductId = ((Integer) in.readValue((Integer.class.getClassLoader())));
        in.readList(this.aPackages, (APackage.class.getClassLoader()));
    }

    public Body() {
    }

    public Integer getIProductId() {
        return iProductId;
    }

    public void setIProductId(Integer iProductId) {
        this.iProductId = iProductId;
    }

    public List<APackage> getAPackages() {
        return aPackages;
    }

    public void setAPackages(List<APackage> aPackages) {
        this.aPackages = aPackages;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(iProductId);
        dest.writeList(aPackages);
    }

    public int describeContents() {
        return  0;
    }

}
