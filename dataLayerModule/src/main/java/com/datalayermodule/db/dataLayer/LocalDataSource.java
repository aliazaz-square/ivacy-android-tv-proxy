package com.datalayermodule.db.dataLayer;

import android.content.Context;
import android.util.Log;

import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureRepository;
import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureTable;
import com.datalayermodule.db.dbModels.channels.ChannelsRepository;
import com.datalayermodule.db.dbModels.channels.ChannelsTable;
import com.datalayermodule.db.dbModels.cities.CitiesRepository;
import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.countries.CountriesRepository;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.datacenters.DatacentersRepository;
import com.datalayermodule.db.dbModels.datacenters.DatacentersTable;
import com.datalayermodule.db.dbModels.failovers.FailoversRepository;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;
import com.datalayermodule.db.dbModels.mixpanel.MixpanelRepository;
import com.datalayermodule.db.dbModels.mixpanel.MixpanelTable;
import com.datalayermodule.db.dbModels.protocol.ProtocolRepository;
import com.datalayermodule.db.dbModels.protocol.ProtocolTable;
import com.datalayermodule.db.dbModels.purpose.PurposeRepository;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;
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

import io.realm.Realm;

/**
 * Created by asad on 7/26/17.
 */

public class LocalDataSource implements DataLayerParsingInterface {

    private final Context context;

    Realm realm;

    public LocalDataSource(Context context) {
        this.context = context;
        realm = Realm.getInstance(Realm.getDefaultConfiguration());
    }

    @Override
    public void saveAllData(AllJsonModel allData) {
        Log.e("saveAllData", "saveAllData");
        try{
            saveCountries(allData.getBody().getCountry());
        }catch (Exception ex){}

        try{
            saveCities(allData.getBody().getCity());
        }catch (Exception ex){}

        try{
            saveDatacenters(allData.getBody().getData_center());
        }catch (Exception ex){}

        try{
            saveProtocol(allData.getBody().getProtocol());
        }catch (Exception ex){}

        try{
            savePurposes(allData.getBody().getPurpose());
        }catch (Exception ex){}

        try{
            saveChannels(allData.getBody().getChannel());
        }catch (Exception ex){}

        try{
            saveAdvanceFeatures(allData.getBody().getAdvance_feature());
        }catch (Exception ex){}

        try{
            saveMixpanels(allData.getBody().getMixpanel_event());
        }catch (Exception ex){}


        //Building Relationships

        try{
            savePurposeCountries(allData.getBody().getCountry_purpose());
        }catch (Exception ex){}

        try{
            saveChannelCountries(allData.getBody().getCountry_channel());
        }catch (Exception ex){}

        try{
            saveCountriesProtocol(allData.getBody().getCountry_protocol());
        }catch (Exception ex){}

        try{
            saveCitiesProtocol(allData.getBody().getCity_protocol());
        }catch (Exception ex){}

        try{
            saveCountriesAdvanceFeature(allData.getBody().getCountry_advance_feature());
        }catch (Exception ex){}

        try{
            savePurposeAdvanceFeature(allData.getBody().getCountry_advance_feature());
        }catch (Exception ex){}

    }

    @Override
    public void saveCountries(final List<Country> countries) {

        if (countries != null) {
            if (countries.size() > 0) {
                for(int i =0; i<countries.size(); i++){

                    if (countries.get(i).getIs_updated() == 0 && countries.get(i).getIs_deleted() == 0) {

                        Country country = countries.get(i);
                        CountriesTable countriesTable = new CountriesTable();
                        countriesTable.setId(country.getId()+ "");
                        countriesTable.setName(country.getName());
                        countriesTable.setIso_code(country.getIso_code());
                        countriesTable.setLatitude(country.getLatitude()+"");
                        countriesTable.setLongitude(country.getLongitude()+"");
                        countriesTable.setStatus(country.getStatus()+"");
                        CountriesRepository countryRepo = new CountriesRepository();
                        countryRepo.addCountry(countriesTable, null);

                    } else if (countries.get(i).getIs_deleted() == 1) {
                        Log.e("delete", "delete");
                        CountriesRepository countryRepo = new CountriesRepository();
                        countryRepo.deleteCountryById(countries.get(i).getId()+"", null);
                    } else if (countries.get(i).getIs_updated() == 1) {
                        Log.e("update", "update");
                        final int finalI = i;
                        realm.executeTransaction(new Realm.Transaction() {
                            public void execute(Realm realm) {
                                CountriesTable countryTable = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countries.get(finalI).getId()+"").findFirst();
                                Country country = countries.get(finalI);
                                //countryTable.setId(country.getId()+ "");
                                countryTable.setName(country.getName());
                                countryTable.setIso_code(country.getIso_code());
                                countryTable.setLatitude(country.getLatitude()+"");
                                countryTable.setLongitude(country.getLongitude()+"");
                                countryTable.setStatus(country.getStatus()+"");
                                realm.copyToRealmOrUpdate(countryTable);
                            }
                        });
                    }

                }
            }
        } else {
            Log.e("getCountry", "null");
        }
    }

    @Override
    public void saveCities(final List<City> cities) {
        if (cities != null) {
            if (cities.size() > 0) {
                for(int i =0; i<cities.size(); i++){

                    if (cities.get(i).getIs_updated() == 0 && cities.get(i).getIs_deleted() == 0) {

                        City city = cities.get(i);
                        CitiesTable citiesTable = new CitiesTable();
                        citiesTable.setId(city.getId()+"");
                        citiesTable.setName(city.getCity_name());
                        CitiesRepository cityRepo = new CitiesRepository();
                        cityRepo.addCityByCountryId(citiesTable, city.getCountry_id()+"", null);

                    } else if (cities.get(i).getIs_deleted() == 1) {
                        Log.e("delete", "delete");
                        CitiesRepository cityRepo = new CitiesRepository();
                        cityRepo.deleteCityById(cities.get(i).getId()+"", null);
                    } else if (cities.get(i).getIs_updated() == 1) {
                        Log.e("update", "update");
                        final int finalI = i;
                        realm.executeTransaction(new Realm.Transaction() {
                            public void execute(Realm realm) {
                                CitiesTable citiesTable = realm.where(CitiesTable.class).equalTo(RealmTable.ID, cities.get(finalI).getId()+"").findFirst();
                                City city = cities.get(finalI);
                                //citiesTable.setId(city.getId()+"");
                                citiesTable.setName(city.getCity_name());
                                realm.copyToRealmOrUpdate(citiesTable);
                            }
                        });
                    }
                }
            }
        } else {
            Log.e("getCity", "null");
        }
    }

    @Override
    public void saveDatacenters(final List<DataCenter> datacenters) {
        if (datacenters != null) {
            if (datacenters.size() > 0)
            {
                for(int i =0; i<datacenters.size(); i++){

                    if (datacenters.get(i).getIs_updated() == 0 && datacenters.get(i).getIs_deleted() == 0) {

                        final DataCenter datacenter = datacenters.get(i);
                        final DatacentersTable datacenterTable = new DatacentersTable();
                        datacenterTable.setId(datacenter.getId()+"");
                        datacenterTable.setName(datacenter.getName());
                        datacenterTable.setHost_name(datacenter.getHost_name());
                        datacenterTable.setStatus(datacenter.getStatus()+"");
                        datacenterTable.setPing_ip_address(datacenter.getPing_ip_address());
                        DatacentersRepository datacenterRepo = new DatacentersRepository();
                        datacenterRepo.addDatacenterByCountryId(datacenterTable,datacenter.getCountry_id()+"", null);

                        realm.executeTransaction(new Realm.Transaction() {
                            public void execute(Realm realm) {
                                CitiesTable cities = realm.where(CitiesTable.class).equalTo(RealmTable.ID, datacenter.getCity_id()+"").findFirst();
                                cities.getDatacenters().add(datacenterTable);
                                realm.copyToRealmOrUpdate(cities);
                            }
                        });

                    } else if (datacenters.get(i).getIs_deleted() == 1) {
                        Log.e("delete", "delete");
                        DatacentersRepository datacenterRepo = new DatacentersRepository();
                        datacenterRepo.deleteDatacenterById(datacenters.get(i).getId()+"", null);
                    } else if (datacenters.get(i).getIs_updated() == 1) {
                        Log.e("update", "update");
                        final int finalI = i;
                        realm.executeTransaction(new Realm.Transaction() {
                            public void execute(Realm realm) {
                                final DatacentersTable datacentersTable = realm.where(DatacentersTable.class).equalTo(RealmTable.ID, datacenters.get(finalI).getId()+"").findFirst();
                                final DataCenter dataCenter = datacenters.get(finalI);
                                //datacentersTable.setId(dataCenter.getId()+"");
                                datacentersTable.setName(dataCenter.getName());
                                datacentersTable.setHost_name(dataCenter.getHost_name());
                                datacentersTable.setStatus(dataCenter.getStatus()+"");
                                datacentersTable.setPing_ip_address(dataCenter.getPing_ip_address());
                                realm.copyToRealmOrUpdate(datacentersTable);

                                /*realm.executeTransaction(new Realm.Transaction() {
                                    public void execute(Realm realm) {
                                        CitiesTable cities = realm.where(CitiesTable.class).equalTo(RealmTable.ID, dataCenter.getCity_id()+"").findFirst();
                                        cities.getDatacenters().add(datacentersTable);
                                        realm.copyToRealmOrUpdate(cities);
                                    }
                                });*/

                            }
                        });
                    }
                }
            }
        } else {
            Log.e("getDatacenters", "null");
        }
    }

    @Override
    public void saveProtocol(final List<Protocol> protocols) {
        if (protocols != null) {
            if (protocols.size() > 0) {
                for(int i =0; i<protocols.size(); i++){

                    if (protocols.get(i).getIs_updated() == 0 && protocols.get(i).getIs_deleted() == 0) {

                        Protocol protocol = protocols.get(i);
                        ProtocolTable protocolTable = new ProtocolTable();
                        protocolTable.setId(protocol.getId()+"");
                        protocolTable.setName(protocol.getName());
                        protocolTable.setDescription(protocol.getDescription());
                        protocolTable.setSecurity(protocol.getSecurity()+"");
                        protocolTable.setSpeed(protocol.getSpeed()+"");
                        protocolTable.setIs_default(protocol.getIs_default()+"");
                        protocolTable.setProtocol_number(protocol.getNumber()+"");
                        ProtocolRepository protocolRepo = new ProtocolRepository();
                        protocolRepo.addProtocol(protocolTable, null);

                    } else if (protocols.get(i).getIs_deleted() == 1) {
                        Log.e("delete", "delete");
                        ProtocolRepository protocolRepo = new ProtocolRepository();
                        protocolRepo.deleteProtocolById(protocols.get(i).getId()+"", null);
                    } else if (protocols.get(i).getIs_updated() == 1) {
                        Log.e("update", "update");
                        final int finalI = i;
                        realm.executeTransaction(new Realm.Transaction() {
                            public void execute(Realm realm) {
                                ProtocolTable protocolTable = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocols.get(finalI).getId()+"").findFirst();
                                Protocol protocol = protocols.get(finalI);
                                //protocolTable.setId(protocol.getId()+"");
                                protocolTable.setName(protocol.getName());
                                protocolTable.setDescription(protocol.getDescription());
                                protocolTable.setSecurity(protocol.getSecurity()+"");
                                protocolTable.setSpeed(protocol.getSpeed()+"");
                                protocolTable.setIs_default(protocol.getIs_default()+"");
                                protocolTable.setProtocol_number(protocol.getNumber()+"");
                                realm.copyToRealmOrUpdate(protocolTable);
                            }
                        });
                    }
                }
            }
        } else {
            Log.e("getProtocol", "null");
        }
    }

    @Override
    public void savePurposes(final List<Purpose> purposes) {
        if (purposes != null) {
            if (purposes.size() > 0) {
                for(int i =0; i<purposes.size(); i++){

                    if (purposes.get(i).getIs_updated() == 0 && purposes.get(i).getIs_deleted() == 0) {

                        Purpose purpose = purposes.get(i);
                        PurposeTable purposeTable = new PurposeTable();
                        purposeTable.setId(purpose.getId()+"");
                        purposeTable.setTitle(purpose.getTitle());
                        purposeTable.setCta(purpose.getCta());
                        purposeTable.setIcon_url(purpose.getIcon_url());
                        purposeTable.setRecommend_protocol(String.valueOf(purpose.getRecommend_protocol()));
                        purposeTable.setStatus(purpose.getStatus()+"");
                        purposeTable.setDescription(purpose.getDescription());
                        purposeTable.setScreen_template(purpose.getScreen_template()+"");
                        PurposeRepository purposeRepo = new PurposeRepository();
                        purposeRepo.addPurpose(purposeTable, null);

                    } else if (purposes.get(i).getIs_deleted() == 1) {
                        Log.e("delete", "delete");
                        PurposeRepository purposeRepo = new PurposeRepository();
                        purposeRepo.deletePurposeById(purposes.get(i).getId()+"", null);
                    } else if (purposes.get(i).getIs_updated() == 1) {
                        Log.e("update", "update");
                        final int finalI = i;
                        realm.executeTransaction(new Realm.Transaction() {
                            public void execute(Realm realm) {
                                PurposeTable purposeTable = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposes.get(finalI).getId()+"").findFirst();
                                Purpose purpose = purposes.get(finalI);
                                //purposeTable.setId(purpose.getId()+"");
                                purposeTable.setTitle(purpose.getTitle());
                                purposeTable.setCta(purpose.getCta());
                                purposeTable.setDescription(purpose.getDescription());
                                purposeTable.setIcon_url(purpose.getIcon_url());
                                purposeTable.setRecommend_protocol(String.valueOf(purpose.getRecommend_protocol()));
                                purposeTable.setStatus(purpose.getStatus()+"");
                                purposeTable.setScreen_template(purpose.getScreen_template()+"");
                                realm.copyToRealmOrUpdate(purposeTable);
                            }
                        });
                    }
                }
            }
        } else {
            Log.e("getPurpose", "null");
        }
    }

    @Override
    public void saveChannels(final List<Channel> channels) {
        if (channels != null) {
            if (channels.size() > 0) {
                for(int i =0; i<channels.size(); i++){

                    if (channels.get(i).getIs_updated() == 0 && channels.get(i).getIs_deleted() == 0) {

                        Channel channel = channels.get(i);
                        ChannelsTable channelsTable = new ChannelsTable();
                        channelsTable.setId(channel.getId()+"");
                        channelsTable.setTitle(channel.getTitle());
                        channelsTable.setRecommend_protocol(channel.getRecommend_protocol()+"");
                        ChannelsRepository channelsRepository = new ChannelsRepository();
                        channelsRepository.addChannelByPurposeId(channelsTable,channel.getPurpose_id()+"", null);

                    } else if (channels.get(i).getIs_deleted() == 1) {
                        Log.e("delete", "delete");
                        ChannelsRepository channelsRepository = new ChannelsRepository();
                        channelsRepository.deleteChannelById(channels.get(i).getId()+"", null);
                    } else if (channels.get(i).getIs_updated() == 1) {
                        Log.e("update", "update");
                        final int finalI = i;
                        realm.executeTransaction(new Realm.Transaction() {
                            public void execute(Realm realm) {
                                ChannelsTable channelsTable = realm.where(ChannelsTable.class).equalTo(RealmTable.ID, channels.get(finalI).getId()+"").findFirst();
                                Channel channel = channels.get(finalI);
                                //channelsTable.setId(channel.getId()+"");
                                channelsTable.setTitle(channel.getTitle());
                                channelsTable.setRecommend_protocol(channel.getRecommend_protocol()+"");
                                realm.copyToRealmOrUpdate(channelsTable);
                            }
                        });
                    }
                }
            }
        } else {
            Log.e("getChannel", "null");
        }
    }

    @Override
    public void saveAdvanceFeatures(final List<AdvanceFeature> advanceFeatures) {
        if (advanceFeatures != null) {
            if (advanceFeatures.size() > 0) {
                for(int i =0; i<advanceFeatures.size(); i++){

                    if (advanceFeatures.get(i).getIs_updated() == 0 && advanceFeatures.get(i).getIs_deleted() == 0) {

                        AdvanceFeature advanceFeature = advanceFeatures.get(i);
                        AdvanceFeatureTable advanceFeatureTable = new AdvanceFeatureTable();

                        advanceFeatureTable.setId(advanceFeature.getId()+"");
                        advanceFeatureTable.setName(advanceFeature.getName());

                        advanceFeatureTable.setSlug(advanceFeature.getSlug());
                        advanceFeatureTable.setCreated_at(advanceFeature.getCreated_at());
                        advanceFeatureTable.setUpdated_at(advanceFeature.getUpdated_at());
                        advanceFeatureTable.setStatus(advanceFeature.getStatus()+"");

                        AdvanceFeatureRepository advanceFeatureRepository = new AdvanceFeatureRepository();
                        advanceFeatureRepository.addAdvanceFeature(advanceFeatureTable, null);

                    } else if (advanceFeatures.get(i).getIs_deleted() == 1) {
                        Log.e("delete", "delete");
                        AdvanceFeatureRepository advanceFeatureRepository = new AdvanceFeatureRepository();
                        advanceFeatureRepository.deleteAdvanceFeatureById(advanceFeatures.get(i).getId()+"", null);
                    } else if (advanceFeatures.get(i).getIs_updated() == 1) {
                        Log.e("update", "update");
                        final int finalI = i;
                        realm.executeTransaction(new Realm.Transaction() {
                            public void execute(Realm realm) {
                                AdvanceFeatureTable advanceFeatureTable = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatures.get(finalI).getId()+"").findFirst();
                                AdvanceFeature advanceFeature = advanceFeatures.get(finalI);

                                //advanceFeatureTable.setId(advanceFeature.getId()+"");
                                advanceFeatureTable.setName(advanceFeature.getName());
                                advanceFeatureTable.setSlug(advanceFeature.getSlug());
                                advanceFeatureTable.setCreated_at(advanceFeature.getCreated_at());
                                advanceFeatureTable.setUpdated_at(advanceFeature.getUpdated_at());
                                advanceFeatureTable.setStatus(advanceFeature.getStatus()+"");

                                realm.copyToRealmOrUpdate(advanceFeatureTable);
                            }
                        });
                    }
                }
            }
        } else {
            Log.e("getChannel", "null");
        }
    }

    @Override
    public void saveMixpanels(List<String> mixpanels) {
        if (mixpanels != null) {
            if (mixpanels.size() > 0) {
                for(int i =0; i<mixpanels.size(); i++){
                    MixpanelTable mixpanelTable = new MixpanelTable();
                    mixpanelTable.setId(i+"");
                    mixpanelTable.setName(mixpanels.get(i));
                    MixpanelRepository mixpanelRepository = new MixpanelRepository();
                    mixpanelRepository.addMixpanel(mixpanelTable, null);
                }
            }
        } else {
            Log.e("getMixpanels", "null");
        }
    }

    @Override
    public void saveChannelCountries(final List<CountryChannel> countryChannels) {
        if (countryChannels != null) {
            if (countryChannels.size() > 0) {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {

                        for(int i =0; i<countryChannels.size(); i++){

                            if (countryChannels.get(i).getIs_updated() == 0 && countryChannels.get(i).getIs_deleted() == 0) {
                                CountryChannel channelCont = countryChannels.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, channelCont.getCountry_id()+"").findFirst();
                                ChannelsTable realmChannel = realm.where(ChannelsTable.class).equalTo(RealmTable.ID, channelCont.getChannel_id()+"").findFirst();

                                if(realmChannel!=null && realmCountry!=null){
                                    realmCountry.getChannels().add(realmChannel);
                                    realm.copyToRealmOrUpdate(realmCountry);
                                    realmChannel.getCountries().add(realmCountry);
                                    realm.copyToRealmOrUpdate(realmChannel);
                                }else{

                                    if(realmChannel==null) {
                                        Log.e("ChannelCountries", "Channel null (ID = "+channelCont.getChannel_id()+")");
                                    }

                                    if(realmCountry==null) {
                                        Log.e("ChannelCountries", "Country null (ID = "+channelCont.getCountry_id()+")");
                                    }

                                }
                            } else if (countryChannels.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                CountryChannel channelCont = countryChannels.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, channelCont.getCountry_id()+"").findFirst();
                                ChannelsTable realmChannel = realm.where(ChannelsTable.class).equalTo(RealmTable.ID, channelCont.getChannel_id()+"").findFirst();

                                if(realmChannel!=null && realmCountry!=null){

                                    for(int j=0; j<realmCountry.getChannels().size(); j++){
                                        if(realmCountry.getChannels().get(j).getId().equals(channelCont.getChannel_id()+"")){
                                            realmCountry.getChannels().remove(realmCountry.getChannels().get(j));
                                            realm.copyToRealmOrUpdate(realmCountry);
                                        }
                                    }

                                    for(int j=0; j<realmChannel.getCountries().size(); j++){
                                        if(realmChannel.getCountries().get(j).getId().equals(channelCont.getCountry_id()+"")){
                                            realmChannel.getCountries().remove(realmChannel.getCountries().get(j));
                                            realm.copyToRealmOrUpdate(realmChannel);
                                        }
                                    }

                                }else{

                                    if(realmChannel==null) {
                                        Log.e("ChannelCountries", "Channel null (ID = "+channelCont.getChannel_id()+")");
                                    }

                                    if(realmCountry==null) {
                                        Log.e("ChannelCountries", "Country null (ID = "+channelCont.getCountry_id()+")");
                                    }

                                }

                            } else if (countryChannels.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");
                                CountryChannel channelCont = countryChannels.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, channelCont.getCountry_id()+"").findFirst();
                                ChannelsTable realmChannel = realm.where(ChannelsTable.class).equalTo(RealmTable.ID, channelCont.getChannel_id()+"").findFirst();

                                if(realmChannel!=null && realmCountry!=null){
                                    realmCountry.getChannels().add(realmChannel);
                                    realm.copyToRealmOrUpdate(realmCountry);
                                    realmChannel.getCountries().add(realmCountry);
                                    realm.copyToRealmOrUpdate(realmChannel);
                                }else{

                                    if(realmChannel==null) {
                                        Log.e("ChannelCountries", "Channel null (ID = "+channelCont.getChannel_id()+")");
                                    }

                                    if(realmCountry==null) {
                                        Log.e("ChannelCountries", "Country null (ID = "+channelCont.getCountry_id()+")");
                                    }

                                }
                            }

                        }
                    }
                });

            }
        } else {
            Log.e("ChannelCountries", "null");
        }
    }

    @Override
    public void savePurposeCountries(final List<CountryPurpose> countryPurposes) {
        if (countryPurposes != null) {
            if (countryPurposes.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<countryPurposes.size(); i++){

                            if (countryPurposes.get(i).getIs_updated() == 0 && countryPurposes.get(i).getIs_deleted() == 0) {

                                CountryPurpose purposeCont = countryPurposes.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, purposeCont.getCountry_id()+"").findFirst();
                                PurposeTable realmPurpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeCont.getPurpose_id()+"").findFirst();

                                if(realmPurpose!=null && realmCountry!=null){
                                    realmCountry.getPurposes().add(realmPurpose);
                                    realm.copyToRealmOrUpdate(realmCountry);
                                    realmPurpose.getCountries().add(realmCountry);
                                    realm.copyToRealmOrUpdate(realmPurpose);
                                }else{
                                    if(realmPurpose==null){
                                        Log.e("PurposeCountries", "Purpose null (ID = "+purposeCont.getPurpose_id()+")");
                                    }

                                    if(realmCountry==null) {
                                        Log.e("PurposeCountries", "Country null (ID = "+purposeCont.getCountry_id()+")");
                                    }
                                }

                            } else if (countryPurposes.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                CountryPurpose purposeCont = countryPurposes.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, purposeCont.getCountry_id()+"").findFirst();
                                PurposeTable realmPurpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeCont.getPurpose_id()+"").findFirst();

                                if(realmPurpose!=null && realmCountry!=null){

                                    for(int j=0; j<realmCountry.getPurposes().size(); j++){
                                        if(realmCountry.getPurposes().get(j).getId().equals(purposeCont.getPurpose_id()+"")){
                                            realmCountry.getPurposes().remove(realmCountry.getPurposes().get(j));
                                            realm.copyToRealmOrUpdate(realmCountry);
                                        }
                                    }

                                    for(int j=0; j<realmPurpose.getCountries().size(); j++){
                                        if(realmPurpose.getCountries().get(j).getId().equals(purposeCont.getCountry_id()+"")){
                                            realmPurpose.getCountries().remove(realmPurpose.getCountries().get(j));
                                            realm.copyToRealmOrUpdate(realmPurpose);
                                        }
                                    }

                                }else{

                                    if(realmPurpose==null) {
                                        Log.e("PurposeCountries", "Purpose null (ID = "+purposeCont.getPurpose_id()+")");
                                    }

                                    if(realmCountry==null) {
                                        Log.e("PurposeCountries", "Country null (ID = "+purposeCont.getCountry_id()+")");
                                    }

                                }

                            } else if (countryPurposes.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                CountryPurpose purposeCont = countryPurposes.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, purposeCont.getCountry_id()+"").findFirst();
                                PurposeTable realmPurpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeCont.getPurpose_id()+"").findFirst();

                                if(realmPurpose!=null && realmCountry!=null){
                                    realmCountry.getPurposes().add(realmPurpose);
                                    realm.copyToRealmOrUpdate(realmCountry);
                                    realmPurpose.getCountries().add(realmCountry);
                                    realm.copyToRealmOrUpdate(realmPurpose);
                                }else{
                                    if(realmPurpose==null){
                                        Log.e("PurposeCountries", "Purpose null (ID = "+purposeCont.getPurpose_id()+")");
                                    }

                                    if(realmCountry==null) {
                                        Log.e("PurposeCountries", "Country null (ID = "+purposeCont.getCountry_id()+")");
                                    }
                                }

                            }


                        }
                    }
                });

            }
        } else {
            Log.e("PurposeCountries", "null");
        }
    }


    @Override
    public void saveCountriesProtocol(final List<CountryProtocol> countryProtocols) {
        if (countryProtocols != null) {
            if (countryProtocols.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<countryProtocols.size(); i++){

                            if (countryProtocols.get(i).getIs_updated() == 0 && countryProtocols.get(i).getIs_deleted() == 0) {

                                CountryProtocol protocolCont = countryProtocols.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, protocolCont.getCountry_id()+"").findFirst();
                                ProtocolTable realmProtocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolCont.getProtocol_id()+"").findFirst();

                                if(realmProtocol!=null && realmCountry!=null){
                                    realmCountry.getProtocols().add(realmProtocol);
                                    realm.copyToRealmOrUpdate(realmCountry);
                                    realmProtocol.getCountries().add(realmCountry);
                                    realm.copyToRealmOrUpdate(realmProtocol);
                                }else{

                                    if(realmProtocol==null) {
                                        Log.e("CountriesProtocol", "Protocol null (ID = "+protocolCont.getProtocol_id()+")");
                                    }

                                    if(realmCountry==null) {
                                        Log.e("CountriesProtocol", "Country null (ID = "+protocolCont.getCountry_id()+")");
                                    }

                                }

                            } else if (countryProtocols.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                CountryProtocol protocolCont = countryProtocols.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, protocolCont.getCountry_id()+"").findFirst();
                                ProtocolTable realmProtocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolCont.getProtocol_id()+"").findFirst();

                                if(realmProtocol!=null && realmCountry!=null){

                                    for(int j=0; j<realmCountry.getProtocols().size(); j++){
                                        if(realmCountry.getProtocols().get(j).getId().equals(protocolCont.getProtocol_id()+"")){
                                            realmCountry.getProtocols().remove(realmCountry.getProtocols().get(j));
                                            realm.copyToRealmOrUpdate(realmCountry);
                                        }
                                    }

                                    for(int j=0; j<realmProtocol.getCountries().size(); j++){
                                        if(realmProtocol.getCountries().get(j).getId().equals(protocolCont.getCountry_id()+"")){
                                            realmProtocol.getCountries().remove(realmProtocol.getCountries().get(j));
                                            realm.copyToRealmOrUpdate(realmProtocol);
                                        }
                                    }

                                }else{

                                    if(realmProtocol==null) {
                                        Log.e("CountriesProtocol", "Protocol null (ID = "+protocolCont.getProtocol_id()+")");
                                    }

                                    if(realmCountry==null) {
                                        Log.e("CountriesProtocol", "Country null (ID = "+protocolCont.getCountry_id()+")");
                                    }

                                }

                            } else if (countryProtocols.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                CountryProtocol protocolCont = countryProtocols.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, protocolCont.getCountry_id()+"").findFirst();
                                ProtocolTable realmProtocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolCont.getProtocol_id()+"").findFirst();

                                if(realmProtocol!=null && realmCountry!=null){
                                    realmCountry.getProtocols().add(realmProtocol);
                                    realm.copyToRealmOrUpdate(realmCountry);
                                    realmProtocol.getCountries().add(realmCountry);
                                    realm.copyToRealmOrUpdate(realmProtocol);
                                }else{

                                    if(realmProtocol==null) {
                                        Log.e("CountriesProtocol", "Protocol null (ID = "+protocolCont.getProtocol_id()+")");
                                    }

                                    if(realmCountry==null) {
                                        Log.e("CountriesProtocol", "Country null (ID = "+protocolCont.getCountry_id()+")");
                                    }

                                }

                            }


                        }
                    }
                });

            }
        } else {
            Log.e("CountriesProtocol", "null");
        }
    }

    @Override
    public void saveCitiesProtocol(final List<CityProtocol> cityProtocols) {
        if (cityProtocols != null) {
            if (cityProtocols.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<cityProtocols.size(); i++){

                            if (cityProtocols.get(i).getIs_updated() == 0 && cityProtocols.get(i).getIs_deleted() == 0) {

                                CityProtocol citiesProtocol = cityProtocols.get(i);
                                CitiesTable realmCities = realm.where(CitiesTable.class).equalTo(RealmTable.ID, citiesProtocol.getCity_id()+"").findFirst();
                                ProtocolTable realmProtocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, citiesProtocol.getProtocol_id()+"").findFirst();

                                if(realmProtocol!=null && realmCities!=null){
                                    realmCities.getProtocols().add(realmProtocol);
                                    realm.copyToRealmOrUpdate(realmCities);
                                    realmProtocol.getCities().add(realmCities);
                                    realm.copyToRealmOrUpdate(realmProtocol);
                                }else{

                                    if(realmProtocol==null) {
                                        Log.e("CitiesProtocol", "Protocol null (ID = "+citiesProtocol.getProtocol_id()+")");
                                    }

                                    if(realmCities==null){
                                        Log.e("CitiesProtocol", "City null (ID = "+citiesProtocol.getCity_id()+")");
                                    }


                                }

                            } else if (cityProtocols.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                CityProtocol citiesProtocol = cityProtocols.get(i);
                                CitiesTable realmCities = realm.where(CitiesTable.class).equalTo(RealmTable.ID, citiesProtocol.getCity_id()+"").findFirst();
                                ProtocolTable realmProtocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, citiesProtocol.getProtocol_id()+"").findFirst();

                                if(realmProtocol!=null && realmCities!=null){

                                    for(int j=0; j<realmCities.getProtocols().size(); j++){
                                        if(realmCities.getProtocols().get(j).getId().equals(citiesProtocol.getProtocol_id()+"")){
                                            realmCities.getProtocols().remove(realmCities.getProtocols().get(j));
                                            realm.copyToRealmOrUpdate(realmCities);
                                        }
                                    }

                                    for(int j=0; j<realmProtocol.getCities().size(); j++){
                                        if(realmProtocol.getCities().get(j).getId().equals(citiesProtocol.getCity_id()+"")){
                                            realmProtocol.getCities().remove(realmProtocol.getCities().get(j));
                                            realm.copyToRealmOrUpdate(realmProtocol);
                                        }
                                    }

                                }else{

                                    if(realmProtocol==null) {
                                        Log.e("CitiesProtocol", "Protocol null (ID = "+citiesProtocol.getProtocol_id()+")");
                                    }

                                    if(realmCities==null){
                                        Log.e("CitiesProtocol", "City null (ID = "+citiesProtocol.getCity_id()+")");
                                    }

                                }

                            } else if (cityProtocols.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                CityProtocol citiesProtocol = cityProtocols.get(i);
                                CitiesTable realmCities = realm.where(CitiesTable.class).equalTo(RealmTable.ID, citiesProtocol.getCity_id()+"").findFirst();
                                ProtocolTable realmProtocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, citiesProtocol.getProtocol_id()+"").findFirst();

                                if(realmProtocol!=null && realmCities!=null){
                                    realmCities.getProtocols().add(realmProtocol);
                                    realm.copyToRealmOrUpdate(realmCities);
                                    realmProtocol.getCities().add(realmCities);
                                    realm.copyToRealmOrUpdate(realmProtocol);
                                }else{

                                    if(realmProtocol==null) {
                                        Log.e("CitiesProtocol", "Protocol null (ID = "+citiesProtocol.getProtocol_id()+")");
                                    }

                                    if(realmCities==null){
                                        Log.e("CitiesProtocol", "City null (ID = "+citiesProtocol.getCity_id()+")");
                                    }


                                }

                            }


                        }
                    }
                });

            }
        } else {
            Log.e("CitiesProtocol", "null");
        }
    }

    @Override
    public void saveCountriesAdvanceFeature(final List<CountryAdvanceFeature> countryAdvanceFeatures) {
        if (countryAdvanceFeatures != null) {
            if (countryAdvanceFeatures.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<countryAdvanceFeatures.size(); i++){

                            if (countryAdvanceFeatures.get(i).getIs_updated() == 0 && countryAdvanceFeatures.get(i).getIs_deleted() == 0) {

                                CountryAdvanceFeature advanceFeatureCont = countryAdvanceFeatures.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getCountry_id()+"").findFirst();
                                AdvanceFeatureTable realmAdvanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getAdvance_feature_id()+"").findFirst();

                                if(realmAdvanceFeature!=null && realmCountry!=null){
                                    realmCountry.getAdvanceFeatures().add(realmAdvanceFeature);
                                    realm.copyToRealmOrUpdate(realmCountry);
                                    realmAdvanceFeature.getCountries().add(realmCountry);
                                    realm.copyToRealmOrUpdate(realmAdvanceFeature);
                                }else{
                                    if(realmCountry==null) {
                                        Log.e("AdvanceFeatureCountries", "Country null (ID = "+advanceFeatureCont.getCountry_id()+")");
                                    }

                                    if(realmAdvanceFeature==null){
                                        Log.e("AdvanceFeatureCountries", "AdvanceFeature null (ID = "+advanceFeatureCont.getAdvance_feature_id()+")");
                                    }
                                }

                            } else if (countryAdvanceFeatures.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                CountryAdvanceFeature advanceFeatureCont = countryAdvanceFeatures.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getCountry_id()+"").findFirst();
                                AdvanceFeatureTable realmAdvanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getAdvance_feature_id()+"").findFirst();

                                if(realmAdvanceFeature!=null && realmCountry!=null){

                                    for(int j=0; j<realmAdvanceFeature.getCountries().size(); j++){
                                        if(realmAdvanceFeature.getCountries().get(j).getId().equals(advanceFeatureCont.getCountry_id()+"")){
                                            realmAdvanceFeature.getCountries().remove(realmAdvanceFeature.getCountries().get(j));
                                            realm.copyToRealmOrUpdate(realmAdvanceFeature);
                                        }
                                    }

                                    for(int j=0; j<realmCountry.getAdvanceFeatures().size(); j++){
                                        if(realmCountry.getAdvanceFeatures().get(j).getId().equals(advanceFeatureCont.getAdvance_feature_id()+"")){
                                            realmCountry.getAdvanceFeatures().remove(realmCountry.getAdvanceFeatures().get(j));
                                            realm.copyToRealmOrUpdate(realmCountry);
                                        }
                                    }

                                }else{

                                    if(realmCountry==null) {
                                        Log.e("AdvanceFeatureCountries", "Country null (ID = "+advanceFeatureCont.getCountry_id()+")");
                                    }

                                    if(realmAdvanceFeature==null){
                                        Log.e("AdvanceFeatureCountries", "AdvanceFeature null (ID = "+advanceFeatureCont.getAdvance_feature_id()+")");
                                    }

                                }

                            } else if (countryAdvanceFeatures.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                CountryAdvanceFeature advanceFeatureCont = countryAdvanceFeatures.get(i);
                                CountriesTable realmCountry = realm.where(CountriesTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getCountry_id()+"").findFirst();
                                AdvanceFeatureTable realmAdvanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getAdvance_feature_id()+"").findFirst();

                                if(realmAdvanceFeature!=null && realmCountry!=null){
                                    realmCountry.getAdvanceFeatures().add(realmAdvanceFeature);
                                    realm.copyToRealmOrUpdate(realmCountry);
                                    realmAdvanceFeature.getCountries().add(realmCountry);
                                    realm.copyToRealmOrUpdate(realmAdvanceFeature);
                                }else{
                                    if(realmCountry==null) {
                                        Log.e("AdvanceFeatureCountries", "Country null (ID = "+advanceFeatureCont.getCountry_id()+")");
                                    }

                                    if(realmAdvanceFeature==null){
                                        Log.e("AdvanceFeatureCountries", "AdvanceFeature null (ID = "+advanceFeatureCont.getAdvance_feature_id()+")");
                                    }
                                }

                            }




                        }
                    }
                });

            }
        } else {
            Log.e("AdvanceFeatureCountries", "null");
        }
    }

    @Override
    public void savePurposeAdvanceFeature(final List<CountryAdvanceFeature> purposesAdvanceFeatures) {
        if (purposesAdvanceFeatures != null) {
            if (purposesAdvanceFeatures.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<purposesAdvanceFeatures.size(); i++){

                            if (purposesAdvanceFeatures.get(i).getIs_updated() == 0 && purposesAdvanceFeatures.get(i).getIs_deleted() == 0) {

                                CountryAdvanceFeature advanceFeatureCont = purposesAdvanceFeatures.get(i);
                                PurposeTable realmPurpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getPurpose_id()+"").findFirst();
                                AdvanceFeatureTable realmAdvanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getAdvance_feature_id()+"").findFirst();

                                if(realmAdvanceFeature!=null && realmPurpose!=null){
                                    realmPurpose.getAdvanceFeatures().add(realmAdvanceFeature);
                                    realm.copyToRealmOrUpdate(realmPurpose);
                                    realmAdvanceFeature.getPurposes().add(realmPurpose);
                                    realm.copyToRealmOrUpdate(realmAdvanceFeature);
                                }else{
                                    if(realmPurpose==null) {
                                        Log.e("AdvanceFeaturePurposes", "Purpose null (ID = "+advanceFeatureCont.getPurpose_id()+")");
                                    }

                                    if(realmAdvanceFeature==null){
                                        Log.e("AdvanceFeaturePurposes", "AdvanceFeature null (ID = "+advanceFeatureCont.getAdvance_feature_id()+")");
                                    }
                                }

                            } else if (purposesAdvanceFeatures.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                CountryAdvanceFeature advanceFeatureCont = purposesAdvanceFeatures.get(i);
                                PurposeTable realmPurpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getPurpose_id()+"").findFirst();
                                AdvanceFeatureTable realmAdvanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getAdvance_feature_id()+"").findFirst();

                                if(realmAdvanceFeature!=null && realmPurpose!=null){

                                    for(int j=0; j<realmAdvanceFeature.getPurposes().size(); j++){
                                        if(realmAdvanceFeature.getPurposes().get(j).getId().equals(advanceFeatureCont.getPurpose_id()+"")){
                                            realmAdvanceFeature.getPurposes().remove(realmAdvanceFeature.getPurposes().get(j));
                                            realm.copyToRealmOrUpdate(realmAdvanceFeature);
                                        }
                                    }

                                    for(int j=0; j<realmPurpose.getAdvanceFeatures().size(); j++){
                                        if(realmPurpose.getAdvanceFeatures().get(j).getId().equals(advanceFeatureCont.getAdvance_feature_id()+"")){
                                            realmPurpose.getAdvanceFeatures().remove(realmPurpose.getAdvanceFeatures().get(j));
                                            realm.copyToRealmOrUpdate(realmPurpose);
                                        }
                                    }

                                }else{

                                    if(realmPurpose==null) {
                                        Log.e("AdvanceFeaturePurposes", "Purpose null (ID = "+advanceFeatureCont.getPurpose_id()+")");
                                    }

                                    if(realmAdvanceFeature==null){
                                        Log.e("AdvanceFeaturePurposes", "AdvanceFeature null (ID = "+advanceFeatureCont.getAdvance_feature_id()+")");
                                    }

                                }

                            } else if (purposesAdvanceFeatures.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                CountryAdvanceFeature advanceFeatureCont = purposesAdvanceFeatures.get(i);
                                PurposeTable realmPurpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getPurpose_id()+"").findFirst();
                                AdvanceFeatureTable realmAdvanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureCont.getAdvance_feature_id()+"").findFirst();

                                if(realmAdvanceFeature!=null && realmPurpose!=null){
                                    realmPurpose.getAdvanceFeatures().add(realmAdvanceFeature);
                                    realm.copyToRealmOrUpdate(realmPurpose);
                                    realmAdvanceFeature.getPurposes().add(realmPurpose);
                                    realm.copyToRealmOrUpdate(realmAdvanceFeature);
                                }else{
                                    if(realmPurpose==null) {
                                        Log.e("AdvanceFeaturePurposes", "Purpose null (ID = "+advanceFeatureCont.getPurpose_id()+")");
                                    }

                                    if(realmAdvanceFeature==null){
                                        Log.e("AdvanceFeaturePurposes", "AdvanceFeature null (ID = "+advanceFeatureCont.getAdvance_feature_id()+")");
                                    }
                                }

                            }

                        }
                    }
                });

            }
        } else {
            Log.e("AdvanceFeaturePurposes", "null");
        }
    }

    @Override
    public void saveAllFailovers(FailoverModel failoverModel) {

        try{
            saveFailovers(failoverModel.getBody().getFailovers());
        }catch (Exception ex){}

        try{
            saveCountryFailovers(failoverModel.getBody().getCountry_failovers());
        }catch (Exception ex){}

        try{
            saveCityFailovers(failoverModel.getBody().getCity_failovers());
        }catch (Exception ex){}

        try{
            saveAdvanceFeatureFailovers(failoverModel.getBody().getAvf_failovers());
        }catch (Exception ex){}

        try{
            savePurposeFailovers(failoverModel.getBody().getPurpose_failovers());
        }catch (Exception ex){}

        try{
            saveProtocolFailovers(failoverModel.getBody().getProtocols_failovers());
        }catch (Exception ex){}


    }

    @Override
    public void saveFailovers(final List<Failover> failovers) {
        if (failovers != null) {
            if (failovers.size() > 0) {
                for(int i =0; i<failovers.size(); i++){

                    if (failovers.get(i).getIs_updated() == 0 && failovers.get(i).getIs_deleted() == 0) {

                        Failover failover = failovers.get(i);
                        FailoversTable failoversTable = new FailoversTable();

                        failoversTable.setId(failover.getFailover_id()+"");
                        failoversTable.setFailover_id(failover.getFailover_id()+"");
                        failoversTable.setFailover(failover.getFailover());

                        FailoversRepository failoversRepository = new FailoversRepository();
                        failoversRepository.addFailover(failoversTable, null);

                    } else if (failovers.get(i).getIs_deleted() == 1) {
                        Log.e("delete", "delete");
                        FailoversRepository failoversRepository = new FailoversRepository();
                        failoversRepository.deleteFailoverById(failovers.get(i).getFailover_id()+"", null);
                    } else if (failovers.get(i).getIs_updated() == 1) {
                        Log.e("update", "update");
                        final int finalI = i;
                        realm.executeTransaction(new Realm.Transaction() {
                            public void execute(Realm realm) {
                                FailoversTable failoverTable = realm.where(FailoversTable.class).equalTo(RealmTable.ID, failovers.get(finalI).getFailover_id()+"").findFirst();
                                Failover failover = failovers.get(finalI);

                                failoverTable.setId(failover.getFailover_id()+"");
                                failoverTable.setFailover_id(failover.getFailover_id()+"");
                                failoverTable.setFailover(failover.getFailover());

                                realm.copyToRealmOrUpdate(failoverTable);
                            }
                        });
                    }
                }
            }
        } else {
            Log.e("getFailover", "null");
        }
    }


    @Override
    public void saveCountryFailovers(final List<CountryFailover> countryFailovers) {
        if (countryFailovers != null) {
            if (countryFailovers.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<countryFailovers.size(); i++){

                            if (countryFailovers.get(i).getIs_updated() == 0 && countryFailovers.get(i).getIs_deleted() == 0) {

                                CountryFailover countryFailover = countryFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, countryFailover.getFailover_id()+"").findFirst();
                                CountriesTable realmCountries = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryFailover.getCountry_id()+"").findFirst();

                                if(realmCountries!=null && realmFailover!=null){
                                    realmFailover.getCountries().add(realmCountries);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmCountries.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmCountries);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("CountryFailover", "Failover null (ID = "+countryFailover.getFailover_id()+")");
                                    }

                                    if(realmCountries==null){
                                        Log.e("CountryFailover", "Country null (ID = "+countryFailover.getCountry_id()+")");
                                    }
                                }

                            } else if (countryFailovers.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                CountryFailover countryFailover = countryFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, countryFailover.getFailover_id()+"").findFirst();
                                CountriesTable realmCountries = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryFailover.getCountry_id()+"").findFirst();

                                if(realmFailover!=null && realmCountries!=null){

                                    for(int j=0; j<realmCountries.getFailovers().size(); j++){
                                        if(realmCountries.getFailovers().get(j).getId().equals(countryFailover.getFailover_id()+"")){
                                            realmCountries.getFailovers().remove(realmCountries.getFailovers().get(j));
                                            realm.copyToRealmOrUpdate(realmCountries);
                                        }
                                    }

                                    for(int j=0; j<realmFailover.getCountries().size(); j++){
                                        if(realmFailover.getCountries().get(j).getId().equals(countryFailover.getCountry_id()+"")){
                                            realmFailover.getCountries().remove(realmFailover.getCountries().get(j));
                                            realm.copyToRealmOrUpdate(realmFailover);
                                        }
                                    }

                                }else{

                                    if(realmFailover==null) {
                                        Log.e("CountryFailover", "Failover null (ID = "+countryFailover.getFailover_id()+")");
                                    }

                                    if(realmCountries==null){
                                        Log.e("CountryFailover", "Countries null (ID = "+countryFailover.getCountry_id()+")");
                                    }

                                }

                            } else if (countryFailovers.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                CountryFailover countryFailover = countryFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, countryFailover.getFailover_id()+"").findFirst();
                                CountriesTable realmCountries = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryFailover.getCountry_id()+"").findFirst();

                                if(realmCountries!=null && realmFailover!=null){
                                    realmFailover.getCountries().add(realmCountries);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmCountries.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmCountries);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("CountryFailover", "Failover null (ID = "+countryFailover.getFailover_id()+")");
                                    }

                                    if(realmCountries==null){
                                        Log.e("CountryFailover", "Country null (ID = "+countryFailover.getCountry_id()+")");
                                    }
                                }

                            }

                        }
                    }
                });

            }
        } else {
            Log.e("CountryFailover", "null");
        }
    }

    @Override
    public void saveCityFailovers(final List<CityFailover> cityFailovers) {
        if (cityFailovers != null) {
            if (cityFailovers.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<cityFailovers.size(); i++){

                            if (cityFailovers.get(i).getIs_updated() == 0 && cityFailovers.get(i).getIs_deleted() == 0) {

                                CityFailover cityFailover = cityFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, cityFailover.getFailover_id()+"").findFirst();
                                CitiesTable realmCities = realm.where(CitiesTable.class).equalTo(RealmTable.ID, cityFailover.getCity_id()+"").findFirst();

                                if(realmCities!=null && realmFailover!=null){
                                    realmFailover.getCities().add(realmCities);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmCities.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmCities);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("CityFailover", "Failover null (ID = "+cityFailover.getFailover_id()+")");
                                    }

                                    if(realmCities==null){
                                        Log.e("CityFailover", "City null (ID = "+cityFailover.getCity_id()+")");
                                    }
                                }

                            } else if (cityFailovers.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                CityFailover cityFailover = cityFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, cityFailover.getFailover_id()+"").findFirst();
                                CitiesTable realmCities = realm.where(CitiesTable.class).equalTo(RealmTable.ID, cityFailover.getCity_id()+"").findFirst();

                                if(realmFailover!=null && realmCities!=null){

                                    for(int j=0; j<realmCities.getFailovers().size(); j++){
                                        if(realmCities.getFailovers().get(j).getId().equals(cityFailover.getFailover_id()+"")){
                                            realmCities.getFailovers().remove(realmCities.getFailovers().get(j));
                                            realm.copyToRealmOrUpdate(realmCities);
                                        }
                                    }

                                    for(int j=0; j<realmFailover.getCities().size(); j++){
                                        if(realmFailover.getCities().get(j).getId().equals(cityFailover.getCity_id()+"")){
                                            realmFailover.getCities().remove(realmFailover.getCities().get(j));
                                            realm.copyToRealmOrUpdate(realmFailover);
                                        }
                                    }

                                }else{

                                    if(realmFailover==null) {
                                        Log.e("CityFailover", "Failover null (ID = "+cityFailover.getFailover_id()+")");
                                    }

                                    if(realmCities==null){
                                        Log.e("CityFailover", "City null (ID = "+cityFailover.getCity_id()+")");
                                    }

                                }

                            } else if (cityFailovers.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                CityFailover cityFailover = cityFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, cityFailover.getFailover_id()+"").findFirst();
                                CitiesTable realmCities = realm.where(CitiesTable.class).equalTo(RealmTable.ID, cityFailover.getCity_id()+"").findFirst();

                                if(realmCities!=null && realmFailover!=null){
                                    realmFailover.getCities().add(realmCities);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmCities.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmCities);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("CityFailover", "Failover null (ID = "+cityFailover.getFailover_id()+")");
                                    }

                                    if(realmCities==null){
                                        Log.e("CityFailover", "City null (ID = "+cityFailover.getCity_id()+")");
                                    }
                                }

                            }

                        }
                    }
                });

            }
        } else {
            Log.e("CityFailover", "null");
        }
    }

    @Override
    public void saveAdvanceFeatureFailovers(final List<AvfFailover> advanceFeatureFailovers) {
        if (advanceFeatureFailovers != null) {
            if (advanceFeatureFailovers.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<advanceFeatureFailovers.size(); i++){

                            if (advanceFeatureFailovers.get(i).getIs_updated() == 0 && advanceFeatureFailovers.get(i).getIs_deleted() == 0) {

                                AvfFailover avfFailover = advanceFeatureFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, avfFailover.getFailover_id()+"").findFirst();
                                AdvanceFeatureTable realmAdvanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, avfFailover.getAdvance_feature_id()+"").findFirst();

                                if(realmAdvanceFeature!=null && realmFailover!=null){
                                    realmFailover.getAdvanceFeatures().add(realmAdvanceFeature);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmAdvanceFeature.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmAdvanceFeature);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("AvfFailover", "Failover null (ID = "+avfFailover.getFailover_id()+")");
                                    }

                                    if(realmAdvanceFeature==null){
                                        Log.e("AvfFailover", "AdvanceFeature null (ID = "+avfFailover.getAdvance_feature_id()+")");
                                    }
                                }

                            } else if (advanceFeatureFailovers.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                AvfFailover avfFailover = advanceFeatureFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, avfFailover.getFailover_id()+"").findFirst();
                                CitiesTable realmAdvanceFeature = realm.where(CitiesTable.class).equalTo(RealmTable.ID, avfFailover.getAdvance_feature_id()+"").findFirst();

                                if(realmFailover!=null && realmAdvanceFeature!=null){

                                    for(int j=0; j<realmAdvanceFeature.getFailovers().size(); j++){
                                        if(realmAdvanceFeature.getFailovers().get(j).getId().equals(avfFailover.getFailover_id()+"")){
                                            realmAdvanceFeature.getFailovers().remove(realmAdvanceFeature.getFailovers().get(j));
                                            realm.copyToRealmOrUpdate(realmAdvanceFeature);
                                        }
                                    }

                                    for(int j=0; j<realmFailover.getAdvanceFeatures().size(); j++){
                                        if(realmFailover.getAdvanceFeatures().get(j).getId().equals(avfFailover.getAdvance_feature_id()+"")){
                                            realmFailover.getAdvanceFeatures().remove(realmFailover.getAdvanceFeatures().get(j));
                                            realm.copyToRealmOrUpdate(realmFailover);
                                        }
                                    }

                                }else{

                                    if(realmFailover==null) {
                                        Log.e("AvfFailover", "Failover null (ID = "+avfFailover.getFailover_id()+")");
                                    }

                                    if(realmAdvanceFeature==null){
                                        Log.e("AvfFailover", "AdvanceFeature null (ID = "+avfFailover.getAdvance_feature_id()+")");
                                    }

                                }

                            } else if (advanceFeatureFailovers.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                AvfFailover avfFailover = advanceFeatureFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, avfFailover.getFailover_id()+"").findFirst();
                                AdvanceFeatureTable realmAdvanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, avfFailover.getAdvance_feature_id()+"").findFirst();

                                if(realmAdvanceFeature!=null && realmFailover!=null){
                                    realmFailover.getAdvanceFeatures().add(realmAdvanceFeature);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmAdvanceFeature.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmAdvanceFeature);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("AvfFailover", "Failover null (ID = "+avfFailover.getFailover_id()+")");
                                    }

                                    if(realmAdvanceFeature==null){
                                        Log.e("AvfFailover", "AdvanceFeature null (ID = "+avfFailover.getAdvance_feature_id()+")");
                                    }
                                }

                            }

                        }
                    }
                });

            }
        } else {
            Log.e("AvfFailover", "null");
        }
    }

    @Override
    public void savePurposeFailovers(final List<PurposeFailover> purposeFailovers) {
        if (purposeFailovers != null) {
            if (purposeFailovers.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<purposeFailovers.size(); i++){

                            if (purposeFailovers.get(i).getIs_updated() == 0 && purposeFailovers.get(i).getIs_deleted() == 0) {

                                PurposeFailover purposeFailover = purposeFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, purposeFailover.getFailover_id()+"").findFirst();
                                PurposeTable realmPurpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeFailover.getPurpose_id()+"").findFirst();

                                if(realmPurpose!=null && realmFailover!=null){
                                    realmFailover.getPurposes().add(realmPurpose);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmPurpose.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmPurpose);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("PurposeFailover", "Failover null (ID = "+purposeFailover.getFailover_id()+")");
                                    }

                                    if(realmPurpose==null){
                                        Log.e("PurposeFailover", "Purpose null (ID = "+purposeFailover.getPurpose_id()+")");
                                    }
                                }

                            } else if (purposeFailovers.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                PurposeFailover purposeFailover = purposeFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, purposeFailover.getFailover_id()+"").findFirst();
                                PurposeTable realmPurpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeFailover.getPurpose_id()+"").findFirst();

                                if(realmFailover!=null && realmPurpose!=null){

                                    for(int j=0; j<realmPurpose.getFailovers().size(); j++){
                                        if(realmPurpose.getFailovers().get(j).getId().equals(purposeFailover.getFailover_id()+"")){
                                            realmPurpose.getFailovers().remove(realmPurpose.getFailovers().get(j));
                                            realm.copyToRealmOrUpdate(realmPurpose);
                                        }
                                    }

                                    for(int j=0; j<realmFailover.getPurposes().size(); j++){
                                        if(realmFailover.getPurposes().get(j).getId().equals(purposeFailover.getPurpose_id()+"")){
                                            realmFailover.getPurposes().remove(realmFailover.getPurposes().get(j));
                                            realm.copyToRealmOrUpdate(realmFailover);
                                        }
                                    }

                                }else{

                                    if(realmFailover==null) {
                                        Log.e("PurposeFailover", "Failover null (ID = "+purposeFailover.getFailover_id()+")");
                                    }

                                    if(realmPurpose==null){
                                        Log.e("PurposeFailover", "Purpose null (ID = "+purposeFailover.getPurpose_id()+")");
                                    }

                                }

                            } else if (purposeFailovers.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                PurposeFailover purposeFailover = purposeFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, purposeFailover.getFailover_id()+"").findFirst();
                                PurposeTable realmPurpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeFailover.getPurpose_id()+"").findFirst();

                                if(realmPurpose!=null && realmFailover!=null){
                                    realmFailover.getPurposes().add(realmPurpose);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmPurpose.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmPurpose);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("PurposeFailover", "Failover null (ID = "+purposeFailover.getFailover_id()+")");
                                    }

                                    if(realmPurpose==null){
                                        Log.e("PurposeFailover", "Purpose null (ID = "+purposeFailover.getPurpose_id()+")");
                                    }
                                }

                            }

                        }
                    }
                });

            }
        } else {
            Log.e("PurposeFailover", "null");
        }
    }

    @Override
    public void saveProtocolFailovers(final List<ProtocolsFailover> protocolFailovers) {
        if (protocolFailovers != null) {
            if (protocolFailovers.size() > 0)
            {
                realm.executeTransaction(new Realm.Transaction() {
                    public void execute(Realm realm) {
                        for(int i =0; i<protocolFailovers.size(); i++){

                            if (protocolFailovers.get(i).getIs_updated() == 0 && protocolFailovers.get(i).getIs_deleted() == 0) {

                                ProtocolsFailover protocolsFailover = protocolFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, protocolsFailover.getFailover_id()+"").findFirst();
                                ProtocolTable realmProtocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolsFailover.getProtocol_id()+"").findFirst();

                                if(realmProtocol!=null && realmFailover!=null){
                                    realmFailover.getProtocols().add(realmProtocol);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmProtocol.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmProtocol);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("ProtocolsFailover", "Failover null (ID = "+protocolsFailover.getFailover_id()+")");
                                    }

                                    if(realmProtocol==null){
                                        Log.e("ProtocolsFailover", "Protocol null (ID = "+protocolsFailover.getProtocol_id()+")");
                                    }
                                }

                            } else if (protocolFailovers.get(i).getIs_deleted() == 1) {
                                Log.e("delete", "delete");

                                ProtocolsFailover protocolsFailover = protocolFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, protocolsFailover.getFailover_id()+"").findFirst();
                                ProtocolTable realmProtocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolsFailover.getProtocol_id()+"").findFirst();

                                if(realmFailover!=null && realmProtocol!=null){

                                    for(int j=0; j<realmProtocol.getFailovers().size(); j++){
                                        if(realmProtocol.getFailovers().get(j).getId().equals(protocolsFailover.getFailover_id()+"")){
                                            realmProtocol.getFailovers().remove(realmProtocol.getFailovers().get(j));
                                            realm.copyToRealmOrUpdate(realmProtocol);
                                        }
                                    }

                                    for(int j=0; j<realmFailover.getProtocols().size(); j++){
                                        if(realmFailover.getProtocols().get(j).getId().equals(protocolsFailover.getProtocol_id()+"")){
                                            realmFailover.getProtocols().remove(realmFailover.getProtocols().get(j));
                                            realm.copyToRealmOrUpdate(realmFailover);
                                        }
                                    }

                                }else{

                                    if(realmFailover==null) {
                                        Log.e("ProtocolsFailover", "Failover null (ID = "+protocolsFailover.getFailover_id()+")");
                                    }

                                    if(realmProtocol==null){
                                        Log.e("ProtocolsFailover", "Protocol null (ID = "+protocolsFailover.getProtocol_id()+")");
                                    }

                                }

                            } else if (protocolFailovers.get(i).getIs_updated() == 1) {
                                Log.e("update", "update");

                                ProtocolsFailover protocolsFailover = protocolFailovers.get(i);
                                FailoversTable realmFailover = realm.where(FailoversTable.class).equalTo(RealmTable.ID, protocolsFailover.getFailover_id()+"").findFirst();
                                ProtocolTable realmProtocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolsFailover.getProtocol_id()+"").findFirst();

                                if(realmProtocol!=null && realmFailover!=null){
                                    realmFailover.getProtocols().add(realmProtocol);
                                    realm.copyToRealmOrUpdate(realmFailover);
                                    realmProtocol.getFailovers().add(realmFailover);
                                    realm.copyToRealmOrUpdate(realmProtocol);
                                }else{
                                    if(realmFailover==null) {
                                        Log.e("ProtocolsFailover", "Failover null (ID = "+protocolsFailover.getFailover_id()+")");
                                    }

                                    if(realmProtocol==null){
                                        Log.e("ProtocolsFailover", "Protocol null (ID = "+protocolsFailover.getProtocol_id()+")");
                                    }
                                }

                            }

                        }
                    }
                });

            }
        } else {
            Log.e("ProtocolsFailover", "null");
        }
    }
}
