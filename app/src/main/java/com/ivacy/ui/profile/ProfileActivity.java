package com.ivacy.ui.profile;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.fragments.DialogClickListener;
import com.ivacy.common.fragments.DialogListener;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityProfileBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.AuthenticationActivity;
import com.ivacy.ui.feedback.FeedbackActivity;
import com.ivacy.ui.pricing.PricingActivity;

import javax.inject.Inject;

public class ProfileActivity extends BaseActionBarActivity implements ProfileContract.View {

    private ProfileContract.Presenter mPresenter;
    ActivityProfileBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_profile);

        AppController.get(this).getComponent().injectProfileActivity(this);

        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new ProfilePresenter(this, this, ivacyRepository, binding);
        setupToolbar(binding.toolbar, getResources().getString(R.string.profile));
        onClickInit();
        binding.tvPass.setTag(0);
        mPresenter.initProfileAccount();

    }

    @Override
    public void setPresenter(ProfileContract.Presenter presenter) {

    }

    @Override
    protected void onResume() {
        super.onResume();
        //using tracker variable to set Screen Name
        mTracker.setScreenName(getClass().getName());
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker.send(new HitBuilders.ScreenViewBuilder().build());
    }

    @Override
    public void onClickInit() {
        binding.tvShowHide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.showHideOnClick();
            }
        });

        binding.btUpgradePlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.upgAccountOnClick();
            }
        });

    }


    @Override
    public void initProfileActivity(UserModel userModel) {
        binding.tvEmail.setText(Utilities.getSaveData(this, Constants.EMAIL_ID));
        String password = Utilities.getSaveData(this, Constants.PASSWORD);
        //Log.e("password",password);
        binding.tvPass.setText(password);
        if(userModel.getiIsPremium()<1){
            binding.lblPremium.setText(getString(R.string.non_premium_user));
        }else{
            binding.lblPremium.setText(getString(R.string.premium_user));
            binding.llaccountStatus.setVisibility(View.VISIBLE);
            binding.tvaccountStatus.setVisibility(View.VISIBLE);
        }
        binding.tvPlan.setText(userModel.getPlan());
        binding.tvDate.setText(userModel.getExpiry());

    }

    @Override
    public void showResponseError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showNetworkError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onBackPressed() {
        this.finish();
        overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
    }

}
