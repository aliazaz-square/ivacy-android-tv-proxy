package com.ivacy.data.pushNotification;

import static com.ivacy.core.helper.Constants.mustBePremiumMessage;
import static org.koin.java.KoinJavaComponent.get;
import static org.koin.java.KoinJavaComponent.inject;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.Version;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.core.IService.IAuthenticationService;
import com.ivacy.core.model.Resource;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.data.source.remote.RemoteDataSource;
import com.ivacy.service.AuthenticationService;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.uiTV.authentication.AuthenticationViewModel;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.ivacy.uiTV.splash.SplashTVActivity;
import com.ivacy.data.models.Header;
import com.purevpn.proxy.ProxyManager;

import javax.inject.Inject;

import kotlin.Lazy;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;


public class MessagingService extends FirebaseMessagingService {

    private static final String TAG = "MessagingService";
    private final String MIXPANEL_NOTIFICATION_CHANNEL_ID = "mixpanel_notify_10001";
    private final int MIXPANEL_NOTIFICATION_ID = 10001;

    Lazy<IvacyRepository> lazyIvacyRepository = inject(IvacyRepository.class);
    IvacyRepository ivacyRepository = lazyIvacyRepository.getValue();


    IAuthenticationService authenticationService = (AuthenticationService) get(IAuthenticationService.class);


    @Override
    public void onCreate() {
        super.onCreate();
//        AppController.get(this).getComponent().injectMessagingService(this);
    }

    @Override
    public void onNewToken(String token) {
        //Log.e("NEW_TOKEN", token);
        if (!TextUtils.isEmpty(token)) {
            Utilities.saveData(this, Constants.DEVICE_TOKEN, token);
            //Log.e(TAG, "FirebaseInstanceId: " + token);

            MixPanelHelper.identify(ConnectionProfile.getConnectingProfile());

            // If you want to send messages to this application instance or
            // manage this apps subscriptions on the server side, send the
            // Instance ID token to your app server.
            if (Utilities.getSavedBoolean(this, Constants.LOGIN_CHK)) {
                sendRegistrationToServer(token);
            }
        }
    }

    /**
     * Called when message is received.
     *
     * @param remoteMessage Object representing the message received from Firebase Cloud Messaging.
     */
    // [START receive_message]
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        // [START_EXCLUDE]
        // There are two types of messages data messages and notification messages. Data messages are handled
        // here in onMessageReceived whether the app is in the foreground or background. Data messages are the type
        // traditionally used with GCM. Notification messages are only received here in onMessageReceived when the app
        // is in the foreground. When the app is in the background an automatically generated notification is displayed.
        // When the user taps on the notification they are returned to the app. Messages containing both notification
        // and data payloads are treated as notification messages. The Firebase console always sends notification
        // messages. For more see: https://firebase.google.com/docs/cloud-messaging/concept-options
        // [END_EXCLUDE]


        // TODO(developer): Handle FCM messages here.
        // Not getting messages here? See why this may be: https://goo.gl/39bRNJ
        //Log.d(TAG, "From: " + remoteMessage.getFrom());

        // Check if message contains a data payload.

        //Log.e(TAG, "Message data payload: " + remoteMessage.getData());

        if (remoteMessage.getData() != null) {
            if (remoteMessage.getData().containsKey("mp_message")) {
                String mp_message = remoteMessage.getData().get("mp_message");
                //sendNotification(context,mp_message);
            } else if (remoteMessage.getData().containsKey("action")) {
                String action = remoteMessage.getData().get("action");
                if (action.equals("LoginViaQRCode")) {
                    try {
                        if (AuthenticationViewModel.Companion.getQrCodeVerificationCount() < 6) {
                            if (!AuthenticationViewModel.Companion.getSuccessfulLogin()) {
                                AuthenticationViewModel
                                        .Companion
                                        .setQrCodeVerificationCount(
                                                AuthenticationViewModel
                                                        .Companion
                                                        .getQrCodeVerificationCount() + 1);
                                loginViaQRCode();
                            }
                        }
//                        LoginTVActivity.mPresenter.getQRCodeVerificationToLogin();
                    } catch (Exception ex) {
                    }
                } else if (action.equals("updateDB")) {
                    //updateGetAllData();
                } else if (action.equals("forceUpdate")) {
                    forceUpdateApp(remoteMessage);
                } else if (action.equals("updateAssets")) {

                } else if (action.equals("updateProfile")) {
                    if (Utilities.getSavedBoolean(getApplicationContext(), Constants.LOGIN_CHK)) {
                        String clientId = Utilities.getSaveData(getApplicationContext(), Constants.CLIENT_ID);

                        if (clientId != null)
                            if (clientId.equals(remoteMessage.getData().get(IvacyRepository.PRM_CLIENT_ID)))
                                updateProfile(clientId);
                    }
                } else if (action.equals("changePassword")) {
                    if (Utilities.getSavedBoolean(getApplicationContext(), Constants.LOGIN_CHK)) {

                        String clientId = Utilities.getSaveData(getApplicationContext(), Constants.CLIENT_ID);

                        if (clientId != null)
                            if (clientId.equals(remoteMessage.getData().get(IvacyRepository.PRM_CLIENT_ID)))
                                logOutUser();


                    }
                } else if (action.equals("logout")) {
                    if (Utilities.getSavedBoolean(getApplicationContext(), Constants.LOGIN_CHK)) {
                        String clientId = Utilities.getSaveData(getApplicationContext(), Constants.CLIENT_ID);

                        if (clientId != null)
                            if (clientId.equals(remoteMessage.getData().get(IvacyRepository.PRM_CLIENT_ID)))
                                logOutUser();
                    }
                }
            }
        }

//        if (remoteMessage.getData().size() > 0) {
//        Log.d(TAG, "Message data payload: " + remoteMessage.getData());
//        }

        // Check if message contains a notification payload.
        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
        }

        // Also if you intend on generating your own notifications as a result of a received FCM
        // message, here is where that should be initiated. See sendNotification method below.
    }

    private void loginViaQRCode() {
        authenticationService
                .qrCodeVerificationStatus(
                        AuthenticationViewModel.Companion.getQrCode(),
                        new Continuation<Resource<? extends com.ivacy.core.model.UserModel>>() {
                            @NonNull
                            @Override
                            public CoroutineContext getContext() {
                                return EmptyCoroutineContext.INSTANCE;
                            }

                            @Override
                            public void resumeWith(@NonNull Object response) {
                                if (response instanceof Resource.Success) {

                                    AuthenticationViewModel
                                            .Companion
                                            .getQrCodeToServerResponse()
                                            .postValue((Resource<com.ivacy.core.model.UserModel>) response);

                                    AuthenticationViewModel
                                            .Companion
                                            .setSuccessfulLogin(true);


                                } else if (response instanceof Resource.Error) {
                                    AuthenticationViewModel
                                            .Companion
                                            .getQrCodeToServerResponse()
                                            .postValue(new Resource.Error(new Exception(mustBePremiumMessage)));
                                }
                            }
                        });
    }
    // [END receive_message]

    private void forceUpdateApp(RemoteMessage remoteMessage) {
        String updatedVersion = remoteMessage.getData().get("version");

        Version currentVersion = new Version(Utilities.getAppVersion(getApplicationContext()));
        Version newerVersion = new Version(updatedVersion);

        if (newerVersion.compareTo(currentVersion) == 1) {

            if (ProxyManager.Companion.isConnected()) {

                //if(Integer.parseInt(remoteMessage.getData().get("forceUpdate"))==1) {
                Utilities.saveData(getApplicationContext(), Constants.UPDATED_VERSION, remoteMessage.getData().get("version"));

                Utilities.saveBoolean(getApplicationContext(), Constants.FORCE_UPDATE, true);
                //}

            } else {

                //if(Integer.parseInt(remoteMessage.getData().get("forceUpdate"))==1) {

                Utilities.saveData(getApplicationContext(), Constants.UPDATED_VERSION, remoteMessage.getData().get("version"));

                Utilities.saveBoolean(getApplicationContext(), Constants.FORCE_UPDATE, true);

                    /*if(Utilities.getSavedBoolean(getApplicationContext(),Constants.APP_OPEN)) {
                        Log.e("force_update3", "force_update3");
                        Intent intent = new Intent(getApplicationContext(), ForceUpdateActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    }*/

                //}


            }


        } else {
            Utilities.saveData(getApplicationContext(), Constants.UPDATED_VERSION, remoteMessage.getData().get("version"));

            Utilities.saveBoolean(getApplicationContext(), Constants.FORCE_UPDATE, false);
        }

    }

    private void logOutUser() {

        if (!Utilities.isVPNConnected(this)) {

            Utilities.saveBoolean(this
                    , Constants.LOG_OUT_USER_FROM_APP
                    , false);

            Utilities.saveBoolean(this
                    , Constants.LOGIN_CHK
                    , false);

            try {
                SharedPreferences sp = getSharedPreferences(getPackageName(),
                        Context.MODE_PRIVATE);
                sp.edit().remove(Constants.CLIENT_ID).apply();
                sp.edit().remove(IvacyRepository.PRM_TIME_STAMP).apply();

                ConnectionProfile.getConnectingProfile().setEmail("");
                ConnectionProfile.getConnectingProfile().setClientId("");
                ConnectionProfile.getConnectingProfile().setUuid("");
                ConnectionProfile.getConnectingProfile().setUsername("");
                ConnectionProfile.getConnectingProfile().setFirstname("");
                ConnectionProfile.getConnectingProfile().setLastname("");
                ConnectionProfile.getConnectingProfile().setPlan("");
                ConnectionProfile.getConnectingProfile().setExpiry("");
                ConnectionProfile.getConnectingProfile().setiIsPremium(-1);
                ConnectionProfile.getConnectingProfile().setsVPNUserName("");
                ConnectionProfile.getConnectingProfile().setsVPNPassword("");
                ConnectionProfile.getConnectingProfile().setsSKU("");
                ConnectionProfile.getConnectingProfile().setsGUID("");

            } catch (Exception e) {
                com.ivacy.common.logger.Log.e("exception", e.toString());
            }

            Intent login = new Intent(this, SplashTVActivity.class);
            login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(login);
        } else {
            Utilities.saveBoolean(getApplicationContext()
                    , Constants.LOG_OUT_USER_FROM_APP
                    , true);
        }

    }

    private void updateProfile(final String clientId) {

        //AppController.getInstance().getAtomManager().disconnect(getApplicationContext());
        ProxyManager.Companion.disconnect(getApplicationContext());


        ivacyRepository.getProfile(clientId, null, new GeneralCallback<UserModel>() {
            @Override
            public void onSuccess(UserModel userResponseObject) {

                ProxyManager.Companion.disconnect(getApplicationContext());
                //AppController.getInstance().getAtomManager().disconnect(getApplicationContext());

                Utilities.saveData(getApplicationContext()
                        , Constants.PROFILE_RESPONSE
                        , Utilities.getJSON(userResponseObject));

                ConnectionProfile.getConnectingProfile().setEmail(userResponseObject.getEmail());
                ConnectionProfile.getConnectingProfile().setClientId(userResponseObject.getClientId());
                ConnectionProfile.getConnectingProfile().setUuid(userResponseObject.getUuid());
                ConnectionProfile.getConnectingProfile().setUsername(userResponseObject.getUsername());
                ConnectionProfile.getConnectingProfile().setFirstname(userResponseObject.getFirstName());
                ConnectionProfile.getConnectingProfile().setLastname(userResponseObject.getLastName());
                ConnectionProfile.getConnectingProfile().setPlan(userResponseObject.getPlan());
                ConnectionProfile.getConnectingProfile().setExpiry(userResponseObject.getExpiry());
                ConnectionProfile.getConnectingProfile().setiIsPremium(userResponseObject.getIsPremium());
                ConnectionProfile.getConnectingProfile().setsVPNUserName(userResponseObject.getsVPNUserName());
                ConnectionProfile.getConnectingProfile().setsVPNPassword(userResponseObject.getsVPNPassword());
                ConnectionProfile.getConnectingProfile().setsSKU(userResponseObject.getsSKU());
                ConnectionProfile.getConnectingProfile().setsGUID(userResponseObject.getsGUID());
                ConnectionProfile.getConnectingProfile().setSubscriptionId(userResponseObject.getSubscriberId());


            }

            @Override
            public void onError(String message) {
                updateProfile(clientId);
            }

            @Override
            public void onError(int code, String message) {

            }

            @Override
            public void onNetworkError(String message) {
                updateProfile(clientId);
            }
        });
    }

//    /**
//     * Create and show a simple notification containing the received FCM message.
//     *
//     * @param messageBody FCM message body received.
//     */
//    private void sendNotification(String messageBody) {
//        Intent intent = new Intent(this, SplashActivity.class);
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0 /* Request code */, intent,
//                PendingIntent.FLAG_ONE_SHOT);
//
//        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
//        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this)
////                .setSmallIcon(R.drawable.ic_stat_ic_notification)
//                .setContentTitle("Ivacy Test MixPanel")
//                .setContentText(messageBody)
//                .setAutoCancel(true)
//                .setSound(defaultSoundUri)
//                .setContentIntent(pendingIntent);
//
//        NotificationManager notificationManager =
//                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
//
//        if(notificationManager!=null)
//        notificationManager.notify(0 /* ID of notification */, notificationBuilder.build());
//    }


    /**
     * Create and show a simple notification containing the received FCM message.
     *
     * @param messageBody FCM message body received.
     */
    private void sendNotification(Context context, String messageBody) {
        NotificationCompat.Builder mBuilder =
                new NotificationCompat.Builder(context.getApplicationContext(), MIXPANEL_NOTIFICATION_CHANNEL_ID);


        NotificationCompat.BigTextStyle bigText = new NotificationCompat.BigTextStyle();
        bigText.bigText(messageBody);
        bigText.setBigContentTitle(context.getString(R.string.ivacy));
        bigText.setSummaryText(messageBody);

        mBuilder.setSmallIcon(R.mipmap.ivacy_launcher);
        mBuilder.setAutoCancel(true);
        mBuilder.setContentTitle(context.getString(R.string.ivacy));
        mBuilder.setContentText(messageBody);
        mBuilder.setPriority(Notification.PRIORITY_MAX);
        mBuilder.setStyle(bigText);

        NotificationManager mNotificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(MIXPANEL_NOTIFICATION_CHANNEL_ID,
                    messageBody,
                    NotificationManager.IMPORTANCE_DEFAULT);
            if (mNotificationManager != null) {
                mNotificationManager.createNotificationChannel(channel);
            }
        }

        if (mNotificationManager != null)
            mNotificationManager.notify(MIXPANEL_NOTIFICATION_ID, mBuilder.build());
    }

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
        if (!TextUtils.isEmpty(Utilities.getSaveData(this, Constants.CLIENT_ID))) {
            ivacyRepository.registerDevice(token, Utilities.getSaveData(this, Constants.CLIENT_ID), null, new GeneralCallback<Header>() {
                @Override
                public void onSuccess(Header responseObject) {

                }

                @Override
                public void onError(String message) {
                    sendRegistrationToServer(token);
                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError(String message) {
                    sendRegistrationToServer(token);
                }
            });
        }
    }
}
