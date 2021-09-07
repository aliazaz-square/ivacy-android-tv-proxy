package com.ivacy.ui;


import android.text.TextUtils;

import com.ivacy.AppController;
import com.ivacy.common.Utilities;
import java.io.Serializable;


/**
 * Created by asad on 3/2/17.
 */

public class ConnectionProfile implements Serializable {
    private static ConnectionProfile connectionProfile;

    // User Details
    private String email ="";

    private String clientId ="";

    private String uuid;

    private String firstname;

    private String lastname;

    private String username;

    private String plan;

    private String expiry;

    private int iIsPremium;

    private String sVPNUserName;

    private String sVPNPassword;

    private String sGUID;

    private String sSKU;

    private int iSubscriptionId;

    private int isTrialAvailable;

    public static ConnectionProfile getConnectingProfile() {
        if (connectionProfile == null) {
            connectionProfile = new ConnectionProfile();

            String compare = Utilities.getSaveData(AppController.getInstance().getApplicationContext(),Constants.CONNECTED_PROFILE);


                if(compare != null && !compare.equals("")){
                    String str = Utilities.getSaveData(AppController.getInstance().getApplicationContext(),Constants.CONNECTED_PROFILE);
                    setConnectionProfile(Utilities.getObjectFromGSON(str, ConnectionProfile.class));
                }


        }

        return connectionProfile;
    }


    public static void setConnectionProfile(ConnectionProfile connectionProfile) {
        ConnectionProfile.connectionProfile = connectionProfile;
    }

    public static void saveConnectionProfile() {
        Utilities.saveObject(AppController.getInstance().getApplicationContext(), Constants.CONNECTED_PROFILE, ConnectionProfile.getConnectingProfile());
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        saveConnectionProfile();
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
        saveConnectionProfile();
    }

    public String getsVPNUserName() {
        return sVPNUserName;
    }

    public void setsVPNUserName(String sVPNUserName) {
        this.sVPNUserName = sVPNUserName;
        saveConnectionProfile();

    }

    public String getsVPNPassword() {
        return sVPNPassword;
    }

    public void setsVPNPassword(String sVPNPassword) {
        this.sVPNPassword = sVPNPassword;
        saveConnectionProfile();

    }

    public String getsGUID() {
        return sGUID;
    }

    public void setsGUID(String sGUID) {
        this.sGUID = sGUID;
        saveConnectionProfile();

    }

    public String getsSKU() {
        return sSKU;
    }

    public void setsSKU(String sSKU) {
        this.sSKU = sSKU;
        saveConnectionProfile();

    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
        saveConnectionProfile();
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
        saveConnectionProfile();
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
        saveConnectionProfile();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
        saveConnectionProfile();
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
        saveConnectionProfile();
    }

    public String getExpiry() {
        return expiry;
    }

    public void setExpiry(String expiry) {
        this.expiry = expiry;
        saveConnectionProfile();
    }

    public int getiIsPremium() {
        return iIsPremium;
    }

    public void setiIsPremium(int iIsPremium) {
        this.iIsPremium = iIsPremium;
        saveConnectionProfile();
    }


    public int getSubscriptionId() {
        return iSubscriptionId;
    }

    public void setSubscriptionId(int iSubscriptionId) {
        this.iSubscriptionId = iSubscriptionId;
        saveConnectionProfile();

    }

    public int getIsTrialAvailable() {
        return isTrialAvailable;
    }
}
