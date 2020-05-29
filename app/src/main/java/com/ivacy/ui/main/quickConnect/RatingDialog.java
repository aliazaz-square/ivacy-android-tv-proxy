package com.ivacy.ui.main.quickConnect;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.RatingBar;

import androidx.databinding.DataBindingUtil;

import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.databinding.DialogRatingBinding;

import com.ivacy.ui.Constants;
import com.ivacy.ui.feedback.FeedbackActivity;
import com.ivacy.ui.main.MainActivity;


/**
 * Created by munib on 10/26/17.
 */


public class RatingDialog extends Dialog implements
        android.view.View.OnClickListener, RatingBar.OnRatingBarChangeListener {

    public Activity mainActivity;
    public DialogRatingBinding binding;

    public RatingDialog(Activity mainActivity) {
        super(mainActivity);
        // TODO Auto-generated constructor stub
        this.mainActivity = mainActivity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(false);
        binding = DataBindingUtil.inflate(LayoutInflater.from(getContext()), R.layout.dialog_rating, null, false);
        setContentView(binding.getRoot());
        binding.ratingBar.setOnRatingBarChangeListener(this);
        binding.tvOk.setOnClickListener(this);
        binding.tvNoThanks.setOnClickListener(this);
        binding.tvMayBeLater.setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.tvOk:

                break;
            case R.id.tvNoThanks:
                Utilities.saveInt(mainActivity, Constants.SUCCESSFUL_CONNCTED_COUNT,-1);
                dismiss();
                break;

            case R.id.tvMayBeLater:
                Utilities.saveInt(mainActivity, Constants.SUCCESSFUL_CONNCTED_COUNT,0);
                dismiss();

                break;
            default:
                break;
        }
    }

    @Override
    public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {

        if (ratingBar.getRating() >= 4) {

            binding.btnLay.setVisibility(View.GONE);
            binding.ratingBar.setVisibility(View.GONE);
            binding.tvSuccess.setText(mainActivity.getString(R.string.rate_high_message));
            binding.tvSuccess.setVisibility(View.VISIBLE);
            binding.tvDesc.setVisibility(View.VISIBLE);

            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    rateApp(mainActivity);
                }
            }, 1000);

        } else if (ratingBar.getRating() >= 1 && ratingBar.getRating() < 4) {

            binding.btnLay.setVisibility(View.GONE);
            binding.ratingBar.setVisibility(View.GONE);
            binding.tvSuccess.setText(mainActivity.getString(R.string.rate_low_message));
            binding.tvSuccess.setVisibility(View.VISIBLE);
            binding.tvDesc.setVisibility(View.GONE);

            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

                    Intent intent = new Intent(mainActivity, FeedbackActivity.class);
                    mainActivity.startActivity(intent);
                    mainActivity.overridePendingTransition(R.anim.enter, R.anim.exit);

                    dismiss();
                }
            }, 1000);

        }

    }


    private void rateApp(Activity activity) {
        try {
            Utilities.saveInt(mainActivity, Constants.SUCCESSFUL_CONNCTED_COUNT,-1);

            Intent rateIntent = rateIntentForUrl("market://details");
            activity.startActivity(rateIntent);
            dismiss();

        } catch (ActivityNotFoundException e) {
            Utilities.saveInt(mainActivity, Constants.SUCCESSFUL_CONNCTED_COUNT,-1);

            Intent rateIntent = rateIntentForUrl("https://play.google.com/store/apps/details");
            activity.startActivity(rateIntent);
            dismiss();
        }
    }

    private Intent rateIntentForUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(String.format("%s?id=%s", url, mainActivity.getPackageName())));
        int flags = Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_ACTIVITY_MULTIPLE_TASK;
        if (Build.VERSION.SDK_INT >= 21) {
            flags |= Intent.FLAG_ACTIVITY_NEW_DOCUMENT;
        } else {
            //noinspection deprecation
            flags |= Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET;
        }
        intent.addFlags(flags);
        return intent;
    }
}