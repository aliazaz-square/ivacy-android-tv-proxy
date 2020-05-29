package com.ivacy.ui.help;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;

import com.ivacy.R;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.FragmentHelpBinding;

import org.json.JSONException;

/**
 * Created by asad on 9/6/17.
 */

public class HelpFragment extends Fragment {

    FragmentHelpBinding binding;
    HelpActivity activity;
    IvacyRepository ivacyRepository;
    public static HelpFragment newInstance() {
        return new HelpFragment();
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
        activity = (HelpActivity)getActivity();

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
