
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Country implements Parcelable {


    @Json(name = "name")
    @Expose
    private String name;
    @Json(name = "code")
    @Expose
    private String code;
    @Json(name = "failover_host")
    @Expose
    private String failoverHost;
    @Json(name = "failover_port")
    @Expose
    private String failoverPort;

    public final static Creator<Country> CREATOR = new Creator<Country>() {

        @SuppressWarnings({
            "unchecked"
        })
        public Country createFromParcel(Parcel in) {
            return new Country(in);
        }

        public Country[] newArray(int size) {
            return (new Country[size]);
        }

    }
    ;

    protected Country(Parcel in) {
        this.name = ((String) in.readValue((String.class.getClassLoader())));
        this.code = ((String) in.readValue((String.class.getClassLoader())));
        this.failoverHost = ((String) in.readValue((String.class.getClassLoader())));
        this.failoverPort = ((String) in.readValue((String.class.getClassLoader())));

    }

    public Country() {
    }



    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(name);
        dest.writeValue(code);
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

    public String getFailoverHost() {
        return failoverHost;
    }

    public void setFailoverHost(String failoverHost) {
        this.failoverHost = failoverHost;
    }

    public String getFailoverPort() {
        return failoverPort;
    }

    public void setFailoverPort(String failoverPort) {
        this.failoverPort = failoverPort;
    }
}
