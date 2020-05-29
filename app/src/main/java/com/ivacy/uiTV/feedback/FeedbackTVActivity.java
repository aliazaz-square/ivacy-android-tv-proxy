package com.ivacy.uiTV.feedback;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.TvActivityFeedbackBinding;
import com.ivacy.ui.feedback.FeedbackContract;
import com.ivacy.ui.feedback.FeedbackPresenter;
import com.ivacy.uiTV.authentication.login.LoginTVActivity;
import com.nispok.snackbar.Snackbar;
import com.nispok.snackbar.listeners.ActionClickListener;

import javax.inject.Inject;

/**
 * Created by asad on 3/27/18.
 */

public class FeedbackTVActivity extends BaseActionBarActivity implements FeedbackContract.View {

    private FeedbackContract.Presenter mPresenter;
    TvActivityFeedbackBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_feedback);

        AppController.get(this).getComponent().injectFeedbackTVActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        mPresenter = new FeedbackPresenter(this, this, ivacyRepository, binding);
        setupToolbarForTV(binding.toolbar, getResources().getString(R.string.app_feedback));
        onClickInit();
        FeedbackPresenter.rating = 1;
    }

    @Override
    public void setPresenter(FeedbackContract.Presenter presenter) {

    }

    @Override
    protected void onResume() {
        super.onResume();
        //using tracker variable to set Screen Name
        mTracker.setScreenName(getClass().getName());
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker.send(new HitBuilders.ScreenViewBuilder().build());
    }

    @Override
    public void onClickInit() {
        /*binding.ivOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //mPresenter.setFeedbackIcons(1);
            }
        });

        binding.ivTwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //mPresenter.setFeedbackIcons(2);
            }
        });

        binding.ivThree.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //mPresenter.setFeedbackIcons(3);
            }
        });

        binding.ivFour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //mPresenter.setFeedbackIcons(4);
            }
        });

        binding.ivFive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //mPresenter.setFeedbackIcons(5);
            }
        });*/

        binding.btSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.onClickSubmit();
            }
        });


       /* binding.etMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                removeErrors();
            }
        });*/

    }

    @Override
    public String getMessage() {
        return binding.etMessage.getText().toString();
    }


    @Override
    public void showMessageError(int resId) {
        binding.etMessage.setError(getString(resId));
    }

    @Override
    public void resetFields() {
        binding.etMessage.setText("");
        FeedbackPresenter.rating = 1;
        //binding.ivOne.setImageResource(R.drawable.ic_feedback1_active);
        //binding.ivTwo.setImageResource(R.drawable.ic_feedback2_inactive);
        //binding.ivThree.setImageResource(R.drawable.ic_feedback3_inactive);
        //binding.ivFour.setImageResource(R.drawable.ic_feedback4_inactive);
        //binding.ivFive.setImageResource(R.drawable.ic_feedback5_inactive);
    }

    @Override
    public void showResponseError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showNetworkError(String message) {
        message = getString(R.string.feedback_error_message);
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showSuccessMessage(String message) {
        message = getString(R.string.feedback_success_message);
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showLoginErrorMessage(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void removeErrors() {
        binding.etMessage.setError(null);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;

            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onBackPressed() {
        this.finish();
        overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);
        Utilities.hideKeyboard(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Utilities.hideKeyboard(this);

    }
}
