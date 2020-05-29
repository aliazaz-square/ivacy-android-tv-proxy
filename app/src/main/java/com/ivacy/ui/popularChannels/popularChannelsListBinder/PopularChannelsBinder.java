package com.ivacy.ui.popularChannels.popularChannelsListBinder;

import android.content.Context;

import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.channels.ChannelsRepository;
import com.datalayermodule.db.dbModels.channels.ChannelsTable;

import java.util.ArrayList;
import java.util.List;

import io.realm.RealmResults;

/**
 * Created by asad on 9/8/17.
 */

public class PopularChannelsBinder {
    public List<PopularChannelsModel> channels;
    List<PopularChannelsModel> channelsList = new ArrayList<>();
    Context context;

    public PopularChannelsBinder(Context context) {
        this.context = context;
        channels = new ArrayList<>();
        channelsList = new ArrayList<>();
        listInit();
    }

    private void listInit(){

        ChannelsRepository channelsRepository = new ChannelsRepository();
        channelsRepository.getAllChannels(new RealmResultCallback<ChannelsTable>() {
            @Override
            public void onSuccess(RealmResults<ChannelsTable> list) {

                if(list != null){
                    for(int i=0; i<list.size(); i++){
                        PopularChannelsModel channel = new PopularChannelsModel();

                        channel.setChannelName(list.get(i).getTitle());
                        channel.setChannelId(list.get(i).getId());

                        channelsList.add(channel);
                    }
                }

            }

            @Override
            public void onError(String message) {

            }
        });

        channels = channelsList;


    }
}
