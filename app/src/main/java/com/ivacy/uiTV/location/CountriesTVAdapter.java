package com.ivacy.uiTV.location;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.databinding.DataBindingUtil;

import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.TvItemCountryBinding;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by asad on 2/7/18.
 */

public class CountriesTVAdapter extends BaseAdapter {

    private Context context;
    private List<CountriesListModel> countriesList = new ArrayList<CountriesListModel>();
    private ArrayList<CountriesListModel> arraylist;

    public CountriesTVAdapter(Context context, List<CountriesListModel> countriesList) {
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

        TvItemCountryBinding binding;

        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) viewGroup.getContext().getSystemService
                    (Context.LAYOUT_INFLATER_SERVICE);
            binding = TvItemCountryBinding.inflate(inflater,viewGroup,false);
        }
        else {
            binding = DataBindingUtil.getBinding(view);
        }

        binding.tvCountryName.setSelected(true);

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

}

