
package com.datalayermodule.models.failovers;

import java.util.List;
import android.os.Parcel;
import android.os.Parcelable;

import com.datalayermodule.models.Properties;
import com.google.gson.annotations.Expose;
import com.squareup.moshi.Json;

public class Body implements Parcelable
{

    @Json(name = "country_failovers")
    private List<CountryFailover> country_failovers = null;
    @Json(name = "city_failovers")
    private List<CityFailover> city_failovers = null;
    @Json(name = "protocols_failovers")
    private List<ProtocolsFailover> protocols_failovers = null;
    @Json(name = "avf_failovers")
    private List<AvfFailover> avf_failovers = null;
    @Json(name = "purpose_failovers")
    private List<PurposeFailover> purpose_failovers = null;
    @Json(name = "failovers")
    private List<Failover> failovers = null;
    @Json(name = "property")
    @Expose
    private Properties property;

    public final static Creator<Body> CREATOR = new Creator<Body>() {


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
        in.readList(this.country_failovers, (com.datalayermodule.models.failovers.CountryFailover.class.getClassLoader()));
        in.readList(this.city_failovers, (com.datalayermodule.models.failovers.CityFailover.class.getClassLoader()));
        in.readList(this.protocols_failovers, (com.datalayermodule.models.failovers.ProtocolsFailover.class.getClassLoader()));
        in.readList(this.avf_failovers, (AvfFailover.class.getClassLoader()));
        in.readList(this.purpose_failovers, (com.datalayermodule.models.failovers.PurposeFailover.class.getClassLoader()));
        in.readList(this.failovers, (com.datalayermodule.models.failovers.Failover.class.getClassLoader()));
        this.property = ((Properties) in.readValue((Properties.class.getClassLoader())));
    }

    /**
     * No args constructor for use in serialization
     * 
     */
    public Body() {
    }

    /**
     * 
     * @param protocols_failovers
     * @param city_failovers
     * @param country_failovers
     * @param failovers
     * @param purpose_failovers
     * @param avf_failovers
     */
    public Body(List<CountryFailover> country_failovers, List<CityFailover> city_failovers, List<ProtocolsFailover> protocols_failovers, List<AvfFailover> avf_failovers, List<PurposeFailover> purpose_failovers, List<Failover> failovers,Properties property) {
        super();
        this.country_failovers = country_failovers;
        this.city_failovers = city_failovers;
        this.protocols_failovers = protocols_failovers;
        this.avf_failovers = avf_failovers;
        this.purpose_failovers = purpose_failovers;
        this.failovers = failovers;
        this.property = property;
    }

    public List<CountryFailover> getCountry_failovers() {
        return country_failovers;
    }

    public void setCountry_failovers(List<CountryFailover> country_failovers) {
        this.country_failovers = country_failovers;
    }

    public List<CityFailover> getCity_failovers() {
        return city_failovers;
    }

    public void setCity_failovers(List<CityFailover> city_failovers) {
        this.city_failovers = city_failovers;
    }

    public List<ProtocolsFailover> getProtocols_failovers() {
        return protocols_failovers;
    }

    public void setProtocols_failovers(List<ProtocolsFailover> protocols_failovers) {
        this.protocols_failovers = protocols_failovers;
    }

    public List<AvfFailover> getAvf_failovers() {
        return avf_failovers;
    }

    public void setAvf_failovers(List<AvfFailover> avf_failovers) {
        this.avf_failovers = avf_failovers;
    }

    public List<PurposeFailover> getPurpose_failovers() {
        return purpose_failovers;
    }

    public void setPurpose_failovers(List<PurposeFailover> purpose_failovers) {
        this.purpose_failovers = purpose_failovers;
    }

    public List<Failover> getFailovers() {
        return failovers;
    }

    public void setFailovers(List<Failover> failovers) {
        this.failovers = failovers;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(country_failovers);
        dest.writeList(city_failovers);
        dest.writeList(protocols_failovers);
        dest.writeList(avf_failovers);
        dest.writeList(purpose_failovers);
        dest.writeList(failovers);
        dest.writeValue(property);

    }

    public int describeContents() {
        return  0;
    }


    public Properties getProperty() {
        return property;
    }

    public void setProperty(Properties property) {
        this.property = property;
    }
}
