package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.Comparator;

/**
 * Created by munib on 10/7/17.
 */

public class HelpContent implements Parcelable {

    @SerializedName("title")
    @Expose
    private String title;

    @SerializedName("description")
    @Expose
    private String description;

    @SerializedName("is_updated")
    @Expose
    private int is_updated;

    @SerializedName("is_deleted")
    @Expose
    private int is_deleted;

    @SerializedName("sort_order")
    @Expose
    private int sort_order;

    public final static Creator<HelpContent> CREATOR = new Creator<HelpContent>() {

        @SuppressWarnings({
                "unchecked"
        })
        public HelpContent createFromParcel(Parcel in) {
            return new HelpContent(in);
        }

        public HelpContent[] newArray(int size) {
            return (new HelpContent[size]);
        }

    };

    protected HelpContent(Parcel in) {
        this.title = ((String) in.readValue((String.class.getClassLoader())));
        this.description = ((String) in.readValue((String.class.getClassLoader())));
        this.is_updated = ((int) in.readValue((int.class.getClassLoader())));
        this.is_deleted = ((int) in.readValue((int.class.getClassLoader())));
        this.sort_order = ((int) in.readValue((int.class.getClassLoader())));
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(title);
        dest.writeValue(description);
        dest.writeValue(is_updated);
        dest.writeValue(is_deleted);
        dest.writeValue(sort_order);
    }

    public int describeContents() {
        return 0;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getIs_updated() {
        return is_updated;
    }

    public void setIs_updated(int is_updated) {
        this.is_updated = is_updated;
    }

    public int getIs_deleted() {
        return is_deleted;
    }

    public void setIs_deleted(int is_deleted) {
        this.is_deleted = is_deleted;
    }

    public int getSort_order() {
        return sort_order;
    }

    public void setSort_order(int sort_order) {
        this.sort_order = sort_order;
    }

    public static Comparator<HelpContent> sortComparator = new Comparator<HelpContent>() {

        public int compare(HelpContent h1, HelpContent h2) {

            //ascending order
            return h1.getSort_order()-h2.getSort_order();

        }};

}