
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;



public class ExternalLinks implements Parcelable {

    @Json(name = "support")
    @Expose
    private String support;
    @Json(name = "privacy_policy")
    @Expose
    private String privacy_policy;
    @Json(name = "terms_conditions")
    @Expose
    private String terms_conditions;
    @Json(name = "download_link")
    @Expose
    private String download_link;
    @Json(name ="windows_download_link")
    @Expose
    private String windows_download_link;
    @Json(name = "android_download_link")
    @Expose
    private String android_download_link;
    @Json(name ="mac_download_link")
    @Expose
    private String mac_download_link;
    @Json(name = "ios_download_link")
    @Expose
    private String ios_download_link;
    @Json(name ="share_link")
    @Expose
    private String share_link;
    public final static Parcelable.Creator<ExternalLinks> CREATOR = new Creator<ExternalLinks>() {


        @SuppressWarnings({
                "unchecked"
        })
        public ExternalLinks createFromParcel(Parcel in) {
            return new ExternalLinks(in);
        }

        public ExternalLinks[] newArray(int size) {
            return (new ExternalLinks[size]);
        }

    };

    protected ExternalLinks(Parcel in) {
        this.support = ((String) in.readValue((String.class.getClassLoader())));
        this.privacy_policy = ((String) in.readValue((String.class.getClassLoader())));
        this.terms_conditions = ((String) in.readValue((String.class.getClassLoader())));
        this.download_link = ((String) in.readValue((String.class.getClassLoader())));
        this.windows_download_link = ((String) in.readValue((String.class.getClassLoader())));
        this.android_download_link = ((String) in.readValue((String.class.getClassLoader())));
        this.mac_download_link = ((String) in.readValue((String.class.getClassLoader())));
        this.ios_download_link = ((String) in.readValue((String.class.getClassLoader())));
        this.share_link = ((String) in.readValue((String.class.getClassLoader())));
    }

    public ExternalLinks() {
    }

    public String getSupport() {
        return support;
    }

    public void setSupport(String support) {
        this.support = support;
    }

    public String getPrivacy_policy() {
        return privacy_policy;
    }

    public void setPrivacy_policy(String privacy_policy) {
        this.privacy_policy = privacy_policy;
    }

    public String getTerms_conditions() {
        return terms_conditions;
    }

    public void setTerms_conditions(String terms_conditions) {
        this.terms_conditions = terms_conditions;
    }

    public String getDownload_link() {
        return download_link;
    }

    public void setDownload_link(String download_link) {
        this.download_link = download_link;
    }

    public String getWindows_download_link() {
        return windows_download_link;
    }

    public void setWindows_download_link(String windows_download_link) {
        this.windows_download_link = windows_download_link;
    }

    public String getAndroid_download_link() {
        return android_download_link;
    }

    public void setAndroid_download_link(String android_download_link) {
        this.android_download_link = android_download_link;
    }

    public String getMac_download_link() {
        return mac_download_link;
    }

    public void setMac_download_link(String mac_download_link) {
        this.mac_download_link = mac_download_link;
    }

    public String getIos_download_link() {
        return ios_download_link;
    }

    public void setIos_download_link(String ios_download_link) {
        this.ios_download_link = ios_download_link;
    }

    public String getShare_link() {
        return share_link;
    }

    public void setShare_link(String share_link) {
        this.share_link = share_link;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(support);
        dest.writeValue(privacy_policy);
        dest.writeValue(terms_conditions);
        dest.writeValue(download_link);
        dest.writeValue(windows_download_link);
        dest.writeValue(android_download_link);
        dest.writeValue(mac_download_link);
        dest.writeValue(ios_download_link);
        dest.writeValue(share_link);
    }

    public int describeContents() {
        return 0;
    }

}
