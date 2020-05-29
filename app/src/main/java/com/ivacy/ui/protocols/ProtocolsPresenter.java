package com.ivacy.ui.protocols;

import android.app.Activity;
import android.os.Handler;
import android.widget.RadioButton;
import android.widget.TextView;
import com.datalayermodule.models.Protocol;
import com.ivacy.databinding.ActivityProtocolsBinding;
import com.ivacy.databinding.TvActivityProtocolsBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.ItemsBinder;
import com.ivacy.ui.main.locations.LocationsFragment;
import com.ivacy.uiTV.protocols.ProtocolsTVActivity;

/**
 * Created by asad on 8/30/17.
 */

public class ProtocolsPresenter implements ProtocolsContract.Presenter {

    private final ProtocolsContract.View mView;
    Activity mActivity;

    ActivityProtocolsBinding binding;
    TvActivityProtocolsBinding tvBinding;

    public ProtocolsPresenter(ProtocolsContract.View mView, ProtocolsActivity mActivity,  ActivityProtocolsBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.binding = binding;
    }

    public ProtocolsPresenter(ProtocolsContract.View mView, ProtocolsTVActivity mTvActivity, TvActivityProtocolsBinding tvBinding) {
        this.mView = mView;
        this.mActivity = mTvActivity;
        this.tvBinding = tvBinding;
    }

    @Override
    public void start() {

    }

    @Override
    public void listViewInit() {
        ProtocolsList list = new ProtocolsList(mActivity);
        binding.setContext(mActivity);
        binding.setProtocolsList(list);
        this.mActivity = mActivity;
    }

    @Override
    public void listViewTvInit() {
        ProtocolsList list = new ProtocolsList(mActivity);
        tvBinding.setContext(mActivity);
        tvBinding.setProtocolsList(list);
        this.mActivity = mActivity;
    }

    @Override
    public void listItemTvClick(RadioButton itemCheck, TextView tvProtocol, Protocol protocol) {
        ConnectionProfile.getConnectingProfile().setProtocolId(protocol.getId());
        ConnectionProfile.getConnectingProfile().setProtocolName(protocol.getName());
        ConnectionProfile.getConnectingProfile().setProtocolNumber1(protocol.getNumber());
        ItemsBinder.protocolsTvAdapter.notifyDataSetChanged();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                mActivity.finish();
            }
        }, 300);
    }

    @Override
    public void listItemClick(RadioButton itemCheck, TextView tvProtocol, Protocol protocol) {
        ConnectionProfile.getConnectingProfile().setProtocolId(protocol.getId());
        ConnectionProfile.getConnectingProfile().setProtocolName(protocol.getName());
        ConnectionProfile.getConnectingProfile().setProtocolNumber1(protocol.getNumber());
        LocationsFragment.protocolChange = true;
        ItemsBinder.protocolsAdapter.notifyDataSetChanged();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                mActivity.finish();
            }
        }, 300);

    }

}
