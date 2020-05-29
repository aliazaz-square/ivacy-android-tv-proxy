package com.datalayermodule.db.dbModels.channels;

import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.models.Channel;

/**
 * Created by asad on 7/28/17.
 */

interface IChannelsRepository {

    void addChannel(ChannelsTable channel, GeneralCallback<ChannelsTable> callback);

    void deleteChannelById(String Id, GeneralCallback<ChannelsTable> callback);

    void deleteChannelByPosition(int position, RealmResultCallback<ChannelsTable> callback);

    void getChannelById(String id, GeneralCallback<ChannelsTable> callback);

    void getAllChannels(RealmResultCallback<ChannelsTable> callback);

    void addChannelByCountryId(ChannelsTable channel, String countryId, GeneralCallback<ChannelsTable> callback);

    void getAllChannelsByCountryId(String countryId, CollectionCallback<ChannelsTable> callback);

    void addChannelByPurposeId(ChannelsTable channel, String purposeId, GeneralCallback<ChannelsTable> callback);

    void getAllChannelsByPurposeId(String purposeId, CollectionCallback<ChannelsTable> callback);

}
