package com.ivacy.ui.purposeDetails;

import android.app.Activity;
import android.content.Intent;
import android.text.Html;
import android.util.Log;
import android.view.View;

import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.ActivityPurposeDetailsBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.quickConnect.QuickConnectFragment;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.ivacy.ui.popularChannels.PopularChannelsActivity;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.ui.purposeDetails.purposeDetailsBinderList.PurposeDetailsBinder;
import com.ivacy.ui.purposeDetails.purposeDetailsBinderList.PurposeDetailsModel;

import org.json.JSONStringer;

/**
 * Created by asad on 9/7/17.
 */

public class PurposeDetailsPresenter implements PurposeDetailsContract.Presenter {

    private final PurposeDetailsContract.View mView;
    PurposeDetailsActivity mActivity;

    ActivityPurposeDetailsBinding binding;

    public PurposeDetailsPresenter(PurposeDetailsContract.View mView, PurposeDetailsActivity mActivity,  ActivityPurposeDetailsBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.binding = binding;
    }

    @Override
    public void start() {

    }

    @Override
    public void listViewInit(String purposeId, String actionType) {
        new PurposeDetailsBinder(mActivity, binding.listview, purposeId, actionType);
    }

    @Override
    public void listItemClick(int pos) {
        if (!Utilities.getSavedBoolean(mActivity, Constants.LOGIN_CHK)) {
            Intent intent = new Intent(mActivity, LoginActivity.class);
            mActivity.startActivity(intent);
            ((Activity)mActivity).overridePendingTransition(R.anim.enter, R.anim.exit);
            return;
        }

        if (ConnectionProfile.getConnectingProfile().getiIsPremium() < 1) {
            Intent intent = new Intent(mActivity, PricingActivity.class);
            mActivity.startActivity(intent);
            ((Activity)mActivity).overridePendingTransition(R.anim.enter, R.anim.exit);
            return;
        }

        PurposeDetailsModel country = (PurposeDetailsModel)binding.listview.getItemAtPosition(pos);
        ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(country.getCountryId()));
        ConnectionProfile.getConnectingProfile().setCountryName(country.getCountryName());
        ConnectionProfile.getConnectingProfile().setCountryIcon(Integer.valueOf(country.getCountryIcon()));

        ConnectionProfile.getConnectingProfile().setCityId(0);
        ConnectionProfile.getConnectingProfile().setCityName("");

        Intent intent = new Intent(mActivity, MainActivity.class);
        mActivity.startActivity(intent);
        MainActivity.viewPager.setCurrentItem(1);
        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
        QuickConnectPresenter.updateBottomView(mActivity, true);

    }

    @Override
    public void onClickHeading() {
        Intent intent = new Intent(mActivity, PopularChannelsActivity.class);
        mActivity.startActivity(intent);
        mActivity.overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void initPopularChannelView() {
        final String desc = "<font color=#575757>Stream channels with the</font> <font color=#000000>best optimized server</font> <font color=#575757>to get the best experience</font>";
        binding.tvDesc.setText(Html.fromHtml(desc));
        binding.tvHeading.setText(mActivity.getResources().getString(R.string.view_channels));
        binding.scPurspose.setVisibility(View.GONE);
        binding.llDetailDesc.setVisibility(View.VISIBLE);
        binding.scPurspose.setChecked(false);
    }

    @Override
    public void initTorrentingView() {
        binding.tvHeading.setText(mActivity.getResources().getString(R.string.turn_on_torrenting));
        final String desc = "<font color=#575757>Download securely with the advance server level</font> <font color=#000000>virus &amp; malware protection</font>";
        binding.tvDesc.setText(Html.fromHtml(desc));
        binding.scPurspose.setVisibility(View.VISIBLE);
        binding.llDetailDesc.setVisibility(View.VISIBLE);

        if(ConnectionProfile.getConnectingProfile().isSmartTorrentingEnabled()){
            binding.scPurspose.setChecked(true);
        }else{
            binding.scPurspose.setChecked(false);
        }
    }

    @Override
    public void initUnblockingView() {
        binding.llDetailDesc.setVisibility(View.GONE);
        binding.scPurspose.setVisibility(View.GONE);
        binding.scPurspose.setChecked(false);
    }
}
