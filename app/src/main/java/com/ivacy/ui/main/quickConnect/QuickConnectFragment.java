package com.ivacy.ui.main.quickConnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.fragments.BaseFragment;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.FragmentQuickConnectBinding;
import com.ivacy.ui.main.MainActivity;

import com.squareup.picasso.Picasso;


import javax.inject.Inject;

/**
 * Created by asad on 8/24/17.
 */

public class QuickConnectFragment extends BaseFragment implements QuickConnectContract.View {

    @Inject
    IvacyRepository ivacyRepository;
    @Inject
    Picasso picasso;

    private QuickConnectContract.Presenter mPresenter;

    FragmentQuickConnectBinding binding;

    public static ConnectionButtonState connectionButtonState;

    private Tracker mTracker;

    public enum ConnectionButtonState {
        CONNECTING,
        CONNECTED,
        DISCONNECT,
        DISABLE
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_quick_connect, container, false);
        View view = binding.getRoot();

        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AppController.get(getActivity()).getComponent().injectQuickConnectFragment(this);
        mPresenter = new QuickConnectPresenter(this, getActivity(), ivacyRepository, binding);
        mPresenter.startTextAnimation();
        mPresenter.startBottomAnimation();

        if(Utilities.isVPNConnected(getActivity())) {
            mPresenter.setupConnectedButtonState();
        }else{
            mPresenter.setupConnectButton();
        }

        AppController application = (AppController) getActivity().getApplication();
        mTracker = application.getDefaultTracker();
        onClickInit();

        QuickConnectPresenter.updateBottomView(getActivity(), false);

    }

    @Override
    public void onResume() {
        super.onResume();
        //using tracker variable to set Screen Name
        mTracker.setScreenName(getClass().getName());
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker.send(new HitBuilders.ScreenViewBuilder().build());
    }

    @Override
    public void setPresenter(QuickConnectContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {

        binding.llCountryBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                MainActivity.viewPager.setCurrentItem(2);

            }
        });

        binding.animationView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.onConnectClick();
            }
        });


        mPresenter.getSmartConnectServers();

    }

    @Override
    public void onAutoConnect() {
        QuickConnectPresenter.manualDisconnect = true;
        mPresenter.onConnectClick();
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if(binding.animationView!=null) {
            binding.animationView.pauseAnimation();
            System.gc();
        }
    }
}
