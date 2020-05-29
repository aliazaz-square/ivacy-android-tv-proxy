package com.ivacy.ui.main.locations.citiesListBinder;

/**
 * Created by asad on 8/28/17.
 */

public class CitiesListModel {
    private String CityName;
    private String CityId;
    private String CountryName;
    private String CountryId;
    private String CountryIcon;

    public CitiesListModel() {

    }

    public String getCityName() {
        return CityName;
    }

    public void setCityName(String cityName) {
        CityName = cityName;
    }

    public String getCityId() {
        return CityId;
    }

    public void setCityId(String cityId) {
        CityId = cityId;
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
            CitiesListModel city = (CitiesListModel) object;
            if (this.CityId.equals(city.getCityId()) && this.CityName.equals(city.getCityName())) {
                result = true;
            }
        }
        return result;
    }
}
