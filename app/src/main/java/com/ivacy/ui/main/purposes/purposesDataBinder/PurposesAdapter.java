package com.ivacy.ui.main.purposes.purposesDataBinder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.databinding.DataBindingUtil;

import com.datalayermodule.models.Purpose;
import com.ivacy.databinding.ItemPurposesBinding;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by asad on 8/26/17.
 */

public class PurposesAdapter extends BaseAdapter {

    private Context context;
    private List<Purpose> purposesList = new ArrayList<Purpose>();
    private ArrayList<Purpose> arraylist;
    private static LayoutInflater inflater=null;
    Picasso picasso;

    public PurposesAdapter(Context context, List<Purpose> purposesList, Picasso picasso) {
        this.context = context;
        this.purposesList = purposesList;
        this.picasso = picasso;
        this.arraylist = new ArrayList<Purpose>();
        this.arraylist.addAll(purposesList);
    }

    @Override
    public int getCount() {
        return purposesList.size();
    }

    @Override
    public Purpose getItem(int position) {
        return purposesList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        ItemPurposesBinding binding;

        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) viewGroup.getContext().getSystemService
                    (Context.LAYOUT_INFLATER_SERVICE);
            binding = ItemPurposesBinding.inflate(inflater,viewGroup,false);
        }
        else {
            binding = DataBindingUtil.getBinding(view);
        }

        binding.setPurpose(purposesList.get(i));

        picasso.load(purposesList.get(i).getIcon_url()).into(binding.ivPurposeIcon);

        return binding.getRoot();
    }
/*
    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase(Locale.getDefault());
        purposesList.clear();
        if (charText.length() == 0) {
            purposesList.addAll(arraylist);
        } else {
            for (Purpose wp : arraylist) {
                if (wp.getName().toLowerCase(Locale.getDefault())
                        .contains(charText)) {
                    purposesList.add(wp);
                }
            }
        }
        notifyDataSetChanged();
    }*/

}
