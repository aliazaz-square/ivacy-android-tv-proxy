package com.ivacy.uiTV.help;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;


import com.ivacy.R;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.databinding.FragmentHelpBinding;

import org.json.JSONException;

import javax.inject.Inject;

/**
 * Created by asad on 9/6/17.
 */

public class HelpTVFragment extends Fragment {

    FragmentHelpBinding binding;
    HelpTVActivity activity;

    public static HelpTVFragment newInstance() {
        return new HelpTVFragment();
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_help, container, false);
        View view = binding.getRoot();

        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        activity = (HelpTVActivity)getActivity();
        binding.llBottom.setVisibility(View.GONE);
        activity.mPresenter.listViewInit(binding);
        onClickInit();
    }

    public void onClickInit() {

        binding.listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                try {
                    String title = (String)binding.listview.getItemAtPosition(position);
                    MixPanelHelper.trackHelpEvent(title);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                activity.mPresenter.listItemClick(position);
            }
        });

        binding.tvContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                activity.mPresenter.onClickContact();
            }
        });

        binding.btTicket.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                activity.mPresenter.gotoSupportTicketAct();
            }
        });
    }




}
