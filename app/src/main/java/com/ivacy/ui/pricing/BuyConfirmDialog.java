package com.ivacy.ui.pricing;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Adapter;

import androidx.databinding.DataBindingUtil;

import com.ivacy.R;
import com.ivacy.common.Utilities;

import com.ivacy.databinding.DialogBuyNoticeBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.signUp.SignUpActivity;
import com.ivacy.ui.pricing.packagesListBinder.PackagesAdapter;

/**
 * Created by munib on 10/20/17.
 */



public class BuyConfirmDialog extends Dialog implements
        android.view.View.OnClickListener {

    public PricingActivity pricingActivity;
    public DialogBuyNoticeBinding binding;
    PackagesAdapter packagesAdapter;
    int position;

    public BuyConfirmDialog(PricingActivity pricingActivity, Adapter adapter, int position) {
        super(pricingActivity);
        // TODO Auto-generated constructor stub
        this.pricingActivity = pricingActivity;
        this.packagesAdapter = (PackagesAdapter)adapter;
        this.position = position;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(false);
        binding = DataBindingUtil.inflate(LayoutInflater.from(getContext()), R.layout.dialog_buy_notice, null, false);
        setContentView(binding.getRoot());
        binding.tvOk.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.tvOk:
                packagesAdapter.isPopupVisible = true;
                if (!Utilities.getSavedBoolean(pricingActivity, Constants.LOGIN_CHK)) {
                    Intent intent = new Intent(pricingActivity, SignUpActivity.class);
                    pricingActivity.startActivityForResult(intent, Constants.LOGIN_REQUEST_CODE);
                    packagesAdapter.isPopupVisible =false;
                } else {
                    pricingActivity.proceedToPurchase(packagesAdapter.plansList.get(position).getSSKU(), PricingActivity.hashSku);
                    packagesAdapter.isPopupVisible =false;
                }
                dismiss();
                break;
            default:
                break;
        }
    }

}