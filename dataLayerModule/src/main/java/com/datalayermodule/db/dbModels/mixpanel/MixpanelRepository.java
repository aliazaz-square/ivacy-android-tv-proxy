package com.datalayermodule.db.dbModels.mixpanel;


import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;

import io.realm.Realm;
import io.realm.RealmQuery;
import io.realm.RealmResults;

/**
 * Created by asad on 7/28/17.
 */

public class MixpanelRepository implements IMixpanelRepository {
    @Override
    public void addMixpanel(MixpanelTable mixpanel, GeneralCallback<MixpanelTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            MixpanelTable realmObject = realm.createObject(MixpanelTable.class, mixpanel.getId());

            realmObject.setName(mixpanel.getName());
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(realmObject);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void deleteMixpanelById(String Id, GeneralCallback<MixpanelTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            MixpanelTable result = realm.where(MixpanelTable.class).equalTo(RealmTable.ID, Id).findFirst();
            result.deleteFromRealm();
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(result);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void deleteMixpanelByPosition(int position, RealmResultCallback<MixpanelTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            RealmQuery query = realm.where(MixpanelTable.class);
            RealmResults results = query.findAll();
            results.remove(position);
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(results);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void getMixpanelById(String id, GeneralCallback<MixpanelTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            MixpanelTable mixpanel = realm.where(MixpanelTable.class).equalTo(RealmTable.ID, id).findFirst();
            if (callback != null)
                callback.onSuccess(mixpanel);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllMixpanels(RealmResultCallback<MixpanelTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(MixpanelTable.class).findAll();
            if (callback != null)
                callback.onSuccess(results);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

}
