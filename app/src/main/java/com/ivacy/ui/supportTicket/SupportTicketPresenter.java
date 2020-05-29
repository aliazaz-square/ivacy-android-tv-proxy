package com.ivacy.ui.supportTicket;

import android.text.TextUtils;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.retrofitResponses.MessageResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.ActivitySupportTicketBinding;
import com.ivacy.databinding.TvActivitySupportTicketBinding;
import com.ivacy.ui.Constants;
import com.ivacy.uiTV.supportTicket.SupportTicketTVActivity;
import org.json.JSONException;

/**
 * Created by asad on 9/6/17.
 */

public class SupportTicketPresenter implements SupportTicketContract.Presenter {

    private final SupportTicketContract.View mView;
    BaseActionBarActivity mActivity;

    ActivitySupportTicketBinding binding;
    TvActivitySupportTicketBinding tvBinding;
    IvacyRepository repository;

    public SupportTicketPresenter(SupportTicketContract.View mView, SupportTicketActivity mActivity, IvacyRepository repository,  ActivitySupportTicketBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.repository = repository;
        this.binding = binding;
    }

    public SupportTicketPresenter(SupportTicketContract.View mView, SupportTicketTVActivity mActivity, IvacyRepository repository, TvActivitySupportTicketBinding tvBinding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.repository = repository;
        this.tvBinding = tvBinding;
    }

    @Override
    public void start() {

    }

    @Override
    public void submitOnClick() {

        Utilities.hideKeyboard(mActivity);

        String clientId = Utilities.getSaveData(mActivity, Constants.CLIENT_ID);
        final String message = mView.getMessage();
        if (message.trim().length() > 0) {

            if(message.trim().length()>500) {
                mView.showMessageError(R.string.max_character_limit);
            }else {
                mView.removeErrors();
                Utilities.hideKeyboard(mActivity);

                if(TextUtils.isEmpty(clientId)){
                    mView.showLoginErrorMessage(mActivity.getString(R.string.please_login_first_submit_ticket));
                }
                else {

                    if (!Utilities.connection(mActivity) || !Utilities.isNetworkConnected()) {
                        Utilities.toast(mActivity, mActivity.getString(R.string.connect_internet_message));
                        return;
                    }else {
                        if (mActivity.progressDailog != null && !mActivity.isFinishing()) {
                            mActivity.progressDailog.show();
                        }
                    }

                    repository.createTicketInZendesk(clientId, message, mActivity.progressDailog, new GeneralCallback<MessageResponse>() {
                        @Override
                        public void onSuccess(MessageResponse responseObject) {

                            try {
                                MixPanelHelper.trackSupportTicketEvent();
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            mView.resetFields();
                            mView.showSuccessMessage();

                        }

                        @Override
                        public void onError(String message) {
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

        } else {
            if (message.trim().length() <= 0) {
                mView.showMessageError(R.string.field_required);
            }
        }
    }
}
