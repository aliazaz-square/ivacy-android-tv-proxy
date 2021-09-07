package com.ivacy.uiTV.pricing

import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import com.ivacy.AppController
import com.ivacy.R
import com.ivacy.common.Utilities
import com.ivacy.common.activities.BaseActionBarActivity
import com.ivacy.data.models.APackage
import com.ivacy.data.source.IvacyRepository
import com.ivacy.databinding.FooterPricingListBinding
import com.ivacy.databinding.HeaderPricingListBinding
import com.ivacy.databinding.TvActivityPricingBinding
import com.ivacy.ui.ConnectionProfile
import javax.inject.Inject

open class PricingTVActivity: BaseActionBarActivity() , PricingContract.View {
    private var mPresenter: PricingPresenter? = null
    internal lateinit var  binding: TvActivityPricingBinding

    internal lateinit var headerBinding: HeaderPricingListBinding
    internal lateinit var footerBinding: FooterPricingListBinding

    lateinit var runnable: Runnable

    companion object {
        internal var currency = "usd"
        @kotlin.jvm.JvmField
        internal var plansList :MutableList<APackage>? = null
        @kotlin.jvm.JvmField
        var position: Int = 0
    }

    @Inject
    lateinit var ivacyRepository: IvacyRepository

    val isItemPurchased: Boolean?
        get() = mPresenter?.isItemPurchased()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_pricing)
        AppController.get(this).component.injectPricingTVActivity(this)
        mPresenter = PricingPresenter(this, this, binding!!, ivacyRepository)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        val upArrow: Drawable? = ResourcesCompat.getDrawable(resources, R.drawable.back_button, null)
        upArrow?.setColorFilter(Color.parseColor("#000000"), PorterDuff.Mode.SRC_ATOP)
        supportActionBar?.setHomeAsUpIndicator(upArrow)
        inflateHeaderAndFooterInList()
        onClickInit()
        mPresenter?.loadProducts(currency)
    }

    override fun onClickInit() {

    }

    override fun initUiView(trialPeriod: Int) {
        if (ConnectionProfile.getConnectingProfile().isTrialAvailable == 1
            && trialPeriod != 0) {
            Utilities.toast(this, "initUiView 1")
            val desc1 = getString(R.string.trial_desc_start) + " " + trialPeriod + " " + getString(R.string.trial_desc_end)
            val desc2 = getString(R.string.trial_desc2_start) + " " + trialPeriod + " " + getString(R.string.trial_desc2_end)
            val desc3 = getString(R.string.trial_desc3_start) + " " + trialPeriod + " " + getString(R.string.trial_desc3_end)
            footerBinding.btBuyNow.text = desc1
            headerBinding.tvStartTrial.text = desc2
            footerBinding.tvTrialDesc.text = desc3
        } else {
            Utilities.toast(this, "initUiView 2")
            footerBinding.btBuyNow.setText(R.string.buy_now)
            headerBinding.tvStartTrial.setText(R.string.buy_hassle_free)
            footerBinding.tvTrialDesc.setText(R.string.money_back)
        }
    }

    override fun setPresenter(presenter: PricingContract.Presenter?) {

    }

    override fun onBackPressed() {
        this.finish()
        overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit)
    }

    public override fun onDestroy() {
        plansList = null
        position = 0
        super.onDestroy()
    }

    private fun inflateHeaderAndFooterInList() {
        val inflaterHeader = layoutInflater
        val header = inflaterHeader.inflate(
            R.layout.header_pricing_list, binding.list, false) as ViewGroup
        binding.list.addHeaderView(header)

        headerBinding = HeaderPricingListBinding.bind(header)

        val inflaterFooter = layoutInflater
        val footer = inflaterFooter.inflate(
            R.layout.footer_pricing_list, binding.list, false) as ViewGroup
        binding.list.addFooterView(footer)

        footerBinding = FooterPricingListBinding.bind(footer)

        binding.list.overScrollMode = View.OVER_SCROLL_NEVER
    }

//    internal fun getBillingProvider(): BillingProvider {
//        return this
//    }
//
//    override fun initUiView(trialDays: Int) {
//        if (ConnectionProfile.getConnectingProfile().isTrialAvailable == 1
//            && trialDays != 0) {
//            val desc1 = getString(R.string.trial_desc_start) + " " + trialDays + " " + getString(R.string.trial_desc_end)
//            val desc2 = getString(R.string.trial_desc2_start) + " " + trialDays + " " + getString(R.string.trial_desc2_end)
//            val desc3 = getString(R.string.trial_desc3_start) + " " + trialDays + " " + getString(R.string.trial_desc3_end)
//            footerBinding.btBuyNow.text = desc1
//            headerBinding.tvStartTrial.text = desc2
//            footerBinding.tvTrialDesc.text = desc3
//        } else {
//            footerBinding.btBuyNow.setText(R.string.buy_now)
//            headerBinding.tvStartTrial.setText(R.string.buy_hassle_free)
//            footerBinding.tvTrialDesc.setText(R.string.money_back)
//        }
//    }


}