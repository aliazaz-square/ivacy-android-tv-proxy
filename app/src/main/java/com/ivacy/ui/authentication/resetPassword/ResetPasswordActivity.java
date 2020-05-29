package com.ivacy.ui.authentication.resetPassword;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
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
import com.ivacy.databinding.ActivityResetPasswordBinding;
import com.ivacy.ui.main.MainActivity;

import javax.inject.Inject;

public class ResetPasswordActivity extends BaseActionBarActivity implements ResetPasswordContract.View {

    private ResetPasswordContract.Presenter mPresenter;
    ActivityResetPasswordBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_reset_password);

        AppController.get(this).getComponent().injectResetPasswordActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        mPresenter = new ResetPasswordPresenter(this, this, ivacyRepository, binding);
        setupToolbar(binding.toolbar, getResources().getString(R.string.reset_password));
        onClickInit();
    }

    @Override
    public void setPresenter(ResetPasswordContract.Presenter presenter) {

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
        binding.btResetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.onClickResetPassword();
            }
        });

        binding.etEmailAddress.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    binding.viewEmailAddress.setBackgroundColor(Color.parseColor("#367EC6"));
                } else {
                    binding.viewEmailAddress.setBackgroundColor(Color.parseColor("#B3B3B3"));
                }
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
        binding.viewEmailAddress.setBackgroundColor(Color.parseColor("#ff0000"));
    }

    @Override
    public void resetEdittextBottomView() {
        binding.viewEmailAddress.setBackgroundColor(Color.parseColor("#B3B3B3"));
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
    public boolean onCreateOptionsMenu(Menu menu){

        getMenuInflater().inflate(R.menu.cross_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item){
        switch(item.getItemId()){
            case android.R.id.home:
                onBackPressed();
                return true;

            case R.id.id_close:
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
    protected void onDestroy() {
        super.onDestroy();
        Utilities.hideKeyboard(this);
    }
}
