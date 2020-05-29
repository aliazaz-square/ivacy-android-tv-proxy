package com.ivacy.ui.splitTunneling.splitTunnelingListBinder;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.github.nitrico.fontbinder.FontBinder;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.MainActivity;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by asad on 9/6/17.
 */

public class SplitTunnelingAdapter extends BaseAdapter {

    private Context context;
    private List<SplitTunnelingModel> appList = new ArrayList<SplitTunnelingModel>();
    public static ArrayList<SplitTunnelingModel> packagesList;

    PackageManager mPm;

    ViewHolderItem viewHolder;

    public SplitTunnelingAdapter(Context context, List<SplitTunnelingModel> appList) {
        this.context = context;
        this.appList = appList;
        this.packagesList = new ArrayList<SplitTunnelingModel>();
        this.packagesList.addAll(appList);
        mPm = context.getPackageManager();
    }

    @Override
    public int getCount() {
        return appList.size();
    }

    @Override
    public SplitTunnelingModel getItem(int position) {
        return appList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(final int i, View convertView, ViewGroup viewGroup) {


        if(convertView==null){

            viewHolder = new ViewHolderItem();
            // inflate the layout
            LayoutInflater inflater = ((Activity) context).getLayoutInflater();

            convertView = inflater.inflate(R.layout.item_split_tunneling, null);

            //convertView = inflater.inflate(R.layout.item_split_tunneling, viewGroup, false);

            // well set up the ViewHolder
            viewHolder.app_name = (TextView) convertView.findViewById(R.id.app_name);
            viewHolder.app_icon = (ImageView) convertView.findViewById(R.id.app_icon);
            viewHolder.app_selected = (CheckBox) convertView.findViewById(R.id.app_selected);

            // store the holder with the view.
            convertView.setTag(viewHolder);

        }else{
            // we've just avoided calling findViewById() on resource everytime
            // just use the viewHolder
            viewHolder = (ViewHolderItem) convertView.getTag();
        }

        viewHolder.app_name.setText(appList.get(i).getAppInfo().loadLabel(mPm));

        viewHolder.app_name.setTypeface(FontBinder.get("Muli-Light"));

        viewHolder.app_selected.setTag(i);
        viewHolder.app_selected.setChecked(appList.get(i).isChecked());

        viewHolder.app_selected.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {

                int getPosition = (Integer) compoundButton.getTag();
                appList.get(getPosition).setChecked(checked);
                if(checked) {
                    MainActivity.selectedApps.add(appList.get(getPosition).getAppInfo().packageName);
                    Utilities.saveSetData(context, Constants.SPLIT_TUNNELING_SETS, MainActivity.selectedApps);
                }else{
                    MainActivity.selectedApps.remove(appList.get(getPosition).getAppInfo().packageName);
                    Utilities.saveSetData(context, Constants.SPLIT_TUNNELING_SETS, MainActivity.selectedApps);
                }
            }
        });

        try{

            Uri uri = Uri.parse("android.resource://" + appList.get(i).getAppInfo().packageName + "/" + appList.get(i).getAppInfo().icon);

            Picasso.with(context).load(uri).into(viewHolder.app_icon);

        }catch (Exception ex){}


        return convertView;
    }

    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase(Locale.getDefault());
        appList.clear();
        if (charText.length() == 0) {
            appList.addAll(packagesList);
        } else {
            for (final SplitTunnelingModel wp : packagesList) {
                if (wp.getAppInfo().loadLabel(mPm).toString().toLowerCase(Locale.getDefault())
                        .contains(charText)) {
                    appList.add(wp);
                }
            }
        }
        notifyDataSetChanged();
    }

    final static class ViewHolderItem {
        TextView app_name;
        ImageView app_icon;
        CheckBox app_selected;
        boolean isChecked;
    }

}
