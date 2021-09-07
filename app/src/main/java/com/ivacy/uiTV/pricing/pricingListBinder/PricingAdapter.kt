package com.ivacy.uiTV.pricing.pricingListBinder

import android.content.Context
import android.text.Spannable
import android.text.TextUtils
import android.text.style.RelativeSizeSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.ivacy.R
import com.ivacy.common.Utilities
import com.ivacy.databinding.ItemPackageBinding
import com.ivacy.ui.ConnectionProfile
import com.ivacy.uiTV.pricing.PricingTVActivity

class PricingAdapter(private val context: Context, private val pricingList: List<PricingModel>) : BaseAdapter() {

    override fun getCount(): Int {
        return pricingList.size
    }

    override fun getItem(position: Int): PricingModel {
        return pricingList[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, view: View?, viewGroup: ViewGroup): View {
        val binding: ItemPackageBinding?

        if (view == null) {
            val inflater = viewGroup.context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            binding = ItemPackageBinding.inflate(inflater, viewGroup, false)
        } else {
            binding = DataBindingUtil.getBinding(view)
        }

        binding!!.pricing = pricingList[position]

        if(pricingList[position].isBestSeller == 1) {
            binding.llParent?.setBackgroundResource(R.drawable.light_blue_gradient_btn_active)
            binding.tvPlan?.setTextColor(ContextCompat.getColor(context, R.color.white))
            binding.tvPrice?.setTextColor(ContextCompat.getColor(context, R.color.white))
            binding.tvSymbol?.setTextColor(ContextCompat.getColor(context, R.color.white))
            binding.tvBilled?.setTextColor(ContextCompat.getColor(context, R.color.white))
            binding.tvDuration?.setTextColor(ContextCompat.getColor(context, R.color.white))
            binding.tvSave?.setTextColor(ContextCompat.getColor(context, R.color.light_yellow))
            binding.separator?.background = ContextCompat.getDrawable(context, R.drawable.white_sep)
        } else {
            binding.llParent?.setBackgroundResource(R.drawable.orange_thick_outline)
            binding.tvPlan?.setTextColor(ContextCompat.getColor(context, R.color.white))
            binding.tvPrice?.setTextColor(ContextCompat.getColor(context, R.color.black))
            binding.tvSymbol?.setTextColor(ContextCompat.getColor(context, R.color.black))
            binding.tvBilled?.setTextColor(ContextCompat.getColor(context, R.color.black))
            binding.tvDuration?.setTextColor(ContextCompat.getColor(context, R.color.black))
            binding.tvSave?.setTextColor(ContextCompat.getColor(context, R.color.dark_gray))
            binding.separator?.background = ContextCompat.getDrawable(context, R.drawable.black_sep)
        }

        if(pricingList[position].checkSelection) {
            binding.ivCheck?.setImageResource(R.drawable.pricing_check)
            binding.tvPlan?.setBackgroundResource(R.drawable.ic_cart_plan_orange)

            if(pricingList[position].isBestSeller == 1) {
                binding.llParent?.setBackgroundResource(R.drawable.light_blue_gradient_btn_active)
            } else {
                binding.llParent?.setBackgroundResource(R.drawable.orange_thick_outline)
            }

        } else {
            binding.ivCheck?.setImageResource(R.drawable.circle_gray)
            binding.tvPlan?.setBackgroundResource(R.drawable.ic_cart_plan_gray)

            if(pricingList[position].isBestSeller == 1) {
                binding.llParent?.setBackgroundResource(R.drawable.light_blue_gradient_btn_inactive)
            } else {
                binding.llParent?.setBackgroundResource(R.drawable.gray_outline)
            }
        }

        if(pricingList[position].showTrialProduct) {
            binding.tvFreeTrial?.visibility = View.VISIBLE
            binding.tvBilledMerge?.visibility = View.VISIBLE
            binding.tvBilled?.visibility = View.GONE
        } else {
            binding.tvFreeTrial?.visibility = View.GONE
            binding.tvBilledMerge?.visibility = View.GONE
            binding.tvBilled?.visibility = View.VISIBLE
        }

        /*val splittedPrice = pricingList[position].tvPrice.split(".")


        if(splittedPrice != null && splittedPrice.isNotEmpty()){
            //increaseFontSizeForPath(SpannableString(pricingList[position].tvPrice), splittedPrice[0], 3f)
            binding.tvPrice?.text = increaseFontSizeForPath(SpannableString(pricingList[position].tvPrice), splittedPrice[0], 2.5f)
        }*/

        binding.llParent?.setOnClickListener {

            if(!PricingTVActivity.plansList.isNullOrEmpty()){

                PricingTVActivity.position = position

                for(i in pricingList.indices){
                    pricingList[i].checkSelection = i == position
                }

//                if (ConnectionProfile.getConnectingProfile().getiIsPremium() == 1) {
//                    if (!(context as PricingTVActivity).isFinishing) {
//                        val buyConfirmDialog = BuyConfirmDialog(context)
//                        buyConfirmDialog.show()
//                    }
//                } else {
//
//                    if (PricingTVActivity.plansList!![position].iIsSubscription == 1) {
//                        startSubscriptionPurchase(position)
//                    } else if (PricingTVActivity.plansList!![position].iIsSubscription == 0) {
//                        startInAppPurchase(position)
//                    }
//                }

                notifyDataSetChanged()

            }else{
                Utilities.showSnackBarMultiline(context, context.getString(R.string.something_went_wrong))
            }

        }

        return binding.root
    }

//    private fun startInAppPurchase(position: Int) {
//        val inAppSku = ArrayList<String>()
//        inAppSku.add(PricingTVActivity.plansList!![position].ssku)
//
//        (context as PricingTVActivity).getBillingProvider().billingManager?.initiateInAppPurchaseFlow(inAppSku,
//            BillingClient.SkuType.INAPP)
//    }
//
//    private fun startSubscriptionPurchase(position: Int) {
//        if (TextUtils.isEmpty(ConnectionProfile.getConnectingProfile().getsSKU())) {
//            //Log.e("New Payment", plansList!![position].ssku)
//
//            val newSubscriptionSku = ArrayList<String>()
//            newSubscriptionSku.add(PricingTVActivity.plansList!![position].ssku)
//
//            (context as PricingTVActivity).getBillingProvider().billingManager?.initiatePurchaseFlow(newSubscriptionSku,
//                BillingClient.SkuType.SUBS)
//        } else {
//            //Log.e("Old Payment", ConnectionProfile.getConnectingProfile().getsSKU())
//            //Log.e("Replace with", plansList!![position].ssku)
//
//            val newSubscriptionSku = ArrayList<String>()
//            newSubscriptionSku.add(PricingTVActivity.plansList!![position].ssku)
//
//            if (ConnectionProfile.getConnectingProfile().getiIsPremium() <= 0) {
//                (context as PricingTVActivity).getBillingProvider().billingManager?.initiatePurchaseFlow(newSubscriptionSku,
//                    BillingClient.SkuType.SUBS)
//            } else {
//                (context as PricingTVActivity).getBillingProvider().billingManager?.initiatePurchaseFlow(newSubscriptionSku
//                    , ConnectionProfile.getConnectingProfile().getsSKU(), BillingClient.SkuType.SUBS)
//            }
//
//        }
//    }

    companion object {
        private val inflater: LayoutInflater? = null
    }


    private fun increaseFontSizeForPath(spannable: Spannable, path: String, increaseTime: Float): Spannable {
        val startIndexOfPath = spannable.toString().indexOf(path)
        spannable.setSpan(
            RelativeSizeSpan(increaseTime), startIndexOfPath,
            startIndexOfPath + path.length, 0)

        return spannable
    }


}