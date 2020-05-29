package com.ivacy.ui.purposeDetails.purposeDetailsBinderList;

/**
 * Created by asad on 9/7/17.
 */

public class PurposeDetailsModel {
    private String CountryName;
    private String CountryId;
    private String CountryIcon;
    private String ServerName;

    public PurposeDetailsModel() {
    }

    public String getCountryName() {
        return CountryName;
    }

    public void setCountryName(String countryName) {
        CountryName = countryName;
    }

    public String getCountryId() {
        return CountryId;
    }

    public void setCountryId(String countryId) {
        CountryId = countryId;
    }

    public String getCountryIcon() {
        return CountryIcon;
    }

    public void setCountryIcon(String countryIcon) {
        CountryIcon = countryIcon;
    }

    public String getServerName() {
        return ServerName;
    }

    public void setServerName(String serverName) {
        ServerName = serverName;
    }
}
