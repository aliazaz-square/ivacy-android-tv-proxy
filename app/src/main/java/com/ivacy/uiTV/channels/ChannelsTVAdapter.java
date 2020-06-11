package com.ivacy.uiTV.channels;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.databinding.DataBindingUtil;

import com.datalayermodule.models.Channel;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.TvItemChannelBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChannelsTVAdapter extends BaseAdapter {

    private Context context;
    private List<Channel> channelsList = new ArrayList<Channel>();
    private ArrayList<Channel> arraylist;

    public ChannelsTVAdapter(Context context, List<Channel> channels) {
        this.context = context;
        this.channelsList = channels;
        this.arraylist = new ArrayList<Channel>();
        this.arraylist.addAll(channelsList);
    }

    @Override
    public int getCount() {
        return channelsList.size();
    }

    @Override
    public Channel getItem(int position) {
        return channelsList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        TvItemChannelBinding binding;

        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) viewGroup.getContext().getSystemService
                    (Context.LAYOUT_INFLATER_SERVICE);
            binding = TvItemChannelBinding.inflate(inflater,viewGroup,false);
        }
        else {
            binding = DataBindingUtil.getBinding(view);
        }

        binding.ivChannelIcon.setImageBitmap(channelsList.get(i).getIconFromBase64());

        binding.tvChannelName.setSelected(true);

        binding.setChannel(channelsList.get(i));

        return binding.getRoot();
    }

    // Filter Class
    public void filter(String charText) {
        charText = charText.toLowerCase(Locale.getDefault());
        channelsList.clear();
        if (charText.length() == 0) {
            channelsList.addAll(arraylist);
        } else {
            for (Channel wp : arraylist) {
                if (wp.getName().toLowerCase(Locale.getDefault())
                        .contains(charText)) {
                    channelsList.add(wp);
                }
            }
        }
        notifyDataSetChanged();

        if(channelsList.size()==0) {
            Utilities.showSnackBarSingleline(context, context.getString(R.string.no_record_found));
        }else{
            Utilities.hideSnackBar(context);
        }
    }

}
