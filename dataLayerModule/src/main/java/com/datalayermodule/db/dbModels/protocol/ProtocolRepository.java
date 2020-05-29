package com.datalayermodule.db.dbModels.protocol;

import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmQuery;
import io.realm.RealmResults;

/**
 * Created by asad on 7/28/17.
 */

public class ProtocolRepository implements IProtocolRepository {
    @Override
    public void addProtocol(ProtocolTable protocol, GeneralCallback<ProtocolTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            ProtocolTable realmObject = realm.createObject(ProtocolTable.class, protocol.getId());

            realmObject.setName(protocol.getName());
            realmObject.setDescription(protocol.getDescription());
            realmObject.setSecurity(protocol.getSecurity());
            realmObject.setSpeed(protocol.getSpeed());
            realmObject.setIs_default(protocol.getIs_default());
            realmObject.setProtocol_number(protocol.getProtocol_number());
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
    public void deleteProtocolById(String Id, GeneralCallback<ProtocolTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            ProtocolTable result = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, Id).findFirst();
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
    public void deleteProtocolByPosition(int position, RealmResultCallback<ProtocolTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            RealmQuery query = realm.where(ProtocolTable.class);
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
    public void getProtocolById(String id, GeneralCallback<ProtocolTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            ProtocolTable protocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, id).findFirst();
            if (callback != null)
                callback.onSuccess(protocol);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getProtocolByNumber(String number, GeneralCallback<ProtocolTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            ProtocolTable protocol = realm.where(ProtocolTable.class).equalTo("protocol_number", number).findFirst();
            if (callback != null)
                callback.onSuccess(protocol);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllProtocols(RealmResultCallback<ProtocolTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(ProtocolTable.class).findAll();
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
    public void addProtocolByCountryId(ProtocolTable protocol, String countryId, GeneralCallback<ProtocolTable> callback) {

    }

    @Override
    public void getAllProtocolsByCountryId(String countryId, CollectionCallback<ProtocolTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CountriesTable country = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();
            RealmList protocols = country.getProtocols();
            if (callback != null)
                callback.onSuccess(protocols);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }


    @Override
    public void addProtocolByCityId(ProtocolTable protocol, String cityId, GeneralCallback<ProtocolTable> callback) {

    }

    @Override
    public void getAllProtocolsByCityId(String cityId, CollectionCallback<ProtocolTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CitiesTable city = realm.where(CitiesTable.class).equalTo(RealmTable.ID, cityId).findFirst();
            RealmList protocols = city.getProtocols();
            if (callback != null)
                callback.onSuccess(protocols);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void addProtocolByFailoverId(ProtocolTable protocol, String failoverId, GeneralCallback<ProtocolTable> callback) {

    }

    @Override
    public void getAllProtocolsByFailoverId(String failoverId, CollectionCallback<ProtocolTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            FailoversTable city = realm.where(FailoversTable.class).equalTo(RealmTable.ID, failoverId).findFirst();
            RealmList protocols = city.getProtocols();
            if (callback != null)
                callback.onSuccess(protocols);

        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

}
