package com.ivacy.ui.main.locations;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.fragments.BaseFragment;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.FragmentLocationsBinding;
import com.ivacy.ui.ItemsBinder;
import com.ivacy.ui.main.quickConnect.QuickConnectContract;
import com.squareup.picasso.Picasso;

import java.util.Locale;

import javax.inject.Inject;

/**
 * Created by asad on 8/24/17.
 */

public class LocationsFragment extends BaseFragment implements LocationsContract.View {

    @Inject
    IvacyRepository ivacyRepository;
    @Inject
    Picasso picasso;

    public LocationsContract.Presenter mPresenter;

    public static FragmentLocationsBinding binding;
    private boolean countries;

    private Tracker mTracker;

    public static boolean protocolChange;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_locations, container, false);
        View view = binding.getRoot();

        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AppController.get(getActivity()).getComponent().injectLocationsFragment(this);
        mPresenter = new LocationsPresenter(this, getActivity(), binding);
        mPresenter.listViewInit();
        AppController application = (AppController) getActivity().getApplication();
        mTracker = application.getDefaultTracker();
        onClickInit();
        countries = true;
    }

    @Override
    public void onResume() {
        super.onResume();
        if(protocolChange){
            mPresenter.listViewInit();
        }
        //using tracker variable to set Screen Name
        mTracker.setScreenName(getClass().getName());
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker.send(new HitBuilders.ScreenViewBuilder().build());
    }

    @Override
    public void onClickInit() {
        binding.rlCountries.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.countriesOnClick();
            }
        });

        binding.rlCities.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.citiesOnClick();
            }
        });


        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable arg0) {
                // TODO Auto-generated method stub
                String text = binding.etSearch.getText().toString().toLowerCase(Locale.getDefault());
                if(countries){
                    if(ItemsBinder.countriesAdapter!=null)
                    ItemsBinder.countriesAdapter.filter(text);
                }else{
                    if(ItemsBinder.citiesAdapter!=null)
                    ItemsBinder.citiesAdapter.filter(text);
                }
            }

            @Override
            public void beforeTextChanged(CharSequence arg0, int arg1,
                                          int arg2, int arg3) {
                // TODO Auto-generated method stub
            }

            @Override
            public void onTextChanged(CharSequence arg0, int arg1, int arg2,
                                      int arg3) {
                // TODO Auto-generated method stub
            }
        });

        binding.etSearch.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {

                if( !hasFocus) {

                    InputMethodManager imm =  (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                    if(imm!=null)
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);

                }
            }
        });

//        binding.lvCities.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
//                if(view.getId() == R.id.ivConnect) {
//                    mPresenter.citiesListItemClick(i);
//                }
//            }
//        });
//
//        binding.lvCountries.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
//                if(view.getId() == R.id.ivConnect) {
//                    mPresenter.countriesListItemClick(i);
//                }
//            }
//        });

    }

    @Override
    public void initSelectedViewForCountry() {
        countries = true;

        binding.ivCountriesTab.setImageResource(R.drawable.img_tabcountriesactive);
        binding.tvCountries.setTextColor(Color.parseColor("#ffffff"));
        binding.lvCountries.setVisibility(View.VISIBLE);

        binding.ivCitiesTab.setImageResource(R.drawable.img_tabcitiesinactive);
        binding.tvCities.setTextColor(Color.parseColor("#0b6684"));
        binding.lvCities.setVisibility(View.GONE);
    }

    @Override
    public void initSelectedViewForCity() {
        countries = false;

        binding.ivCountriesTab.setImageResource(R.drawable.img_tabcountriesinactive);
        binding.tvCountries.setTextColor(Color.parseColor("#0b6684"));
        binding.lvCountries.setVisibility(View.GONE);

        binding.ivCitiesTab.setImageResource(R.drawable.img_tabcitiesactive);
        binding.tvCities.setTextColor(Color.parseColor("#ffffff"));
        binding.lvCities.setVisibility(View.VISIBLE);
    }

    @Override
    public void setPresenter(QuickConnectContract.Presenter presenter) {

    }
}
