package com.ivacy.uiTV.supportTicket;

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
import com.ivacy.common.fragments.DialogClickListener;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.TvActivitySupportTicketBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.supportTicket.SupportTicketContract;
import com.ivacy.ui.supportTicket.SupportTicketPresenter;
import javax.inject.Inject;

/**
 * Created by asad on 3/26/18.
 */

public class SupportTicketTVActivity extends BaseActionBarActivity implements SupportTicketContract.View {

    private SupportTicketContract.Presenter mPresenter;
    TvActivitySupportTicketBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_support_ticket);

        AppController.get(this).getComponent().injectSupportTicketTVActivity(this);

        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new SupportTicketPresenter(this, this, ivacyRepository, binding);
        setupToolbarForTV(binding.toolbar, getResources().getString(R.string.support_ticket));
        onClickInit();
    }

    @Override
    public void setPresenter(SupportTicketContract.Presenter presenter) {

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

        binding.btSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(Utilities.getSavedBoolean(SupportTicketTVActivity.this, Constants.LOGIN_CHK)){
                    if(Utilities.connection(SupportTicketTVActivity.this)) {
                        Utilities.hideKeyboard(SupportTicketTVActivity.this);
                        mPresenter.submitOnClick();
                    }else{
                        showDialog(getString(R.string.connect_internet_message)
                                , getString(R.string.connect_ok)
                                , new DialogClickListener() {
                                    @Override
                                    public void onPositiveButtonClick() {

                                    }
                                });
                    }
                } else {
                    showLoginErrorMessage(getResources().getString(R.string.login_first));
                }


            }
        });

        /*binding.etMessage.setOnTouchListener(new View.OnTouchListener() {

            public boolean onTouch(View v, MotionEvent event) {

                v.getParent().requestDisallowInterceptTouchEvent(true);
                switch (event.getAction() & MotionEvent.ACTION_MASK){
                    case MotionEvent.ACTION_UP:
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                        break;
                }
                return false;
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
    }

    @Override
    public void showResponseError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showNetworkError(String message) {
        Utilities.showSnackBarMultiline(this, message);
    }

    @Override
    public void showSuccessMessage() {
        resetFields();
        String ticketMessage = getResources().getString(R.string.support_ticket_success_message);
        Utilities.showSnackBarMultiline(this, ticketMessage);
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
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        Utilities.hideKeyboard(this);

    }
}
