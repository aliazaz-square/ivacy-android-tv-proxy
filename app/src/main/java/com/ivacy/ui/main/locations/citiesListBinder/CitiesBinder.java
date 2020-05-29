package com.ivacy.ui.main.locations.citiesListBinder;

import android.content.Context;
import android.content.res.Resources;

import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.cities.CitiesRepository;
import com.datalayermodule.db.dbModels.cities.CitiesTable;
import com.datalayermodule.db.dbModels.countries.CountriesRepository;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.ivacy.ui.ConnectionProfile;

import java.util.ArrayList;
import java.util.List;

import io.realm.RealmList;
import io.realm.RealmResults;

/**
 * Created by asad on 8/28/17.
 */

public class CitiesBinder {
    public List<CitiesListModel> cities;
    Context context;
    List<CitiesListModel> citiesList = new ArrayList<>();

    public CitiesBinder(Context context) {
        this.context = context;
        cities = new ArrayList<>();
        citiesList = new ArrayList<>();
        listInit(ConnectionProfile.getConnectingProfile().getProtocolId());
    }

    private void listInit(){

        CountriesRepository countriesRepository = new CountriesRepository();
        final CitiesRepository citiesRepository = new CitiesRepository();
        countriesRepository.getAllCountries(new RealmResultCallback<CountriesTable>() {
            @Override
            public void onSuccess(final RealmResults<CountriesTable> contlist) {

                if(contlist != null){
                    for(int i=0; i<contlist.size(); i++){

                        final int finalI = i;

                        citiesRepository.getAllCitiesByCountryId(contlist.get(i).getId(), new CollectionCallback<CitiesTable>() {
                            @Override
                            public void onSuccess(RealmList<CitiesTable> list) {

                                if(list != null){
                                    for(int j=0; j<list.size(); j++){
                                        CitiesListModel city = new CitiesListModel();
                                        city.setCountryName(contlist.get(finalI).getName());
                                        Resources resources = context.getResources();
                                        int resourceId = resources.getIdentifier("ic_flag_"+contlist.get(finalI).getIso_code().toLowerCase(), "drawable",
                                                context.getPackageName());
                                        city.setCountryIcon(resourceId+"");
                                        city.setCountryId(contlist.get(finalI).getId());
                                        city.setCityName(list.get(j).getName());
                                        city.setCityId(list.get(j).getId());

                                        if(!citiesList.contains(city)) {
                                            citiesList.add(city);
                                        }
                                    }
                                }

                            }

                            @Override
                            public void onError(String message) {

                            }
                        });
                    }
                }


                CitiesListModel city = new CitiesListModel();
                city.setCountryName("Any");
                Resources resources = context.getResources();
                int resourceId = resources.getIdentifier("ivacy_launcher", "mipmap",
                        context.getPackageName());
                city.setCountryIcon("" + resourceId);
                city.setCityName("Automatic");
                citiesList.add(0,city);

            }

            @Override
            public void onError(String message) {

            }
        });

        cities = citiesList;

        //MainActivity mainActivity = (MainActivity)context;

    }



    private void listInit(int protocolId){

        CountriesRepository countriesRepository = new CountriesRepository();
        final CitiesRepository citiesRepository = new CitiesRepository();
        countriesRepository.getAllCountryByProtocolId(String.valueOf(protocolId), new RealmResultCallback<CountriesTable>() {
            @Override
            public void onSuccess(final RealmResults<CountriesTable> contlist) {
                if(contlist != null){
                    for(int i=0; i<contlist.size(); i++){
                        final int finalI = i;
                        citiesRepository.getAllCitiesByCountryId(contlist.get(i).getId(), new CollectionCallback<CitiesTable>() {
                            @Override
                            public void onSuccess(RealmList<CitiesTable> list) {

                                if(list != null){
                                    for(int j=0; j<list.size(); j++){
                                        CitiesListModel city = new CitiesListModel();
                                        city.setCountryName(contlist.get(finalI).getName());
                                        Resources resources = context.getResources();
                                        int resourceId = resources.getIdentifier("ic_flag_"+contlist.get(finalI).getIso_code().toLowerCase(), "drawable",
                                                context.getPackageName());
                                        city.setCountryIcon(resourceId+"");
                                        city.setCountryId(contlist.get(finalI).getId());
                                        city.setCityName(list.get(j).getName());
                                        city.setCityId(list.get(j).getId());

                                        if(!citiesList.contains(city)) {
                                            citiesList.add(city);
                                        }
                                    }
                                }

                            }

                            @Override
                            public void onError(String message) {

                            }
                        });
                    }
                }


                CitiesListModel city = new CitiesListModel();
                city.setCountryName("Any");
                Resources resources = context.getResources();
                int resourceId = resources.getIdentifier("ic_globe", "drawable",
                        context.getPackageName());
                city.setCountryIcon("" + resourceId);
                city.setCityName("Automatic");
                citiesList.add(0,city);

            }

            @Override
            public void onError(String message) {

            }
        });

        cities = citiesList;


    }

}
