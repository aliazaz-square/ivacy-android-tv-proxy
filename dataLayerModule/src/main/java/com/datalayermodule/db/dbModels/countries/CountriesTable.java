package com.datalayermodule.db.dbModels.countries;

import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureTable;
import com.datalayermodule.db.dbModels.channels.ChannelsTable;
import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.datacenters.DatacentersTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;
import com.datalayermodule.db.dbModels.protocol.ProtocolTable;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;

import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 7/28/17.
 */

public class CountriesTable extends RealmObject {

    @PrimaryKey
    private String id;
    @Required
    private String name;
    @Required
    private String iso_code;
    @Required
    private String latitude;
    @Required
    private String longitude;
    @Required
    private String status;
    private RealmList<CitiesTable> cities = new RealmList<>();
    private RealmList<ProtocolTable> protocols = new RealmList<>();
    private RealmList<PurposeTable> purposes = new RealmList<>();
    private RealmList<DatacentersTable> datacenters = new RealmList<>();
    private RealmList<ChannelsTable> channels = new RealmList<>();
    private RealmList<AdvanceFeatureTable> advanceFeatures = new RealmList<>();
    private RealmList<FailoversTable> failovers = new RealmList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIso_code() {
        return iso_code;
    }

    public void setIso_code(String iso_code) {
        this.iso_code = iso_code;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public RealmList<CitiesTable> getCities() {
        return cities;
    }

    public void setCities(RealmList<CitiesTable> cities) {
        this.cities = cities;
    }

    public RealmList<ProtocolTable> getProtocols() {
        return protocols;
    }

    public void setProtocols(RealmList<ProtocolTable> protocols) {
        this.protocols = protocols;
    }

    public RealmList<PurposeTable> getPurposes() {
        return purposes;
    }

    public void setPurposes(RealmList<PurposeTable> purposes) {
        this.purposes = purposes;
    }

    public RealmList<DatacentersTable> getDatacenters() {
        return datacenters;
    }

    public void setDatacenters(RealmList<DatacentersTable> datacenters) {
        this.datacenters = datacenters;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public RealmList<ChannelsTable> getChannels() {
        return channels;
    }

    public void setChannels(RealmList<ChannelsTable> channels) {
        this.channels = channels;
    }

    public RealmList<AdvanceFeatureTable> getAdvanceFeatures() {
        return advanceFeatures;
    }

    public void setAdvanceFeatures(RealmList<AdvanceFeatureTable> advanceFeatures) {
        this.advanceFeatures = advanceFeatures;
    }

    public RealmList<FailoversTable> getFailovers() {
        return failovers;
    }

    public void setFailovers(RealmList<FailoversTable> failovers) {
        this.failovers = failovers;
    }
}
