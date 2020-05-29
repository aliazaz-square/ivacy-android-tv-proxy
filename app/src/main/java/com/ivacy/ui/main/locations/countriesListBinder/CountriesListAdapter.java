package com.ivacy.ui.main.locations.countriesListBinder;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.databinding.DataBindingUtil;

import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.ItemCountriesBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.locations.LocationsFragment;
import com.ivacy.ui.main.locations.citiesListBinder.CitiesListModel;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.ivacy.ui.pricing.PricingActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by asad on 8/28/17.
 */

public class CountriesListAdapter extends BaseAdapter {

    private Context context;
    private List<CountriesListModel> countriesList = new ArrayList<CountriesListModel>();
    private ArrayList<CountriesListModel> arraylist;

    public CountriesListAdapter(Context context, List<CountriesListModel> countriesList) {
        this.context = context;
        this.countriesList = countriesList;
        this.arraylist = new ArrayList<CountriesListModel>();
        this.arraylist.addAll(countriesList);
    }

    @Override
    public int getCount() {
        return countriesList.size();
    }

    @Override
    public CountriesListModel getItem(int position) {
        return countriesList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        ItemCountriesBinding binding;

        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) viewGroup.getContext().getSystemService
                    (Context.LAYOUT_INFLATER_SERVICE);
            binding = ItemCountriesBinding.inflate(inflater,viewGroup,false);
        }
        else {
            binding = DataBindingUtil.getBinding(view);
        }

        binding.ivConnect.setOnClickListener(ivConnectListener);

        binding.setCountry(countriesList.get(i));

        return binding.getRoot();
    }

    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase(Locale.getDefault());
        countriesList.clear();
        if (charText.length() == 0) {
            countriesList.addAll(arraylist);
        } else {
            for (CountriesListModel wp : arraylist) {
                if (wp.getCountryName().toLowerCase(Locale.getDefault())
                        .contains(charText)) {
                    countriesList.add(wp);
                }
            }
        }
        notifyDataSetChanged();

        if(countriesList.size()==0) {
            Utilities.showSnackBarSingleline(context, context.getString(R.string.no_record_found));
        }else{
            Utilities.hideSnackBar(context);
        }
    }

    private View.OnClickListener ivConnectListener = new View.OnClickListener() {
        @Override
        public void onClick(final View v) {

            if(!Utilities.isVPNConnecting(context)) {
                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        final int position = LocationsFragment.binding.lvCountries.getPositionForView((View) v.getParent());

                        CountriesListModel country = (CountriesListModel) LocationsFragment.binding.lvCountries.getItemAtPosition(position);
                        if (TextUtils.isEmpty(country.getCountryId())) {
                            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
                            ConnectionProfile.getConnectingProfile().setCountryId(0);
                            ConnectionProfile.getConnectingProfile().setPurposeId(0);
                            ConnectionProfile.getConnectingProfile().setChannelId(0);

                            ConnectionProfile.getConnectingProfile().setSelectedServerType("Smart Connect");

                        } else {

                            ConnectionProfile.getConnectingProfile().setSelectedServerType("Country");

                            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                            ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(country.getCountryId()));
                            ConnectionProfile.getConnectingProfile().setCountryName(country.getCountryName());
                            ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(country.getCountryIcon()));
                            ConnectionProfile.getConnectingProfile().setCityId(0);
                            ConnectionProfile.getConnectingProfile().setCityName("");
                            ConnectionProfile.getConnectingProfile().setPurposeId(0);
                            ConnectionProfile.getConnectingProfile().setChannelId(0);
                        }

                        ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                        ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                        ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");


                        if (!Utilities.getSavedBoolean(context, Constants.LOGIN_CHK)) {
                            Intent intent = new Intent(context, LoginActivity.class);
                            context.startActivity(intent);
                            ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
                            QuickConnectPresenter.updateBottomView(context, false);

                        } else if (ConnectionProfile.getConnectingProfile().getiIsPremium() < 1) {
                            Intent intent = new Intent(context, PricingActivity.class);
                            context.startActivity(intent);
                            ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
                            QuickConnectPresenter.updateBottomView(context, false);


                        }else{
                            MainActivity.viewPager.setCurrentItem(1);

                            QuickConnectPresenter.updateBottomView(context, true);

                        }



                    }
                }, 100);
            }else{

                AppController.getInstance().getAtomManager().disconnect(context);
                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        final int position = LocationsFragment.binding.lvCountries.getPositionForView((View) v.getParent());

                        CountriesListModel country = (CountriesListModel) LocationsFragment.binding.lvCountries.getItemAtPosition(position);
                        if (TextUtils.isEmpty(country.getCountryId())) {
                            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
                            ConnectionProfile.getConnectingProfile().setCountryId(0);
                            ConnectionProfile.getConnectingProfile().setPurposeId(0);
                            ConnectionProfile.getConnectingProfile().setChannelId(0);

                            ConnectionProfile.getConnectingProfile().setSelectedServerType("Smart Connect");

                        } else {

                            ConnectionProfile.getConnectingProfile().setSelectedServerType("Country");

                            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                            ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(country.getCountryId()));
                            ConnectionProfile.getConnectingProfile().setCountryName(country.getCountryName());
                            ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(country.getCountryIcon()));
                            ConnectionProfile.getConnectingProfile().setCityId(0);
                            ConnectionProfile.getConnectingProfile().setCityName("");
                            ConnectionProfile.getConnectingProfile().setPurposeId(0);
                            ConnectionProfile.getConnectingProfile().setChannelId(0);
                        }

                        ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                        ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                        ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");

                        MainActivity.viewPager.setCurrentItem(1);
                        QuickConnectPresenter.updateBottomView(context, true);

                    }
                }, 600);
               // Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
            }

        }
    };
}
