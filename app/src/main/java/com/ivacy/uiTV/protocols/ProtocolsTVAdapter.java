package com.ivacy.uiTV.protocols;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.databinding.DataBindingUtil;

import com.datalayermodule.models.Protocol;
import com.ivacy.databinding.TvItemProtocolsBinding;
import com.ivacy.ui.ConnectionProfile;

import java.util.List;

/**
 * Created by asad on 1/30/18.
 */

public class ProtocolsTVAdapter extends BaseAdapter {

    private Context context;
    private List<Protocol> protocolsList;
    private static LayoutInflater inflater=null;

    public ProtocolsTVAdapter(Context context, List<Protocol> protocolsList) {
        this.context = context;
        this.protocolsList = protocolsList;
    }

    @Override
    public int getCount() {
        return protocolsList.size();
    }

    @Override
    public Protocol getItem(int position) {
        return protocolsList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
    @Override
    public View getView(final int position, View view, ViewGroup viewGroup) {
        TvItemProtocolsBinding binding;

        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) viewGroup.getContext().getSystemService
                    (Context.LAYOUT_INFLATER_SERVICE);
            binding = TvItemProtocolsBinding.inflate(inflater,viewGroup,false);
        }
        else {
            binding = DataBindingUtil.getBinding(view);
        }

        binding.setProtocol(protocolsList.get(position));

        if(ConnectionProfile.getConnectingProfile().getProtocolId() == protocolsList.get(position).getId()){
            binding.rbtProtocols.setChecked(true);
        }else{
            binding.rbtProtocols.setChecked(false);
        }

        return binding.getRoot();
    }



}
