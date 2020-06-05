package com.datalayermodule.db.dbModels.channels;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.models.Channel;


/**
 * Created by asad on 7/28/17.
 */

interface IChannelsRepository {

    void getChannels(CollectionsCallback<Channel> callback);

}
