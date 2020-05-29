package com.ivacy.common.mixpanel;

import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.mixpanel.MixpanelRepository;
import com.datalayermodule.db.dbModels.mixpanel.MixpanelTable;
import com.ivacy.AppController;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import io.realm.RealmResults;


public class MixpanelValidator {
    private static final String TAG = "MixpanelValidator";
    public static List<String> allowedEventList = new ArrayList<>();

    public static void build() {

            MixpanelRepository mixpanelRepository = new MixpanelRepository();
            mixpanelRepository.getAllMixpanels(new RealmResultCallback<MixpanelTable>() {
                @Override
                public void onSuccess(RealmResults<MixpanelTable> list) {
                    allowedEventList = new ArrayList<>();
                    for (int i = 0; i < list.size(); i++)
                        allowedEventList.add(list.get(i).getName());
                }

                @Override
                public void onError(String message) {

                }
            });

    }

    static void validateAndPostEvent(String eventName, JSONObject properties) {

        if (allowedEventList != null &&
                allowedEventList.size() > 0 &&
                allowedEventList.contains(eventName)) {
//            AppController
//                    .getInstance()
//                    .getMixpanelAPI()
//                    .track(event, properties);

            try {
                AppController.getInstance().getMixpanelAPI()
                        .track(eventName
                                , MixPanelHelper.getMergedProperties(MixPanelHelper.getProperties(eventName), properties));
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}