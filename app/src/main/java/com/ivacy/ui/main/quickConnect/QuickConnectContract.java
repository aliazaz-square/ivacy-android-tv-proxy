package com.ivacy.ui.main.quickConnect;

import android.content.Context;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 8/24/17.
 */

public class QuickConnectContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
        void onAutoConnect();
    }

    public interface Presenter extends BasePresenter {
        void setupConnectButton();
        void setupConnectedButtonState();
        void onConnectClick();
        void startTextAnimation();
        void startBottomAnimation();
        void connectButtonAnimation();
        void generatePSKCall(String dataCenters);
        void getLocationFromIp(String ip,String callFrom);
        String getConnectedIp();
        void stopIksIfEnabled();
        void startIKSIfEnable();
        void clickConnectButtonAnimation();
        void disconnectButton();
        void getSmartConnectServers();
        void showLocalLocation();
        void showConnectedLocation();
        void logOutUser();
    }
}
