package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/**
 * Created by munib on 10/9/17.
 */



public class CheckForUpdateBody implements Parcelable
{

    @SerializedName("version")
    @Expose
    private String version;
    @SerializedName("force_update")
    @Expose
    private int force_update;
    @SerializedName("update_url")
    @Expose
    private String update_url;
    @SerializedName("title")
    @Expose
    private String title;
    @SerializedName("description")
    @Expose
    private String description;
    @SerializedName("release_note")
    @Expose
    private String release_note;
    public final static Parcelable.Creator<CheckForUpdateBody> CREATOR = new Creator<CheckForUpdateBody>() {


        @SuppressWarnings({
                "unchecked"
        })
        public CheckForUpdateBody createFromParcel(Parcel in) {
            return new CheckForUpdateBody(in);
        }

        public CheckForUpdateBody[] newArray(int size) {
            return (new CheckForUpdateBody[size]);
        }

    };

    protected CheckForUpdateBody(Parcel in) {
        this.version = ((String) in.readValue((String.class.getClassLoader())));
        this.force_update = ((int) in.readValue((int.class.getClassLoader())));
        this.update_url = ((String) in.readValue((String.class.getClassLoader())));
        this.title = ((String) in.readValue((String.class.getClassLoader())));
        this.description = ((String) in.readValue((String.class.getClassLoader())));
        this.release_note = ((String) in.readValue((String.class.getClassLoader())));
    }

    public CheckForUpdateBody() {
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public int getForce_update() {
        return force_update;
    }

    public void setForce_update(int force_update) {
        this.force_update = force_update;
    }

    public String getUpdate_url() {
        return update_url;
    }

    public void setUpdate_url(String update_url) {
        this.update_url = update_url;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(version);
        dest.writeValue(force_update);
        dest.writeValue(update_url);
        dest.writeValue(title);
        dest.writeValue(description);
        dest.writeValue(release_note);
    }

    public int describeContents() {
        return 0;
    }

    public String getRelease_note() {
        return release_note;
    }

    public void setRelease_note(String release_note) {
        this.release_note = release_note;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}