package com.datalayermodule.db.dbModels.channels;


import com.datalayermodule.db.RealmTable;
import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmQuery;
import io.realm.RealmResults;

/**
 * Created by asad on 7/28/17.
 */

public class ChannelsRepository implements IChannelsRepository {
    @Override
    public void addChannel(ChannelsTable channel, GeneralCallback<ChannelsTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            ChannelsTable realmObject = realm.createObject(ChannelsTable.class, channel.getId());

            realmObject.setTitle(channel.getTitle());
            realmObject.setRecommend_protocol(channel.getRecommend_protocol());
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(realmObject);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void deleteChannelById(String Id, GeneralCallback<ChannelsTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            ChannelsTable result = realm.where(ChannelsTable.class).equalTo(RealmTable.ID, Id).findFirst();
            result.deleteFromRealm();
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(result);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void deleteChannelByPosition(int position, RealmResultCallback<ChannelsTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            RealmQuery query = realm.where(ChannelsTable.class);
            RealmResults results = query.findAll();
            results.remove(position);
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(results);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void getChannelById(String id, GeneralCallback<ChannelsTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            ChannelsTable region = realm.where(ChannelsTable.class).equalTo(RealmTable.ID, id).findFirst();
            if (callback != null)
                callback.onSuccess(region);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void getAllChannels(RealmResultCallback<ChannelsTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            RealmResults results = realm.where(ChannelsTable.class).findAll();
            if (callback != null)
                callback.onSuccess(results);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void addChannelByCountryId(ChannelsTable channel, String countryId, GeneralCallback<ChannelsTable> callback) {

    }

    @Override
    public void getAllChannelsByCountryId(String countryId, CollectionCallback<ChannelsTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            CountriesTable country = realm.where(CountriesTable.class).equalTo(RealmTable.ID, countryId).findFirst();
            RealmList channels = country.getChannels();
            if (callback != null)
                callback.onSuccess(channels);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

    @Override
    public void addChannelByPurposeId(ChannelsTable channel, String purposeId, GeneralCallback<ChannelsTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            realm.beginTransaction();
            ChannelsTable realmObject = realm.createObject(ChannelsTable.class, channel.getId());

            realmObject.setTitle(channel.getTitle());
            realmObject.setRecommend_protocol(channel.getRecommend_protocol());
            PurposeTable purpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeId).findFirst();
            purpose.getChannels().add(realmObject);
            realm.commitTransaction();
            if (callback != null)
                callback.onSuccess(realmObject);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }
    }

    @Override
    public void getAllChannelsByPurposeId(String purposeId, CollectionCallback<ChannelsTable> callback) {

        Realm realm = null;
        try {
            realm = Realm.getInstance(Realm.getDefaultConfiguration());
            PurposeTable purpose = realm.where(PurposeTable.class).equalTo(RealmTable.ID, purposeId).findFirst();
            RealmList channels = purpose.getChannels();
            if (callback != null)
                callback.onSuccess(channels);
        }catch (Exception ex){
              if(realm!=null) {
                if (realm.isInTransaction()) {
                    realm.cancelTransaction();
                }
            }
        }

    }

}
