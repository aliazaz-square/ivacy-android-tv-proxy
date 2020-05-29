package com.datalayermodule.db.dbModels.purpose;


import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureTable;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmQuery;
import io.realm.RealmResults;

/**
 * Created by asad on 7/28/17.
 */

public class PurposeRepository implements IPurposeRepository {
    @Override
    public void addPurpose(PurposeTable purpose, GeneralCallback<PurposeTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            PurposeTable realmObject = realm.createObject(PurposeTable.class, purpose.getId());

            realmObject.setTitle(purpose.getTitle());
            realmObject.setScreen_template(purpose.getScreen_template());
            realmObject.setRecommend_protocol(purpose.getRecommend_protocol());
            realmObject.setCta(purpose.getCta());
            realmObject.setStatus(purpose.getStatus());
            realmObject.setDescription(purpose.getDescription());
            realmObject.setIcon_url(purpose.getIcon_url());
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
    public void deletePurposeById(String Id, GeneralCallback<PurposeTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            PurposeTable result = realm.where(PurposeTable.class).equalTo(RealmTable.ID, Id).findFirst();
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
    public void deletePurposeByPosition(int position, RealmResultCallback<PurposeTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            RealmQuery query = realm.where(PurposeTable.class);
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
    public void getPurposeById(String id, GeneralCallback<PurposeTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            PurposeTable purpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, id).findFirst();
            if (callback != null)
                callback.onSuccess(purpose);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllPurposes(RealmResultCallback<PurposeTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(PurposeTable.class).findAll();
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
    public void addPurposeByCountryId(PurposeTable purpose, String countryId, GeneralCallback<PurposeTable> callback) {

    }

    @Override
    public void getAllPurposesByCountryId(String countryId, CollectionCallback<PurposeTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CountriesTable country = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();
            RealmList purposes = country.getPurposes();
            if (callback != null)
                callback.onSuccess(purposes);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void addPurposeByAdvanceFeatureId(PurposeTable purpose, String advanceFeatureId, GeneralCallback<PurposeTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            PurposeTable realmObject = realm.createObject(PurposeTable.class, purpose.getId());

            realmObject.setTitle(purpose.getTitle());
            realmObject.setScreen_template(purpose.getScreen_template());
            realmObject.setRecommend_protocol(purpose.getRecommend_protocol());
            realmObject.setCta(purpose.getCta());
            realmObject.setStatus(purpose.getStatus());
            realmObject.setDescription(purpose.getDescription());
            realmObject.setIcon_url(purpose.getIcon_url());

            AdvanceFeatureTable advanceFeatureTable = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureId).findFirst();
            advanceFeatureTable.getPurposes().add(realmObject);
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
    public void getAllPurposeByAdvanceFeatureId(String advanceFeatureId, CollectionCallback<PurposeTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            AdvanceFeatureTable advanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureId).findFirst();
            RealmList purposes = advanceFeature.getPurposes();
            if (callback != null)
                callback.onSuccess(purposes);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void addPurposeByFailoverId(PurposeTable purpose, String failoverId, GeneralCallback<PurposeTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            PurposeTable realmObject = realm.createObject(PurposeTable.class, purpose.getId());

            realmObject.setTitle(purpose.getTitle());
            realmObject.setScreen_template(purpose.getScreen_template());
            realmObject.setRecommend_protocol(purpose.getRecommend_protocol());
            realmObject.setCta(purpose.getCta());
            realmObject.setStatus(purpose.getStatus());
            realmObject.setDescription(purpose.getDescription());
            realmObject.setIcon_url(purpose.getIcon_url());

            FailoversTable failoversTable = realm.where(FailoversTable.class).equalTo(RealmTable.ID, failoverId).findFirst();
            failoversTable.getPurposes().add(realmObject);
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
    public void getAllPurposeByFailoverId(String failoverId, CollectionCallback<PurposeTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            FailoversTable failoversTable = realm.where(FailoversTable.class).equalTo(RealmTable.ID, failoverId).findFirst();
            RealmList purposes = failoversTable.getPurposes();
            if (callback != null)
                callback.onSuccess(purposes);

        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

}
