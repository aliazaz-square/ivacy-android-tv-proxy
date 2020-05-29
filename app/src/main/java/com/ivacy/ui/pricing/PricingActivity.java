package com.ivacy.ui.pricing;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityPricingBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.MainActivity;

import javax.inject.Inject;

import static android.content.ContentValues.TAG;

public class PricingActivity extends BaseActionBarActivity implements PricingContract.View {

    public static PricingContract.Presenter mPresenter;
    public ActivityPricingBinding binding;

    public static final int RC_REQUEST = 10001;

    public static String ssku = "";

    public static double price;

    public static String hashSku = "321";

    public static String currency = "usd";

    public static int package_period;

    public static int product_id;

    public static int width = 0;
    public static int height = 0;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    public static boolean payChk = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_pricing);
        AppController.get(this).getComponent().injectPricingActivity(this);
        mPresenter = new PricingPresenter(this, null,this, ivacyRepository);
        setupToolbar(binding.toolbar, "");
        onClickInit();
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

//        View child = View.inflate(this, R.layout.item_package, null);
//        binding.parentLay.addView(child);

        mPresenter.getProductPlan(currency);

    }

    @Override
    protected void onResume() {
        super.onResume();

        Log.e("onResume","onResume");
        if(!payChk){
            binding.packages.invalidateViews();
        }
        //using tracker variable to set Screen Name
        mTracker.setScreenName(getClass().getName());
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker.send(new HitBuilders.ScreenViewBuilder().build());
    }

    @Override
    public void setPresenter(PricingContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {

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
    public void onBackPressed() {
        this.finish();
        overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        //super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == Constants.LOGIN_REQUEST_CODE && resultCode == Constants.LOGIN_RESULT_CODE){
            // TODO: 10/12/17
            proceedToPurchase(ssku, hashSku);
        }

        if (mPresenter.getIabHelper() == null)
            return;

        if (!mPresenter.getIabHelper().handleActivityResult(requestCode, resultCode, data)) {
            super.onActivityResult(requestCode, resultCode, data);
        } else {
            com.ivacy.common.logger.Log.d(TAG, "onActivityResult handled by IABUtil.");
        }

    }

    public void proceedToPurchase(String ssku, String s) {
        mPresenter.showGoogleByPopup(ssku,s);
    }
}
