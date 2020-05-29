package com.datalayermodule.db.dbModels.protocol;

import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;

import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 7/28/17.
 */

public class ProtocolTable extends RealmObject {

    @PrimaryKey
    private String id;
    @Required
    private String name;
    @Required
    private String protocol_number;
    @Required
    private String description;
    @Required
    private String security;
    @Required
    private String speed;
    @Required
    private String is_default;
    private RealmList<CitiesTable> cities = new RealmList<>();
    private RealmList<CountriesTable> countries = new RealmList<>();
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

    public String getProtocol_number() {
        return protocol_number;
    }

    public void setProtocol_number(String protocol_number) {
        this.protocol_number = protocol_number;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSecurity() {
        return security;
    }

    public void setSecurity(String security) {
        this.security = security;
    }

    public String getSpeed() {
        return speed;
    }

    public void setSpeed(String speed) {
        this.speed = speed;
    }

    public RealmList<CitiesTable> getCities() {
        return cities;
    }

    public void setCities(RealmList<CitiesTable> cities) {
        this.cities = cities;
    }

    public RealmList<CountriesTable> getCountries() {
        return countries;
    }

    public void setCountries(RealmList<CountriesTable> countries) {
        this.countries = countries;
    }

    public String getIs_default() {
        return is_default;
    }

    public void setIs_default(String is_default) {
        this.is_default = is_default;
    }

    public RealmList<FailoversTable> getFailovers() {
        return failovers;
    }

    public void setFailovers(RealmList<FailoversTable> failovers) {
        this.failovers = failovers;
    }
}
