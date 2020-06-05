package com.datalayermodule.db.dbModels.mixpanel;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.models.Channel;

/**
 * Created by asad on 7/28/17.
 */

interface IMixpanelRepository {

    void getAllMixpanels(CollectionsCallback<String> callback);

}
