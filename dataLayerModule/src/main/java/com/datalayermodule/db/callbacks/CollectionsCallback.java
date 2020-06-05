package com.datalayermodule.db.callbacks;

import java.util.List;

public interface CollectionsCallback<T> extends OnErrorCallback {
    void onSuccess(List<T> list);
}