package com.ivacy.common.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;


import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;

import com.github.nitrico.fontbinder.FontBinder;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.fragments.AlertDialogFragment;
import com.ivacy.common.fragments.DialogClickListener;
import com.ivacy.common.fragments.DialogListener;
import com.ivacy.common.logger.Log;
import com.ivacy.common.logger.LogWrapper;
import com.squareup.picasso.Picasso;

import javax.inject.Inject;


public class BaseActionBarActivity extends AppCompatActivity {
    private static final String TAG = "Base Activity";

    public ProgressDialog progressDailog;

    @Inject
    Picasso picasso;

    protected FragmentManager.OnBackStackChangedListener mOnBackStackChangedListener = new FragmentManager.OnBackStackChangedListener() {
        @Override
        public void onBackStackChanged() {
            setActionBarArrowDependingOnFragmentsBackStack();

        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseAnalytics.getInstance(this);

        AppController.get(this).getComponent().injectActionBarActivity(this);
        //Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));
/*
        getWindow().setBackgroundDrawableResource(R.drawable.bg_default);
        getFragmentManager().addOnBackStackChangedListener(mOnBackStackChangedListener);
        initializeLogging();
*/

        progressDailog = new ProgressDialog(BaseActionBarActivity.this);
        progressDailog.setProgressStyle(R.style.MyAlertDialogStyle);
        progressDailog.setCancelable(false);
        progressDailog.setMessage(getResources().getString(R.string.please_wait));

    }

    private void setActionBarArrowDependingOnFragmentsBackStack() {
        int backStackEntryCount =
                getFragmentManager().getBackStackEntryCount();
        if (getActionBar() != null)
            getActionBar().setDisplayHomeAsUpEnabled(backStackEntryCount > 0);

    }

    @Override
    protected void onResume() {
        super.onResume();

/*
        if (AppController.getInstance().getAtomManager() != null) {
            if (AppController.getInstance().getAtomManager().getCurrentVpnStatus(this) != null) {
                if (AppController.getInstance().getAtomManager().getCurrentVpnStatus(this).equalsIgnoreCase(PureVpnManager.VpnState.CONNECTED)) {
                    if (!TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getCountryBackgroundUrl())) {
                        changeBackgroundLayout(this, ConnectionProfile.getConnectingProfile().getCountryBackgroundUrl());
                    } else {
                        setDefaultBackground();

                    }
                }
            }
        }*/
    }

    @Override
    protected void onPause() {
        super.onPause();
    }


    protected void setupToolbar(Toolbar toolbar, String heading) {
        try {
            toolbar.setTitle(heading);
            TextView tvtemp = getToolbarTitleView(this, toolbar);
            if (tvtemp != null)
                tvtemp.setTypeface(FontBinder.get("Muli-Light"));
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null)
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        } catch (Exception ex) {

        }

    }

    protected void setupToolbarForTV(Toolbar toolbar, String heading) {
        try {
            toolbar.setTitle(heading);
            TextView tvtemp = getToolbarTitleView(this, toolbar);
            if (tvtemp != null){
                tvtemp.setTypeface(FontBinder.get("Muli-Light"));
                tvtemp.setTextSize(25);
            }
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null)
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        } catch (Exception ex) {

        }

    }

    protected void setupToolbar(Toolbar toolbar, String heading, boolean showbackNavigation) {

        toolbar.setTitle(heading);
        TextView tvtemp = getToolbarTitleView(this, toolbar);
        if (tvtemp != null)
            tvtemp.setTypeface(FontBinder.get("Muli-Light"));
        if (showbackNavigation) {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    protected void setupToolbarWithOutHome(Toolbar toolbar, String heading) {

        toolbar.setTitle(heading);
        TextView tvtemp = getToolbarTitleView(this, toolbar);
        if (tvtemp != null)
            tvtemp.setTypeface(FontBinder.get("Muli-Light"));

    }

    public static TextView getToolbarTitleView(AppCompatActivity activity, Toolbar toolbar) {
        ActionBar actionBar = activity.getSupportActionBar();
        CharSequence actionbarTitle = null;
        if (actionBar != null)
            actionbarTitle = actionBar.getTitle();
        actionbarTitle = TextUtils.isEmpty(actionbarTitle) ? toolbar.getTitle() : actionbarTitle;
        if (TextUtils.isEmpty(actionbarTitle)) return null;
        // can't find if title not set
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View v = toolbar.getChildAt(i);
            if (v != null && v instanceof TextView) {
                TextView t = (TextView) v;
                CharSequence title = t.getText();
                if (!TextUtils.isEmpty(title) && actionbarTitle.equals(title) && t.getId() == View.NO_ID) {
                    //Toolbar does not assign id to views with layout params SYSTEM, hence getId() == View.NO_ID
                    //in same manner subtitle TextView can be obtained.
                    return t;
                }
            }
        }
        return null;
    }



//    protected void setFragment(Fragment fragment) {
//        getSupportFragmentManager().beginTransaction().replace(R.id.container, fragment).commit();
//
//
//    }
//
//    protected Fragment getAttachFragment() {
//        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.container);
//        if (fragment != null) {
//            return fragment;
//        } else {
//            return HomeFragment.newInstance();
//        }
//    }
//
//
//    protected void setFragmentWithBackStack(Fragment fragment, String tag) {
//        getSupportFragmentManager().beginTransaction().
//                setCustomAnimations(R.anim.enter, R.anim.exit, R.anim.pop_enter, R.anim.pop_exit).
//                //setCustomAnimations(R.animator.enter,R.animator.exit,R.animator.pop_enter,R.animator.pop_exit).
//                        replace(R.id.container, fragment).addToBackStack(tag).commit();
//
//
//    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            popFragmentIfStackExist();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void popFragmentIfStackExist() {
        int backStackEntryCount =
                getSupportFragmentManager().getBackStackEntryCount();
        if (backStackEntryCount > 0)
            getSupportFragmentManager().popBackStack();
        else
            finish();
    }

    /**
     * Set up targets to receive log data
     */
    public void initializeLogging() {
        // Using Log, front-end to the logging chain, emulates android.util.log method signatures.
        // Wraps Android's native log framework
        LogWrapper logWrapper = new LogWrapper();
        Log.setLogNode(logWrapper);
        Log.i(TAG, "Ready");
    }

    public <T> void changeActivity(Intent intent) {
        //  overridePendingTransition(R.anim.enter, R.anim.exit);
        startActivity(intent);
        finish();
    }

    public <T> void changeActivity(Intent intent, boolean isFinish) {
        startActivity(intent);
        //  overridePendingTransition(R.anim.enter, R.anim.exit);

    }

    @Override
    protected void onStart() {
        super.onStart();

    }

    @Override
    protected void onStop() {
        super.onStop();
        if(progressDailog!=null  && progressDailog.isShowing()){
            progressDailog.dismiss();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(progressDailog!=null  && progressDailog.isShowing()){
            progressDailog.dismiss();
        }
    }

    protected <T> void changeActivity(Class<T> cls, boolean is_finish) {
        Intent resultIntent = new Intent(this, cls);
        startActivity(resultIntent);
        this.overridePendingTransition(R.anim.enter, R.anim.exit);

    }

    protected void changeActionBarBackground(int color) {
        ActionBar bar = getSupportActionBar();
        if (bar != null)
            bar.setBackgroundDrawable(new ColorDrawable(color));
    }

    public void showDialog(String message, String done, DialogClickListener listener) {
        try {
            AlertDialogFragment fragment = AlertDialogFragment.newInstance(message, done, listener);
            fragment.show(getSupportFragmentManager(), "Dialog");
        } catch (Exception ex) {
        }

    }

    public void showDialog(String title, String message, String positive, String negative, DialogListener listener) {
        try {
            AlertDialogFragment fragment = AlertDialogFragment.newInstance(title, message, positive, negative, listener);
            fragment.show(getSupportFragmentManager(), "Dialog");
        } catch (Exception ex) {
        }

    }


}
