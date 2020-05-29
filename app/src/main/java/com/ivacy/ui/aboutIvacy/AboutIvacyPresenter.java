package com.ivacy.ui.aboutIvacy;

import android.content.Intent;
import android.net.Uri;

import com.ivacy.common.Utilities;
import com.ivacy.databinding.ActivityAboutIvacyBinding;
import com.ivacy.databinding.TvActivityAboutIvacyBinding;
import com.ivacy.ui.Constants;
import com.ivacy.uiTV.aboutivacy.AboutIvacyTVActivity;

/**
 * Created by asad on 9/5/17.
 */

public class AboutIvacyPresenter implements AboutIvacyContract.Presenter {

    private final AboutIvacyContract.View mView;
    AboutIvacyActivity mActivity;

    ActivityAboutIvacyBinding binding;

    AboutIvacyTVActivity mTvActivity;

    TvActivityAboutIvacyBinding tvBinding;

    public AboutIvacyPresenter(AboutIvacyContract.View mView, AboutIvacyActivity mActivity, ActivityAboutIvacyBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.binding = binding;
    }

    public AboutIvacyPresenter(AboutIvacyContract.View mView, AboutIvacyTVActivity mTvActivity, TvActivityAboutIvacyBinding tvBinding) {
        this.mView = mView;
        this.mTvActivity = mTvActivity;
        this.tvBinding = tvBinding;
    }

    @Override
    public void start() {

    }

    @Override
    public void onClickTermsAndCondition() {
        String url = Utilities.getSaveData(mActivity, Constants.TERMS_CONDITION);
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setData(Uri.parse(url));
        mActivity.startActivity(i);
    }

    @Override
    public void onClickPrivacyAndPolicy() {
        String url = Utilities.getSaveData(mActivity, Constants.PRIVACY_POLICY);
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setData(Uri.parse(url));
        mActivity.startActivity(i);
    }
}
