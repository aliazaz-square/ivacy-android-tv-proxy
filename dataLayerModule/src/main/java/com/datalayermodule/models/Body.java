
package com.datalayermodule.models;

import java.util.List;
import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Body implements Parcelable
{

    @Json(name = "purpose")
    @Expose
    private List<Purpose> purpose = null;
    @Json(name = "country")
    @Expose
    private List<Country> country = null;
    @Json(name = "city")
    @Expose
    private List<City> city = null;
    @Json(name = "data_center")
    @Expose
    private List<DataCenter> data_center = null;
    @Json(name = "protocol")
    @Expose
    private List<Protocol> protocol = null;
    @Json(name = "channel")
    @Expose
    private List<Channel> channel = null;
    @Json(name = "city_protocol")
    @Expose
    private List<CityProtocol> city_protocol = null;
    @Json(name = "country_channel")
    @Expose
    private List<CountryChannel> country_channel = null;
    @Json(name = "country_purpose")
    @Expose
    private List<CountryPurpose> country_purpose = null;
    @Json(name = "country_protocol")
    @Expose
    private List<CountryProtocol> country_protocol = null;
    @Json(name = "mixpanel_event")
    @Expose
    private List<String> mixpanel_event = null;
    @Json(name = "external_link")
    @Expose
    private ExternalLinks external_link;
    @Json(name = "advance_feature")
    @Expose
    private List<AdvanceFeature> advance_feature = null;
    @Json(name = "country_advance_feature")
    @Expose
    private List<CountryAdvanceFeature> country_advance_feature = null;
    @Json(name = "property")
    @Expose
    private Properties property;

    public final static Parcelable.Creator<Body> CREATOR = new Creator<Body>() {


        @SuppressWarnings({
                "unchecked"
        })
        public Body createFromParcel(Parcel in) {
            return new Body(in);
        }

        public Body[] newArray(int size) {
            return (new Body[size]);
        }

    }
            ;

    protected Body(Parcel in) {
        in.readList(this.purpose, (com.datalayermodule.models.Purpose.class.getClassLoader()));
        in.readList(this.country, (com.datalayermodule.models.Country.class.getClassLoader()));
        in.readList(this.city, (com.datalayermodule.models.City.class.getClassLoader()));
        in.readList(this.data_center, (com.datalayermodule.models.DataCenter.class.getClassLoader()));
        in.readList(this.protocol, (com.datalayermodule.models.Protocol.class.getClassLoader()));
        in.readList(this.channel, (com.datalayermodule.models.Channel.class.getClassLoader()));
        in.readList(this.city_protocol, (com.datalayermodule.models.CityProtocol.class.getClassLoader()));
        in.readList(this.country_channel, (com.datalayermodule.models.CountryChannel.class.getClassLoader()));
        in.readList(this.country_purpose, (com.datalayermodule.models.CountryPurpose.class.getClassLoader()));
        in.readList(this.country_protocol, (com.datalayermodule.models.CountryProtocol.class.getClassLoader()));
        in.readList(this.mixpanel_event, (java.lang.String.class.getClassLoader()));
        this.external_link = ((ExternalLinks) in.readValue((ExternalLinks.class.getClassLoader())));
        in.readList(this.advance_feature, (com.datalayermodule.models.AdvanceFeature.class.getClassLoader()));
        in.readList(this.country_advance_feature, (com.datalayermodule.models.CountryAdvanceFeature.class.getClassLoader()));
        this.property = ((Properties) in.readValue((Properties.class.getClassLoader())));
    }

    public Body() {
    }



    public List<Purpose> getPurpose() {
        return purpose;
    }

    public void setPurpose(List<Purpose> purpose) {
        this.purpose = purpose;
    }

    public List<Country> getCountry() {
        return country;
    }

    public void setCountry(List<Country> country) {
        this.country = country;
    }

    public List<City> getCity() {
        return city;
    }

    public void setCity(List<City> city) {
        this.city = city;
    }

    public List<DataCenter> getData_center() {
        return data_center;
    }

    public void setData_center(List<DataCenter> data_center) {
        this.data_center = data_center;
    }

    public List<Protocol> getProtocol() {
        return protocol;
    }

    public void setProtocol(List<Protocol> protocol) {
        this.protocol = protocol;
    }

    public List<Channel> getChannel() {
        return channel;
    }

    public void setChannel(List<Channel> channel) {
        this.channel = channel;
    }

    public List<CityProtocol> getCity_protocol() {
        return city_protocol;
    }

    public void setCity_protocol(List<CityProtocol> city_protocol) {
        this.city_protocol = city_protocol;
    }

    public List<CountryChannel> getCountry_channel() {
        return country_channel;
    }

    public void setCountry_channel(List<CountryChannel> country_channel) {
        this.country_channel = country_channel;
    }

    public List<CountryPurpose> getCountry_purpose() {
        return country_purpose;
    }

    public void setCountry_purpose(List<CountryPurpose> country_purpose) {
        this.country_purpose = country_purpose;
    }

    public List<CountryProtocol> getCountry_protocol() {
        return country_protocol;
    }

    public void setCountry_protocol(List<CountryProtocol> country_protocol) {
        this.country_protocol = country_protocol;
    }

    public List<String> getMixpanel_event() {
        return mixpanel_event;
    }

    public void setMixpanel_event(List<String> mixpanel_event) {
        this.mixpanel_event = mixpanel_event;
    }

    public ExternalLinks getExternal_link() {
        return external_link;
    }

    public void setExternal_link(ExternalLinks external_link) {
        this.external_link = external_link;
    }

    public List<AdvanceFeature> getAdvance_feature() {
        return advance_feature;
    }

    public void setAdvance_feature(List<AdvanceFeature> advance_feature) {
        this.advance_feature = advance_feature;
    }

    public List<CountryAdvanceFeature> getCountry_advance_feature() {
        return country_advance_feature;
    }

    public void setCountry_advance_feature(List<CountryAdvanceFeature> country_advance_feature) {
        this.country_advance_feature = country_advance_feature;
    }

    public Properties getProperty() {
        return property;
    }

    public void setProperty(Properties property) {
        this.property = property;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(purpose);
        dest.writeList(country);
        dest.writeList(city);
        dest.writeList(data_center);
        dest.writeList(protocol);
        dest.writeList(channel);
        dest.writeList(city_protocol);
        dest.writeList(country_channel);
        dest.writeList(country_purpose);
        dest.writeList(country_protocol);
        dest.writeList(mixpanel_event);
        dest.writeValue(external_link);
        dest.writeList(advance_feature);
        dest.writeList(country_advance_feature);
        dest.writeValue(property);
    }

    public int describeContents() {
        return  0;
    }



}