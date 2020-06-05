package com.ivacy.ui.popularChannels.popularChannelsListBinder;

import android.content.Context;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.channels.ChannelsRepository;
import com.datalayermodule.db.dbModels.channels.ChannelsTable;
import com.datalayermodule.models.Channel;

import java.util.ArrayList;
import java.util.List;

import io.realm.RealmResults;

/**
 * Created by asad on 9/8/17.
 */

public class PopularChannelsBinder {
    public List<Channel> channels;
    List<Channel> channelsList = new ArrayList<>();
    Context context;

    public PopularChannelsBinder(Context context) {
        this.context = context;
        channels = new ArrayList<>();
        channelsList = new ArrayList<>();
        listInit();
    }

    private void listInit(){

        ChannelsRepository channelsRepository = new ChannelsRepository(context);
        channelsRepository.getChannels(new CollectionsCallback<Channel>() {
            @Override
            public void onSuccess(List<Channel> list) {

                if(list != null){
                    channelsList =  list;
                }

            }

            @Override
            public void onError(String message) {

            }
        });

        channels = channelsList;


    }
}
