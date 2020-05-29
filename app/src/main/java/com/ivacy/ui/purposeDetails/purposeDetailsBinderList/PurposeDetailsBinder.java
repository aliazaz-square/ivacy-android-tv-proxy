package com.ivacy.ui.purposeDetails.purposeDetailsBinderList;

import android.content.Context;
import android.content.res.Resources;
import android.widget.ListView;

import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.callbacks.RealmResultCallback;
import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureRepository;
import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureTable;
import com.datalayermodule.db.dbModels.countries.CountriesRepository;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.ivacy.R;
import com.ivacy.ui.ConnectionProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.realm.RealmList;
import io.realm.RealmResults;

/**
 * Created by asad on 9/7/17.
 */

public class PurposeDetailsBinder {
    public static List<PurposeDetailsModel> countriesList = new ArrayList<>();
    public static List<PurposeDetailsModel> advCountriesList = new ArrayList<>();
    public List<PurposeDetailsModel> countries;
    //RealmList<CountriesTable> countriesByPurposeList = new RealmList<>();
    Context context;

    String purposeId;
    String actionType;

    ListView listView;

    public PurposeDetailsBinder(Context context, ListView listView, String purposeId, String actionType) {
        this.context = context;
        this.purposeId = purposeId;
        this.actionType = actionType;
        this.listView = listView;
        countries = new ArrayList<>();
        countriesList = new ArrayList<>();
        advCountriesList = new ArrayList<>();
        listInit(ConnectionProfile.getConnectingProfile().getProtocolId()+"",purposeId);
    }

    private void listInit(String protocolId,String purposeId) {

        final CountriesRepository countriesRepository = new CountriesRepository();
        countriesRepository.getAllCountryByProtocolAndPurposeId(protocolId, purposeId , new RealmResultCallback<CountriesTable>() {
            @Override
            public void onSuccess(RealmResults<CountriesTable> list) {

                if (list != null) {
                    //countriesByPurposeList = list;
                    for (int i = 0; i < list.size(); i++) {
                        PurposeDetailsModel country = new PurposeDetailsModel();

                        country.setCountryName(list.get(i).getName());

                        country.setServerName("");

                        Resources resources = context.getResources();

                        int resourceId = resources.getIdentifier("ic_flag_" + list.get(i).getIso_code().toLowerCase(), "drawable",
                                context.getPackageName());

                        country.setCountryIcon("" + resourceId);

                        country.setCountryId(list.get(i).getId());
                        countriesList.add(country);

                    }
                }
            }

            @Override
            public void onError(String message) {

            }
        });


//        countriesRepository.getAllCountryByProtocolId(protocolId+"", new CollectionCallback<CountriesTable>() {
//            @Override
//            public void onSuccess(RealmList<CountriesTable> list) {
//                if(list != null) {
//                    countriesByPurposeList = list;
//                    for (int i = 0; i < list.size(); i++) {
//                        PurposeDetailsModel country = new PurposeDetailsModel();
//
//                        country.setCountryName(list.get(i).getName());
//
//                        country.setServerName("");
//
//                        Resources resources = context.getResources();
//
//                        int resourceId = resources.getIdentifier("ic_flag_" + list.get(i).getIso_code().toLowerCase(), "drawable",
//                                context.getPackageName());
//
//                        country.setCountryIcon("" + resourceId);
//
//                        country.setCountry_id(list.get(i).getId());
//                        countriesList.add(country);
//
//                    }
//
//                }
//            }
//
//            @Override
//            public void onError(String message) {
//
//            }
//        });

        if (actionType.equals("1")) {

            countriesRepository.getAllCountryByAdvanceFeaturePurposeIdProtocolId(protocolId, purposeId, new RealmResultCallback<CountriesTable>() {
                @Override
                public void onSuccess(RealmResults<CountriesTable> list) {
                    if (list != null) {

                        for (int j = 0; j < list.size(); j++) {
                            PurposeDetailsModel country = new PurposeDetailsModel();

                            country.setCountryName(list.get(j).getName());

                            country.setServerName(context.getString(R.string.premium_server));

                            Resources resources = context.getResources();

                            int resourceId = resources.getIdentifier("ic_flag_" + list.get(j).getIso_code().toLowerCase(), "drawable",
                                    context.getPackageName());

                            country.setCountryIcon("" + resourceId);

                            country.setCountryId(list.get(j).getId());
                            advCountriesList.add(country);
                        }

                    }
                }

                @Override
                public void onError(String message) {

                }
            });

        }

        countries = countriesList;

        PurposeDetailsAdapter purposeDetailsAdapter = new PurposeDetailsAdapter(context, countries);
        listView.setAdapter(purposeDetailsAdapter);

    }
}
