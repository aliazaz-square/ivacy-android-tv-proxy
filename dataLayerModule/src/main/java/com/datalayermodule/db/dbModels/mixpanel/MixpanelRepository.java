package com.datalayermodule.db.dbModels.mixpanel;


import android.content.Context;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.models.Channel;

/**
 * Created by asad on 7/28/17.
 */

public class MixpanelRepository implements IMixpanelRepository {

    private Context mContext;

    public MixpanelRepository(Context context) {
        mContext = context;
    }

    @Override
    public void getAllMixpanels(CollectionsCallback<String> callback) {

    }

}
