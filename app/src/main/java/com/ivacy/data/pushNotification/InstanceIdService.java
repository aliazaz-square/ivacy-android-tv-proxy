package com.ivacy.data.pushNotification;

import android.content.Intent;
import android.text.TextUtils;

import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.FirebaseInstanceIdService;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.logger.Log;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.Header;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.MainActivity;

import javax.inject.Inject;

public class InstanceIdService extends FirebaseInstanceIdService {

    private static final String TAG = "InstanceIdService";

    @Inject
    IvacyRepository ivacyRepository;
    String refreshedToken;

    public InstanceIdService() {

    }


    /**
     * Called if InstanceID token is updated. This may occur if the security of
     * the previous token had been compromised. Note that this is called when the InstanceID token
     * is initially generated so this is where you would retrieve the token.
     */
    // [START refresh_token]
    @Override
    public void onTokenRefresh() {
        // Get updated InstanceID token.
        AppController.get(this).getComponent().injectInstanceIdService(this);

        refreshedToken = FirebaseInstanceId.getInstance().getToken();
        Utilities.saveData(this, Constants.DEVICE_TOKEN, refreshedToken);
        Log.e(TAG, "FirebaseInstanceId: " + refreshedToken);

        MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

        // If you want to send messages to this application instance or
        // manage this apps subscriptions on the server side, send the
        // Instance ID token to your app server.
        if(Utilities.getSavedBoolean(this, Constants.LOGIN_CHK)){
            sendRegistrationToServer(refreshedToken);
        }



    }
    // [END refresh_token]

    /**
     * Persist token to third-party servers.
     * <p>
     * Modify this method to associate the user's FCM InstanceID token with any server-side account
     * maintained by your application.
     *
     * @param token The new token.
     */
    private void sendRegistrationToServer(String token) {
        // TODO: Implement this method to send token to your app server.
        if(!TextUtils.isEmpty(Utilities.getSaveData(this, Constants.CLIENT_ID))) {
            ivacyRepository.registerDevice(token, Utilities.getSaveData(this, Constants.CLIENT_ID), null, new GeneralCallback<Header>() {
                @Override
                public void onSuccess(Header responseObject) {

                }

                @Override
                public void onError(String message) {
                    sendRegistrationToServer(refreshedToken);
                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError(String message) {
                    sendRegistrationToServer(refreshedToken);
                }
            });
        }
    }
}
