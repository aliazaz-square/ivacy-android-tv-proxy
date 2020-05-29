package com.datalayermodule.db.dbModels.advanceFeature;

import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;

/**
 * Created by asad on 7/28/17.
 */

interface IAdvanceFeatureRepository {

    void addAdvanceFeature(AdvanceFeatureTable advanceFeatureTable, GeneralCallback<AdvanceFeatureTable> callback);

    void deleteAdvanceFeatureById(String Id, GeneralCallback<AdvanceFeatureTable> callback);

    void deleteAdvanceFeatureByPosition(int position, RealmResultCallback<AdvanceFeatureTable> callback);

    void getAdvanceFeatureById(String id, GeneralCallback<AdvanceFeatureTable> callback);

    void getAllAdvanceFeatures(RealmResultCallback<AdvanceFeatureTable> callback);

    void addAdvanceFeatureByCountryId(AdvanceFeatureTable advanceFeatureTable, String countryId, GeneralCallback<AdvanceFeatureTable> callback);

    void getAllAdvanceFeaturesByCountryId(String countryId, CollectionCallback<AdvanceFeatureTable> callback);

    void addAdvanceFeatureByPurposeId(AdvanceFeatureTable advanceFeatureTable, String purposeId, GeneralCallback<AdvanceFeatureTable> callback);

    void getAllAdvanceFeaturesByPurposeId(String purposeId, CollectionCallback<AdvanceFeatureTable> callback);

    void addAdvanceFeaturesByFailoverId(AdvanceFeatureTable advanceFeatureTable, String failoverId, GeneralCallback<AdvanceFeatureTable> callback);

    void getAllAdvanceFeaturesByFailoverId(String failoverId, CollectionCallback<AdvanceFeatureTable> callback);

}
