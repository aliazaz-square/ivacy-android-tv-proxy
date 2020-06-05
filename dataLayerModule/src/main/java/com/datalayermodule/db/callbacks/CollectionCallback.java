package com.datalayermodule.db.callbacks;

import io.realm.RealmList;
import io.realm.RealmObject;

public interface CollectionCallback<T extends RealmObject> extends OnErrorCallback {
    void onSuccess(RealmList<T> list);
}
