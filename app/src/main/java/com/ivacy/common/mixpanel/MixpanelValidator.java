package com.ivacy.common.mixpanel;

import android.content.Context;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.db.dbModels.mixpanel.MixpanelRepository;
import com.ivacy.AppController;
import com.ivacy.common.Common;
import com.ivacy.common.logger.Log;
import com.ivacy.data.models.daynamicUrls.ApiUrls;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MixpanelValidator {
    private static final String TAG = "MixpanelValidator";
    public static List<String> allowedEventList = new ArrayList<>();

    public static void build(Context context) {
        MixpanelRepository mixpanelRepository = new MixpanelRepository(context);
        mixpanelRepository.getEvents(new CollectionsCallback<String>() {
            @Override
            public void onSuccess(List<String> list) {
                allowedEventList = new ArrayList<>();
                allowedEventList.addAll(list);
                Log.e("list", Common.objectToString(allowedEventList));
            }

            @Override
            public void onError(String message) {

            }
        });

    }

    static void validateAndPostEvent(String eventName, JSONObject properties) {

        if (allowedEventList != null &&
                !allowedEventList.isEmpty() &&
                allowedEventList.contains(eventName)) {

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