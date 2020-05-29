package com.datalayermodule.db.dbModels.purpose;


import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureTable;
import com.datalayermodule.db.dbModels.channels.ChannelsTable;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.datalayermodule.db.dbModels.failovers.FailoversTable;
import com.datalayermodule.models.AdvanceFeature;

import io.realm.RealmList;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.Required;

/**
 * Created by asad on 7/28/17.
 */

public class PurposeTable extends RealmObject {

    @PrimaryKey
    private String id;
    @Required
    private String title;
    @Required
    private String cta;
    @Required
    private String recommend_protocol;
    @Required
    private String screen_template;
    @Required
    private String description;
    @Required
    private String status;
    @Required
    private String icon_url;
    private RealmList<CountriesTable> countries = new RealmList<>();
    private RealmList<ChannelsTable> channels = new RealmList<>();
    private RealmList<AdvanceFeatureTable> advanceFeatures = new RealmList<>();
    private RealmList<FailoversTable> failovers = new RealmList<>();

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

    public String getCta() {
        return cta;
    }

    public void setCta(String cta) {
        this.cta = cta;
    }

    public String getIcon_url() {
        return icon_url;
    }

    public void setIcon_url(String icon_url) {
        this.icon_url = icon_url;
    }

    public RealmList<CountriesTable> getCountries() {
        return countries;
    }

    public void setCountries(RealmList<CountriesTable> countries) {
        this.countries = countries;
    }

    public RealmList<ChannelsTable> getChannels() {
        return channels;
    }

    public void setChannels(RealmList<ChannelsTable> channels) {
        this.channels = channels;
    }

    public String getRecommend_protocol() {
        return recommend_protocol;
    }

    public void setRecommend_protocol(String recommend_protocol) {
        this.recommend_protocol = recommend_protocol;
    }

    public String getScreen_template() {
        return screen_template;
    }

    public void setScreen_template(String screen_template) {
        this.screen_template = screen_template;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
