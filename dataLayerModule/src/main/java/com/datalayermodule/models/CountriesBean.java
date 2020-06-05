package com.datalayermodule.models;


import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

import java.util.List;

public class CountriesBean implements Parcelable {

    @Json(name = "header")
    @Expose
    private Header header;
    @Json(name = "body")
    @Expose
    private List<Country> body;
    public final static Creator<CountriesBean> CREATOR = new Creator<CountriesBean>() {


        @SuppressWarnings({
                "unchecked"
        })
        public CountriesBean createFromParcel(Parcel in) {
            return new CountriesBean(in);
        }

        public CountriesBean[] newArray(int size) {
            return (new CountriesBean[size]);
        }

    };

    private CountriesBean(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        in.readList(this.body, (Country.class.getClassLoader()));
    }

    public CountriesBean() {
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(header);
        dest.writeList(body);
    }

    public int describeContents() {
        return 0;
    }

    public List<Country> getCountries() {
        return body;
    }
}
