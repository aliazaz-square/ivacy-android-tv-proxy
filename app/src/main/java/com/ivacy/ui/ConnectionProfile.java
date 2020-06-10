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
    private String purposeName ="";

    private String channelId="";
    private String channelName="";

    private String dialingCode="";

    private String countryId="";
    private String countryName ="";
    private int countryIcon;

    private String iso2="";

    private String launchPackageName="";

    private int customPort;

    private int connectionAttempt;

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

    private String selectedServerType;

    private int iSubscriptionId;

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


    public String getPurposeName() {
        return purposeName;
    }

    public void setPurposeName(String purposeName) {
        this.purposeName = purposeName;
        saveConnectionProfile();
    }

    public String getCountryId() {
        return countryId;
    }

    public void setCountryId(String countryId) {
        this.countryId = countryId;
        saveConnectionProfile();
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
        saveConnectionProfile();
    }

    public int getCountryIcon() {
        return countryIcon;
    }

    public void setCountryIcon(int countryIcon) {
        this.countryIcon = countryIcon;
        saveConnectionProfile();
    }


    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(String channelId) {
        this.channelId = channelId;
        saveConnectionProfile();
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

    public String getLaunchPackageName() {
        return launchPackageName;
    }

    public void setLaunchPackageName(String launchPackageName) {
        this.launchPackageName = launchPackageName;
        saveConnectionProfile();
    }

    public String getIso2() {
        return iso2;
    }

    public void setIso2(String iso2) {
        this.iso2 = iso2;
        saveConnectionProfile();
    }

    public int getCustomPort() {
        return customPort;
    }

    public void setCustomPort(int customPort) {
        this.customPort = customPort;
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

    public String getSelectedServerType() {
        if(TextUtils.isEmpty(selectedServerType)){
            return Constants.COUNTRY_TYPE;
        }
        return selectedServerType;
    }

    public void setSelectedServerType(String selectedServerType) {
        this.selectedServerType = selectedServerType;
        saveConnectionProfile();
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
        saveConnectionProfile();

    }

    public int getConnectionAttempt() {
        return connectionAttempt;
    }

    public void setConnectionAttempt(int connectionAttempt) {
        this.connectionAttempt = connectionAttempt;
        saveConnectionProfile();
    }

    public int getSubscriptionId() {
        return iSubscriptionId;
    }

    public void setSubscriptionId(int iSubscriptionId) {
        this.iSubscriptionId = iSubscriptionId;
        saveConnectionProfile();

    }

    public String getDialingCode() {
        return dialingCode;
    }

    public void setDialingCode(String dialingCode) {
        this.dialingCode = dialingCode;
        saveConnectionProfile();
    }
}
