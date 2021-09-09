package com.ivacy.uiTV.plans

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.ivacy.R
import com.ivacy.billing.IAPManager
import com.ivacy.billing.SubscriptionServiceListener
import com.ivacy.common.logger.Log
import com.ivacy.databinding.TvActivityPaymentPlansBinding

class PaymentPlansTVActivity : AppCompatActivity(), View.OnClickListener,PaymentPlansAdapter.PackagePlanClickListener {

    lateinit var binding: TvActivityPaymentPlansBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_payment_plans)
        binding.callback = this
        setRecyclerAdapter()


    }

    private fun setRecyclerAdapter() {
        val paymentPlansAdapter = PaymentPlansAdapter(context = this,listener = this)
        binding.rvPlans.apply {
            adapter = paymentPlansAdapter
            layoutManager = LinearLayoutManager(
                    this@PaymentPlansTVActivity,
                    LinearLayoutManager.HORIZONTAL,
                    false
            )
        }
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.ivBack -> onBackPressed()
        }
    }


    override fun onBackPressed() {
        finish()
        overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit)
    }

    override fun onPackageClicked() {

    }
}