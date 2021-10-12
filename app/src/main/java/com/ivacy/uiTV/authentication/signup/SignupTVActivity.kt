package com.ivacy.uiTV.authentication.signup

import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.ivacy.R
import com.ivacy.common.*
import com.ivacy.common.activities.BaseActionBarActivity
import com.ivacy.core.model.Resource
import com.ivacy.databinding.TvActivitySignUpBinding
import com.ivacy.uiTV.authentication.AuthenticationViewModel
import com.ivacy.uiTV.products.PaymentPlansTVActivity


class SignupTVActivity : BaseActionBarActivity(), View.OnClickListener {

    private lateinit var binding: TvActivitySignUpBinding
    private val viewModel: AuthenticationViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_sign_up)
        setBackgroundBasedOnModel()
        initListeners()
        subscribeObservers()
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.btSignUp -> initSignUpProcess()
            R.id.tvForgetPass -> launchActivity<PaymentPlansTVActivity>()
            R.id.ivBack -> finishWithPendingTransition()
        }
    }

    override fun onBackPressed() {
        finishWithPendingTransition()
    }

    private fun subscribeObservers() {
        viewModel.loginSignUpResponse.observe(this, { response ->
            when (response) {
                is Resource.Success -> {
                    displayProgressbar(false)
                    launchActivity<PaymentPlansTVActivity> { }
                }
                is Resource.Error -> {
                    displayProgressbar(false)
                    showSnackBarMultiline(response.exception.message ?: "Something went wrong")
                }
            }
        })
    }

    private fun displayProgressbar(isDisplayed: Boolean) {
        binding.apply {
            if (isDisplayed) {
                pbSignUp.visible()
                btSignUp.invisible()
            } else {
                pbSignUp.gone()
                btSignUp.visible()
            }
        }
    }

    private fun enableButton(isEnabled: Boolean) {
        binding.btSignUp.apply {
            isClickable = isEnabled
            background = ContextCompat.getDrawable(
                this@SignupTVActivity,
                if (isEnabled) R.drawable.orange_btn_with_focused else R.drawable.gray_btn_with_focused
            )
        }
    }

    private fun initListeners() {
        binding.callback = this
        binding.btSignUp.isClickable = false

        binding.cbTerms.setOnCheckedChangeListener { _, isChecked ->
            enableButton(isChecked)
        }

        binding.ivBack.setOnFocusChangeListener { view, isFocused ->
            if (isFocused) binding.ivBack.addCircleRipple()
        }
    }

    private fun initSignUpProcess() {
        if (areAllFieldsValid()) {
            displayProgressbar(isDisplayed = true)
            viewModel.signUp(
                binding.etUsername.text.toString(),
                binding.etPassword.text.toString()
            )
        }
    }

    private fun setBackgroundBasedOnModel() {

        val modelName: String = Build.MODEL
        val isAmazonDevice = Build.MANUFACTURER.equals("amazon", ignoreCase = true)
        val isFireTvStick = modelName.equals("AFTM", ignoreCase = true)
        val isSony = modelName.equals("BRAVIA*", ignoreCase = true)

        binding.clBackground.setBackgroundResource(
            if (isFireTvStick || isAmazonDevice) R.drawable.bg_map_1080
            else if (isSony) R.drawable.bg_map_1080
            else R.drawable.map_bg_4k
        )
    }

    private fun areAllFieldsValid(): Boolean {
        if (binding.etUsername.text.trim().isEmpty()) {
            binding.etUsername.error = getString(R.string.field_required)
            return false
        }

        if (binding.etPassword.text.trim().isEmpty()) {
            binding.etUsername.error = getString(R.string.field_required)
            return false
        }
        if (binding.etConfirmPassword.text.trim().isEmpty()) {
            binding.etUsername.error = getString(R.string.field_required)
            return false
        }
        if (binding.etPassword.text.length < 8) {
            binding.etPassword.error = getString(R.string.password_error)
            return false
        }
        if (binding.etPassword.text.toString() != binding.etConfirmPassword.text.toString()) {
            binding.etPassword.error = getString(R.string.password_not_match)
            binding.etConfirmPassword.error = getString(R.string.password_not_match)
            return false
        }

        return true
    }
}