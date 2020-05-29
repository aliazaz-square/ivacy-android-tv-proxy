package com.datalayermodule.db.dbModels.mixpanel;


import com.datalayermodule.db.dbModels.countries.CountriesTable;

import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 7/28/17.
 */

public class MixpanelTable extends RealmObject {

    @PrimaryKey
    private String id;
    @Required
    private String name;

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

}
