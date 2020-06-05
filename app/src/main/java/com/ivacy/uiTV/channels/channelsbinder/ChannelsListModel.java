package com.ivacy.uiTV.channels.channelsbinder;

/**
 * Created by asad on 8/28/17.
 */

public class ChannelsListModel {
    private String CountryName;
    private String CountryId;
    private String CountryIcon;

    public ChannelsListModel() {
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

    @Override
    public boolean  equals (Object object) {
        boolean result = false;
        if (object == null || object.getClass() != getClass()) {
            result = false;
        } else {
            com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel country = (com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel) object;
            if (this.CountryId.equals(country.getCountryId()) && this.CountryName.equals(country.getCountryName())) {
                result = true;
            }
        }
        return result;
    }
}
