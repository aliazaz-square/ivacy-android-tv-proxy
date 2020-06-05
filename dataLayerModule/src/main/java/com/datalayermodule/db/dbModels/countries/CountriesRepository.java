package com.datalayermodule.db.dbModels.countries;

import android.content.Context;
import android.text.TextUtils;

import com.datalayermodule.common.Utilities;
import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.models.CountriesBean;
import com.datalayermodule.models.Country;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;

/**
 * Created by asad on 7/28/17.
 */

public class CountriesRepository implements ICountriesRepository {

    private Context mContext;

    public CountriesRepository(Context context) {
        mContext = context;
    }

    @Override
    public void getAllCountries(CollectionsCallback<Country> callback) {

        try {
            File channelsFile = new File(mContext.getFilesDir(), "countries.json");
            String content = Utilities.getStringFromFile(channelsFile, "countries.json");
            if (!TextUtils.isEmpty(content)) {
                Gson gson = new GsonBuilder().serializeNulls().create();
                CountriesBean response = gson.fromJson(content, CountriesBean.class);
                callback.onSuccess(response.getCountries());
            }
        }catch (Exception e){

        }

    }

}
