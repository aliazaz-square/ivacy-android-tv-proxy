package com.ivacy.uiTV.authentication.signup

import android.app.Activity
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.ivacy.R
import com.ivacy.ViewModelFactory
import com.ivacy.common.*
import com.ivacy.databinding.TvActivitySignUpBinding
import com.ivacy.uiTV.plans.PaymentPlansTVActivity

class SignupTVActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: TvActivitySignUpBinding
    private lateinit var viewModel: SignUpTVViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_sign_up)
        setBackgroundBasedOnModel()
        initListeners()

        val viewModelFactory = ViewModelFactory(SignUpTVViewModel())

        viewModel = ViewModelProvider(this, viewModelFactory).get(SignUpTVViewModel::class.java)

        viewModel.signupResponse.observe(this, { response ->
            when (response) {
                is ResourceResult.Success -> {
                    hideProgressbar()
                    print(response.data)
                    toast("Success")
                }
                is ResourceResult.Error -> {
                    hideProgressbar()
                    toast(response.message ?: "Something went wrong")
                }
                is ResourceResult.Loading -> showProgressBar()
            }
        })
    }

    private fun hideProgressbar() {
        binding.pbSignUp.gone()
        binding.btSignUp.visible()
    }

    private fun showProgressBar() {
        binding.pbSignUp.visible()
        binding.btSignUp.invisible()
    }

    private fun initListeners() {
        binding.callback = this
        binding.btSignUp.isClickable = false
        binding.cbTerms.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) enableSignUpButton() else disableSignUpButton()
        }
    }

    private fun disableSignUpButton() {
        binding.btSignUp.isClickable = false
        binding.btSignUp.background = ContextCompat.getDrawable(this, R.drawable.gray_circle_background)
    }

    private fun enableSignUpButton() {
        binding.btSignUp.isClickable = true
        binding.btSignUp.background = ContextCompat.getDrawable(this, R.drawable.orange_round_btn)
    }


    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.btSignUp -> initSignUpProcess()
            R.id.tvForgetPass -> launchActivity<PaymentPlansTVActivity>()
            R.id.ivBack -> onBackPressed()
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
        finish()
        overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit)
    }
}