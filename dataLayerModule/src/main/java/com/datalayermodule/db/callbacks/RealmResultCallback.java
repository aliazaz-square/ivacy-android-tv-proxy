package com.datalayermodule.db.callbacks;

import io.realm.RealmObject;
import io.realm.RealmResults;

/**
 * Created by asad on 9/27/17.
 */

public interface RealmResultCallback<T extends RealmObject> extends OnErrorCallback {
    void onSuccess(RealmResults<T> list);
}
