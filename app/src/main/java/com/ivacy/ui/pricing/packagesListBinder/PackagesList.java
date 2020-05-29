package com.ivacy.ui.pricing.packagesListBinder;

import android.content.Context;

import com.ivacy.data.models.APackage;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by munib on 9/26/17.
 */



public class PackagesList {
    public List<APackage> packages;
    Context context;

    public PackagesList(Context context) {
        this.context = context;
        packages = new ArrayList<>();
        listInit();
    }

    private void listInit(){

        List<APackage> list = new ArrayList<>();

        APackage aPackage = new APackage();

        aPackage.setSFeaturedTitle("1 YEAR FREE");
        aPackage.setIIsFeatured("1");
        aPackage.setSPackageTitle("1 Month");

        for(int i=0; i<=4; i++){
            list.add(aPackage);
        }

        packages = list;


    }


}
