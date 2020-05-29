package com.ivacy.ui.popularChannels.popularChannelsListBinder;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.databinding.DataBindingUtil;

import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.dbModels.countries.CountriesRepository;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.ItemPopularChannelsBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.locations.LocationsFragment;
import com.ivacy.ui.main.locations.citiesListBinder.CitiesListModel;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.ivacy.ui.popularChannels.PopularChannelsActivity;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.ui.purposeDetails.PurposeDetailsActivity;
import com.ivacy.ui.purposeDetails.purposeDetailsBinderList.PurposeDetailsModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.realm.RealmList;

/**
 * Created by asad on 9/8/17.
 */

public class PopularChannelsAdapter extends BaseAdapter {
    private Context context;
    public static List<PopularChannelsModel> channelList = new ArrayList<PopularChannelsModel>();
    private ArrayList<PopularChannelsModel> arraylist;
    private static LayoutInflater inflater=null;

    public PopularChannelsAdapter(Context context, List<PopularChannelsModel> channelList) {
        this.context = context;
        this.channelList = channelList;
        this.arraylist = new ArrayList<PopularChannelsModel>();
        this.arraylist.addAll(channelList);
    }

    @Override
    public int getCount() {
        return channelList.size();
    }

    @Override
    public PopularChannelsModel getItem(int position) {
        return channelList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        ItemPopularChannelsBinding binding;

        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) viewGroup.getContext().getSystemService
                    (Context.LAYOUT_INFLATER_SERVICE);
            binding = ItemPopularChannelsBinding.inflate(inflater,viewGroup,false);
        }
        else {
            binding = DataBindingUtil.getBinding(view);
        }

        binding.ivConnect.setOnClickListener(ivConnectListener);

        binding.setChannel(channelList.get(i));

        return binding.getRoot();
    }

    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase(Locale.getDefault());
        channelList.clear();
        if (charText.length() == 0) {
            channelList.addAll(arraylist);
        } else {
            for (PopularChannelsModel wp : arraylist) {
                if (wp.getChannelName().toLowerCase(Locale.getDefault())
                        .contains(charText)) {
                    channelList.add(wp);
                }
            }
        }
        notifyDataSetChanged();
    }




    private View.OnClickListener ivConnectListener = new View.OnClickListener() {
        @Override
        public void onClick(final View v) {

            if(!Utilities.isVPNConnecting(context)) {
                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        final int position = PopularChannelsActivity.binding.listview.getPositionForView((View) v.getParent());

                        PopularChannelsModel channel = (PopularChannelsModel) PopularChannelsActivity.binding.listview.getItemAtPosition(position);
                        ConnectionProfile.getConnectingProfile().setChannelId(Integer.valueOf(channel.getChannelId()));

                        CountriesRepository countriesRepository = new CountriesRepository();
                        countriesRepository.getAllCountryByChannelId(channel.getChannelId(), new CollectionCallback<CountriesTable>() {
                            @Override
                            public void onSuccess(RealmList<CountriesTable> list) {
                                if (list != null) {
                                    ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(list.get(0).getId()));
                                    ConnectionProfile.getConnectingProfile().setCountryName(list.get(0).getName());
                                    Resources resources = context.getResources();

                                    int resourceId = resources.getIdentifier("ic_flag_" + list.get(0).getIso_code().toLowerCase(), "drawable",
                                            context.getPackageName());

                                    ConnectionProfile.getConnectingProfile().setCountryIcon(resourceId);
                                    ConnectionProfile.getConnectingProfile().setCityId(0);
                                    ConnectionProfile.getConnectingProfile().setCityName("");

                                    ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");

                                    if (!Utilities.getSavedBoolean(context, Constants.LOGIN_CHK)) {
                                        Intent loginIntent = new Intent(context, LoginActivity.class);
                                        context.startActivity(loginIntent);
                                        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
                                        QuickConnectPresenter.updateBottomView(context, false);

                                    } else if (ConnectionProfile.getConnectingProfile().getiIsPremium() < 1) {
                                        Intent pricingIntent = new Intent(context, PricingActivity.class);
                                        context.startActivity(pricingIntent);
                                        ((Activity)context).overridePendingTransition(R.anim.enter, R.anim.exit);
                                        QuickConnectPresenter.updateBottomView(context, false);

                                    }else{
                                        Intent intent = new Intent(context, MainActivity.class);
                                        context.startActivity(intent);
                                        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                                        MainActivity.viewPager.setCurrentItem(1);
                                        QuickConnectPresenter.updateBottomView(context, true);
                                    }


                                }
                            }

                            @Override
                            public void onError(String message) {

                            }
                        });





                    }
                }, 100);
            }else{
                Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
            }

        }
    };
}
