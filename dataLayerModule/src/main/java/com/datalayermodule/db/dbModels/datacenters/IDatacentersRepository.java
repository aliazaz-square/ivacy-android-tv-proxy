package com.datalayermodule.db.dbModels.datacenters;


import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;

/**
 * Created by asad on 7/28/17.
 */

interface IDatacentersRepository {

    void addDatacenter(DatacentersTable datacenter, GeneralCallback<DatacentersTable> callback);

    void deleteDatacenterById(String Id, GeneralCallback<DatacentersTable> callback);

    void deleteDatacenterByPosition(int position, RealmResultCallback<DatacentersTable> callback);

    void getDatacenterById(String id, GeneralCallback<DatacentersTable> callback);

    void getAllDatacenters(RealmResultCallback<DatacentersTable> callback);

    void addDatacenterByCountryId(DatacentersTable datacenter, String countryId, GeneralCallback<DatacentersTable> callback);

    void getAllDatacentersByCountryId(String countryId, CollectionCallback<DatacentersTable> callback);

    void addDatacenterByCityId(DatacentersTable datacenter, String cityId, GeneralCallback<DatacentersTable> callback);

    void getAllDatacentersByCityId(String cityId, CollectionCallback<DatacentersTable> callback);

}
