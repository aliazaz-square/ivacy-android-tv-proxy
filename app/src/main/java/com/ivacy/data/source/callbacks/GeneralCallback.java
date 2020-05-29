package com.ivacy.data.source.callbacks;



public interface GeneralCallback<T> extends OnErrorCallback {
    void onSuccess(T responseObject);
}
