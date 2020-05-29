package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.ivacy.data.models.Header;
import com.ivacy.data.models.UserModel;
import com.squareup.moshi.Json;

/**
 * Created by anas on 3/9/17.
 */

public class UserResponse implements Parcelable {

    public final static Parcelable.Creator<UserResponse> CREATOR = new Parcelable.Creator<UserResponse>() {
        @SuppressWarnings({
                "unchecked"
        })
        public UserResponse createFromParcel(Parcel in) {
            UserResponse instance = new UserResponse();
            instance.header = ((Header) in.readValue((Header.class.getClassLoader())));
            instance.body = ((UserModel) in.readValue((UserModel.class.getClassLoader())));
            return instance;
        }

        public UserResponse[] newArray(int size) {
            return (new UserResponse[size]);
        }

    };
    @Json(name = "header")
    @Expose
    private Header header;
    @Json(name = "body")
    @Expose
    private UserModel body;

    public Header getHeader() {
        return header;
    }

    public void setHeader(Header header) {
        this.header = header;
    }

    public UserModel getUserModel() {
        return body;
    }

    public void setUserModel(UserModel body) {
        this.body = body;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(header);
        dest.writeValue(body);
    }

    public int describeContents() {
        return 0;
    }

}
