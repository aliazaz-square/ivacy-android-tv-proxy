package com.ivacy.uiTV.pricing

import com.ivacy.ui.BasePresenter
import com.ivacy.ui.BaseView

class PricingContract {

    interface View : BaseView<Presenter> {
        fun onClickInit()
        fun initUiView(trialPeriod: Int)
    }

    interface Presenter : BasePresenter {
        fun gotoLoginActivity()
        fun loadProducts(currency: String)
        fun getUpdateListener(): PricingPresenter.UpdateListener?
        fun isItemPurchased(): Boolean
        fun listViewInit()
    }


}