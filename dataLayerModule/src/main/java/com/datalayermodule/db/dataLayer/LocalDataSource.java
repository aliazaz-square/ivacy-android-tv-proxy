package com.datalayermodule.db.dataLayer;

import android.content.Context;

import com.datalayermodule.models.AllJsonModel;
/**
 * Created by asad on 7/26/17.
 */

public class LocalDataSource implements DataLayerParsingInterface {

    private final Context context;

    public LocalDataSource(Context context) {
        this.context = context;
    }

    @Override
    public void saveJson(String fileName, AllJsonModel allJsonModel) {

    }

}
