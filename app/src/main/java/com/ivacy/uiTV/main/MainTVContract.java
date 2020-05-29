package com.ivacy.uiTV.main;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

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
        void generatePSKCall(String dataCenters);
        void getLocationFromIp(String ip,String callFrom);
        String getConnectedIp();
        void disconnectButton();
        void getSmartConnectServers();
        void showLocalLocation();
        void showConnectedLocation();
        void logOutUser();
        void disconnectVPN();
    }
}
