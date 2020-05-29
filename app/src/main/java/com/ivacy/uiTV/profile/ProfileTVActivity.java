package com.ivacy.uiTV.profile;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.google.gson.Gson;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.models.UserModel;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.TvActivityProfileBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.profile.ProfileContract;
import com.ivacy.ui.profile.ProfilePresenter;
import javax.inject.Inject;

public class ProfileTVActivity extends BaseActionBarActivity implements ProfileContract.View {

    private ProfileContract.Presenter mPresenter;
    TvActivityProfileBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_profile);

        AppController.get(this).getComponent().injectProfileTVActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        Gson gson = new Gson();
        UserModel userModel = gson.fromJson(Utilities.getSaveData(this, Constants.PROFILE_RESPONSE), UserModel.class);
        initProfileActivity(userModel);

        mPresenter = new ProfilePresenter(this, this, ivacyRepository, binding);
        setupToolbarForTV(binding.toolbar, getResources().getString(R.string.profile));
        onClickInit();
        binding.tvPass.setTag(0);
        mPresenter.initProfileAccount();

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
    public void setPresenter(ProfileContract.Presenter presenter) {

    }


    @Override
    public void onClickInit() {
        binding.tvShowHide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.showHideOnClick();
            }
        });

        binding.btLogOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!Utilities.isVPNConnecting(ProfileTVActivity.this)
                        && !Utilities.isVPNConnected(ProfileTVActivity.this)) {
                    mPresenter.logOutUserOnClick();
                }else{
                    Utilities.toast(ProfileTVActivity.this, getString(R.string.disconnect_vpn_first));
                }

            }
        });

    }


    @Override
    public void initProfileActivity(UserModel userModel) {
        if(userModel != null){
            binding.tvEmail.setText(Utilities.getSaveData(this, Constants.EMAIL_ID));

            if(userModel.getiIsPremium()<1){
                binding.lblPremium.setText(getString(R.string.non_premium_user));
            }else{
                binding.lblPremium.setText(getString(R.string.premium_user));
                binding.llaccountStatus.setVisibility(View.VISIBLE);
                binding.tvaccountStatus.setVisibility(View.VISIBLE);
            }
            binding.tvPlan.setText(userModel.getPlan());
            binding.tvDate.setText(userModel.getExpiry());
        }else{
            binding.tvEmail.setText(Utilities.getSaveData(this, Constants.EMAIL_ID));
            String password = Utilities.getSaveData(this, Constants.PASSWORD);
            binding.tvPass.setText(password);
            binding.llaccountStatus.setVisibility(View.GONE);
            binding.tvaccountStatus.setVisibility(View.GONE);
        }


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
