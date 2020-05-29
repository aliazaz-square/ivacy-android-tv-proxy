package com.ivacy.ui.main;

/**
 * Created by asad on 1/5/17.
 */

public class DrawerItemModel {

    public int icon;
    public String name;
    public boolean tbCheck;
    public boolean arrowCheck;

    // Constructor.
    public DrawerItemModel(int icon, String name, boolean tbCheck, boolean arrowCheck) {

        this.icon = icon;
        this.name = name;
        this.tbCheck = tbCheck;
        this.arrowCheck = arrowCheck;
    }
}
