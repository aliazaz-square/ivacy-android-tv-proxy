package com.datalayermodule.db.dbModels.failovers;

import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureTable;
import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.protocol.ProtocolTable;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.RealmQuery;
import io.realm.RealmResults;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 12/18/17.
 */

public class FailoversRepository implements IFailoversRepository {
    @Override
    public void addFailover(FailoversTable failover, GeneralCallback<FailoversTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            FailoversTable realmObject = realm.createObject(FailoversTable.class, failover.getId());
            realmObject.setFailover_id(failover.getFailover_id());
            realmObject.setFailover(failover.getFailover());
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
    public void deleteFailoverById(String Id, GeneralCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            FailoversTable result = realm.where(FailoversTable.class).equalTo(RealmTable.ID, Id).findFirst();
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
    public void deleteFailoverByPosition(int position, RealmResultCallback<FailoversTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            RealmQuery query = realm.where(FailoversTable.class);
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
    public void getFailoverById(String id, GeneralCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            FailoversTable failover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, id).findFirst();
            if (callback != null)
                callback.onSuccess(failover);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllFailovers(RealmResultCallback<FailoversTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(FailoversTable.class).findAll();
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
    public void addFailoverByCountryId(FailoversTable failover, String countryId, GeneralCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            FailoversTable realmObject = realm.createObject(FailoversTable.class, failover.getId());

            realmObject.setFailover_id(failover.getFailover_id());
            realmObject.setFailover(failover.getFailover());

            CountriesTable countriesTable = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();
            countriesTable.getFailovers().add(realmObject);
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
    public void getAllFailoversByCountryId(String countryId, CollectionCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CountriesTable countriesTable = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();
            RealmList failovers = countriesTable.getFailovers();
            if (callback != null)
                callback.onSuccess(failovers);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void addFailoverByPurposeId(FailoversTable failover, String purposeId, GeneralCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            FailoversTable realmObject = realm.createObject(FailoversTable.class, failover.getId());

            realmObject.setFailover_id(failover.getFailover_id());
            realmObject.setFailover(failover.getFailover());

            PurposeTable purposeTable = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeId).findFirst();
            purposeTable.getFailovers().add(realmObject);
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
    public void getAllFailoversByPurposeId(String purposeId, CollectionCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            PurposeTable purposeTable = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeId).findFirst();
            RealmList failovers = purposeTable.getFailovers();
            if (callback != null)
                callback.onSuccess(failovers);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void addFailoverByCityId(FailoversTable failover, String cityId, GeneralCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            FailoversTable realmObject = realm.createObject(FailoversTable.class, failover.getId());

            realmObject.setFailover_id(failover.getFailover_id());
            realmObject.setFailover(failover.getFailover());

            CitiesTable citiesTable = realm.where(CitiesTable.class).equalTo(RealmTable.ID, cityId).findFirst();
            citiesTable.getFailovers().add(realmObject);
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
    public void getAllFailoversByCityId(String cityId, CollectionCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CitiesTable citiesTable = realm.where(CitiesTable.class).equalTo(RealmTable.ID, cityId).findFirst();
            RealmList failovers = citiesTable.getFailovers();
            if (callback != null)
                callback.onSuccess(failovers);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void addFailoverByProtocolId(FailoversTable failover, String protocolId, GeneralCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            FailoversTable realmObject = realm.createObject(FailoversTable.class, failover.getId());

            realmObject.setFailover_id(failover.getFailover_id());
            realmObject.setFailover(failover.getFailover());

            ProtocolTable protocolTable = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolId).findFirst();
            protocolTable.getFailovers().add(realmObject);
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
    public void getAllFailoversByProtocolId(String protocolId, CollectionCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            ProtocolTable protocolTable = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolId).findFirst();
            RealmList failovers = protocolTable.getFailovers();
            if (callback != null)
                callback.onSuccess(failovers);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void addFailoverByAdvanceFeatureId(FailoversTable failover, String advanceFeatureId, GeneralCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            FailoversTable realmObject = realm.createObject(FailoversTable.class, failover.getId());

            realmObject.setFailover_id(failover.getFailover_id());
            realmObject.setFailover(failover.getFailover());

            AdvanceFeatureTable advanceFeatureTable = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureId).findFirst();
            advanceFeatureTable.getFailovers().add(realmObject);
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
    public void getAllFailoversByAdvanceFeatureId(String advanceFeatureId, CollectionCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            AdvanceFeatureTable advanceFeatureTable = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureId).findFirst();
            RealmList failovers = advanceFeatureTable.getFailovers();
            if (callback != null)
                callback.onSuccess(failovers);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }


    //

    @Override
    public void getAllFailoversByCityAndProtocol(String cityId, String protocolId, RealmResultCallback<FailoversTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(FailoversTable.class)
                    .equalTo("cities.id", cityId)
                    .equalTo("protocols.id", protocolId).findAll();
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
    public void getAllFailoversByCountryIdAndProtocol(String countryId, String protocolId, RealmResultCallback<FailoversTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(FailoversTable.class)
                    .equalTo("countries.id", countryId)
                    .equalTo("protocols.id", protocolId).findAll();
            if (callback != null && results!=null)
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
    public void getAllFailoversByPurposeAndProtocol(String purposeId, String protocolId, RealmResultCallback<FailoversTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(FailoversTable.class)
                    .equalTo("countries.id", purposeId)
                    .equalTo("protocols.id", protocolId).findAll();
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
    public void getAllFailoversByPurposeCountryProtocol(String purposeId, String countryId, String protocolId, RealmResultCallback<FailoversTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(FailoversTable.class)
                    .equalTo("purposes.id", purposeId)
                    .equalTo("countries.id", countryId)
                    .equalTo("protocols.id", protocolId).findAll();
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
    public void getAllFailoversByAdvanceFeaturePurposeCountryProtocol(String purposeId,String countryId,String advanceFeatureId, String protocolId, RealmResultCallback<FailoversTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(FailoversTable.class)
                    .equalTo("purposes.id", purposeId)
                    .equalTo("countries.id", countryId)
                    .equalTo("advanceFeatures.id", advanceFeatureId)
                    .equalTo("protocols.id", protocolId).findAll();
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

