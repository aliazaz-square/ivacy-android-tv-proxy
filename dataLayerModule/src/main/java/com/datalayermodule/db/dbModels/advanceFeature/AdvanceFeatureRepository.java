package com.datalayermodule.db.dbModels.advanceFeature;

import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmQuery;
import io.realm.RealmResults;

/**
 * Created by asad on 7/28/17.
 */

public class AdvanceFeatureRepository implements IAdvanceFeatureRepository {
    @Override
    public void addAdvanceFeature(AdvanceFeatureTable advanceFeatureTable, GeneralCallback<AdvanceFeatureTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            AdvanceFeatureTable realmObject = realm.createObject(AdvanceFeatureTable.class, advanceFeatureTable.getId());

            realmObject.setName(advanceFeatureTable.getName());
            realmObject.setCreated_at(advanceFeatureTable.getCreated_at());
            realmObject.setSlug(advanceFeatureTable.getSlug());
            realmObject.setUpdated_at(advanceFeatureTable.getUpdated_at());
            realmObject.setStatus(advanceFeatureTable.getStatus());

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
    public void deleteAdvanceFeatureById(String Id, GeneralCallback<AdvanceFeatureTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            AdvanceFeatureTable result = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, Id).findFirst();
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
    public void deleteAdvanceFeatureByPosition(int position, RealmResultCallback<AdvanceFeatureTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            RealmQuery query = realm.where(AdvanceFeatureTable.class);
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
    public void getAdvanceFeatureById(String id, GeneralCallback<AdvanceFeatureTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            AdvanceFeatureTable region = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, id).findFirst();
            if (callback != null)
                callback.onSuccess(region);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllAdvanceFeatures(RealmResultCallback<AdvanceFeatureTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(AdvanceFeatureTable.class).findAll();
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
    public void addAdvanceFeatureByCountryId(AdvanceFeatureTable advanceFeatureTable, String countryId, GeneralCallback<AdvanceFeatureTable> callback) {

    }

    @Override
    public void getAllAdvanceFeaturesByCountryId(String countryId, CollectionCallback<AdvanceFeatureTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CountriesTable country = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();
            RealmList advanceFeature = country.getAdvanceFeatures();
            if (callback != null)
                callback.onSuccess(advanceFeature);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void addAdvanceFeatureByPurposeId(AdvanceFeatureTable advanceFeatureTable, String purposeId, GeneralCallback<AdvanceFeatureTable> callback) {

    }

    @Override
    public void getAllAdvanceFeaturesByPurposeId(String purposeId, CollectionCallback<AdvanceFeatureTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            PurposeTable purpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeId).findFirst();
            RealmList advanceFeature = purpose.getAdvanceFeatures();
            if (callback != null)
                callback.onSuccess(advanceFeature);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void addAdvanceFeaturesByFailoverId(AdvanceFeatureTable advanceFeatureTable, String failoverId, GeneralCallback<AdvanceFeatureTable> callback) {

    }

    @Override
    public void getAllAdvanceFeaturesByFailoverId(String failoverId, CollectionCallback<AdvanceFeatureTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            FailoversTable failoversTable = realm.where(FailoversTable.class).equalTo(RealmTable.ID, failoverId).findFirst();
            RealmList advanceFeature = failoversTable.getAdvanceFeatures();
            if (callback != null)
                callback.onSuccess(advanceFeature);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

}
