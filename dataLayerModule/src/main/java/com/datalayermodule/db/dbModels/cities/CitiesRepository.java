package com.datalayermodule.db.dbModels.cities;


import android.util.Log;

import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmQuery;
import io.realm.RealmResults;

/**
 * Created by asad on 7/28/17.
 */

public class CitiesRepository implements ICitiesRepository {

    @Override
    public void addCity(CitiesTable city, GeneralCallback<CitiesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CitiesTable realmObject = realm.createObject(CitiesTable.class, city.getId());
            realmObject.setName(city.getName());
            //realmObject.setProtocol(city.getProtocol());
            //realmObject.setDatacenters(city.getDatacenters());
            //realmObject.setFailover(city.getFailover());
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
    public void deleteCityById(String Id, GeneralCallback<CitiesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CitiesTable result = realm.where(CitiesTable.class).equalTo(RealmTable.ID, Id).findFirst();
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
    public void deleteCityByPosition(int position, RealmResultCallback<CitiesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            RealmQuery query = realm.where(CitiesTable.class);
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
    public void getCityById(String id, GeneralCallback<CitiesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CitiesTable city = realm.where(CitiesTable.class).equalTo(RealmTable.ID, id).findFirst();
            if (callback != null)
                callback.onSuccess(city);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void getAllCities(RealmResultCallback<CitiesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(CitiesTable.class).findAll();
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
    public void addCityByCountryId(CitiesTable city, String countryId, GeneralCallback<CitiesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CitiesTable realmObject = realm.createObject(CitiesTable.class, city.getId());

            realmObject.setName(city.getName());
            //realmObject.setProtocol(city.getProtocol());
            //realmObject.setDatacenters(city.getDatacenters());
            //realmObject.setFailover(city.getFailover());
            CountriesTable countries = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();

            if(countries != null){
                countries.getCities().add(realmObject);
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
    public void getAllCitiesByCountryId(String countryId, CollectionCallback<CitiesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CountriesTable countries = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();
            RealmList cities = countries.getCities();
            if (callback != null)
                callback.onSuccess(cities);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void addCityByFailoverId(CitiesTable city, String failoverId, GeneralCallback<CitiesTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CitiesTable realmObject = realm.createObject(CitiesTable.class, city.getId());

            realmObject.setName(city.getName());
            //realmObject.setProtocol(city.getProtocol());
            //realmObject.setDatacenters(city.getDatacenters());
            //realmObject.setFailover(city.getFailover());
            FailoversTable failoversTable = realm.where(FailoversTable.class).equalTo(RealmTable.ID, failoverId).findFirst();

            if(failoversTable != null){
                failoversTable.getCities().add(realmObject);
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
    public void getAllCitiesByFailoverId(String failoverId, CollectionCallback<CitiesTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            FailoversTable failoversTable = realm.where(FailoversTable.class).equalTo(RealmTable.ID, failoverId).findFirst();
            RealmList cities = failoversTable.getCities();
            if (callback != null)
                callback.onSuccess(cities);
        }catch (Exception ex){
            if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }


}
