package com.ivacy.uiTV.authentication.resetpassword;

import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import androidx.activity.viewModels

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.HitBuilders.ScreenViewBuilder
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.*
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.core.model.Resource
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.TvActivityResetPasswordBinding;
import com.ivacy.ui.authentication.resetPassword.ResetPasswordContract;
import com.ivacy.ui.authentication.resetPassword.ResetPasswordPresenter;
import com.ivacy.uiTV.authentication.AuthenticationViewModel
import javax.inject.Inject;

/**
 * Created by fahad on 10/5/18.
 */
 class ResetPasswordTVActivity : BaseActionBarActivity() {

    private lateinit var binding: TvActivityResetPasswordBinding
    private var mTracker: Tracker? = null
    private val viewModel: AuthenticationViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_reset_password)
        setBackgroundBasedOnModel()

        val application = application as AppController
        mTracker = application.defaultTracker
        setupToolbarForTV(binding.toolbar, resources.getString(R.string.reset_password))
        onClickInit()
        subscribeObserver()
    }

    private fun subscribeObserver() {
        viewModel.resetPasswordResponse.observe(this, { response ->
            when (response) {
                is Resource.Success -> {
                    displayProgressbar(false)
                    toast(response.data.message)
                }
                is Resource.Error -> {
                    displayProgressbar(false)
                    Utilities.showSnackBarMultiline(this, response.exception.message)
                }
            }
        })
    }

    private fun displayProgressbar(isDisplayed: Boolean) {
        binding.apply {
            if (isDisplayed) {
                pbResetPassword.visible()
                btResetPassword.gone()
            } else {
                pbResetPassword.gone()
                btResetPassword.visible()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        //using tracker variable to set Screen Name
        mTracker?.setScreenName(javaClass.name)
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker?.send(ScreenViewBuilder().build())
    }

    fun onClickInit() {
        binding.btResetPassword.setOnClickListener {
            resetPassword()
        }
    }

    private fun resetPassword() {

        val email = binding.etEmailAddress.text.toString()
        if (email.trim { it <= ' ' }.isNotEmpty()
            && Utilities.isValidEmail(email)
        ) {
            removeErrors()
            displayProgressbar(isDisplayed = true)
            viewModel.resetPassword(email)
        } else {
            if (email.trim { it <= ' ' }.isEmpty()) {
                showEmailAddressError(R.string.field_required)
            } else if (!Utilities.isValidEmail((email))) {
                showEmailAddressError(R.string.invalid_email)
            }
        }
    }

    private fun showEmailAddressError(resId: Int) {
        binding.etEmailAddress.error = resources.getString(resId)
    }

    private fun removeErrors() {
        binding.etEmailAddress.error = null
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onBackPressed() {
        finishWithPendingTransition()
    }

    override fun onDestroy() {
        super.onDestroy()
        Utilities.hideKeyboard(this)
    }

    private fun setBackgroundBasedOnModel() {
        val modelName: String = Build.MODEL
        val isAmazonDevice = Build.MANUFACTURER.equals("amazon", ignoreCase = true)
        val isFireTvStick = modelName.equals("AFTM", ignoreCase = true)
        val isSony = modelName.equals("BRAVIA*", ignoreCase = true)

        binding.rlBg.setBackgroundResource(
            if (isFireTvStick || isAmazonDevice) R.drawable.bg_map_1080
            else if (isSony) R.drawable.bg_map_1080
            else R.drawable.map_bg_4k
        )
    }
}
