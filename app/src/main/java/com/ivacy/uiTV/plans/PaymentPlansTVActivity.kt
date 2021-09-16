package com.ivacy.uiTV.plans

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.ivacy.R
import com.ivacy.common.*
import com.ivacy.common.activities.BaseActionBarActivity
import com.ivacy.databinding.TvActivityPaymentPlansBinding

class PaymentPlansTVActivity : BaseActionBarActivity(), View.OnClickListener, PaymentPlansTVAdapter.PackagePlanClickListener {

    private lateinit var binding: TvActivityPaymentPlansBinding
    private val viewModel: PaymentPlansTVViewModel by viewModels()
    private var paymentPlansTVAdapter: PaymentPlansTVAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_payment_plans)
        binding.callback = this

        binding.ivBack.setOnFocusChangeListener { _, isFocused ->
            if (isFocused) binding.ivBack.addCircleRipple()
        }

        initRecyclerView()
        subscribeObservers()
        getProductPlans()
    }

    private fun subscribeObservers() {
        viewModel.productPlansResponse.observe(this, { response ->
            when (response) {
                is ResourceResult.Success -> {
                    binding.pb.gone()
                    response.data?.body?.products?.let {
                        paymentPlansTVAdapter?.setPackagesList(it[1].aPackages)
                        binding.rvPlans.requestFocus()
                    }
                }
                is ResourceResult.Error -> {
                    binding.pb.gone()
                    toast(response.message ?: "Something went wrong")
                }
                is ResourceResult.Loading -> binding.pb.visible()
            }

        })
    }

    private fun getProductPlans() {
        viewModel.getProductPlans()
    }

    private fun initRecyclerView() {
        paymentPlansTVAdapter = PaymentPlansTVAdapter(context = this, listener = this)
        binding.rvPlans.apply {
            adapter = paymentPlansTVAdapter
            layoutManager = LinearLayoutManager(
                    this@PaymentPlansTVActivity,
                    LinearLayoutManager.HORIZONTAL,
                    false
            )
        }
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.ivBack -> finishWithPendingTransition()
        }
    }


    override fun onBackPressed() {
        finishWithPendingTransition()
    }

    override fun onPackageClicked(aPackage: com.ivacy.data.retrofitResponses.APackage) {
        viewModel.initAmazonPayment(this, aPackage.sSKU)
        toast(aPackage.sEventTitle)
    }
}