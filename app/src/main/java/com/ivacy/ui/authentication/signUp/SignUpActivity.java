package com.ivacy.ui.authentication.signUp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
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
import com.ivacy.common.fragments.DialogClickListener;
import com.ivacy.common.logger.Log;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivitySignUpBinding;
import com.ivacy.ui.main.MainActivity;

import javax.inject.Inject;

public class SignUpActivity extends BaseActionBarActivity implements SignUpContract.View {

    private SignUpContract.Presenter mPresenter;
    ActivitySignUpBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_sign_up);

        AppController.get(this).getComponent().injectSignUpActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        mPresenter = new SignUpPresenter(this, this, ivacyRepository, binding);
        setupToolbar(binding.toolbar, getResources().getString(R.string.sign_up));
        onClickInit();
    }

    @Override
    public void setPresenter(SignUpContract.Presenter presenter) {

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

        binding.btProceedToPayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(Utilities.connection(SignUpActivity.this)) {
                    Utilities.hideKeyboard(SignUpActivity.this);
                    mPresenter.onClickProceedToPayment();
                }else{
                    showDialog(getString(R.string.connect_internet_message)
                            , getString(R.string.connect_ok)
                            , new DialogClickListener() {
                                @Override
                                public void onPositiveButtonClick() {

                                }
                            });
                }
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

        binding.etPassword.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    binding.viewPass.setBackgroundColor(Color.parseColor("#367EC6"));
                } else {
                    binding.viewPass.setBackgroundColor(Color.parseColor("#B3B3B3"));
                }
            }
        });

        binding.etConfirmPassword.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    binding.viewConfirmPass.setBackgroundColor(Color.parseColor("#367EC6"));
                } else {
                    binding.viewConfirmPass.setBackgroundColor(Color.parseColor("#B3B3B3"));
                }
            }
        });
    }

    @Override
    public String getEmailAddress() {
        return binding.etEmailAddress.getText().toString();
    }

    @Override
    public String getPassword() {
        return binding.etPassword.getText().toString();
    }

    @Override
    public String getConfirmPassword() {
        return binding.etConfirmPassword.getText().toString();
    }

    @Override
    public void showEmailAddressError(int resId) {
        binding.etEmailAddress.setError(getResources().getString(resId));
        binding.viewEmailAddress.setBackgroundColor(Color.parseColor("#ff0000"));
    }

    @Override
    public void showPasswordError(int resId) {
        binding.etPassword.setError(getResources().getString(resId));
        binding.viewPass.setBackgroundColor(Color.parseColor("#ff0000"));
    }

    @Override
    public void showConfirmPasswordError(int resId) {
        binding.etConfirmPassword.setError(getResources().getString(resId));
        binding.viewConfirmPass.setBackgroundColor(Color.parseColor("#ff0000"));
    }

    @Override
    public void resetEdittextBottomView() {
        binding.viewEmailAddress.setBackgroundColor(Color.parseColor("#B3B3B3"));
        binding.viewPass.setBackgroundColor(Color.parseColor("#B3B3B3"));
        binding.viewConfirmPass.setBackgroundColor(Color.parseColor("#B3B3B3"));
    }

    @Override
    public void showResponseError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showNetworkError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void removeErrors() {
        binding.etEmailAddress.setError(null);
        binding.etPassword.setError(null);
        binding.etConfirmPassword.setError(null);
    }

    @Override
    public void clearEditTextFields() {
        binding.etEmailAddress.setText("");
        binding.etPassword.setText("");
        binding.etConfirmPassword.setText("");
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

}
