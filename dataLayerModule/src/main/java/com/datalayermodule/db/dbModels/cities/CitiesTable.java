package com.datalayermodule.db.dbModels.cities;

import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.datacenters.DatacentersTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;
import com.datalayermodule.db.dbModels.protocol.ProtocolTable;

import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 7/28/17.
 */

public class CitiesTable extends RealmObject {
    @PrimaryKey
    private String id;
    @Required
    private String name;
    private RealmList<ProtocolTable> protocols = new RealmList<>();
    private RealmList<DatacentersTable> datacenters = new RealmList<>();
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

    public RealmList<ProtocolTable> getProtocols() {
        return protocols;
    }

    public void setProtocols(RealmList<ProtocolTable> protocols) {
        this.protocols = protocols;
    }

    public RealmList<DatacentersTable> getDatacenters() {
        return datacenters;
    }

    public void setDatacenters(RealmList<DatacentersTable> datacenters) {
        this.datacenters = datacenters;
    }

    public RealmList<FailoversTable> getFailovers() {
        return failovers;
    }

    public void setFailovers(RealmList<FailoversTable> failovers) {
        this.failovers = failovers;
    }
}
