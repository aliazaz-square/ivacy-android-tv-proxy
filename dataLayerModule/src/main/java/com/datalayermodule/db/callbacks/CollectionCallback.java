package com.datalayermodule.db.callbacks;

import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.RealmResults;

public interface CollectionCallback<T extends RealmObject> extends OnErrorCallback {
    void onSuccess(RealmList<T> list);
}
