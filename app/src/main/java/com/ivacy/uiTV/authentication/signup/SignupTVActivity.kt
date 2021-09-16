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
import com.ivacy.databinding.TvActivitySignUpBinding
import com.ivacy.uiTV.plans.PaymentPlansTVActivity


class SignupTVActivity : BaseActionBarActivity(), View.OnClickListener {

    private lateinit var binding: TvActivitySignUpBinding
    private val viewModel: SignUpTVViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_sign_up)
        setBackgroundBasedOnModel()
        initListeners()
        subscribeObservers()
    }

    private fun subscribeObservers() {
        viewModel.signupResponse.observe(this, { response ->
            when (response) {
                is ResourceResult.Success -> {
                    displayProgressbar(false)
                    toast("Success")
                }
                is ResourceResult.Error -> {
                    displayProgressbar(false)
                    toast(response.message ?: "Something went wrong")
                }
                is ResourceResult.Loading -> displayProgressbar(true)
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
        binding.apply {
            btSignUp.isClickable = isEnabled
            if (isEnabled)
                btSignUp.background = ContextCompat.getDrawable(this@SignupTVActivity, R.drawable.orange_btn_with_focused)
            else
                btSignUp.background = ContextCompat.getDrawable(this@SignupTVActivity, R.drawable.gray_btn_with_focused)
        }
    }

    private fun initListeners() {
        binding.callback = this
        binding.btSignUp.isClickable = false

        binding.cbTerms.setOnCheckedChangeListener { _, isChecked ->
            enableButton(isChecked)
        }

        binding.ivBack.setOnFocusChangeListener { view, isFocused ->
            if(isFocused) binding.ivBack.addCircleRipple()
        }
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.btSignUp -> initSignUpProcess()
            R.id.tvForgetPass -> launchActivity<PaymentPlansTVActivity>()
            R.id.ivBack -> finishWithPendingTransition()
        }
    }

    private fun initSignUpProcess() {
        if (areAllFieldsValid()) {
            viewModel.initSignUpProcess(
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

        if (isFireTvStick || isAmazonDevice) {
            binding.clBackground.setBackgroundResource(R.drawable.bg_map_1080)
        } else if (isSony) {
            binding.clBackground.setBackgroundResource(R.drawable.bg_map_1080)
        } else {
            binding.clBackground.setBackgroundResource(R.drawable.map_bg_4k)
        }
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

    override fun onBackPressed() {
        finishWithPendingTransition()
    }
}