package com.datalayermodule.db.dataLayer;


import com.datalayermodule.models.AllJsonModel;

/**
 * Created by asad on 7/26/17.
 */

public interface DataLayerParsingInterface {
    void saveJson(String fileName, AllJsonModel allJsonModel);
}
