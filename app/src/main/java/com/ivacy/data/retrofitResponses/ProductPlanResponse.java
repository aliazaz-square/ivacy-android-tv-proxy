
package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.Parcelable.Creator;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.ivacy.data.models.Body;
import com.ivacy.data.models.Header;

public class ProductPlanResponse implements Parcelable
{

    @SerializedName("header")
    @Expose
    private Header header;
    @SerializedName("body")
    @Expose
    private ProductBody body;
    public final static Creator<ProductPlanResponse> CREATOR = new Creator<ProductPlanResponse>() {


        @SuppressWarnings({
            "unchecked"
        })
        public ProductPlanResponse createFromParcel(Parcel in) {
            return new ProductPlanResponse(in);
        }

        public ProductPlanResponse[] newArray(int size) {
            return (new ProductPlanResponse[size]);
        }

    }
    ;

    protected ProductPlanResponse(Parcel in) {
        this.header = ((Header) in.readValue((Header.class.getClassLoader())));
        this.body = (ProductBody) in.readValue((Body.class.getClassLoader()));
    }

    public ProductPlanResponse() {
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public ProductBody getBody() {
        return body;
    }

    public void setBody(ProductBody body) {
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
