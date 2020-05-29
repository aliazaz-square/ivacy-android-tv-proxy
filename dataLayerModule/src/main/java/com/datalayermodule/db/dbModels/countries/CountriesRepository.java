package com.datalayermodule.db.dbModels.countries;

import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureTable;
import com.datalayermodule.db.dbModels.channels.ChannelsTable;
import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;
import com.datalayermodule.db.dbModels.protocol.ProtocolTable;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmQuery;
import io.realm.RealmResults;
import io.realm.Sort;

/**
 * Created by asad on 7/28/17.
 */

public class CountriesRepository implements ICountriesRepository {
    @Override
    public void addCountry(CountriesTable country, GeneralCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CountriesTable realmObject = realm.createObject(CountriesTable.class, country.getId());
            realmObject.setName(country.getName());
            //realmObject.setProtocol(country.getProtocol());
            //realmObject.setDatacenters(country.getDatacenters());
            //realmObject.setFailover(country.getFailover());
            //realmObject.setCity(country.getCity());
            realmObject.setIso_code(country.getIso_code());
            realmObject.setLatitude(country.getLatitude());
            realmObject.setLongitude(country.getLongitude());
            realmObject.setStatus(country.getStatus());
            //realmObject.setPurposes(country.getPurposes());
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(realmObject);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void deleteCountryById(String Id, GeneralCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CountriesTable result = realm.where(CountriesTable.class).equalTo(RealmTable.ID, Id).findFirst();
            result.deleteFromRealm();
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(result);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void deleteCountryByPosition(int position, RealmResultCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            RealmQuery query = realm.where(CountriesTable.class);
            RealmResults results = query.findAll();
            results.remove(position);
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(results);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void getCountryById(String id, GeneralCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CountriesTable country = realm.where(CountriesTable.class).equalTo(RealmTable.ID, id).findFirst();
            if (callback != null)
                callback.onSuccess(country);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void getAllCountries(RealmResultCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(CountriesTable.class).findAll();
            if (callback != null)
                callback.onSuccess(results);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }


    @Override
    public void addCountryByPurposeId(CountriesTable country, String purposeId, GeneralCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CountriesTable realmObject = realm.createObject(CountriesTable.class, country.getId());

            realmObject.setName(country.getName());
            //realmObject.setProtocol(country.getProtocol());
            //realmObject.setDatacenters(country.getDatacenters());
            //realmObject.setFailover(country.getFailover());
            //realmObject.setCity(country.getCity());
            realmObject.setIso_code(country.getIso_code());
            realmObject.setLatitude(country.getLatitude());
            realmObject.setLongitude(country.getLongitude());
            realmObject.setStatus(country.getStatus());
            //realmObject.setPurposes(country.getPurposes());
            PurposeTable purpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeId).findFirst();
            purpose.getCountries().add(realmObject);
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(realmObject);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void getAllCountryByPurposeId(String purposeId, CollectionCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            PurposeTable purpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeId).findFirst();
            RealmList countries = purpose.getCountries();
            if (callback != null)
                callback.onSuccess(countries);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void addCountryByProtocolId(CountriesTable country, String protocolId, GeneralCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CountriesTable realmObject = realm.createObject(CountriesTable.class, country.getId());

            realmObject.setName(country.getName());
            //realmObject.setProtocol(country.getProtocol());
            //realmObject.setDatacenters(country.getDatacenters());
            //realmObject.setFailover(country.getFailover());
            //realmObject.setCity(country.getCity());
            realmObject.setIso_code(country.getIso_code());
            realmObject.setLatitude(country.getLatitude());
            realmObject.setLongitude(country.getLongitude());
            realmObject.setStatus(country.getStatus());
            //realmObject.setPurposes(country.getPurposes());
            ProtocolTable protocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolId).findFirst();
            protocol.getCountries().add(realmObject);
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(realmObject);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllCountryByProtocolId(String protocolId, CollectionCallback<CountriesTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            ProtocolTable protocol = realm.where(ProtocolTable.class).equalTo(RealmTable.ID, protocolId).findFirst();
            RealmList countries = protocol.getCountries();
            if (callback != null)
                callback.onSuccess(countries);
        } catch (Exception e) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void addCountryByChannelId(CountriesTable country, String channelId, GeneralCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CountriesTable realmObject = realm.createObject(CountriesTable.class, country.getId());

            realmObject.setName(country.getName());
            //realmObject.setProtocol(country.getProtocol());
            //realmObject.setDatacenters(country.getDatacenters());
            //realmObject.setFailover(country.getFailover());
            //realmObject.setCity(country.getCity());
            realmObject.setIso_code(country.getIso_code());
            realmObject.setLatitude(country.getLatitude());
            realmObject.setLongitude(country.getLongitude());
            realmObject.setStatus(country.getStatus());
            //realmObject.setPurposes(country.getPurposes());
            ChannelsTable channel = realm.where(ChannelsTable.class).equalTo(RealmTable.ID, channelId).findFirst();
            channel.getCountries().add(realmObject);
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(realmObject);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void getAllCountryByChannelId(String channelId, CollectionCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            ChannelsTable channel = realm.where(ChannelsTable.class).equalTo(RealmTable.ID, channelId).findFirst();
            RealmList countries = channel.getCountries();
            if (callback != null)
                callback.onSuccess(countries);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void addCountryByAdvanceFeatureId(CountriesTable country, String advanceFeatureId, GeneralCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CountriesTable realmObject = realm.createObject(CountriesTable.class, country.getId());

            realmObject.setName(country.getName());
            //realmObject.setProtocol(country.getProtocol());
            //realmObject.setDatacenters(country.getDatacenters());
            //realmObject.setFailover(country.getFailover());
            //realmObject.setCity(country.getCity());
            realmObject.setIso_code(country.getIso_code());
            realmObject.setLatitude(country.getLatitude());
            realmObject.setLongitude(country.getLongitude());
            realmObject.setStatus(country.getStatus());
            //realmObject.setPurposes(country.getPurposes());
            AdvanceFeatureTable advanceFeatureTable = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureId).findFirst();
            advanceFeatureTable.getCountries().add(realmObject);
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(realmObject);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void getAllCountryByAdvanceFeatureId(String advanceFeatureId, CollectionCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            AdvanceFeatureTable advanceFeature = realm.where(AdvanceFeatureTable.class).equalTo(RealmTable.ID, advanceFeatureId).findFirst();
            RealmList countries = advanceFeature.getCountries();
            if (callback != null)
                callback.onSuccess(countries);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }


    @Override
    public void getAllCountryByProtocolAndPurposeId(String protocolId, String purposeId, RealmResultCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            //RealmResults results =
            RealmQuery<CountriesTable> countriesResults = (realm.where(CountriesTable.class)
                    .equalTo("purposes.id", purposeId)
                    .equalTo("protocols.id", protocolId)).distinct(RealmTable.ID);
            if (callback != null)
                callback.onSuccess(countriesResults.findAll());

        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void addCountryByFailoverId(CountriesTable country, String failoverId, GeneralCallback<CountriesTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            CountriesTable realmObject = realm.createObject(CountriesTable.class, country.getId());

            realmObject.setName(country.getName());
            //realmObject.setProtocol(country.getProtocol());
            //realmObject.setDatacenters(country.getDatacenters());
            //realmObject.setFailover(country.getFailover());
            //realmObject.setCity(country.getCity());
            realmObject.setIso_code(country.getIso_code());
            realmObject.setLatitude(country.getLatitude());
            realmObject.setLongitude(country.getLongitude());
            realmObject.setStatus(country.getStatus());
            //realmObject.setPurposes(country.getPurposes());
            FailoversTable failoversTable = realm.where(FailoversTable.class).equalTo(RealmTable.ID, failoverId).findFirst();
            failoversTable.getCountries().add(realmObject);
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(realmObject);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllCountryByFailoverId(String failoverId, CollectionCallback<CountriesTable> callback) {
        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            FailoversTable failoversTable = realm.where(FailoversTable.class).equalTo(RealmTable.ID, failoverId).findFirst();
            RealmList countries = failoversTable.getCountries();
            if (callback != null)
                callback.onSuccess(countries);
        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllCountryByProtocolId(String protocolId, RealmResultCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
           // RealmResults results

            RealmQuery<CountriesTable> countriesTablesResults  = (realm.where(CountriesTable.class)
                    .equalTo("protocols.id", protocolId)).distinct(RealmTable.ID).sort("name");
            if (callback != null)
                callback.onSuccess(countriesTablesResults.findAll());

        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }


    @Override
    public void getAllCountryByAdvanceFeaturePurposeIdProtocolId(String protocolId, String purposeId, RealmResultCallback<CountriesTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
//            RealmResults results = (realm.where(CountriesTable.class)
//                    .equalTo("advanceFeatures.purposes.id", purposeId)
//                    .equalTo("protocols.id", protocolId)).distinct(RealmTable.ID);

            RealmQuery<CountriesTable> countriesTableRealmQuery = (realm.where(CountriesTable.class)
                    .equalTo("advanceFeatures.purposes.id", purposeId)
                    .equalTo("protocols.id", protocolId)).distinct(RealmTable.ID);
            if (callback != null)
                callback.onSuccess(countriesTableRealmQuery.findAll());

        } catch (Exception ex) {
            if (realm != null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

}
