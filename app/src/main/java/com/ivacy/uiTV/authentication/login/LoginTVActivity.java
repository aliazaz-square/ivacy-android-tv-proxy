package com.ivacy.uiTV.authentication.login;

import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.fragments.DialogClickListener;
import com.ivacy.core.helper.StringValuesHelper;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityLoginBinding;
import com.ivacy.databinding.TvActivityLoginBinding;
import com.ivacy.modules.IvacyNetworkModule;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginContract;
import com.ivacy.ui.authentication.login.LoginPresenter;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

public class LoginTVActivity extends BaseActionBarActivity implements LoginContract.View {

    public static LoginContract.Presenter mPresenter;
    TvActivityLoginBinding binding;

    String MODELNAME = android.os.Build.MODEL;
    boolean isAmazonDevice = Build.MANUFACTURER.equalsIgnoreCase("amazon");
    boolean ISFIRETVSTICK = MODELNAME.equalsIgnoreCase("AFTM");
    boolean ISSONY = MODELNAME.equalsIgnoreCase("BRAVIA*");

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        Toast.makeText(this , new StringValuesHelper().getHXK(), Toast.LENGTH_SHORT).show();

        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_login);

        if (ISFIRETVSTICK || isAmazonDevice) {
            binding.llBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else if (ISSONY) {
            binding.llBg.setBackgroundResource(R.drawable.bg_map_1080);
        } else {
            binding.llBg.setBackgroundResource(R.drawable.map_bg_4k);
        }

       if (IvacyNetworkModule.INSTANCE.getOkHttpClient() != null) {
            try {
                IvacyNetworkModule.INSTANCE.getOkHttpClient().connectionPool().evictAll();
            } catch (Exception e) {

            }
        }

//        AppController.get(this).getComponent().injectLoginTVActivity(this);

        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new LoginPresenter(this, this, ivacyRepository, binding);
        onClickInit();
        mPresenter.generateQRCode();
    }

    @Override
    public void setPresenter(LoginContract.Presenter presenter) {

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

        binding.etUsername.addTextChangedListener(new TextWatcher() {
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
                    binding.etUsername.setText(result);
                    binding.etUsername.setSelection(result.length());
                    // alert the user
                }
            }
        });

        binding.tvRegenerate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.generateQRCode();
            }
        });

        binding.btSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(Utilities.connection(LoginTVActivity.this)) {
                    Utilities.hideKeyboard(LoginTVActivity.this);
                    mPresenter.onClickTvSignIn();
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

        binding.tvForgetPass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.onClickTvForgotPass();
            }
        });

        //TODO Change ivLogo back to tvSignUp
        binding.tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.onClickTvSignUp();
            }
        });

    }

    @Override
    public String getUsername() {
        return binding.etUsername.getText().toString();
    }

    @Override
    public String getPassword() {
        return binding.etPassword.getText().toString();
    }

    @Override
    public void showUsernameError(int resId) {
        binding.etUsername.setError(getResources().getString(resId));
    }

    @Override
    public void showPasswordError(int resId) {
        binding.etPassword.setError(getResources().getString(resId));
    }

    @Override
    public void removeErrors() {
        binding.etUsername.setError(null);
        binding.etPassword.setError(null);
    }

    @Override
    public void showLoginError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showNetworkError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void setQRImageToImageView(Bitmap bitmap) {
        binding.ivQrCode.setImageBitmap(bitmap);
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
        if(!Utilities.getSavedBoolean(this, Constants.LOGIN_CHK)){
            Utilities.saveBoolean(getApplicationContext(), Constants.APP_OPEN,false);
            Utilities.saveBoolean(getApplicationContext(), Constants.NO_THANKS_CHK, false);
            Utilities.saveData(getApplicationContext(), Constants.APP_EXIT_TIME, Utilities.getCurrentAppTime());
            Utilities.saveData(getApplicationContext(), Constants.PREVIOUS_LAUNCH_TIME, Utilities.getSaveData(this, Constants.LAUNCH_TIME));
        }
    }
}
