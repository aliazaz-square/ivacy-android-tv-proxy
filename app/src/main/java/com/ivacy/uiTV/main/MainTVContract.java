package com.ivacy.uiTV.main;


/**
 * Created by asad on 2/12/18.
 */

public class MainTVContract {
    public interface View {
        void initPurposeStreamingForTv();
    }

    public interface Presenter {
        void setupConnectButton();
        void setupConnectedButtonState();
        void onConnectClick();
        void disconnectButton();
        void getServer(String type,String code,String username);
        void showLocalLocation();
        void logOutUser();
        void disconnectVPN();
    }
}
