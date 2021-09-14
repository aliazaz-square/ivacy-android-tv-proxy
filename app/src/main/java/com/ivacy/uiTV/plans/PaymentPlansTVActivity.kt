package com.ivacy.uiTV.plans

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.ivacy.AppController
import com.ivacy.R
import com.ivacy.ViewModelFactory
import com.ivacy.billing.IAPManager
import com.ivacy.billing.SubscriptionServiceListener
import com.ivacy.common.ResourceResult
import com.ivacy.common.finishWithPendingTransition
import com.ivacy.common.toast
import com.ivacy.databinding.TvActivityPaymentPlansBinding

class PaymentPlansTVActivity : AppCompatActivity(), View.OnClickListener, PaymentPlansTVAdapter.PackagePlanClickListener {

    lateinit var binding: TvActivityPaymentPlansBinding
    lateinit var TVViewModel: PaymentPlansTVViewModel
    var paymentPlansTVAdapter: PaymentPlansTVAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_payment_plans)
        binding.callback = this
        initRecyclerView()
        TVViewModel = ViewModelProvider(this,
                ViewModelFactory(PaymentPlansTVViewModel())
        ).get(PaymentPlansTVViewModel::class.java)

        getProductPlans()

        TVViewModel.productPlansResponse.observe(this, { response ->
            when (response) {
                is ResourceResult.Success -> {
                    response.data?.body?.products?.let {
                        paymentPlansTVAdapter?.setPackagesList(it[1].aPackages)
                    }
                }
                is ResourceResult.Error -> {
                    toast(response.message ?: "Something went wrong")
                }
                is ResourceResult.Loading -> toast("Fetching Packages")
            }

        })


    }

    private fun getProductPlans() {
        TVViewModel.getProductPlans()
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

    override fun onPackageClicked(aPackage:com.ivacy.data.retrofitResponses.APackage) {
//        viewModel.initAmazonPayment(aPackage.sSKU)

        IAPManager.build(AppController.instance, arrayListOf(aPackage.sSKU), ArrayList())

        IAPManager.addSubscriptionListener(object : SubscriptionServiceListener {
            override fun onSubscriptionRestored(sku: String) {
                toast(sku)
            }

            override fun onSubscriptionPurchased(sku: String) {
                toast(sku)
            }

            override fun onPricesUpdated(iapKeyPrices: Map<String, String>) {
                toast("Price updated ")
            }
        })
        IAPManager.init(enableLogging = true)

        IAPManager.subscribe(this,aPackage.sSKU)

    }
}