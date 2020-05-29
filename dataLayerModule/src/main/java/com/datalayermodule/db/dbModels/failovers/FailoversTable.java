package com.datalayermodule.db.dbModels.failovers;

import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureTable;
import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.protocol.ProtocolTable;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;

import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 12/18/17.
 */

public class FailoversTable extends RealmObject {

    @PrimaryKey
    private String id;
    @Required
    private String failover_id;
    @Required
    private String failover;

    private RealmList<CitiesTable> cities = new RealmList<>();
    private RealmList<ProtocolTable> protocols = new RealmList<>();
    private RealmList<PurposeTable> purposes = new RealmList<>();
    private RealmList<CountriesTable> countries = new RealmList<>();
    private RealmList<AdvanceFeatureTable> advanceFeatures = new RealmList<>();

    public String getFailover_id() {
        return failover_id;
    }

    public void setFailover_id(String failover_id) {
        this.failover_id = failover_id;
    }

    public String getFailover() {
        return failover;
    }

    public void setFailover(String failover) {
        this.failover = failover;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public RealmList<AdvanceFeatureTable> getAdvanceFeatures() {
        return advanceFeatures;
    }

    public void setAdvanceFeatures(RealmList<AdvanceFeatureTable> advanceFeatures) {
        this.advanceFeatures = advanceFeatures;
    }

    public RealmList<CountriesTable> getCountries() {
        return countries;
    }

    public void setCountries(RealmList<CountriesTable> countries) {
        this.countries = countries;
    }
}
