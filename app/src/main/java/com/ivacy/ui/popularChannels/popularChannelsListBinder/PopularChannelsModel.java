package com.ivacy.ui.popularChannels.popularChannelsListBinder;

/**
 * Created by asad on 9/8/17.
 */

public class PopularChannelsModel {
    private String ChannelName;
    private String ChannelId;
    private String ChannelLocation;

    public PopularChannelsModel() {
    }

    public String getChannelName() {
        return ChannelName;
    }

    public void setChannelName(String channelName) {
        ChannelName = channelName;
    }

    public String getChannelLocation() {
        return ChannelLocation;
    }

    public void setChannelLocation(String channelLocation) {
        ChannelLocation = channelLocation;
    }

    public String getChannelId() {
        return ChannelId;
    }

    public void setChannelId(String channelId) {
        ChannelId = channelId;
    }
}
