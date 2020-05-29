package com.ivacy.ui.main.purposes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;

import com.datalayermodule.models.Purpose;
import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.fragments.BaseFragment;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.FragmentPurposesBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.main.quickConnect.QuickConnectContract;
import com.squareup.picasso.Picasso;

import javax.inject.Inject;

/**
 * Created by asad on 8/24/17.
 */

public class PurposesFragment extends BaseFragment implements PurposesContract.View {

    @Inject
    IvacyRepository ivacyRepository;
    @Inject
    Picasso picasso;

    private PurposesContract.Presenter mPresenter;

    FragmentPurposesBinding binding;

    private Tracker mTracker;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_purposes, container, false);
        View view = binding.getRoot();

        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AppController.get(getActivity()).getComponent().injectPurposesFragment(this);
        mPresenter = new PurposesPresenter(this, getActivity(), binding);
        mPresenter.listViewInit(picasso);
        AppController application = (AppController) getActivity().getApplication();
        mTracker = application.getDefaultTracker();
        onClickInit();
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
    public void onClickInit() {
        binding.lvPurposes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                Purpose purpose = (Purpose)binding.lvPurposes.getItemAtPosition(i);
                ConnectionProfile.getConnectingProfile().setPurposeId(purpose.getId());
                ConnectionProfile.getConnectingProfile().setPurposeName(purpose.getTitle());

                mPresenter.listItemClick(purpose.getScreen_template()+"", purpose.getId()+"", purpose.getRecommend_protocol()+"");
            }
        });
    }

    @Override
    public void setPresenter(QuickConnectContract.Presenter presenter) {

    }
}
