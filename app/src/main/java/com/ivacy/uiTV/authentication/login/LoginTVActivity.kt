package com.ivacy.uiTV.authentication.login;

import android.content.Intent
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable
import android.os.Build;
import android.os.Bundle;
import android.os.Handler
import android.view.View

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders.ScreenViewBuilder
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.*
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixPanelHelper
import com.ivacy.core.helper.Utilities
import com.ivacy.core.model.Resource
import com.ivacy.core.model.UserModel
import com.ivacy.databinding.TvActivityLoginBinding;
import com.ivacy.modules.koin.KoinModules
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginContract;
import com.ivacy.uiTV.authentication.AuthenticationViewModel
import com.ivacy.uiTV.authentication.resetpassword.ResetPasswordTVActivity
import com.ivacy.uiTV.authentication.signup.SignupTVActivity
import com.ivacy.uiTV.main.MainTVActivity
import jp.wasabeef.blurry.Blurry
import org.json.JSONException

import org.koin.androidx.viewmodel.ext.android.viewModel
import java.lang.Exception

class LoginTVActivity : BaseActionBarActivity() {

    var mPresenter: LoginContract.Presenter? = null
    private lateinit var binding: TvActivityLoginBinding
    private var mTracker: Tracker? = null
    private val viewModel: AuthenticationViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_login)
        setBackgroundBasedOnModel()
        subscribeObservers()
        initListeners()
        initTracker()
        viewModel.generateQRCode()
    }

    private fun initTracker() {
        val application = application as AppController
        mTracker = application.defaultTracker
        kotlin.runCatching {
            KoinModules.okHttpClient?.connectionPool?.evictAll()
        }
    }

    private fun subscribeObservers() {
        viewModel.loginSignUpResponse.observe(this, { response ->
            when (response) {
                is Resource.Success -> handleSuccessResponse(response.data)
                is Resource.Error -> showSnackBarMultiline(
                    response.exception.message ?: "An error occurred"
                )
            }
        })

        viewModel.captureQrCodeResponse.observe(this, { response ->
            when (response) {
                is Resource.Success -> {
                    binding.pbQrCode.gone()
                    binding.ivQrCode.visible()
                    try {
                        MixPanelHelper.trackQRCodeGeneratedEvent(viewModel.qrCode)
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
                is Resource.Error -> {
                    binding.pbQrCode.gone()
                    try {
                        val bitmap = (binding.ivQrCode.drawable as BitmapDrawable).bitmap
                        Blurry.with(this).radius(10).from(bitmap).into(binding.ivQrCode)
                    } catch (ex: Exception) {
                        try {
                            binding.ivQrCode.setImageResource(R.drawable.blur_qrcode)
                        } catch (exp: Exception) {
                            print(exp)
                        }
                    }
                    binding.tvRegenerate.visible()
                }
            }
        })

        viewModel.qrCodeToServerResponse.observe(this, { response ->
            when (response) {
                is Resource.Success -> {

                }
                is Resource.Error -> {
                }
            }

        })
    }

    private fun handleSuccessResponse(response: UserModel) {
        if (response.iIsPremium != 1) {
            showSnackBarMultiline(getString(R.string.non_premium_user_message))
            Handler().postDelayed({
                try {
                    MixPanelHelper.trackLoginEvent(viewModel.qrCode, false)
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }, 1000)

            launchActivity<MainTVActivity> {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }
    }

    private fun setBackgroundBasedOnModel() {
        val modelName: String = Build.MODEL
        val isAmazonDevice = Build.MANUFACTURER.equals("amazon", ignoreCase = true)
        val isFireTvStick = modelName.equals("AFTM", ignoreCase = true)
        val isSony = modelName.equals("BRAVIA*", ignoreCase = true)

        binding.llBg.setBackgroundResource(
            if (isFireTvStick || isAmazonDevice) R.drawable.bg_map_1080
            else if (isSony) R.drawable.bg_map_1080
            else R.drawable.map_bg_4k
        )
    }

    fun setPresenter(presenter: LoginContract.Presenter?) {}

    override fun onResume() {
        super.onResume()
        mTracker?.setScreenName(javaClass.name)
        mTracker?.send(ScreenViewBuilder().build())
    }

    private fun initListeners() {

        binding.etUsername.afterTextChanged {
            val result = it.replace(" ".toRegex(), "")
            if (it != result) {
                binding.etUsername.setText(result)
                binding.etUsername.setSelection(result.length)
                // alert the user
            }
        }
        binding.tvRegenerate.setOnClickListener {
            val bitmapString = viewModel.generateQRCode()
            Utilities.textToImageEncode(bitmapString)
            mPresenter.generateQRCode()
        }
        binding.btSignIn.setOnClickListener {
            if (Utilities.connection(this) || Utilities.isNetworkConnected(this)) {
                initLoginInProcess()
            } else {
                showDialog(
                    getString(R.string.connect_internet_message),
                    getString(R.string.connect_ok)
                ) { }
            }
        }
        binding.tvForgetPass.setOnClickListener {
            launchActivity<ResetPasswordTVActivity> {}
        }

        binding.tvSignUp.setOnClickListener {
            launchActivity<SignupTVActivity> {}
        }
    }

    private fun initLoginInProcess() {
        hideKeyboard()
        val email = binding.etUsername.text.toString()
        val password = binding.etPassword.text.toString()

        if (email.trim().isNotEmpty() && password.trim().isNotEmpty()) {
            removeErrors()
            viewModel.login(email, password)
        } else {
            if (email.trim().isEmpty()) {
                binding.etUsername.error = getString(R.string.field_required)
            }
            if (password.trim().isEmpty()) {
                binding.etPassword.error = getString(R.string.field_required)
            } else if (password.trim().length < 8) {
                binding.etPassword.error = getString(R.string.password_error)
            }
        }

    }

    private fun removeErrors() {
        binding.etUsername.error = null
        binding.etPassword.error = null
    }

    private fun setQRImageToImageView(bitmap: Bitmap?) {
        binding.ivQrCode.setImageBitmap(bitmap)
    }

    override fun onBackPressed() {
        finish()
        overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit)
    }

    override fun onDestroy() {
        super.onDestroy()
        hideKeyboard()
        if (Utilities.getSavedBoolean(this, Constants.LOGIN_CHK)) {
            Utilities.saveBoolean(applicationContext, Constants.APP_OPEN, false)
            Utilities.saveBoolean(applicationContext, Constants.NO_THANKS_CHK, false)
            Utilities.saveData(
                applicationContext,
                Constants.APP_EXIT_TIME,
                Utilities.getCurrentAppTime()
            )
            Utilities.saveData(
                applicationContext,
                Constants.PREVIOUS_LAUNCH_TIME,
                Utilities.getSaveData(this, Constants.LAUNCH_TIME)
            )
        }
    }

}
