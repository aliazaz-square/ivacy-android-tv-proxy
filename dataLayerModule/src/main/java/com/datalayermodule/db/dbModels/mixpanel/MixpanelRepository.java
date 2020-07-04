package com.datalayermodule.db.dbModels.mixpanel;


import android.content.Context;
import android.text.TextUtils;

import com.datalayermodule.common.Utilities;
import com.datalayermodule.db.callbacks.CollectionsCallback;
import com.datalayermodule.models.EventsBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by asad on 7/28/17.
 */

public class MixpanelRepository implements IMixpanelRepository {

    private Context mContext;
    private static final String NAMESPACE_EVENT = "VPNApp_";
    String VPN_UNABLE_TO_CONNECT = NAMESPACE_EVENT + "VPNUnableToConnect";
    String VPN_CONNECT = NAMESPACE_EVENT + "VPNConnect";
    String VPN_CONNECTED = NAMESPACE_EVENT + "VPNConnected";
    String VPN_DISCONNECTED = NAMESPACE_EVENT + "VPNDisconnected";
    String VPN_CONNECTION_CANCELLED = NAMESPACE_EVENT + "VPNConnectionCancelled";
    String LOGIN = NAMESPACE_EVENT + "Login";
    String LOGIN_FAILED = NAMESPACE_EVENT + "LoginFailed";
    String SUPPORT_TICKET = NAMESPACE_EVENT + "TicketSubmit";
    String UPDATE_NOW = NAMESPACE_EVENT + "UpdateNow";
    String FEEDBACK = NAMESPACE_EVENT + "Feedback";
    String IVACY_HELP = NAMESPACE_EVENT + "IvacyHelp";
    String APP_LAUNCH = NAMESPACE_EVENT + "AppLaunch";
    String APP_EXIT = NAMESPACE_EVENT + "AppExit";
    String QR_CODE_GENERATED = NAMESPACE_EVENT + "QRCodeGenerated";

    public MixpanelRepository(Context context) {
        mContext = context;
    }

    @Override
    public void getEvents(CollectionsCallback<String> callback) {

        try {
            File eventsFile = new File(mContext.getFilesDir(), "events.json");
            String content = Utilities.getStringFromFile(eventsFile, "events.json");
            if (!TextUtils.isEmpty(content)) {
                Gson gson = new GsonBuilder().serializeNulls().create();
                EventsBean response = gson.fromJson(content, EventsBean.class);
                callback.onSuccess(response.getEvents());
            }
        }catch (Exception e){
            List<String> mixpanelEvents = new ArrayList();
            mixpanelEvents.add(VPN_UNABLE_TO_CONNECT);
            mixpanelEvents.add(VPN_CONNECT);
            mixpanelEvents.add(VPN_CONNECTED);
            mixpanelEvents.add(VPN_CONNECTION_CANCELLED);
            mixpanelEvents.add(VPN_DISCONNECTED);
            mixpanelEvents.add(LOGIN);
            mixpanelEvents.add(LOGIN_FAILED);
            mixpanelEvents.add(SUPPORT_TICKET);
            mixpanelEvents.add(UPDATE_NOW);
            mixpanelEvents.add(FEEDBACK);
            mixpanelEvents.add(IVACY_HELP);
            mixpanelEvents.add(APP_LAUNCH);
            mixpanelEvents.add(IVACY_HELP);
            mixpanelEvents.add(APP_EXIT);
            mixpanelEvents.add(QR_CODE_GENERATED);

            callback.onSuccess(mixpanelEvents);
        }


    }

}
