package com.ivacy.data.retrofitResponses;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by anas on 3/10/17.
 */

public class SupportTicketResponse implements Parcelable {


    protected SupportTicketResponse(Parcel in) {
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<SupportTicketResponse> CREATOR = new Creator<SupportTicketResponse>() {
        @Override
        public SupportTicketResponse createFromParcel(Parcel in) {
            return new SupportTicketResponse(in);
        }

        @Override
        public SupportTicketResponse[] newArray(int size) {
            return new SupportTicketResponse[size];
        }
    };
}