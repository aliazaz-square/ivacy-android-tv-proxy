package com.ivacy.uiTV.channels.channelsbinder;

import android.content.Context;
import android.content.res.Resources;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.channels.ChannelsRepository;
import com.datalayermodule.db.dbModels.channels.ChannelsTable;
import com.datalayermodule.models.Channel;
import com.ivacy.ui.ConnectionProfile;

import java.util.ArrayList;
import java.util.List;


/**
 * Created by asad on 8/28/17.
 */

public class ChannelsBinder {
    public List<Channel> channels;
    Context context;

    public ChannelsBinder(Context context, boolean tv) {
        this.context = context;
        channels = new ArrayList<>();
        if(tv){
            listInitTv();
        }

    }

    private void listInitTv(){
        ChannelsRepository channelsRepository = new ChannelsRepository(context);
        channelsRepository.getChannels(new CollectionsCallback<Channel>() {
            @Override
            public void onSuccess(List<Channel> list) {
                if(list != null){
                    channels = list;
                }
            }

            @Override
            public void onError(String message) {

            }
        });
    }

}
