package com.datalayermodule.db.dbModels.datacenters;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 7/28/17.
 */

public class DatacentersTable extends RealmObject {

    @PrimaryKey
    private String id;
    @Required
    private String name;
    @Required
    private String ping_ip_address;
    @Required
    private String status;
    @Required
    private String host_name;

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

    public String getPing_ip_address() {
        return ping_ip_address;
    }

    public void setPing_ip_address(String ping_ip_address) {
        this.ping_ip_address = ping_ip_address;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getHost_name() {
        return host_name;
    }

    public void setHost_name(String host_name) {
        this.host_name = host_name;
    }
}
