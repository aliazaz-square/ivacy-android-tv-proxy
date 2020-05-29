package com.ivacy.ui.help;

import android.app.Activity;
import android.content.Intent;;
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
import com.ivacy.ui.feedback.FeedbackContract;
import com.ivacy.ui.language.LanguageActivity;
import com.ivacy.ui.main.MainActivity;

import javax.inject.Inject;

public class HelpActivity extends BaseActionBarActivity implements HelpContract.View {

    HelpContract.Presenter mPresenter;
    ActivityHelpBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_help);

        AppController.get(this).getComponent().injectHelpActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        mPresenter = new HelpPresenter(this, this, binding);
        setupToolbar(binding.toolbar, getResources().getString(R.string.help));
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
    public boolean onCreateOptionsMenu(Menu menu){

        getMenuInflater().inflate(R.menu.cross_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item){
        Log.e("optionClick","optionClick");
        switch(item.getItemId()){
            case android.R.id.home:
                onBackPressed();
                return true;

            case R.id.id_close:
                Log.e("optionClicked","optionClicked");
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                return true;


            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void gotoHelpFrag() {
        HelpFragment help = new HelpFragment();

        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fm.beginTransaction();
        fragmentTransaction.setCustomAnimations(R.anim.slide_enter, R.anim.slide_exit);
        fragmentTransaction.replace(R.id.container, help);
        fragmentTransaction.commit();

    }

    @Override
    public void gotoHelpBrowserFrag(String htmlData) {
        HelpBrowserFragment helpBrowser = new HelpBrowserFragment();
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
        if(f instanceof HelpFragment)
        {
            this.finish();
            overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
        } else if(f instanceof HelpBrowserFragment) {
            gotoHelpFrag();
        }
    }


}
