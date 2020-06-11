package com.ivacy.uiTV.main;


/**
 * Created by asad on 2/12/18.
 */

public class MainTVContract {
    public interface View {
        void onAutoConnect();
        void initPurposeStreamingForTv();
    }

    public interface Presenter {
        void setupConnectButton();
        void setupConnectedButtonState();
        void onConnectClick();
        void getLocationFromIp(String ip,String callFrom);
        String getConnectedIp();
        void disconnectButton();
        void showChannelScreen();
        void showCountryScreen();
        void getServer(String type,String code,String username);
        void showLocalLocation();
        void showConnectedLocation();
        void logOutUser();
        void disconnectVPN();
    }
}
