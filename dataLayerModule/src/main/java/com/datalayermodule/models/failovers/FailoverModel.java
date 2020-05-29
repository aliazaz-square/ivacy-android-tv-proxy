
package com.datalayermodule.models.failovers;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.Parcelable.Creator;
import com.squareup.moshi.Json;

public class FailoverModel implements Parcelable
{

    @Json(name = "header")
    private Header header;
    @Json(name = "body")
    private Body body;
    public final static Creator<FailoverModel> CREATOR = new Creator<FailoverModel>() {


        @SuppressWarnings({
            "unchecked"
        })
        public FailoverModel createFromParcel(Parcel in) {
            return new FailoverModel(in);
        }

        public FailoverModel[] newArray(int size) {
            return (new FailoverModel[size]);
        }

    }
    ;

    protected FailoverModel(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        this.body = ((Body) in.readValue((Body.class.getClassLoader())));
    }

    /**
     * No args constructor for use in serialization
     * 
     */
    public FailoverModel() {
    }

    /**
     * 
     * @param body
     * @param header
     */
    public FailoverModel(Header header, Body body) {
        super();
        this.header = header;
        this.body = body;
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
