package com.datalayermodule.db.dbModels.protocol;


import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;

/**
 * Created by asad on 7/28/17.
 */

interface IProtocolRepository {

    void addProtocol(ProtocolTable protocol, GeneralCallback<ProtocolTable> callback);

    void deleteProtocolById(String Id, GeneralCallback<ProtocolTable> callback);

    void deleteProtocolByPosition(int position, RealmResultCallback<ProtocolTable> callback);

    void getProtocolById(String id, GeneralCallback<ProtocolTable> callback);

    void getProtocolByNumber(String number, GeneralCallback<ProtocolTable> callback);

    void getAllProtocols(RealmResultCallback<ProtocolTable> callback);

    void addProtocolByCountryId(ProtocolTable protocol, String countryId, GeneralCallback<ProtocolTable> callback);

    void getAllProtocolsByCountryId(String countryId, CollectionCallback<ProtocolTable> callback);

    void addProtocolByCityId(ProtocolTable protocol, String cityId, GeneralCallback<ProtocolTable> callback);

    void getAllProtocolsByCityId(String cityId, CollectionCallback<ProtocolTable> callback);

    void addProtocolByFailoverId(ProtocolTable protocol, String failoverId, GeneralCallback<ProtocolTable> callback);

    void getAllProtocolsByFailoverId(String failoverId, CollectionCallback<ProtocolTable> callback);

}
