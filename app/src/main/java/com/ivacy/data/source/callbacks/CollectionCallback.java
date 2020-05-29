package com.ivacy.data.source.callbacks;

import java.util.List;


public interface CollectionCallback<T> extends OnErrorCallback {
    void onSuccess(List<T> list);
}
