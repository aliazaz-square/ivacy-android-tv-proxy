package com.datalayermodule.db.dbModels.channels;


import android.content.Context;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.models.Channel;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by asad on 7/28/17.
 */

public class ChannelsRepository implements IChannelsRepository {

    Context mContext;

    public ChannelsRepository(Context context) {
        mContext = context;
    }

    @Override
    public void getChannels(CollectionsCallback<Channel> callback) {
        List<Channel> channels = new ArrayList<>();
        callback.onSuccess(channels);
    }


}
