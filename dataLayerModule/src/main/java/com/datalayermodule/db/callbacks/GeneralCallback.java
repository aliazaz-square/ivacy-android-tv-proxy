package com.datalayermodule.db.callbacks;

public interface GeneralCallback<T> extends OnErrorCallback {
    void onSuccess(T responseObject);
}
