package com.ivacy.common.mixpanel;

import android.content.Context;

import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.db.dbModels.mixpanel.MixpanelRepository;
import com.ivacy.AppController;
import com.ivacy.common.Common;
import com.ivacy.common.logger.Log;
import com.ivacy.core.helper.ApiUrls;
import com.ivacy.service.ApiUrlsService;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import timber.log.Timber;

public class MixpanelValidator {
    private static final String TAG = "MixpanelValidator";
    public static List<String> allowedEventList = new ArrayList<>();

    public static void build(Context context) {


        allowedEventList = ApiUrls.INSTANCE.getMixpanel_event();
        Timber.i(allowedEventList.get(0));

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