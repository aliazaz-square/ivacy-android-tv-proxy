package com.datalayermodule.models;

import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;

import com.datalayermodule.common.BitmapCreator;
import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Channel implements Parcelable {

    @Json(name = "name")
    @Expose
    private String name;
    @Json(name = "code")
    @Expose
    private String code;
    @Json(name = "icon")
    @Expose
    private String icon;
    @Json(name = "site_url")
    @Expose
    private String siteUrl;
    @Json(name = "package_name_android_tv")
    @Expose
    private String packageNameAndroidtv;
    @Json(name = "package_name_android")
    @Expose
    private String packageNameAndroid;
    @Json(name = "package_name_amazon_fs")
    @Expose
    private String packageNameAmazonFs;
    @Json(name = "allowed_to_free")
    @Expose
    private String allowedToFree;
    @Json(name = "package_name")
    @Expose
    private String packageName;
    @Json(name = "failover_host")
    @Expose
    private String failoverHost;
    @Json(name = "failover_port")
    @Expose
    private String failoverPort;

    BitmapCreator bmpCreator = new BitmapCreator();

    public final static Creator<Channel> CREATOR = new Creator<Channel>() {

        @SuppressWarnings({
            "unchecked"
        })
        public Channel createFromParcel(Parcel in) {
            return new Channel(in);
        }

        public Channel[] newArray(int size) {
            return (new Channel[size]);
        }

    };

    protected Channel(Parcel in) {

        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.code = ((String) in.readValue((String.class.getClassLoader())));
        this.icon = ((String) in.readValue((String.class.getClassLoader())));
        this.siteUrl = ((String) in.readValue((String.class.getClassLoader())));
        this.packageNameAndroidtv = ((String) in.readValue((String.class.getClassLoader())));
        this.packageNameAndroid = ((String) in.readValue((String.class.getClassLoader())));
        this.packageNameAmazonFs = ((String) in.readValue((String.class.getClassLoader())));
        this.allowedToFree = ((String) in.readValue((String.class.getClassLoader())));
        this.packageName = ((String) in.readValue((String.class.getClassLoader())));
        this.failoverHost = ((String) in.readValue((String.class.getClassLoader())));
        this.failoverPort = ((String) in.readValue((String.class.getClassLoader())));

    }

    public Channel() {
    }


    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(name);
        dest.writeValue(code);
        dest.writeValue(icon);
        dest.writeValue(siteUrl);
        dest.writeValue(packageNameAndroidtv);
        dest.writeValue(packageNameAndroid);
        dest.writeValue(packageNameAmazonFs);
        dest.writeValue(allowedToFree);
        dest.writeValue(packageName);
        dest.writeValue(failoverHost);
        dest.writeValue(failoverHost);
        dest.writeValue(failoverPort);

    }

    public int describeContents() {
        return  0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getSiteUrl() {
        return siteUrl;
    }

    public String getAllowedToFree() {
        return allowedToFree;
    }

    public String getPackageName() {
        return packageName;
    }

    public String getFailoverHost() {
        return failoverHost;
    }

    public String getFailoverPort() {
        return failoverPort;
    }

    public String getPackageNameAndroidtv() {
        return packageNameAndroidtv;
    }

    public String getPackageNameAndroid() {
        return packageNameAndroid;
    }

    public String getPackageNameAmazonFs() {
        return packageNameAmazonFs;
    }

    public Bitmap getIconFromBase64(){
        if(bmpCreator==null) {
            bmpCreator = new BitmapCreator();
        }
        return bmpCreator.getBitmapFromBase64(icon);
    }

}
