package com.ivacy.ui.splitTunneling;

import android.app.Activity;
import android.widget.CheckBox;
import android.widget.TextView;

import com.ivacy.common.logger.Log;
import com.ivacy.databinding.ActivitySplitTunnelingBinding;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.splitTunneling.splitTunnelingListBinder.SplitTunnelingAdapter;
import com.ivacy.ui.splitTunneling.splitTunnelingListBinder.SplitTunnelingBinder;

/**
 * Created by asad on 8/29/17.
 */

public class SplitTunnelingPresenter implements SplitTunnelingContract.Presenter {

    private final SplitTunnelingContract.View mView;

    ActivitySplitTunnelingBinding binding;
    Activity activity;

    public SplitTunnelingPresenter(SplitTunnelingContract.View mView, Activity activity, ActivitySplitTunnelingBinding binding) {
        this.mView = mView;
        this.binding = binding;
        this.activity = activity;
    }

    @Override
    public void start() {

    }

    @Override
    public void listViewInit() {
        binding.list.setEmptyView(binding.empty);
        new SplitTunnelingBinder(activity, binding);
    }

    @Override
    public void listItemClick(CheckBox itemCheck, TextView tvAppName,String packageName) {
        if(itemCheck.isChecked()){
            itemCheck.setChecked(false);
        }else{
            itemCheck.setChecked(true);
        }
    }
}
