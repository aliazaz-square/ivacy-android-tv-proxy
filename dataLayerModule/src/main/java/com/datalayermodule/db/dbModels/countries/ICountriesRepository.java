package com.datalayermodule.db.dbModels.countries;


import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.models.Country;

/**
 * Created by asad on 7/28/17.
 */

interface ICountriesRepository {

    void getAllCountries(CollectionsCallback<Country> callback);

}
