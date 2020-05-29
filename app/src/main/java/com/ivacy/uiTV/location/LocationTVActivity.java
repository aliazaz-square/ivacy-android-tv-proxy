package com.ivacy.uiTV.location;

import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;

import androidx.appcompat.widget.SearchView;
import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.TvActivityLocationBinding;
import com.ivacy.ui.ItemsBinder;
import com.ivacy.ui.main.locations.LocationsContract;
import com.ivacy.ui.main.locations.LocationsPresenter;
import com.ivacy.ui.main.quickConnect.QuickConnectContract;

import javax.inject.Inject;

/**
 * Created by asad on 2/7/18.
 */

public class LocationTVActivity extends BaseActionBarActivity implements LocationsContract.View {

    LocationsContract.Presenter mPresenter;
    TvActivityLocationBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    String MODELNAME = android.os.Build.MODEL;
    boolean isAmazonDevice = Build.MANUFACTURER.equalsIgnoreCase("amazon");
    boolean ISFIRETVSTICK = MODELNAME.equalsIgnoreCase("AFTM");
    boolean ISSONY = MODELNAME.equalsIgnoreCase("BRAVIA*");

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_location);

        if (ISFIRETVSTICK || isAmazonDevice) {
            binding.rlBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else if (ISSONY) {
            binding.rlBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else {
            binding.rlBg.setBackgroundResource(R.drawable.map_bg_4k);
        }
        
        AppController.get(this).getComponent().injectLocationTVActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new LocationsPresenter(this, this, binding);
        mPresenter.listViewTVInit();
        setupToolbarForTV(binding.toolbar, getResources().getString(R.string.select_country));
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
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.search_view_menu_item, menu);
        MenuItem searchViewItem = menu.findItem(R.id.action_search);
        final SearchView searchViewAndroidActionBar = (SearchView) searchViewItem.getActionView();
        searchViewAndroidActionBar.setMaxWidth(Integer.MAX_VALUE);
        searchViewAndroidActionBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchViewAndroidActionBar.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                ItemsBinder.countriesTVAdapter.filter(newText);
                return true;
            }

        });

        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public void setPresenter(QuickConnectContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {
        binding.lvCountries.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                mPresenter.gridViewTVItemClick(i);
            }
        });
    }

    @Override
    public void initSelectedViewForCountry() {

    }

    @Override
    public void initSelectedViewForCity() {

    }

    @Override
    public void onBackPressed() {
        this.finish();
        overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
    }

}
