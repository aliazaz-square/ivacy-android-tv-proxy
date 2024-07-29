package com.ivacy.uiTV.main;


import com.ivacy.data.retrofitResponses.CutOffResultantModel;

/**
 * Created by asad on 2/12/18.
 */

public class MainTVContract {
    public interface View {
        void initPurposeStreamingForTv();
        void callCutOffBanner(CutOffResultantModel cutOffModel);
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

        void callCutOffAPI();
        void getCutOffBannerFromStorage();
    }
}
