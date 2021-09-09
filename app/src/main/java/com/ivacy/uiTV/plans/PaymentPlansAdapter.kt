package com.ivacy.uiTV.plans

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.ivacy.R
import com.ivacy.databinding.TvItemPackageBinding

class PaymentPlansAdapter(val context: Context, val listener: PackagePlanClickListener) : RecyclerView.Adapter<PaymentPlansAdapter.ItemViewHolder>() {

    private var lastCheckedPosition = -1

    interface PackagePlanClickListener {
        fun onPackageClicked()
    }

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
                if (adapterPosition == lastCheckedPosition) {
                    lastCheckedPosition = -1
                    notifyDataSetChanged()
                } else {
                    val copyOfLastCheckedPosition = lastCheckedPosition
                    lastCheckedPosition = adapterPosition
                    notifyItemChanged(copyOfLastCheckedPosition)
                    notifyItemChanged(lastCheckedPosition)
                    listener.onPackageClicked()
                    notifyDataSetChanged()
                }

            }
        }

        fun bind(position: Int) {
            if (position == lastCheckedPosition) {
                setUIForSelectedItem()
            } else {
                setUIForUnselectedItem()
            }

        }

        private fun setUIForSelectedItem() {
            binding.apply {
                itemView.background = ContextCompat.getDrawable(context, R.drawable.selected_pkg_background)
                btBuyNow.background = ContextCompat.getDrawable(context, R.drawable.orange_round_btn)
                btPlanName.background = ContextCompat.getDrawable(context, R.drawable.cyan_color_selected_round)
                tvSave.setTextColor(Color.YELLOW)
                tvBillDesc.setTextColor(Color.WHITE)
                tvDesc.setTextColor(Color.WHITE)
                tvPlanPrice.setTextColor(Color.WHITE)
            }
        }

        private fun setUIForUnselectedItem() {
            binding.apply {
                itemView.background = ContextCompat.getDrawable(context, R.drawable.gray_outline)
                btBuyNow.background = ContextCompat.getDrawable(context, R.drawable.gray_circle_background)
                btPlanName.background = ContextCompat.getDrawable(context, R.drawable.gray_circle_background)
                tvSave.setTextColor(Color.parseColor("#D6D5D5"))
                tvDesc.setTextColor(Color.parseColor("#D6D5D5"))
                tvBillDesc.setTextColor(Color.parseColor("#D6D5D5"))
                tvPlanPrice.setTextColor(Color.parseColor("#D6D5D5"))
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
        return 3
    }

}