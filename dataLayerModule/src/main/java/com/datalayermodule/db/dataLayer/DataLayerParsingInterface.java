package com.datalayermodule.db.dataLayer;


import com.datalayermodule.models.AdvanceFeature;
import com.datalayermodule.models.AllJsonModel;
import com.datalayermodule.models.Channel;
import com.datalayermodule.models.City;
import com.datalayermodule.models.CityProtocol;
import com.datalayermodule.models.Country;
import com.datalayermodule.models.CountryAdvanceFeature;
import com.datalayermodule.models.CountryChannel;
import com.datalayermodule.models.CountryProtocol;
import com.datalayermodule.models.CountryPurpose;
import com.datalayermodule.models.DataCenter;
import com.datalayermodule.models.Protocol;
import com.datalayermodule.models.Purpose;
import com.datalayermodule.models.failovers.AvfFailover;
import com.datalayermodule.models.failovers.CityFailover;
import com.datalayermodule.models.failovers.CountryFailover;
import com.datalayermodule.models.failovers.Failover;
import com.datalayermodule.models.failovers.FailoverModel;
import com.datalayermodule.models.failovers.ProtocolsFailover;
import com.datalayermodule.models.failovers.PurposeFailover;

import java.util.List;

/**
 * Created by asad on 7/26/17.
 */

public interface DataLayerParsingInterface {
    void saveAllData(AllJsonModel allData);
    void saveCountries(List<Country> countries);
    void saveCities(List<City> cities);
    void saveDatacenters(List<DataCenter> dataCenters);
    void saveProtocol(List<Protocol> protocols);
    void savePurposes(List<Purpose> purposes);
    void saveChannels(List<Channel> channels);
    void saveAdvanceFeatures(List<AdvanceFeature> advanceFeatures);
    void saveMixpanels(List<String> mixpanels);
    void saveChannelCountries(List<CountryChannel> countryChannels);
    void savePurposeCountries(List<CountryPurpose> countryPurposes);
    void saveCountriesProtocol(List<CountryProtocol> countryProtocols);
    void saveCitiesProtocol(List<CityProtocol> cityProtocols);
    void saveCountriesAdvanceFeature(List<CountryAdvanceFeature> countryAdvanceFeatures);
    void savePurposeAdvanceFeature(List<CountryAdvanceFeature> purposesAdvanceFeatures);

    void saveAllFailovers(FailoverModel failoverModel);
    void saveFailovers(List<Failover> failovers);
    void saveCountryFailovers(List<CountryFailover> countryFailovers);
    void saveCityFailovers(List<CityFailover> cityFailovers);
    void saveAdvanceFeatureFailovers(List<AvfFailover> advanceFeatureFailovers);
    void savePurposeFailovers(List<PurposeFailover> purposeFailovers);
    void saveProtocolFailovers(List<ProtocolsFailover> protocolFailovers);
}
