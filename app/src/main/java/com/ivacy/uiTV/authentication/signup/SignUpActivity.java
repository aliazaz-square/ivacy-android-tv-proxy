package com.ivacy.uiTV.authentication.signup;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.fragments.DialogClickListener;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivitySignUpBinding;
import com.ivacy.databinding.TvActivitySignupBinding;
import com.ivacy.ui.Constants;
import com.ivacy.uiTV.main.MainTVActivity;

import javax.inject.Inject;

public class SignUpActivity extends BaseActionBarActivity implements SignUpContract.View {

    @Inject
    public IvacyRepository ivacyRepository;
    TvActivitySignupBinding binding;
    private SignUpContract.Presenter mPresenter;
    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_signup);

        AppController.get(this).getComponent().injectSignUpActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        mPresenter = new SignUpPresenter(this, this, ivacyRepository, binding);
        setupToolbar(binding.toolbar, getResources().getString(R.string.sign_up));
        onClickInit();

        binding.etPassword.setTag(0);
        binding.etConfirmPassword.setTag(0);
    }

    @Override
    public void setPresenter(SignUpContract.Presenter presenter) {

    }

    @Override
    protected void onResume() {
        super.onResume();
        if(mTracker!=null) {
            //using tracker variable to set Screen Name
            mTracker.setScreenName(getClass().getName());
            //sending the screen to analytics using ScreenViewBuilder() method
            mTracker.send(new HitBuilders.ScreenViewBuilder().build());
        }
    }

    @Override
    public void onClickInit() {

        String termsServices = Utilities.getSaveData(this, Constants.TERMS_CONDITION);
        String privacyPolicy = Utilities.getSaveData(this, Constants.PRIVACY_POLICY);

        String value = "<html> " + getString(R.string.lbl_terms_label) + " <a href=\"" + termsServices + "\">Terms of Service</a>, <a href=\"" + privacyPolicy + "\">Privacy Policy</a> & <a href=\"" + privacyPolicy + "\">Data Protection Policy</a>.</html>";

        binding.checkTerms.setText(Html.fromHtml(value));
        binding.checkTerms.setMovementMethod(LinkMovementMethod.getInstance());

        binding.etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                // TODO Auto-generated method stub


            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                // TODO Auto-generated method stub
            }

            @Override
            public void afterTextChanged(Editable s) {

                // TODO Auto-generated method stub
                enableDisableButton();


            }
        });

        binding.etConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                // TODO Auto-generated method stub


            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                // TODO Auto-generated method stub
            }

            @Override
            public void afterTextChanged(Editable s) {

                // TODO Auto-generated method stub

                enableDisableButton();

            }
        });

        binding.checkboxTerms.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                enableDisableButton();

            }
        });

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

                enableDisableButton();
            }
        });

        binding.btProceedToPayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Utilities.connection(SignUpActivity.this)) {
                    Utilities.hideKeyboard(SignUpActivity.this);
                    mPresenter.onClickProceedToPayment();
                } else {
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


        binding.ivPassView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.showHidePassOnClick();
            }
        });

        binding.ivConfirmPassView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.showHideConfirmPassOnClick();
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
    public void enableDisableButton() {
        if (Utilities.isValidEmail(binding.etEmailAddress.getText().toString().trim()) &&
                binding.etPassword.getText().toString().trim().length() > 0 &&
                binding.etPassword.getText().toString().trim().length() >= 8 &&
                binding.etConfirmPassword.getText().toString().trim().length() > 0 &&
                binding.etConfirmPassword.getText().toString().trim().equals(binding.etPassword.getText().toString().trim()) && binding.checkboxTerms.isChecked()) {
            binding.btProceedToPayment.setBackgroundResource(R.drawable.orange_round_btn);

        } else {
            binding.btProceedToPayment.setBackgroundResource(R.drawable.grey_round_button);
        }
    }

    @Override
    public void showEmailAddressError(int resId) {
        binding.etEmailAddress.requestFocus();
        binding.etEmailAddress.setError(getResources().getString(resId));
        binding.viewEmailAddress.setBackgroundColor(Color.parseColor("#ff0000"));
    }

    @Override
    public void showPasswordError(int resId) {
        binding.etPassword.requestFocus();
        binding.etPassword.setError(getResources().getString(resId));
        binding.viewPass.setBackgroundColor(Color.parseColor("#ff0000"));
    }

    @Override
    public void showConfirmPasswordError(int resId) {
        binding.etConfirmPassword.requestFocus();
        binding.etConfirmPassword.setError(getResources().getString(resId));
        binding.viewConfirmPass.setBackgroundColor(Color.parseColor("#ff0000"));
    }

    @Override
    public void showPasswordPolicyError(int resId) {
        binding.etPassword.requestFocus();
        binding.etPassword.setError(getResources().getString(resId));
        binding.viewPass.setBackgroundColor(Color.parseColor("#ff0000"));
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
        //binding.tvErrorMessage.setVisibility(View.GONE);
    }

    @Override
    public void clearEditTextFields() {
        binding.etEmailAddress.setText("");
        binding.etPassword.setText("");
        binding.etConfirmPassword.setText("");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.cross_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;

            case R.id.id_close:
                Intent intent = new Intent(this, MainTVActivity.class);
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
        Utilities.hideKeyboard(this);
    }

}