package com.datalayermodule.db.dbModels.channels;


import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import com.datalayermodule.common.Utilities;
import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.models.Channel;
import com.datalayermodule.models.ChannelsBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;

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

        Log.e("getFilesDir()",mContext.getFilesDir().getPath());
            File channelsFile = new File(mContext.getFilesDir(), "channels.json");
            String content = Utilities.getStringFromFile(channelsFile, "channels.json");
            Log.e("content",content);
            if(!TextUtils.isEmpty(content)) {
                Gson gson = new GsonBuilder().serializeNulls().create();
                ChannelsBean response = gson.fromJson(content, ChannelsBean.class);
                callback.onSuccess(response.getChannels());
            }


    }


}
