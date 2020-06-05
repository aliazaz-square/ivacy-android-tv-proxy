package com.ivacy.ui;

import android.content.Context;
import android.graphics.Paint;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.databinding.BindingAdapter;

import com.datalayermodule.models.Channel;

import com.ivacy.ui.main.locations.countriesListBinder.CountriesListModel;
import com.ivacy.uiTV.channels.ChannelsTVAdapter;
import com.ivacy.uiTV.location.CountriesTVAdapter;

import java.util.List;

/**
 * Created by asad on 1/18/17.
 */

public class ItemsBinder {

    public static CountriesTVAdapter countriesTVAdapter;
    public static ChannelsTVAdapter channelsTVAdapter;

    @BindingAdapter("imageRes")
    public static void setImageRes(ImageView view, String r) {
        if(r != null){
            view.setImageResource(Integer.valueOf(r));
        }

    }

    @BindingAdapter("loadImage")
    public static void setLoadImage(ImageView view, String url) {

    }

    @BindingAdapter(value = {"context","itemsTvCountry"})
    public static void setItemsTvCountry(GridView view, Context context, List<CountriesListModel> list) {
        countriesTVAdapter = new CountriesTVAdapter(context, list);
        view.setAdapter(countriesTVAdapter);
    }

    @BindingAdapter(value = {"context","itemsTvCountry"})
    public static void setItemsTvChannel(GridView view, Context context, List<Channel> list) {
        channelsTVAdapter = new ChannelsTVAdapter(context, list);
        view.setAdapter(channelsTVAdapter);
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
