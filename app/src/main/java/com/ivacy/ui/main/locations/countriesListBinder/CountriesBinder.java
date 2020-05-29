package com.ivacy.ui.main.locations.countriesListBinder;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;

import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.countries.CountriesRepository;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.ivacy.R;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.main.locations.citiesListBinder.CitiesListModel;

import java.util.ArrayList;
import java.util.List;

import io.realm.RealmList;
import io.realm.RealmResults;

/**
 * Created by asad on 8/28/17.
 */

public class CountriesBinder {
    public List<CountriesListModel> countries;
    List<CountriesListModel> countryList = new ArrayList<>();
    Context context;

    public CountriesBinder(Context context, boolean tv) {
        this.context = context;
        countries = new ArrayList<>();
        countryList = new ArrayList<>();
        if(tv){
            listInitTv(ConnectionProfile.getConnectingProfile().getProtocolId()+"", ConnectionProfile.getConnectingProfile().getPurposeId()+"");
        }else{
            listInit(ConnectionProfile.getConnectingProfile().getProtocolId());
        }

    }

//    private void listInit(int protocolId){
//
//        CountriesRepository countriesRepository = new CountriesRepository();
//        countriesRepository.getAllCountryByProtocolId(protocolId+"", new CollectionCallback<CountriesTable>() {
//            @Override
//            public void onSuccess(RealmList<CountriesTable> list) {
//
//
//                    if(list != null){
//                        for (int i=0; i<list.size(); i++){
//                            CountriesListModel country = new CountriesListModel();
//                            Log.e("name",list.get(i).getName());
//                            country.setCountryName(list.get(i).getName());
//
//                            Resources resources = context.getResources();
//
//                            int resourceId = resources.getIdentifier("ic_flag_"+list.get(i).getIso_code().toLowerCase(), "drawable",
//                                    context.getPackageName());
//
//                            country.setCountryIcon("" + resourceId);
//
//                            country.setCountryId(list.get(i).getId());
//
//                            if(!countryList.contains(country)) {
//                                countryList.add(country);
//                            }
//                        }
//                    }
//
//
//                    CountriesListModel country = new CountriesListModel();
//                    country.setCountryName("Automatic");
//                    Resources resources = context.getResources();
//                    int resourceId = resources.getIdentifier("ic_globe", "drawable",
//                        context.getPackageName());
//                    country.setCountryIcon("" + resourceId);
//                    countryList.add(0,country);
//
//
//
//            }
//
//            @Override
//            public void onError(String message) {
//
//            }
//        });
//
//        countries = countryList;
//
//    }

    private void listInit(int protocolId){

        CountriesRepository countriesRepository = new CountriesRepository();
        countriesRepository.getAllCountryByProtocolId(String.valueOf(protocolId), new RealmResultCallback<CountriesTable>() {
            @Override
            public void onSuccess(RealmResults<CountriesTable> list) {
                if(list != null){
                    for (int i=0; i<list.size(); i++){
                        CountriesListModel country = new CountriesListModel();
                        country.setCountryName(list.get(i).getName());

                        Resources resources = context.getResources();

                        int resourceId = resources.getIdentifier("ic_flag_"+list.get(i).getIso_code().toLowerCase(), "drawable",
                                context.getPackageName());

                        country.setCountryIcon("" + resourceId);

                        country.setCountryId(list.get(i).getId());
                        countryList.add(country);
                    }
                }


                CountriesListModel country = new CountriesListModel();
                country.setCountryName("Automatic");
                Resources resources = context.getResources();
                int resourceId = resources.getIdentifier("ic_globe", "drawable",
                        context.getPackageName());
                country.setCountryIcon("" + resourceId);
                countryList.add(0,country);

            }

            @Override
            public void onError(String message) {

            }
        });

        countries = countryList;

    }

    private void listInitTv(String protocolId, String purposeId){

        final CountriesRepository countriesRepository = new CountriesRepository();
        countriesRepository.getAllCountryByProtocolAndPurposeId(protocolId, purposeId , new RealmResultCallback<CountriesTable>() {
            @Override
            public void onSuccess(RealmResults<CountriesTable> list) {

                if(list != null){
                    for (int i=0; i<list.size(); i++){
                        CountriesListModel country = new CountriesListModel();
                        country.setCountryName(list.get(i).getName());

                        Resources resources = context.getResources();

                        int resourceId = resources.getIdentifier("ic_flag_"+list.get(i).getIso_code().toLowerCase(), "drawable",
                                context.getPackageName());

                        country.setCountryIcon("" + resourceId);

                        country.setCountryId(list.get(i).getId());
                        countryList.add(country);
                    }
                }


                CountriesListModel country = new CountriesListModel();
                country.setCountryName("Automatic");
                Resources resources = context.getResources();
                int resourceId = resources.getIdentifier("ic_globe", "drawable",
                        context.getPackageName());
                country.setCountryIcon("" + resourceId);
                countryList.add(0,country);

            }

            @Override
            public void onError(String message) {

            }
        });

        countries = countryList;

    }

}
