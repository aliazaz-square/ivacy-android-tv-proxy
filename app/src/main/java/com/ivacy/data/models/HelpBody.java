package com.ivacy.data.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by munib on 10/7/17.
 */

public class HelpBody implements Parcelable
{

    @SerializedName("helpContent")
    @Expose
    private List<HelpContent> helpContent = null;
    @SerializedName("sTimeStamp")
    @Expose
    private String sTimeStamp;
    public final static Parcelable.Creator<HelpBody> CREATOR = new Creator<HelpBody>() {

        @SuppressWarnings({
                "unchecked"
        })
        public HelpBody createFromParcel(Parcel in) {
            return new HelpBody(in);
        }

        public HelpBody[] newArray(int size) {
            return (new HelpBody[size]);
        }

    }
            ;

    protected HelpBody(Parcel in) {
        in.readList(this.helpContent, (HelpContent.class.getClassLoader()));
        this.sTimeStamp = ((String) in.readValue((String.class.getClassLoader())));
    }

    public HelpBody() {
    }

    public List<HelpContent> getHelpContent() {
        return helpContent;
    }

    public void setHelpContent(List<HelpContent> helpContent) {
        this.helpContent = helpContent;
    }

    public String getSTimeStamp() {
        return sTimeStamp;
    }

    public void setSTimeStamp(String sTimeStamp) {
        this.sTimeStamp = sTimeStamp;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(helpContent);
        dest.writeValue(sTimeStamp);
    }

    public int describeContents() {
        return 0;
    }

}