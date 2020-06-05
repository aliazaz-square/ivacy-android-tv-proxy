package com.ivacy.ui.main.locations.countriesListBinder;

import android.content.Context;


import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.db.dbModels.countries.CountriesRepository;
import com.datalayermodule.models.Country;

import java.util.ArrayList;
import java.util.List;
/**
 * Created by asad on 8/28/17.
 */

public class CountriesBinder {

    public List<Country> countries;
    List<Country> countryList = new ArrayList<>();

    Context context;

    public CountriesBinder(Context context, boolean tv) {
        this.context = context;
        countries = new ArrayList<>();
        countryList = new ArrayList<>();
        if(tv){
            listInitTv();
        }
    }

    private void listInitTv(){

        final CountriesRepository countriesRepository = new CountriesRepository(context);
        countriesRepository.getAllCountries(new CollectionsCallback<Country>() {
            @Override
            public void onSuccess(List<Country> list) {
                countries = list;
                countryList = list;
            }

            @Override
            public void onError(String message) {

            }
        });
    }

}
