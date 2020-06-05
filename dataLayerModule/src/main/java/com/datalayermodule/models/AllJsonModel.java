
package com.datalayermodule.models;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class AllJsonModel implements Parcelable {

    @Json(name = "header")
    @Expose
    private Header header;
    @Json(name = "body")
    @Expose
    private Body body;
    public final static Creator<AllJsonModel> CREATOR = new Creator<AllJsonModel>() {


        @SuppressWarnings({
            "unchecked"
        })
        public AllJsonModel createFromParcel(Parcel in) {
            return new AllJsonModel(in);
        }

        public AllJsonModel[] newArray(int size) {
            return (new AllJsonModel[size]);
        }

    }
    ;

    protected AllJsonModel(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        this.body = ((Body) in.readValue((Body.class.getClassLoader())));
    }

    public AllJsonModel() {
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public Body getBody() {
        return body;
    }

    public void setBody(Body body) {
        this.body = body;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(header);
        dest.writeValue(body);
    }

    public int describeContents() {
        return  0;
    }

}
