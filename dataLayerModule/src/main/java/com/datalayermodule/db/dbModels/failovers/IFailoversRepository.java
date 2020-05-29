package com.datalayermodule.db.dbModels.failovers;

import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;

/**
 * Created by asad on 12/18/17.
 */

interface IFailoversRepository {
    void addFailover(FailoversTable failover, GeneralCallback<FailoversTable> callback);

    void deleteFailoverById(String Id, GeneralCallback<FailoversTable> callback);

    void deleteFailoverByPosition(int position, RealmResultCallback<FailoversTable> callback);

    void getFailoverById(String id, GeneralCallback<FailoversTable> callback);

    void getAllFailovers(RealmResultCallback<FailoversTable> callback);

    void addFailoverByCountryId(FailoversTable failover, String countryId, GeneralCallback<FailoversTable> callback);

    void getAllFailoversByCountryId(String countryId, CollectionCallback<FailoversTable> callback);

    void addFailoverByPurposeId(FailoversTable failover, String purposeId, GeneralCallback<FailoversTable> callback);

    void getAllFailoversByPurposeId(String purposeId, CollectionCallback<FailoversTable> callback);

    void addFailoverByCityId(FailoversTable failover, String cityId, GeneralCallback<FailoversTable> callback);

    void getAllFailoversByCityId(String cityId, CollectionCallback<FailoversTable> callback);

    void addFailoverByProtocolId(FailoversTable failover, String protocolId, GeneralCallback<FailoversTable> callback);

    void getAllFailoversByProtocolId(String protocolId, CollectionCallback<FailoversTable> callback);

    void addFailoverByAdvanceFeatureId(FailoversTable failover, String advanceFeatureId, GeneralCallback<FailoversTable> callback);

    void getAllFailoversByAdvanceFeatureId(String advanceFeatureId, CollectionCallback<FailoversTable> callback);


    // New methods

    void getAllFailoversByCityAndProtocol(String cityId,String protocolId, RealmResultCallback<FailoversTable> callback);

    void getAllFailoversByCountryIdAndProtocol(String countryId,String protocolId, RealmResultCallback<FailoversTable> callback);

    void getAllFailoversByPurposeAndProtocol(String purposeId,String protocolId, RealmResultCallback<FailoversTable> callback);

    void getAllFailoversByPurposeCountryProtocol(String purposeId, String countryId,String protocolId, RealmResultCallback<FailoversTable> callback);

    void getAllFailoversByAdvanceFeaturePurposeCountryProtocol(String purposeId, String countryId, String advanceFeatureId,String protocolId, RealmResultCallback<FailoversTable> callback);

}
