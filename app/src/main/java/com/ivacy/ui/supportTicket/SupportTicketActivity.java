package com.ivacy.ui.supportTicket;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.fragments.DialogClickListener;
import com.ivacy.common.logger.Log;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivitySupportTicketBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.feedback.FeedbackActivity;
import com.ivacy.ui.main.MainActivity;
import com.nispok.snackbar.Snackbar;
import com.nispok.snackbar.listeners.ActionClickListener;

import javax.inject.Inject;

public class SupportTicketActivity extends BaseActionBarActivity implements SupportTicketContract.View {

    private SupportTicketContract.Presenter mPresenter;
    ActivitySupportTicketBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_support_ticket);

        AppController.get(this).getComponent().injectSupportTicketActivity(this);

        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new SupportTicketPresenter(this, this, ivacyRepository, binding);
        setupToolbar(binding.toolbar, getResources().getString(R.string.support_ticket));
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

                if(Utilities.getSavedBoolean(SupportTicketActivity.this, Constants.LOGIN_CHK)){
                    if(Utilities.connection(SupportTicketActivity.this)) {
                        Utilities.hideKeyboard(SupportTicketActivity.this);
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

        Utilities.showSnackBarActionButton(this, ticketMessage
                , getResources().getString(R.string.ok)
                , new ActionClickListener() {
                    @Override
                    public void onActionClicked(Snackbar snackbar) {

                        finish();
                    }
                });

    }

    @Override
    public void showLoginErrorMessage(String message) {
        Utilities.showSnackBarActionButton(this, message
                , getResources().getString(R.string.login_now)
                , new ActionClickListener() {
                    @Override
                    public void onActionClicked(Snackbar snackbar) {
                        Intent intent = new Intent(SupportTicketActivity.this, LoginActivity.class);
                        startActivity(intent);
                        overridePendingTransition(R.anim.enter, R.anim.exit);
                    }
                });
    }

    @Override
    public void removeErrors() {
        binding.etMessage.setError(null);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu){

        getMenuInflater().inflate(R.menu.cross_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item){
        Log.e("optionClick","optionClick");
        switch(item.getItemId()){
            case android.R.id.home:
                onBackPressed();
                return true;

            case R.id.id_close:
                Log.e("optionClicked","optionClicked");
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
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
