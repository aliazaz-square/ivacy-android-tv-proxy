package com.ivacy.ui.feedback;

import android.text.TextUtils;

import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.Header;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.ActivityFeedbackBinding;
import com.ivacy.databinding.TvActivityFeedbackBinding;
import com.ivacy.ui.Constants;
import com.ivacy.uiTV.feedback.FeedbackTVActivity;

import org.json.JSONException;

/**
 * Created by asad on 9/5/17.
 */

public class FeedbackPresenter implements FeedbackContract.Presenter {

    private final FeedbackContract.View mView;
    BaseActionBarActivity mActivity;

    ActivityFeedbackBinding binding;
    TvActivityFeedbackBinding tvBinding;
    IvacyRepository repository;

    public static int rating = 4;

    public FeedbackPresenter(FeedbackContract.View mView, FeedbackActivity mActivity, IvacyRepository repository,  ActivityFeedbackBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.repository = repository;
        this.binding = binding;
    }

    public FeedbackPresenter(FeedbackContract.View mView, FeedbackTVActivity mActivity, IvacyRepository repository, TvActivityFeedbackBinding tvBinding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.repository = repository;
        this.tvBinding = tvBinding;
    }

    @Override
    public void start() {

    }

    @Override
    public void setFeedbackIcons(int pos) {
        switch (pos){
            case 1:
                rating = 1;
                binding.ivOne.setImageResource(R.drawable.ic_feedback1_active);
                binding.ivTwo.setImageResource(R.drawable.ic_feedback2_inactive);
                binding.ivThree.setImageResource(R.drawable.ic_feedback3_inactive);
                binding.ivFour.setImageResource(R.drawable.ic_feedback4_inactive);
                binding.ivFive.setImageResource(R.drawable.ic_feedback5_inactive);
                break;

            case 2:
                rating = 2;
                binding.ivOne.setImageResource(R.drawable.ic_feedback1_active);
                binding.ivTwo.setImageResource(R.drawable.ic_feedback2_active);
                binding.ivThree.setImageResource(R.drawable.ic_feedback3_inactive);
                binding.ivFour.setImageResource(R.drawable.ic_feedback4_inactive);
                binding.ivFive.setImageResource(R.drawable.ic_feedback5_inactive);
                break;

            case 3:
                rating = 3;
                binding.ivOne.setImageResource(R.drawable.ic_feedback1_active);
                binding.ivTwo.setImageResource(R.drawable.ic_feedback2_active);
                binding.ivThree.setImageResource(R.drawable.ic_feedback3_active);
                binding.ivFour.setImageResource(R.drawable.ic_feedback4_inactive);
                binding.ivFive.setImageResource(R.drawable.ic_feedback5_inactive);
                break;

            case 4:
                rating = 4;
                binding.ivOne.setImageResource(R.drawable.ic_feedback1_active);
                binding.ivTwo.setImageResource(R.drawable.ic_feedback2_active);
                binding.ivThree.setImageResource(R.drawable.ic_feedback3_active);
                binding.ivFour.setImageResource(R.drawable.ic_feedback4_active);
                binding.ivFive.setImageResource(R.drawable.ic_feedback5_inactive);
                break;

            case 5:
                rating = 5;
                binding.ivOne.setImageResource(R.drawable.ic_feedback1_active);
                binding.ivTwo.setImageResource(R.drawable.ic_feedback2_active);
                binding.ivThree.setImageResource(R.drawable.ic_feedback3_active);
                binding.ivFour.setImageResource(R.drawable.ic_feedback4_active);
                binding.ivFive.setImageResource(R.drawable.ic_feedback5_active);
                break;
        }

    }

    @Override
    public void onClickSubmit() {

        Utilities.hideKeyboard(mActivity);

        final String feedback = mView.getMessage().trim();
        String clientId = Utilities.getSaveData(mActivity, Constants.CLIENT_ID);

        if(TextUtils.isEmpty(feedback)){
            mView.showMessageError(R.string.required_message);
        }else {
            mView.removeErrors();

            if(TextUtils.isEmpty(clientId)){
                mView.showLoginErrorMessage(mActivity.getString(R.string.please_login_first_submit_feedback));
            }else {
                if (!Utilities.connection(mActivity) || !Utilities.isNetworkConnected()) {
                    Utilities.toast(mActivity, mActivity.getString(R.string.connect_internet_message));
                    return;
                }else {
                    if (mActivity.progressDailog != null && !mActivity.isFinishing()) {
                        mActivity.progressDailog.show();
                    }
                }
                repository.appFeedBack(rating, feedback, clientId, mActivity.progressDailog, new GeneralCallback<Header>() {
                    @Override
                    public void onSuccess(Header responseObject) {
                        mView.resetFields();
                        mView.showSuccessMessage(responseObject.getMessage());

                        try {
                            MixPanelHelper.trackFeedbackEvent();
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(String message) {
                        message = mActivity.getString(R.string.feedback_error_message);
                        mView.showResponseError(message);
                    }

                    @Override
                    public void onError(int code, String message) {

                    }

                    @Override
                    public void onNetworkError(String message) {
                        mView.showNetworkError(mActivity.getString(R.string.connect_internet_message));
                    }
                });
            }
        }
    }
}
