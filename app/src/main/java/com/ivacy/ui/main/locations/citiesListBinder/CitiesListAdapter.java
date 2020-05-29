package com.ivacy.ui.main.locations.citiesListBinder;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.databinding.DataBindingUtil;

import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.ItemCitiesBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.locations.LocationsFragment;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.ivacy.ui.pricing.PricingActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by asad on 8/28/17.
 */

public class CitiesListAdapter extends BaseAdapter {

    private Context context;
    private List<CitiesListModel> citiesList = new ArrayList<CitiesListModel>();
    private ArrayList<CitiesListModel> arraylist;
    private static LayoutInflater inflater=null;
    LocationsFragment  locationsFragment;

    public CitiesListAdapter(Context context, List<CitiesListModel> citiesList) {
        this.context = context;
        this.citiesList = citiesList;
        this.arraylist = new ArrayList<CitiesListModel>();
        this.arraylist.addAll(citiesList);
    }

    @Override
    public int getCount() {
        return citiesList.size();
    }

    @Override
    public CitiesListModel getItem(int position) {
        return citiesList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        final ItemCitiesBinding binding;

        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) viewGroup.getContext().getSystemService
                    (Context.LAYOUT_INFLATER_SERVICE);
            binding = ItemCitiesBinding.inflate(inflater,viewGroup,false);
        }
        else {
            binding = DataBindingUtil.getBinding(view);
        }

        binding.ivConnect.setOnClickListener(ivConnectListener);

        binding.setCity(citiesList.get(i));

        return binding.getRoot();
    }

    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase(Locale.getDefault());
        citiesList.clear();
        if (charText.length() == 0) {
            citiesList.addAll(arraylist);
        } else {
            for (CitiesListModel wp : arraylist) {
                if (wp.getCityName().toLowerCase(Locale.getDefault())
                        .contains(charText)) {
                    citiesList.add(wp);
                }
            }
        }
        notifyDataSetChanged();

        if(citiesList.size()==0) {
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
                        final int position = LocationsFragment.binding.lvCities.getPositionForView((View) v.getParent());

                        CitiesListModel cities = (CitiesListModel) LocationsFragment.binding.lvCities.getItemAtPosition(position);

                        if (TextUtils.isEmpty(cities.getCityId())) {
                            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
                            ConnectionProfile.getConnectingProfile().setCityId(0);
                            ConnectionProfile.getConnectingProfile().setCountryId(0);
                            ConnectionProfile.getConnectingProfile().setChannelId(0);
                            ConnectionProfile.getConnectingProfile().setPurposeId(0);

                            ConnectionProfile.getConnectingProfile().setSelectedServerType("Smart Connect");

                        } else {

                            ConnectionProfile.getConnectingProfile().setSelectedServerType("City");
                            ConnectionProfile.getConnectingProfile().setChannelId(0);
                            ConnectionProfile.getConnectingProfile().setPurposeId(0);

                            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                            ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(cities.getCountryId()));
                            ConnectionProfile.getConnectingProfile().setCountryName(cities.getCountryName());
                            ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(cities.getCountryIcon()));
                            ConnectionProfile.getConnectingProfile().setCityId(Integer.valueOf(cities.getCityId()));
                            ConnectionProfile.getConnectingProfile().setCityName(cities.getCityName());
                        }

                        ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                        ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                        ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");

                        if (!Utilities.getSavedBoolean(context, Constants.LOGIN_CHK)) {
                            Log.e("false",false+"");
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
                        final int position = LocationsFragment.binding.lvCities.getPositionForView((View) v.getParent());

                        CitiesListModel cities = (CitiesListModel) LocationsFragment.binding.lvCities.getItemAtPosition(position);

                        if (TextUtils.isEmpty(cities.getCityId())) {
                            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(true);
                            ConnectionProfile.getConnectingProfile().setCityId(0);
                            ConnectionProfile.getConnectingProfile().setCountryId(0);
                            ConnectionProfile.getConnectingProfile().setChannelId(0);
                            ConnectionProfile.getConnectingProfile().setPurposeId(0);

                            ConnectionProfile.getConnectingProfile().setSelectedServerType("Smart Connect");

                        } else {

                            ConnectionProfile.getConnectingProfile().setSelectedServerType("City");
                            ConnectionProfile.getConnectingProfile().setChannelId(0);
                            ConnectionProfile.getConnectingProfile().setPurposeId(0);

                            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                            ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(cities.getCountryId()));
                            ConnectionProfile.getConnectingProfile().setCountryName(cities.getCountryName());
                            ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(cities.getCountryIcon()));
                            ConnectionProfile.getConnectingProfile().setCityId(Integer.valueOf(cities.getCityId()));
                            ConnectionProfile.getConnectingProfile().setCityName(cities.getCityName());
                        }

                        ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                        ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                        ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");

                        MainActivity.viewPager.setCurrentItem(1);
                        QuickConnectPresenter.updateBottomView(context, true);
                    }
                }, 600);

                //Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
            }


        }
    };
}
