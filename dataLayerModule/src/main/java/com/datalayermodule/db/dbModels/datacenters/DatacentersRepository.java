package com.datalayermodule.db.dbModels.datacenters;

import android.util.Log;

import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.countries.CountriesTable;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmQuery;
import io.realm.RealmResults;

/**
 * Created by asad on 7/28/17.
 */

public class DatacentersRepository implements IDatacentersRepository {
    @Override
    public void addDatacenter(DatacentersTable datacenter, GeneralCallback<DatacentersTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            DatacentersTable realmObject = realm.createObject(DatacentersTable.class, datacenter.getId());

            realmObject.setName(datacenter.getName());
            realmObject.setStatus(datacenter.getStatus());
            realmObject.setPing_ip_address(datacenter.getPing_ip_address());
            realmObject.setHost_name(datacenter.getHost_name());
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
    public void deleteDatacenterById(String Id, GeneralCallback<DatacentersTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            DatacentersTable result = realm.where(DatacentersTable.class).equalTo(RealmTable.ID, Id).findFirst();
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
    public void deleteDatacenterByPosition(int position, RealmResultCallback<DatacentersTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            RealmQuery query = realm.where(DatacentersTable.class);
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
    public void getDatacenterById(String id, GeneralCallback<DatacentersTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            DatacentersTable datacenter = realm.where(DatacentersTable.class).equalTo(RealmTable.ID, id).findFirst();
            if (callback != null)
                callback.onSuccess(datacenter);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllDatacenters (RealmResultCallback<DatacentersTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(DatacentersTable.class).findAll();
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
    public void addDatacenterByCountryId(DatacentersTable datacenter, String countryId, GeneralCallback<DatacentersTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            DatacentersTable realmObject = realm.createObject(DatacentersTable.class, datacenter.getId());

            realmObject.setName(datacenter.getName());
            realmObject.setStatus(datacenter.getStatus());
            realmObject.setPing_ip_address(datacenter.getPing_ip_address());
            realmObject.setHost_name(datacenter.getHost_name());

            CountriesTable countries = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();

            if(countries != null){
                countries.getDatacenters().add(realmObject);
            }else{
                Log.e("DatacenterCountries", "Country null (ID = "+countryId+")");
            }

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
    public void getAllDatacentersByCountryId(String countryId, CollectionCallback<DatacentersTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CountriesTable country = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();
            RealmList datacenters = country.getDatacenters();
            if (callback != null)
                callback.onSuccess(datacenters);

        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void addDatacenterByCityId(DatacentersTable datacenter, String cityId, GeneralCallback<DatacentersTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            DatacentersTable realmObject = realm.createObject(DatacentersTable.class, datacenter.getId());

            realmObject.setName(datacenter.getName());
            realmObject.setStatus(datacenter.getStatus());
            realmObject.setPing_ip_address(datacenter.getPing_ip_address());
            realmObject.setHost_name(datacenter.getHost_name());

            CitiesTable cities = realm.where(CitiesTable.class).equalTo(RealmTable.ID, cityId).findFirst();
            cities.getDatacenters().add(realmObject);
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
    public void getAllDatacentersByCityId(String cityId, CollectionCallback<DatacentersTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CitiesTable city = realm.where(CitiesTable.class).equalTo(RealmTable.ID, cityId).findFirst();
            RealmList datacenters = city.getDatacenters();
            if (callback != null)
                callback.onSuccess(datacenters);


        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }
}
