package com.ivacy.ui.authentication;

import android.content.Intent;

import com.ivacy.R;
import com.ivacy.databinding.ActivityAuthenticationBinding;

/**
 * Created by asad on 9/11/17.
 */

public class AuthenticationPresenter implements AuthenticationContract.Presenter {

    private final AuthenticationContract.View mView;
    AuthenticationActivity mActivity;

    ActivityAuthenticationBinding binding;

    public AuthenticationPresenter(AuthenticationContract.View mView, AuthenticationActivity mActivity, ActivityAuthenticationBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.binding = binding;
    }

    @Override
    public void start() {

    }

    @Override
    public void onClickX() {
        mActivity.onBackPressed();
    }

    @Override
    public void onClickBuyNow() {

    }
}
