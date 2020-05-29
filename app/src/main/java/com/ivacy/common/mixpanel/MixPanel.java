package com.ivacy.common.mixpanel;

import android.content.ContentValues;

/**
 * Created by munib on 6/8/17.
 */

public class MixPanel {

    public static final String TABLE = "mix_panel";
    public static String QUERY = "SELECT * from "+TABLE;

    public static final String MIXPANEL_EVENTS = "mixpanel_events";

    private String mixPanelEvents;

    public String getMixPanelEvents() {
        return mixPanelEvents;
    }

    public void setMixPanelEvents(String mixPanelEvents) {
        this.mixPanelEvents = mixPanelEvents;
    }


    public static final class Builder {
        private final ContentValues values = new ContentValues();

        public MixPanel.Builder mixPanelEvents(String mixPanelEvents) {
            values.put(MIXPANEL_EVENTS, mixPanelEvents);
            return this;
        }

        public ContentValues build() {
            return values; // TODO defensive copy?
        }
    }

}