package com.datalayermodule.db.dbModels.advanceFeature;


import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;
import com.datalayermodule.db.dbModels.purpose.PurposeTable;

import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 7/28/17.
 */

public class AdvanceFeatureTable extends RealmObject {

    @PrimaryKey
    private String id;
    @Required
    private String name;
    @Required
    private String created_at;
    @Required
    private String updated_at;
    @Required
    private String status;
    @Required
    private String slug;
    private RealmList<CountriesTable> countries = new RealmList<>();
    private RealmList<PurposeTable> purposes = new RealmList<>();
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

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public String getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(String updated_at) {
        this.updated_at = updated_at;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public RealmList<CountriesTable> getCountries() {
        return countries;
    }

    public void setCountries(RealmList<CountriesTable> countries) {
        this.countries = countries;
    }

    public RealmList<PurposeTable> getPurposes() {
        return purposes;
    }

    public void setPurposes(RealmList<PurposeTable> purposes) {
        this.purposes = purposes;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public RealmList<FailoversTable> getFailovers() {
        return failovers;
    }

    public void setFailovers(RealmList<FailoversTable> failovers) {
        this.failovers = failovers;
    }
}
