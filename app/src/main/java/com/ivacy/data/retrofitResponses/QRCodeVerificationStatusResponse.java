
package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.ivacy.data.models.Body;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.QRCodeVerificationStatusBody;

public class QRCodeVerificationStatusResponse implements Parcelable
{

    @SerializedName("header")
    @Expose
    private Header header;
    @SerializedName("body")
    @Expose
    private QRCodeVerificationStatusBody body;
    public final static Creator<QRCodeVerificationStatusResponse> CREATOR = new Creator<QRCodeVerificationStatusResponse>() {


        @SuppressWarnings({
            "unchecked"
        })
        public QRCodeVerificationStatusResponse createFromParcel(Parcel in) {
            return new QRCodeVerificationStatusResponse(in);
        }

        public QRCodeVerificationStatusResponse[] newArray(int size) {
            return (new QRCodeVerificationStatusResponse[size]);
        }

    };

    protected QRCodeVerificationStatusResponse(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        this.body = ((QRCodeVerificationStatusBody) in.readValue((Body.class.getClassLoader())));
    }

    public QRCodeVerificationStatusResponse() {
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public QRCodeVerificationStatusBody getBody() {
        return body;
    }

    public void setBody(QRCodeVerificationStatusBody body) {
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
