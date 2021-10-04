package com.ivacy.uiTV.products

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.ivacy.R
import com.ivacy.common.gone
import com.ivacy.common.logger.Log
import com.ivacy.common.visible
import com.ivacy.core.model.PackageModel
import com.ivacy.databinding.TvItemPackageBinding

class PaymentPlansTVAdapter(val context: Context, val listener: PackagePlanClickListener) :
    RecyclerView.Adapter<PaymentPlansTVAdapter.ItemViewHolder>() {

    private var lastCheckedPosition = -1
    var packagesList: ArrayList<PackageModel> = ArrayList()

    interface PackagePlanClickListener {
        fun onPackageClicked(aPackage: PackageModel)
    }

    @SuppressLint("NotifyDataSetChanged")
    inner class ItemViewHolder(
        private val parent: ViewGroup,
        private val binding: TvItemPackageBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.tv_item_package,
            parent,
            false
        )
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.itemView.setOnClickListener {
//                if (adapterPosition == lastCheckedPosition) {
//                    lastCheckedPosition = -1
//                    notifyDataSetChanged()
//                } else {
//                    val copyOfLastCheckedPosition = lastCheckedPosition
//                    lastCheckedPosition = adapterPosition
//                    notifyItemChanged(copyOfLastCheckedPosition)
//                    notifyItemChanged(lastCheckedPosition)
//                    listener.onPackageClicked(aPackage = packagesList[adapterPosition])
//                    notifyDataSetChanged()
//                }
                listener.onPackageClicked(aPackage = packagesList[adapterPosition])

            }

            binding.itemView.setOnFocusChangeListener { view, b ->
                Log.i("Focus", "Focus $b $adapterPosition")
                if (b) setUIForSelectedItem() else setUIForUnselectedItem()
            }
        }

        @SuppressLint("SetTextI18n")
        fun bind(position: Int) {
            binding.apply {
                tvPlanPrice.text =
                    packagesList[position].sPackageCurrencySymbol + packagesList[position].dPackagePrice.toString()
                btPlanName.text = packagesList[position].sEventTitle
                tvSave.text = packagesList[position].sPackageDiscountText
                tvDesc.text = "Billed ${packagesList[position].sPackageSubtitle}"
                tvBillDesc.text = "For just ${packagesList[position].sPackageCurrencySymbol}" +
                        "${packagesList[position].dPackagePrice} ${packagesList[position].sPackageSubtitle}"

            }

//            if (packagesList[position].iIsBestSeller == 1) {
//                setUIForSelectedItem()
//                lastCheckedPosition = position
//            }
//
//            if (position == lastCheckedPosition) {
//                setUIForSelectedItem()
//            } else {
//                setUIForUnselectedItem()
//            }


        }

        private fun setUIForSelectedItem() {
            binding.apply {
                itemView.background =
                    ContextCompat.getDrawable(context, R.drawable.selected_pkg_background)
                btBuyNow.background =
                    ContextCompat.getDrawable(context, R.drawable.orange_round_btn)
                btPlanName.background =
                    ContextCompat.getDrawable(context, R.drawable.cyan_color_selected_round)
                tvSave.setTextColor(Color.YELLOW)
                tvBillDesc.setTextColor(Color.WHITE)
                tvDesc.setTextColor(Color.WHITE)
                tvPlanPrice.setTextColor(Color.WHITE)
                ivTick.visible()
            }
        }

        private fun setUIForUnselectedItem() {
            binding.apply {
                itemView.background = ContextCompat.getDrawable(context, R.drawable.gray_outline)
                btBuyNow.background =
                    ContextCompat.getDrawable(context, R.drawable.gray_circle_background)
                btPlanName.background =
                    ContextCompat.getDrawable(context, R.drawable.gray_circle_background)
                tvSave.setTextColor(Color.parseColor("#D6D5D5"))
                tvDesc.setTextColor(Color.parseColor("#D6D5D5"))
                tvBillDesc.setTextColor(Color.parseColor("#D6D5D5"))
                tvPlanPrice.setTextColor(Color.parseColor("#D6D5D5"))
                ivTick.gone()
            }
        }

    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        return ItemViewHolder(parent)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return packagesList.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setPackagesList(packagesList: List<PackageModel>) {
        this.packagesList = packagesList as ArrayList<PackageModel>
        notifyDataSetChanged()
    }


}