package com.ivacy.ui.aboutIvacy;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityAboutIvacyBinding;

import javax.inject.Inject;

public class AboutIvacyActivity extends BaseActionBarActivity implements AboutIvacyContract.View {

    private AboutIvacyContract.Presenter mPresenter;
    ActivityAboutIvacyBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_about_ivacy);

        AppController.get(this).getComponent().injectAboutIvacyActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        mPresenter = new AboutIvacyPresenter(this, this, binding);
        setupToolbar(binding.toolbar, getResources().getString(R.string.about_ivacy));
        onClickInit();
    }

    @Override
    public void setPresenter(AboutIvacyContract.Presenter presenter) {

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
        binding.rlTermsAndPrivacy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Utilities.clickAnimation(AboutIvacyActivity.this,view);
                mPresenter.onClickTermsAndCondition();
            }
        });

        binding.rlPrivacyAndPolicy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               // Utilities.clickAnimation(AboutIvacyActivity.this,view);
                mPresenter.onClickPrivacyAndPolicy();
            }
        });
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
