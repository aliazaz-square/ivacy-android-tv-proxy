package com.datalayermodule.db.dbModels.purpose;


import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.countries.CountriesTable;

/**
 * Created by asad on 7/28/17.
 */

interface IPurposeRepository {

    void addPurpose(PurposeTable purpose, GeneralCallback<PurposeTable> callback);

    void deletePurposeById(String Id, GeneralCallback<PurposeTable> callback);

    void deletePurposeByPosition(int position, RealmResultCallback<PurposeTable> callback);

    void getPurposeById(String id, GeneralCallback<PurposeTable> callback);

    void getAllPurposes(RealmResultCallback<PurposeTable> callback);

    void addPurposeByCountryId(PurposeTable purpose, String countryId, GeneralCallback<PurposeTable> callback);

    void getAllPurposesByCountryId(String countryId, CollectionCallback<PurposeTable> callback);

    void addPurposeByAdvanceFeatureId(PurposeTable purpose, String advanceFeatureId, GeneralCallback<PurposeTable> callback);

    void getAllPurposeByAdvanceFeatureId(String advanceFeatureId, CollectionCallback<PurposeTable> callback);

    void addPurposeByFailoverId(PurposeTable purpose, String failoverId, GeneralCallback<PurposeTable> callback);

    void getAllPurposeByFailoverId(String failoverId, CollectionCallback<PurposeTable> callback);

}
