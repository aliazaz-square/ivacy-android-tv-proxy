package com.datalayermodule.db.dbModels.channels;


import com.datalayermodule.db.dbModels.countries.CountriesTable;

import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 7/28/17.
 */

public class ChannelsTable extends RealmObject {

    @PrimaryKey
    private String id;
    @Required
    private String title;
    @Required
    private String recommend_protocol;
    private RealmList<CountriesTable> countries = new RealmList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public RealmList<CountriesTable> getCountries() {
        return countries;
    }

    public void setCountries(RealmList<CountriesTable> countries) {
        this.countries = countries;
    }

    public String getRecommend_protocol() {
        return recommend_protocol;
    }

    public void setRecommend_protocol(String recommend_protocol) {
        this.recommend_protocol = recommend_protocol;
    }
}
