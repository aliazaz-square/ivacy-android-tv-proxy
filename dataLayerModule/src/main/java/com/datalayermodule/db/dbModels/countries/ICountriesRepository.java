package com.datalayermodule.db.dbModels.countries;


import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;

/**
 * Created by asad on 7/28/17.
 */

interface ICountriesRepository {
    void addCountry(CountriesTable country, GeneralCallback<CountriesTable> callback);

    void deleteCountryById(String Id, GeneralCallback<CountriesTable> callback);

    void deleteCountryByPosition(int position, RealmResultCallback<CountriesTable> callback);

    void getCountryById(String id, GeneralCallback<CountriesTable> callback);

    void getAllCountries(RealmResultCallback<CountriesTable> callback);

    void addCountryByPurposeId(CountriesTable country, String purposeId, GeneralCallback<CountriesTable> callback);

    void getAllCountryByPurposeId(String purposeId, CollectionCallback<CountriesTable> callback);

    void addCountryByProtocolId(CountriesTable country, String protocolId, GeneralCallback<CountriesTable> callback);

    void getAllCountryByProtocolId(String protocolId, CollectionCallback<CountriesTable> callback);

    void addCountryByChannelId(CountriesTable country, String channelId, GeneralCallback<CountriesTable> callback);

    void getAllCountryByChannelId(String channelId, CollectionCallback<CountriesTable> callback);

    void addCountryByAdvanceFeatureId(CountriesTable country, String advanceFeatureId, GeneralCallback<CountriesTable> callback);

    void getAllCountryByAdvanceFeatureId(String advanceFeatureId, CollectionCallback<CountriesTable> callback);

    void getAllCountryByAdvanceFeaturePurposeIdProtocolId(String purposeId,String protocolId, RealmResultCallback<CountriesTable> callback);

    void getAllCountryByProtocolAndPurposeId(String protocolId,String purposeId, RealmResultCallback<CountriesTable> callback);

    void addCountryByFailoverId(CountriesTable country, String failoverId, GeneralCallback<CountriesTable> callback);

    void getAllCountryByFailoverId(String failoverId, CollectionCallback<CountriesTable> callback);

    void getAllCountryByProtocolId(String protocolId, RealmResultCallback<CountriesTable> callback);


}
