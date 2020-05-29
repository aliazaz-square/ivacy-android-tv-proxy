package com.ivacy.ui;

import android.content.Context;
import android.graphics.Paint;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.databinding.BindingAdapter;

import com.datalayermodule.models.Protocol;
import com.datalayermodule.models.Purpose;
import com.ivacy.ui.main.locations.citiesListBinder.CitiesListAdapter;
import com.ivacy.ui.main.locations.citiesListBinder.CitiesListModel;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesListAdapter;
import com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel;
import com.ivacy.ui.main.purposes.purposesDataBinder.PurposesAdapter;
import com.ivacy.ui.popularChannels.popularChannelsListBinder.PopularChannelsAdapter;
import com.ivacy.ui.popularChannels.popularChannelsListBinder.PopularChannelsModel;
import com.ivacy.ui.purposeDetails.purposeDetailsBinderList.PurposeDetailsAdapter;
import com.ivacy.ui.purposeDetails.purposeDetailsBinderList.PurposeDetailsModel;
import com.ivacy.uiTV.location.CountriesTVAdapter;
import com.squareup.picasso.Picasso;

import java.util.List;

/**
 * Created by asad on 1/18/17.
 */

public class ItemsBinder {

    public static CountriesListAdapter countriesAdapter;
    public static CitiesListAdapter citiesAdapter;
    public static PurposeDetailsAdapter purposeDetailsAdapter;
    public static PopularChannelsAdapter popularChannelsAdapter;

    public static CountriesTVAdapter countriesTVAdapter;

    @BindingAdapter("imageRes")
    public static void setImageRes(ImageView view, String r) {
        if(r != null){
            view.setImageResource(Integer.valueOf(r));
        }

    }

    @BindingAdapter("loadImage")
    public static void setLoadImage(ImageView view, String url) {

    }

    @BindingAdapter(value = {"context","itemsPurpose","picasso"})
    public static void setItemsPurpose(ListView view, Context context, List<Purpose> list, Picasso picasso) {
        PurposesAdapter adapter = new PurposesAdapter(context, list, picasso);
        view.setAdapter(adapter);
    }

    @BindingAdapter(value = {"context","itemsChannel"})
    public static void setItemsChannel(ListView view, Context context, List<PopularChannelsModel> list) {
        popularChannelsAdapter = new PopularChannelsAdapter(context, list);
        view.setAdapter(popularChannelsAdapter);
    }

    @BindingAdapter(value = {"context","itemsTvCountry"})
    public static void setItemsTvCountry(GridView view, Context context, List<CountriesListModel> list) {
        countriesTVAdapter = new CountriesTVAdapter(context, list);
        view.setAdapter(countriesTVAdapter);
    }

    @BindingAdapter(value = {"context","itemsCountry"})
    public static void setItemsCountry(ListView view, Context context, List<CountriesListModel> list) {
        countriesAdapter = new CountriesListAdapter(context, list);
        view.setAdapter(countriesAdapter);
    }

    @BindingAdapter(value = {"context","itemsPurposeDetails"})
    public static void setItemsPurposeDetails(ListView view, Context context, List<PurposeDetailsModel> list) {
        purposeDetailsAdapter = new PurposeDetailsAdapter(context, list);
        view.setAdapter(purposeDetailsAdapter);
    }

    @BindingAdapter(value = {"context","itemsCity"})
    public static void setItemsCity(ListView view, Context context, List<CitiesListModel> list) {
        citiesAdapter = new CitiesListAdapter(context, list);
        view.setAdapter(citiesAdapter);
    }

    @BindingAdapter("textRes")
    public static void setTextRes(TextView view, String str) {
        view.setPaintFlags(view.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        view.setText(str);
    }

    @BindingAdapter("textList")
    public static void setTextList(TextView view, String str) {
        view.setText(str);
    }

}
