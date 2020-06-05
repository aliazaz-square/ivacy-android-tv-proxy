package com.ivacy.ui.forceupdate;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;

import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.ActivityForceUpdateBinding;
import com.ivacy.ui.Constants;

/**
 * Created by munib on 10/14/17.
 */




public class ForceUpdatePresenter implements ForceUpdateContract.Presenter {

    private final ForceUpdateContract.View mView;
    ForceUpdateActivity mActivity;
    ActivityForceUpdateBinding binding;

    public ForceUpdatePresenter(ForceUpdateContract.View mView, ForceUpdateActivity mActivity,  ActivityForceUpdateBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.binding = binding;
    }

    @Override
    public void start() {

    }

    @Override
    public void onClickUpdate() {
        final String appPackageName = mActivity.getPackageName(); // getPackageName() from Context or Activity object
        try {
            mActivity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
        } catch (android.content.ActivityNotFoundException anfe) {
            mActivity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
        }

//        try {
//            String updatedVersion = Utilities.getSaveData(
//                    mActivity, Constants.UPDATED_VERSION);
//            MixPanelHelper.trackUpdateNowEvent(getCurrentVersion(),updatedVersion);
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
    }



    public String getCurrentVersion(){

        try {
            PackageManager manager = mActivity.getPackageManager();
            PackageInfo info = manager.getPackageInfo(
                    mActivity.getPackageName(), 0);
            return info.versionName;

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "";
        }
    }
}
