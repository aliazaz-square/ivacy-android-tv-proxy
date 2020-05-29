package com.ivacy.ui.main;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.VpnService;
import android.os.Build;
import android.preference.Preference;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;

import com.github.nitrico.fontbinder.FontBinder;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.ui.Constants;


import org.json.JSONException;


/**
 * Created by asad on 1/5/17.
 */

public class DrawerItemCustomAdapter extends ArrayAdapter<DrawerItemModel> {

    MainActivity mContext;
    int layoutResourceId;
    DrawerItemModel data[] = null;
    SwitchCompat scIKS;


    public DrawerItemCustomAdapter(MainActivity mContext, int layoutResourceId, DrawerItemModel[] data) {

        super(mContext, layoutResourceId, data);
        this.layoutResourceId = layoutResourceId;
        this.mContext = mContext;
        this.data = data;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View listItem = convertView;

        LayoutInflater inflater = ((Activity) mContext).getLayoutInflater();
        listItem = inflater.inflate(layoutResourceId, parent, false);

        ImageView imageViewIcon = (ImageView) listItem.findViewById(R.id.ivItemIcon);
        TextView textViewName = (TextView) listItem.findViewById(R.id.tvItemName);
        scIKS = (SwitchCompat) listItem.findViewById(R.id.scIKS);
        TextView tvArrow = (TextView) listItem.findViewById(R.id.tvArrow);

        DrawerItemModel folder = data[position];

        scIKS.setChecked(Utilities.getSavedBoolean(mContext, Constants.KEY_IKS));

        scIKS.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    Utilities.saveBoolean(mContext, Constants.KEY_IKS, true);
                } else {
                    Utilities.saveBoolean(mContext, Constants.KEY_IKS, false);
                    SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(mContext);
                    if (pref.getBoolean("enabled", false)) {
                        pref.edit().putBoolean("enabled", false).apply();
                        //SinkholeService.stop("switch off", mContext);
                    }
                }

                try {
                    MixPanelHelper.trackIKSEvent();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });



        if(folder.tbCheck){
            scIKS.setVisibility(View.VISIBLE);
        }else{
            scIKS.setVisibility(View.GONE);
        }

        if(folder.arrowCheck){
            tvArrow.setVisibility(View.VISIBLE);
        }else{
            tvArrow.setVisibility(View.GONE);
        }

        imageViewIcon.setImageResource(folder.icon);
        textViewName.setText(folder.name);
        textViewName.setTypeface(FontBinder.get("Muli-Regular"));


        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (position == 0) {
                listItem.setBackgroundColor(ContextCompat.getColor(mContext, R.color.light_grey_bg));
                if (Utilities.isVPNConnecting(mContext)) {
                    textViewName.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Utilities.showSnackBarSingleline(mContext, mContext.getString(R.string.disconnect_vpn_first));
                        }
                    });

                    imageViewIcon.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Utilities.showSnackBarSingleline(mContext, mContext.getString(R.string.disconnect_vpn_first));

                        }
                    });
                    scIKS.setEnabled(false);
                    listItem.setFocusable(true);
                    listItem.setFocusableInTouchMode(true);
                    listItem.setClickable(true);

                } else {
                    scIKS.setEnabled(true);
                    listItem.setFocusable(false);
                    listItem.setFocusableInTouchMode(false);
                    listItem.setClickable(false);
                }
            } else {
                listItem.setBackgroundColor(ContextCompat.getColor(mContext, android.R.color.white));
            }
        }

        if(position==7) {
            if (Utilities.getSavedBoolean(mContext, Constants.LOGIN_CHK)) {
                listItem.setVisibility(View.VISIBLE);
            }else{
                listItem.setVisibility(View.GONE);
            }
        }

        return listItem;
    }

}
