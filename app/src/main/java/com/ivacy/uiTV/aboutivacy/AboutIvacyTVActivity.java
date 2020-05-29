package com.ivacy.uiTV.aboutivacy;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.databinding.TvActivityAboutIvacyBinding;
import com.ivacy.ui.aboutIvacy.AboutIvacyContract;
import com.ivacy.ui.aboutIvacy.AboutIvacyPresenter;


/**
 * Created by asad on 1/29/18.
 */

public class AboutIvacyTVActivity extends BaseActionBarActivity implements  AboutIvacyContract.View {

    private  AboutIvacyContract.Presenter mPresenter;
    private TvActivityAboutIvacyBinding binding;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_about_ivacy);

        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new AboutIvacyPresenter(this, this, binding);
        setupToolbarForTV(binding.toolbar, getString(R.string.about_us));
        onClickInit();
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
    public void setPresenter(AboutIvacyContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {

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
