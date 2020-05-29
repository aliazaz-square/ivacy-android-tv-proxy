package com.ivacy.ui.main.purposes;

import android.app.Activity;
import android.content.Intent;

import com.google.gson.Gson;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.data.retrofitResponses.IpToLocationResponse;
import com.ivacy.databinding.FragmentPurposesBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.language.LanguageActivity;
import com.ivacy.ui.main.purposes.purposesDataBinder.PurposesList;
import com.ivacy.ui.purposeDetails.PurposeDetailsActivity;
import com.squareup.picasso.Picasso;

/**
 * Created by asad on 8/24/17.
 */

public class PurposesPresenter implements PurposesContract.Presenter {

    private final PurposesContract.View mView;

    Activity activity;
    FragmentPurposesBinding binding;

    public PurposesPresenter(PurposesContract.View mView, Activity activity, FragmentPurposesBinding binding) {
        this.mView = mView;
        this.activity = activity;
        this.binding = binding;
    }

    @Override
    public void start() {

    }

    @Override
    public void listViewInit(Picasso picasso) {
        //binding.lvPurposes.setEmptyView(binding.empty);
        PurposesList list = new PurposesList(activity);
        binding.setContext(activity);
        binding.setPurposeList(list);
        binding.setPicasso(picasso);
    }

    @Override
    public void listItemClick(String purposeAction, String purposeId,String recommendedProtocolId) {
        ConnectionProfile.getConnectingProfile().setRecommendedProtocolId(recommendedProtocolId);
        Intent intent = new Intent(activity, PurposeDetailsActivity.class);
        intent.putExtra(Constants.PURPOSE_ACTION, purposeAction);
        intent.putExtra(Constants.PURPOSE_ID, purposeId);
        activity.startActivity(intent);
        activity.overridePendingTransition(R.anim.enter, R.anim.exit);
    }


}
