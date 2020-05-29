package com.ivacy.ui.purposeDetails.purposeDetailsBinderList;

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

import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureRepository;
import com.datalayermodule.db.dbModels.advanceFeature.AdvanceFeatureTable;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.ItemPurposeDetailsBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.locations.LocationsFragment;
import com.ivacy.ui.main.locations.citiesListBinder.CitiesListModel;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.ui.purposeDetails.PurposeDetailsActivity;

import org.json.JSONException;
import org.json.JSONStringer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.realm.RealmList;

/**
 * Created by asad on 9/7/17.
 */

public class PurposeDetailsAdapter extends BaseAdapter {

    private Context context;
    private List<PurposeDetailsModel> countriesList = new ArrayList<PurposeDetailsModel>();
    private ArrayList<PurposeDetailsModel> arraylist;
    private static LayoutInflater inflater=null;

    public PurposeDetailsAdapter(Context context, List<PurposeDetailsModel> countriesList) {
        this.context = context;
        this.countriesList = countriesList;
        this.arraylist = new ArrayList<PurposeDetailsModel>();
        this.arraylist.addAll(countriesList);
    }

    @Override
    public int getCount() {
        return countriesList.size();
    }

    @Override
    public PurposeDetailsModel getItem(int position) {
        return countriesList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        ItemPurposeDetailsBinding binding;

        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) viewGroup.getContext().getSystemService
                    (Context.LAYOUT_INFLATER_SERVICE);
            binding = ItemPurposeDetailsBinding.inflate(inflater,viewGroup,false);
        }
        else {
            binding = DataBindingUtil.getBinding(view);
        }

        binding.setDetails(countriesList.get(i));


        if(PurposeDetailsActivity.binding.scPurspose.isChecked()){
            binding.tvServerName.setVisibility(View.VISIBLE);
        }else{
            binding.tvServerName.setVisibility(View.GONE);
        }

        binding.ivConnect.setOnClickListener(ivConnectListener);

        return binding.getRoot();
    }

    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase(Locale.getDefault());
        countriesList.clear();
        if (charText.length() == 0) {
            countriesList.addAll(arraylist);
        } else {
            for (PurposeDetailsModel wp : arraylist) {
                if (wp.getCountryName().toLowerCase(Locale.getDefault())
                        .contains(charText)) {
                    countriesList.add(wp);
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

                        final int position = PurposeDetailsActivity.binding.listview.getPositionForView((View) v.getParent());
                        PurposeDetailsModel country = (PurposeDetailsModel) PurposeDetailsActivity.binding.listview.getItemAtPosition(position);
                        ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(country.getCountryId()));
                        ConnectionProfile.getConnectingProfile().setCountryName(country.getCountryName());
                        ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(country.getCountryIcon()));

                        ConnectionProfile.getConnectingProfile().setChannelId(0);
                        ConnectionProfile.getConnectingProfile().setCityId(0);
                        ConnectionProfile.getConnectingProfile().setCityName("");

                        if(!PurposeDetailsActivity.purposeAction.equals("1")){
                            ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                            ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                            ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");

                        }

                        if(ConnectionProfile.getConnectingProfile().isSmartTorrentingEnabled()){

                            AdvanceFeatureRepository advanceFeatureRepository = new AdvanceFeatureRepository();

                            advanceFeatureRepository.getAllAdvanceFeaturesByCountryId(country.getCountryId(), new CollectionCallback<AdvanceFeatureTable>() {
                                @Override
                                public void onSuccess(RealmList<AdvanceFeatureTable> list) {
                                    JSONStringer jsonStringer = null;
                                    try {
                                        jsonStringer = new JSONStringer().object()
                                                .key("aAdvanceFeatures")
                                                .array();
                                        for(int i=0; i<list.size(); i++){

                                            jsonStringer.object()
                                                        .key("id").value(list.get(i).getId())
                                                        .key("key").value(list.get(i).getSlug())
                                                        .endObject();

                                            ConnectionProfile.getConnectingProfile().setAdvanceFeatureId(list.get(0).getId());

                                        }

                                        jsonStringer.endArray()
                                                .endObject();

                                        ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON(jsonStringer.toString());

                                        Log.e("JSON TORRENTING", jsonStringer.toString());

                                    }catch (Exception ex){

                                    }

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
                                        MainActivity.viewPager.setCurrentItem(1);
                                        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                                        QuickConnectPresenter.updateBottomView(context, true);
                                        Intent intent = new Intent(context, MainActivity.class);
                                        context.startActivity(intent);
                                    }

                                    ConnectionProfile.getConnectingProfile().setSelectedServerType("Purpose");

                                }

                                @Override
                                public void onError(String message) {

                                }
                            });

                        }else{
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
                                MainActivity.viewPager.setCurrentItem(1);
                                ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                                QuickConnectPresenter.updateBottomView(context, true);
                                Intent intent = new Intent(context, MainActivity.class);
                                context.startActivity(intent);
                            }

                            ConnectionProfile.getConnectingProfile().setSelectedServerType("Purpose");

                        }

                    }
                }, 100);
            }else{

                AppController.getInstance().getAtomManager().disconnect(context);

                    final Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {

                            final int position = PurposeDetailsActivity.binding.listview.getPositionForView((View) v.getParent());
                            PurposeDetailsModel country = (PurposeDetailsModel) PurposeDetailsActivity.binding.listview.getItemAtPosition(position);
                            ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(country.getCountryId()));
                            ConnectionProfile.getConnectingProfile().setCountryName(country.getCountryName());
                            ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(country.getCountryIcon()));

                            ConnectionProfile.getConnectingProfile().setChannelId(0);
                            ConnectionProfile.getConnectingProfile().setCityId(0);
                            ConnectionProfile.getConnectingProfile().setCityName("");

                            if(!PurposeDetailsActivity.purposeAction.equals("1")){
                                ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                                ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                                ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");

                            }

                            if(ConnectionProfile.getConnectingProfile().isSmartTorrentingEnabled()){

                                AdvanceFeatureRepository advanceFeatureRepository = new AdvanceFeatureRepository();

                                advanceFeatureRepository.getAllAdvanceFeaturesByCountryId(country.getCountryId(), new CollectionCallback<AdvanceFeatureTable>() {
                                    @Override
                                    public void onSuccess(RealmList<AdvanceFeatureTable> list) {
                                        JSONStringer jsonStringer = null;
                                        try {
                                            jsonStringer = new JSONStringer().object()
                                                    .key("aAdvanceFeatures")
                                                    .array();
                                            for(int i=0; i<list.size(); i++){

                                                jsonStringer.object()
                                                        .key("id").value(list.get(i).getId())
                                                        .key("key").value(list.get(i).getSlug())
                                                        .endObject();

                                                ConnectionProfile.getConnectingProfile().setAdvanceFeatureId(list.get(0).getId());

                                            }

                                            jsonStringer.endArray()
                                                    .endObject();

                                            ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON(jsonStringer.toString());


                                        }catch (Exception ex){

                                        }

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
                                            MainActivity.viewPager.setCurrentItem(1);
                                            ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                                            QuickConnectPresenter.updateBottomView(context, true);
                                            Intent intent = new Intent(context, MainActivity.class);
                                            context.startActivity(intent);
                                        }

                                        ConnectionProfile.getConnectingProfile().setSelectedServerType("Purpose");

                                    }

                                    @Override
                                    public void onError(String message) {

                                    }
                                });

                            }else{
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
                                    MainActivity.viewPager.setCurrentItem(1);
                                    ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                                    QuickConnectPresenter.updateBottomView(context, true);
                                    Intent intent = new Intent(context, MainActivity.class);
                                    context.startActivity(intent);
                                }

                                ConnectionProfile.getConnectingProfile().setSelectedServerType("Purpose");

                            }

                        }
                    }, 600);

                //Utilities.showSnackBarSingleline(context,context.getString(R.string.disconnect_vpn_first));
            }

        }
    };
}
