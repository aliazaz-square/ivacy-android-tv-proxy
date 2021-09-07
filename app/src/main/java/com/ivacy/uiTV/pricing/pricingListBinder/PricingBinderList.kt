package com.ivacy.uiTV.pricing.pricingListBinder

import android.content.Context
import com.ivacy.uiTV.pricing.PricingTVActivity
import java.util.ArrayList

class PricingBinderList(internal var context: Context) {
    var fttpPricingList: MutableList<PricingModel> = ArrayList()

    init {
        fttpPricingList = ArrayList()
        listInit()
    }

    private fun listInit() {

        if(!PricingTVActivity.plansList.isNullOrEmpty()){
            for(i in PricingTVActivity.plansList!!.indices){
                val fttpPricing = PricingModel()

                if(PricingTVActivity.plansList!![i].iIsSubscription == 1) {
                    val tvDuration = PricingTVActivity.plansList!![i].sPackageDescription + " " + PricingTVActivity.plansList!![i].sPackageCurrencySymbol + PricingTVActivity.plansList!![i].dPackagePrice.toString() + PricingTVActivity.plansList!![i].sPackageSubtitle
                    fttpPricing.tvDuration = tvDuration
                } else if(PricingTVActivity.plansList!![i].iIsSubscription == 0) {
                    val tvDuration = PricingTVActivity.plansList!![i].sPackageDescription
                    fttpPricing.tvDuration = tvDuration
                }

                fttpPricing.showTrialProduct = PricingTVActivity.plansList!![i].isbShowTrialProduct()
                fttpPricing.tvPlan = PricingTVActivity.plansList!![i].sPackageTitle
                fttpPricing.tvSymbol = PricingTVActivity.plansList!![i].sPackageCurrencySymbol
                fttpPricing.tvPrice = PricingTVActivity.plansList!![i].sPackageBilledPrice.toString()

                fttpPricing.tvBilled = PricingTVActivity.plansList!![i].sPackageBilledSubtitle.toString()
                fttpPricing.isBestSeller = PricingTVActivity.plansList!![i].iIsBestSeller
                fttpPricing.tvSave = PricingTVActivity.plansList!![i].sPackageDiscountText
                fttpPricing.checkSelection = PricingTVActivity.plansList!![i].iIsBestSeller == 1

                fttpPricingList.add(fttpPricing)

            }
        }

    }
}