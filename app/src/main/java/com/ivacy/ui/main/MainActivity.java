package com.ivacy.ui.main;

import android.content.Context;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.view.GravityCompat;
import androidx.databinding.DataBindingUtil;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager.widget.ViewPager;

import com.github.nitrico.fontbinder.FontBinder;
import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.google.android.material.tabs.TabLayout;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixpanelValidator;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityMainBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.locations.LocationsFragment;
import com.squareup.picasso.Picasso;
import com.viewpagerindicator.PageIndicator;

import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;

public class MainActivity extends BaseActionBarActivity
        implements MainActivityContract.View, AdapterView.OnItemClickListener{

    ActionBarDrawerToggle mDrawerToggle;

    @Inject
    IvacyRepository ivacyRepository;
    @Inject
    Picasso picasso;

    private MainActivityContract.Presenter mPresenter;
    private static ActivityMainBinding binding;
    public static ViewPager viewPager;

    public static Set<String> selectedApps;

    DrawerItemCustomAdapter adapter;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        selectedApps = new HashSet<>();

        try {
            MixpanelValidator.build();

        AppController.get(this).getComponent().injectMainActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main);
        mPresenter = new MainActivityPresenter(this, this, ivacyRepository, binding);

        mPresenter.addDrawerItems(MainActivity.this);

        initTabLayout();
        changeTabsFont((ViewGroup)binding.iAppBar.contentMain.tabLayout.getChildAt(0));
        binding.iAppBar.contentMain.pager.setCurrentItem(1);
        onClickInit();

        updateDrawerHeader(this);

        binding.iAppBar.contentMain.pager.addOnPageChangeListener(new PageIndicator() {
            @Override
            public void setViewPager(ViewPager view) {

            }

            @Override
            public void setViewPager(ViewPager view, int initialPosition) {

            }

            @Override
            public void setCurrentItem(int item) {

            }

            @Override
            public void setOnPageChangeListener(ViewPager.OnPageChangeListener listener) {

            }

            @Override
            public void notifyDataSetChanged() {

            }

            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                Utilities.hideKeyboard(MainActivity.this);
            }

            @Override
            public void onPageSelected(int position) {

            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        mPresenter.loadHelpContent(MainActivity.this);

        }catch (Exception e){
            e.printStackTrace();
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        //using tracker variable to set Screen Name
        mTracker.setScreenName(getClass().getName());
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker.send(new HitBuilders.ScreenViewBuilder().build());

        try {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if(getCurrentFocus()!=null) {
                            InputMethodManager inputManager = (InputMethodManager) MainActivity.this
                                    .getSystemService(Context.INPUT_METHOD_SERVICE);
                            if (inputManager != null) {
                                inputManager.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(),
                                        InputMethodManager.HIDE_NOT_ALWAYS);
                            }


                        }
                    }catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }, 300);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu){

        getMenuInflater().inflate(R.menu.main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item){
        Log.e("optionClick","optionClick");
        switch(item.getItemId()){
            case R.id.id_help:
                Log.e("optionClicked","optionClicked");
                mPresenter.onClickHelpMenu(this);
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu){
        menu.findItem(R.id.id_help).setEnabled(true);

        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mPresenter.onClickDrawerItems(i, MainActivity.this);
        }else{
            mPresenter.onClickDrawerItems(android.os.Build.VERSION.SDK_INT,i, MainActivity.this);

        }
        binding.drawerLayout.closeDrawer(GravityCompat.START);

    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        mDrawerToggle.syncState();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

//        try {
//            StopWatch.getStopWatch().stop();
//            StopWatch.stopWatch = null;
//            System.gc();
//        }catch (Exception e){
//
//        }

    }

    @Override
    public void setupDrawerToggle() {

        mDrawerToggle = new ActionBarDrawerToggle(this, binding.drawerLayout,binding.iAppBar.toolbar,
                 R.string.app_name, R.string.app_name) {
            public void onDrawerClosed(View view) {
                super.onDrawerClosed(view);
                // Do whatever you want here
                if(adapter!=null){
                    adapter.notifyDataSetChanged();
                }

            }
            public void onDrawerOpened(View drawerView) {
                super.onDrawerOpened(drawerView);
                // Do whatever you want here
                if(adapter!=null){
                    adapter.notifyDataSetChanged();
                }

            }
        };
        //mDrawerToggle = new android.support.v7.app.ActionBarDrawerToggle(this, binding.drawerLayout, binding.iAppBar.toolbar, R.string.app_name, R.string.app_name);
        //This is necessary to change the icon of the Drawer Toggle upon state change.
        mDrawerToggle.setDrawerIndicatorEnabled(false);

        //Drawable drawable = ResourcesCompat.getDrawable(getResources(), android.R.drawable.ic_menu_more, getTheme());
        //mDrawerToggle.setHomeAsUpIndicator(drawable);
        mDrawerToggle.setDrawerIndicatorEnabled(true);
        mDrawerToggle.setToolbarNavigationClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (binding.drawerLayout.isDrawerVisible(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);

                } else {
                    binding.drawerLayout.openDrawer(GravityCompat.START);

                }

            }
        });
        mDrawerToggle.syncState();
    }

    @Override
    public void setPresenter(MainActivityContract.Presenter presenter) {

    }

    @Override
    public void showDrawerItems() {
        setupToolbar(binding.iAppBar.toolbar, getResources().getString(R.string.ivacy));
        adapter = new DrawerItemCustomAdapter(this, R.layout.nav_drawer_item, mPresenter.getDrawerItems());
        binding.lvDrawer.setAdapter(adapter);
        binding.lvDrawer.setOnItemClickListener(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setHomeButtonEnabled(true);
        }

        try {
            setupDrawerToggle();

            binding.drawerLayout.addDrawerListener(mDrawerToggle);
        }catch (Exception e){

        }


        try {
            PackageManager manager = getPackageManager();
            PackageInfo info = manager.getPackageInfo(
                    getPackageName(), 0);
            String version = getString(R.string.app_version)+" "+info.versionName;

            binding.tvAppVersion.setText(version);

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

    }

    @Override
    public void onClickInit() {
        binding.header.llLoginLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mPresenter.onClickProfile(MainActivity.this);
                    }
                }, 250);

            }
        });

        binding.header.llLogoutLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mPresenter.onClickSignInOrSignUp(MainActivity.this);
                    }
                }, 250);

            }
        });
    }

    @Override
    public void initTabLayout() {
        TabLayout tabLayout = binding.iAppBar.contentMain.tabLayout;

        tabLayout.addTab(tabLayout.newTab().setText(getString(R.string.purpose)));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.quick_connect));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.locations));

        tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);

        viewPager = binding.iAppBar.contentMain.pager;

        final PagerAdapter adapter = new PagerAdapter
                (getSupportFragmentManager(), tabLayout.getTabCount());

        viewPager.setAdapter(adapter);
        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {

                try {
                    viewPager.setCurrentItem(tab.getPosition());

                    if (LocationsFragment.binding != null) {
                        if (LocationsFragment.binding.etSearch != null) {
                            LocationsFragment.binding.etSearch.setText("");
                        }
                    }
                }catch (Exception e){
                    
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

    }

    private void changeTabsFont(ViewGroup viewGroup) {

        final int tabCount = viewGroup.getChildCount();
        ViewGroup tabView;
        int tabChildCount;
        View tabViewChild;

        for(int i=0; i<tabCount; i++){
            tabView = (ViewGroup)viewGroup.getChildAt(i);
            tabChildCount = tabView.getChildCount();
            for(int j=0; j<tabChildCount; j++){
                tabViewChild = tabView.getChildAt(j);
                if(tabViewChild instanceof AppCompatTextView){
                    ((TextView) tabViewChild).setTypeface(FontBinder.get("Muli-SemiBold"));
                }
            }
        }
    }

    public static void updateDrawerHeader(Context context){
        if(Utilities.getSavedBoolean(context, Constants.LOGIN_CHK)){
            binding.header.llLogoutLayout.setVisibility(View.GONE);
            binding.header.llLoginLayout.setVisibility(View.VISIBLE);
            binding.header.tvUserId.setText(Utilities.getSaveData(context, Constants.EMAIL_ID));

        } else {
            binding.header.llLogoutLayout.setVisibility(View.VISIBLE);
            binding.header.llLoginLayout.setVisibility(View.GONE);
        }
    }


}
