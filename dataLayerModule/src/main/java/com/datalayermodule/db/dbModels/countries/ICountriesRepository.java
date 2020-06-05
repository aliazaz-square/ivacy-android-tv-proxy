package com.datalayermodule.db.dbModels.countries;


import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.models.Channel;
import com.datalayermodule.models.Country;

/**
 * Created by asad on 7/28/17.
 */

interface ICountriesRepository {

    void getAllCountries(CollectionsCallback<Country> callback);

}
