package com.datalayermodule.db.dbModels.countries;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.models.Country;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by asad on 7/28/17.
 */

public class CountriesRepository implements ICountriesRepository {

    @Override
    public void getAllCountries(CollectionsCallback<Country> callback) {

        List<Country> list = new ArrayList<>();
        Country c1 = new Country();
        c1.setName("United States");
        c1.setCode("US");
        c1.setFailoverHost("prox-usla.pointtoserver.com");
        c1.setFailoverPort("10799");
        list.add(c1);
        callback.onSuccess(list);

    }

}
