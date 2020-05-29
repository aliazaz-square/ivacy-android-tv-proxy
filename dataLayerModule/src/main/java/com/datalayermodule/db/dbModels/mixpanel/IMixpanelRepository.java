package com.datalayermodule.db.dbModels.mixpanel;


import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.GeneralCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;

/**
 * Created by asad on 7/28/17.
 */

interface IMixpanelRepository {

    void addMixpanel(MixpanelTable mixpanel, GeneralCallback<MixpanelTable> callback);

    void deleteMixpanelById(String Id, GeneralCallback<MixpanelTable> callback);

    void deleteMixpanelByPosition(int position, RealmResultCallback<MixpanelTable> callback);

    void getMixpanelById(String id, GeneralCallback<MixpanelTable> callback);

    void getAllMixpanels(RealmResultCallback<MixpanelTable> callback);

}
