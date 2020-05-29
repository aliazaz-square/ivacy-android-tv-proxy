package com.ivacy.uiTV.help;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.databinding.FragmentHelpBrowserBinding;

/**
 * Created by asad on 9/6/17.
 */

public class HelpTVBrowseFragment extends Fragment {

    FragmentHelpBrowserBinding binding;

    HelpTVActivity activity;

    String htmlData;

    public static HelpTVBrowseFragment newInstance() {
        return new HelpTVBrowseFragment();
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        htmlData = getArguments().getString("htmlData");
        binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_help_browser, container, false);
        View view = binding.getRoot();

        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        activity = (HelpTVActivity)getActivity();
        activity.mPresenter.startWebView(htmlData, binding);

    }

}
