package com.ivacy.ui;


import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.Expose;
import com.ivacy.AppController;
import com.ivacy.common.Utilities;
import com.ivacy.data.models.UserModel;
import com.squareup.moshi.Json;

import org.json.JSONStringer;

import java.io.Serializable;
import java.lang.reflect.Modifier;

import static java.lang.reflect.Modifier.TRANSIENT;


/**
 * Created by asad on 3/2/17.
 */

public class ConnectionProfile implements Serializable {
    private static ConnectionProfile connectionProfile;
    private int purposeId;
    private String purposeName ="";

    private String channelId="";
    private String channelName="";

    private String moodNameDashboard ="";
    private int defaultProtocolId;
    private String recommendedProtocolId;

    private String purposeIcon ="";

    private int categoryId;
    private int itemId;
    private String itemName;

    private String countryId="";
    private String countryName ="";
    private int countryIcon;
    private int cityId;
    private String cityName ="";
    private String countryBackgroundUrl;
    private String countryBackgroundBitmap;
    private String iso2="";

    private int protocolId;
    private String protocolName ="";

    private int protocolNumber1;
    private int protocolNumber2;
    private int protocolNumber3;

    private int protocolSwitchNumber;

    private int actionType=0;

    private String launchUrl="";
    private String launchPackageName="";

    private String mood_dashboard_dialogtitle="";
    private String mood_dashboard_dialogaction="";

    private boolean isMultiPortEnabled;
    private boolean isAutomaticPortEnabled;
    private int customPort;

    private boolean isSplitTunnelingEnabled;

    private boolean isSmartConnectEnabled;

    private boolean isSmartTorrentingEnabled;

    private boolean isIKSEnabled;

    private String advanceFeatureJSON;
    private String advanceFeatureId;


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


    public static ConnectionProfile getConnectingProfile() {
        if (connectionProfile == null) {
            connectionProfile = new ConnectionProfile();


            String compare = Utilities.getSaveData(AppController.getInstance().getApplicationContext(),Constants.CONNECTED_PROFILE);

            if(compare != null){
                if(!compare.equals("")){
                    String str = Utilities.getSaveData(AppController.getInstance().getApplicationContext(),Constants.CONNECTED_PROFILE);
                    setConnectionProfile(Utilities.getObjectFromGSON(str, ConnectionProfile.class));
                }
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


    public String getRecommendedProtocolId() {
        return recommendedProtocolId;
    }

    public void setRecommendedProtocolId(String recommendedProtocolId) {
        this.recommendedProtocolId = recommendedProtocolId;
        saveConnectionProfile();
    }

    public int getPurposeId() {
        return purposeId;
    }

    public void setPurposeId(int purposeId) {
        this.purposeId = purposeId;
        saveConnectionProfile();
    }

    public String getPurposeName() {
        return purposeName;
    }

    public void setPurposeName(String purposeName) {
        this.purposeName = purposeName;
        saveConnectionProfile();
    }

    public int getDefaultProtocolId() {
        return defaultProtocolId;
    }

    public void setDefaultProtocolId(int defaultProtocolId) {
        this.defaultProtocolId = defaultProtocolId;
        saveConnectionProfile();
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
        saveConnectionProfile();
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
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

    public String getCountryBackgroundUrl() {
        return countryBackgroundUrl;
    }

    public void setCountryBackgroundUrl(String countryBackgroundUrl) {
        this.countryBackgroundUrl = countryBackgroundUrl;
        saveConnectionProfile();
    }

    public int getProtocolId() {
        return protocolId;
    }

    public void setProtocolId(int protocolId) {
        this.protocolId = protocolId;
        saveConnectionProfile();
    }

    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(String channelId) {
        this.channelId = channelId;
        saveConnectionProfile();
    }

    public int getProtocolNumber1() {
        return protocolNumber1;
    }

    public void setProtocolNumber1(int protocolNumber1) {
        this.protocolNumber1 = protocolNumber1;
        saveConnectionProfile();
    }

    public String getProtocolName() {
        return protocolName;
    }

    public void setProtocolName(String protocolName) {
        this.protocolName = protocolName;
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

    public String getMoodNameDashboard() {
        return moodNameDashboard;
    }

    public void setMoodNameDashboard(String moodNameDashboard) {
        this.moodNameDashboard = moodNameDashboard;
        saveConnectionProfile();
    }

    public int getActionType() {
        return actionType;
    }

    public void setActionType(int actionType) {
        this.actionType = actionType;
        saveConnectionProfile();
    }

    public String getMood_dashboard_dialogtitle() {
        return mood_dashboard_dialogtitle;
    }

    public void setMood_dashboard_dialogtitle(String mood_dashboard_dialogtitle) {
        this.mood_dashboard_dialogtitle = mood_dashboard_dialogtitle;
        saveConnectionProfile();
    }

    public String getMood_dashboard_dialogaction() {
        return mood_dashboard_dialogaction;
    }

    public void setMood_dashboard_dialogaction(String mood_dashboard_dialogaction) {
        this.mood_dashboard_dialogaction = mood_dashboard_dialogaction;
        saveConnectionProfile();
    }

    public String getPurposeIcon() {
        return purposeIcon;
    }

    public void setPurposeIcon(String purposeIcon) {
        this.purposeIcon = purposeIcon;
        saveConnectionProfile();
    }

    public String getLaunchPackageName() {
        return launchPackageName;
    }

    public void setLaunchPackageName(String launchPackageName) {
        this.launchPackageName = launchPackageName;
        saveConnectionProfile();
    }

    public String getLaunchUrl() {
        return launchUrl;
    }

    public void setLaunchUrl(String launchUrl) {
        this.launchUrl = launchUrl;
        saveConnectionProfile();
    }

    public int getProtocolNumber2() {
        return protocolNumber2;
    }

    public void setProtocolNumber2(int protocolNumber2) {
        this.protocolNumber2 = protocolNumber2;
        saveConnectionProfile();
    }

    public int getProtocolNumber3() {
        return protocolNumber3;
    }

    public void setProtocolNumber3(int protocolNumber3) {
        this.protocolNumber3 = protocolNumber3;
        saveConnectionProfile();
    }

    public String getIso2() {
        return iso2;
    }

    public void setIso2(String iso2) {
        this.iso2 = iso2;
        saveConnectionProfile();
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
        saveConnectionProfile();
    }

    public String getCountryBackgroundBitmap() {
        return countryBackgroundBitmap;
    }

    public void setCountryBackgroundBitmap(String countryBackgroundBitmap) {
        this.countryBackgroundBitmap = countryBackgroundBitmap;
        saveConnectionProfile();
    }

    public boolean isMultiPortEnabled() {
        return isMultiPortEnabled;
    }

    public void setMultiPortEnabled(boolean multiPortEnabled) {
        isMultiPortEnabled = multiPortEnabled;
        saveConnectionProfile();
    }

    public boolean isIKSEnabled() {
        return isIKSEnabled;
    }

    public void setIKSEnabled(boolean IKSEnabled) {
        isIKSEnabled = IKSEnabled;
    }

    public boolean isAutomaticPortEnabled() {
        return isAutomaticPortEnabled;
    }

    public void setAutomaticPortEnabled(boolean automaticPortEnabled) {
        isAutomaticPortEnabled = automaticPortEnabled;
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

    public boolean isSmartTorrentingEnabled() {
        return isSmartTorrentingEnabled;
    }

    public void setSmartTorrentingEnabled(boolean smartTorrentingEnabled) {
        isSmartTorrentingEnabled = smartTorrentingEnabled;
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

    public boolean isSplitTunnelingEnabled() {
        return isSplitTunnelingEnabled;
    }

    public void setSplitTunnelingEnabled(boolean splitTunnelingEnabled) {
        isSplitTunnelingEnabled = splitTunnelingEnabled;
        saveConnectionProfile();
    }

    public boolean isSmartConnectEnabled() {
        return isSmartConnectEnabled;
    }

    public void setSmartConnectEnabled(boolean smartConnectEnabled) {
        isSmartConnectEnabled = smartConnectEnabled;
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

    public int getCityId() {
        return cityId;
    }

    public void setCityId(int cityId) {
        this.cityId = cityId;
        saveConnectionProfile();
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
        saveConnectionProfile();
    }

    public String getAdvanceFeatureJSON() {
        return advanceFeatureJSON;
    }

    public void setAdvanceFeatureJSON(String advanceFeatureJSON) {
        this.advanceFeatureJSON = advanceFeatureJSON;
        saveConnectionProfile();
    }

    public String getAdvanceFeatureId() {
        return advanceFeatureId;
    }

    public void setAdvanceFeatureId(String advanceFeatureId) {
        this.advanceFeatureId = advanceFeatureId;
        saveConnectionProfile();
    }

    public String getSelectedServerType() {
        if(TextUtils.isEmpty(selectedServerType)){
            return "Smart Connect";
        }
        return selectedServerType;
    }

    public void setSelectedServerType(String selectedServerType) {
        this.selectedServerType = selectedServerType;
        saveConnectionProfile();
    }

    public int getProtocolSwitchNumber() {
        return protocolSwitchNumber;
    }

    public void setProtocolSwitchNumber(int protocolSwitchNumber) {
        this.protocolSwitchNumber = protocolSwitchNumber;
        saveConnectionProfile();
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
        saveConnectionProfile();

    }
}
