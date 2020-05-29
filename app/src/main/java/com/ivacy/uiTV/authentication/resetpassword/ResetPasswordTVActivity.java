package com.ivacy.uiTV.authentication.resetpassword;

import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.ivacy.databinding.TvActivityResetPasswordBinding;
import com.ivacy.ui.authentication.resetPassword.ResetPasswordContract;
import com.ivacy.ui.authentication.resetPassword.ResetPasswordPresenter;
import javax.inject.Inject;

/**
 * Created by asad on 1/27/18.
 */

public class ResetPasswordTVActivity  extends BaseActionBarActivity implements ResetPasswordContract.View {

    private ResetPasswordContract.Presenter mPresenter;
    TvActivityResetPasswordBinding binding;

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

        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_reset_password);

        if (ISFIRETVSTICK || isAmazonDevice) {
            binding.rlBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else if (ISSONY) {
            binding.rlBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else {
            binding.rlBg.setBackgroundResource(R.drawable.map_bg_4k);
        }

        AppController.get(this).getComponent().injectResetPasswordTVActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        mPresenter = new ResetPasswordPresenter(this, this, ivacyRepository, binding);
        setupToolbarForTV(binding.toolbar, getResources().getString(R.string.reset_password));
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
    public void setPresenter(ResetPasswordContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {

        binding.etEmailAddress.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String result = s.toString().replaceAll(" ", "");
                if (!s.toString().equals(result)) {
                    binding.etEmailAddress.setText(result);
                    binding.etEmailAddress.setSelection(result.length());
                    // alert the user
                }
            }
        });

        binding.btResetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.onClickResetPassword();
            }
        });

    }

    @Override
    public String getEmailAddress() {
        return binding.etEmailAddress.getText().toString();
    }

    @Override
    public void showEmailAddressError(int resId) {
        binding.etEmailAddress.setError(getResources().getString(resId));
    }

    @Override
    public void resetEdittextBottomView() {
    }

    @Override
    public void removeErrors() {
        binding.etEmailAddress.setError(null);
    }

    @Override
    public void showResetError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showNetworkError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void resetEmailAddress() {
        binding.etEmailAddress.setText("");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item){
        switch(item.getItemId()){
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Utilities.hideKeyboard(this);
    }
}
