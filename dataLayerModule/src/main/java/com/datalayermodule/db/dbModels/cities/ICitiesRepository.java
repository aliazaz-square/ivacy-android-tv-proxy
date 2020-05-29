package com.datalayermodule.db.dbModels.cities;

import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * Created by asad on 7/28/17.
 */

interface ICitiesRepository {

    void addCity(CitiesTable city, GeneralCallback<CitiesTable> callback);

    void deleteCityById(String Id, GeneralCallback<CitiesTable> callback);

    void deleteCityByPosition(int position, RealmResultCallback<CitiesTable> callback);

    void getCityById(String id, GeneralCallback<CitiesTable> callback);

    void getAllCities(RealmResultCallback<CitiesTable> callback);

    void addCityByCountryId(CitiesTable city, String countryId, GeneralCallback<CitiesTable> callback);

    void getAllCitiesByCountryId(String countryId, CollectionCallback<CitiesTable> callback);

    void addCityByFailoverId(CitiesTable city, String failoverId, GeneralCallback<CitiesTable> callback);

    void getAllCitiesByFailoverId(String failoverId, CollectionCallback<CitiesTable> callback);

}
