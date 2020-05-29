package com.ivacy.uiTV.help;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.logger.Log;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityHelpBinding;
import com.ivacy.databinding.TvActivityHelpBinding;
import com.ivacy.ui.feedback.FeedbackContract;
import com.ivacy.ui.help.HelpContract;
import com.ivacy.ui.help.HelpPresenter;
import com.ivacy.ui.main.MainActivity;

import javax.inject.Inject;

/**
 * Created by asad on 2/1/18.
 */

public class HelpTVActivity extends BaseActionBarActivity implements HelpContract.View {

    HelpContract.Presenter mPresenter;
    TvActivityHelpBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;


    private Tracker mTracker;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_help);

        AppController.get(this).getComponent().injectHelpTVActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new HelpPresenter(this, this, binding);
        setupToolbarForTV(binding.toolbar, getResources().getString(R.string.help));
        onClickInit();
        gotoHelpFrag();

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
    public boolean onOptionsItemSelected(MenuItem item){
        Log.e("optionClick","optionClick");
        switch(item.getItemId()){
            case android.R.id.home:
                onBackPressed();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void gotoHelpFrag() {
        HelpTVFragment help = new HelpTVFragment();

        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();
        fragmentTransaction.setCustomAnimations(R.anim.slide_enter, R.anim.slide_exit);
        fragmentTransaction.replace(R.id.container, help);
        fragmentTransaction.commit();

    }

    @Override
    public void gotoHelpBrowserFrag(String htmlData) {
        HelpTVBrowseFragment helpBrowser = new HelpTVBrowseFragment();
        Bundle bundle = new Bundle();
        bundle.putString("htmlData",htmlData);
        helpBrowser.setArguments(bundle);
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();
        fragmentTransaction.setCustomAnimations(R.anim.enter, R.anim.exit);
        fragmentTransaction.replace(R.id.container, helpBrowser);
        fragmentTransaction.commit();

    }

    @Override
    public void setPresenter(FeedbackContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {

    }

    @Override
    public void onBackPressed() {
        Fragment f = getSupportFragmentManager().findFragmentById(R.id.container);
        if(f instanceof HelpTVFragment)
        {
            this.finish();
            overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
        } else if(f instanceof HelpTVBrowseFragment) {
            gotoHelpFrag();
        }
    }


}
