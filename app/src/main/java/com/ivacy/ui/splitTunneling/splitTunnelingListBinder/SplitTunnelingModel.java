package com.ivacy.ui.splitTunneling.splitTunnelingListBinder;

import android.content.pm.ApplicationInfo;

/**
 * Created by asad on 9/6/17.
 */

public class SplitTunnelingModel {
    private ApplicationInfo appInfo;
    private boolean isChecked;

    public SplitTunnelingModel() {
    }


    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    public ApplicationInfo getAppInfo() {
        return appInfo;
    }

    public void setAppInfo(ApplicationInfo appInfo) {
        this.appInfo = appInfo;
    }
}
