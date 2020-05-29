package com.ivacy.ui.multiPort;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;

import androidx.appcompat.app.AlertDialog;
import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.google.android.material.textfield.TextInputEditText;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityMultiPortBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.squareup.picasso.Picasso;

import javax.inject.Inject;


public class MultiPortActivity extends BaseActionBarActivity implements MultiPortContract.View {

    @Inject
    IvacyRepository ivacyRepository;
    @Inject
    Picasso picasso;

    private MultiPortContract.Presenter mPresenter;
    private ActivityMultiPortBinding binding;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multi_port);
        AppController.get(this).getComponent().injectMultiPortActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        binding = DataBindingUtil.setContentView(this, R.layout.activity_multi_port);
        mPresenter = new MultiPortPresenter(this);

        setupToolbar(binding.toolbar, getResources().getString(R.string.multi_port));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        onClickInit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        //using tracker variable to set Screen Name
        mTracker.setScreenName(getClass().getName());
        //sending the screen to analytics using ScreenViewBuilder() method
        mTracker.send(new HitBuilders.ScreenViewBuilder().build());
        Utilities.hideKeyboard(this);

    }

    @Override
    public void onClickInit() {

        binding.autoCheck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    ConnectionProfile.getConnectingProfile().setAutomaticPortEnabled(true);
                    ConnectionProfile.getConnectingProfile().setCustomPort(0);

                    binding.manualLayout.setClickable(false);
                    binding.manualLayout.setAlpha(0.5f);
                    binding.manualLayout.setFocusable(false);
                    binding.manualLayout.setFocusableInTouchMode(false);
                } else {
                    ConnectionProfile.getConnectingProfile().setAutomaticPortEnabled(false);

                    binding.manualLayout.setClickable(true);
                    binding.manualLayout.setAlpha(1f);
                    binding.manualLayout.setFocusable(true);
                    binding.manualLayout.setFocusableInTouchMode(true);

                }

            }
        });

        binding.scMultiPort.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    ConnectionProfile.getConnectingProfile().setMultiPortEnabled(true);
                    if (ConnectionProfile.getConnectingProfile().isAutomaticPortEnabled()) {
                        binding.autoCheck.setChecked(true);
                    }

                    if (ConnectionProfile.getConnectingProfile().getCustomPort() < 5500) {
                        binding.autoCheck.setChecked(true);
                    } else {
                        binding.autoCheck.setChecked(false);
                    }
                    binding.contentLayout.setVisibility(View.GONE);
                    binding.mainLayout.setVisibility(View.VISIBLE);
                    binding.etPortNumber.setClickable(true);
                    binding.etPortNumber.setEnabled(true);
                } else {
                    ConnectionProfile.getConnectingProfile().setMultiPortEnabled(false);
                    binding.contentLayout.setVisibility(View.VISIBLE);
                    binding.mainLayout.setVisibility(View.GONE);
                    binding.etPortNumber.setClickable(false);
                    binding.etPortNumber.setEnabled(false);

                }
            }
        });


        binding.etPortNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!binding.autoCheck.isChecked()) {
                    if (binding.etPortNumber.isEnabled()) {
                        if(!isFinishing()) {
                            inputPortDialog();
                        }
                    }
                }
            }
        });

        if (ConnectionProfile.getConnectingProfile().isMultiPortEnabled()) {
            binding.scMultiPort.setChecked(true);

            if (ConnectionProfile.getConnectingProfile().isAutomaticPortEnabled()) {
                binding.autoCheck.setChecked(true);
            } else {
                if (ConnectionProfile.getConnectingProfile().getCustomPort() >= 5500) {
                    binding.etPortNumber.setText(String.valueOf(ConnectionProfile.getConnectingProfile().getCustomPort()));
                }
            }
        }
    }

    @Override
    public void setPresenter(MultiPortContract.Presenter presenter) {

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
        if (ConnectionProfile.getConnectingProfile().isMultiPortEnabled()) {
            if (!ConnectionProfile.getConnectingProfile().isAutomaticPortEnabled() && TextUtils.isEmpty(binding.etPortNumber.getText().toString().trim())) {
                Utilities.showSnackBarSingleline(MultiPortActivity.this, getString(R.string.multiport_select_error));
                return;
            }
        }
        this.finish();
        overridePendingTransition(R.anim.slide_enter, R.anim.slide_exit);

    }


    private void inputPortDialog() {

        AlertDialog.Builder portDialog = new AlertDialog.Builder(
                this);

        LayoutInflater li = LayoutInflater.from(this);
        View viewInflated = li.inflate(R.layout.edittext_port, null);

        // Set up the input
        final TextInputEditText input = viewInflated.findViewById(R.id.input);
        portDialog.setView(viewInflated);
        portDialog.setTitle(getString(R.string.enter_port_number));
        portDialog.setCancelable(false);
        portDialog.setPositiveButton("OK", null);
        portDialog.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Utilities.hideKeyboard(getBaseContext(), input);
                dialog.cancel();
            }
        });

        final AlertDialog mAlertDialog = portDialog.create();
        mAlertDialog.setOnShowListener(new DialogInterface.OnShowListener() {

            @Override
            public void onShow(final DialogInterface dialog) {

                Button positiveButton = mAlertDialog.getButton(AlertDialog.BUTTON_POSITIVE);
                positiveButton.setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {
                        if (!TextUtils.isEmpty(input.getText().toString())) {
                            int port = Integer.parseInt(input.getText().toString());
                            if (port >= 5500 && port <= 55000) {
                                binding.etPortNumber.setText(input.getText().toString());
                                Utilities.hideKeyboard(getBaseContext(), input);
                                dialog.cancel();
                            } else {
                                input.setError(getString(R.string.invalid_port));
                            }
                        } else {
                            input.setError(getString(R.string.invalid_port));
                        }

                    }
                });
            }
        });
        mAlertDialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ConnectionProfile.getConnectingProfile().setMultiPortEnabled(binding.scMultiPort.isChecked());
        ConnectionProfile.getConnectingProfile().setAutomaticPortEnabled(binding.autoCheck.isChecked());
        Utilities.saveBoolean(this, Constants.KEY_MULTI_PORT, binding.scMultiPort.isChecked());
        Utilities.saveBoolean(this, Constants.KEY_AUTOMATIC_PORT, binding.autoCheck.isChecked());

        if (ConnectionProfile.getConnectingProfile().isMultiPortEnabled() && (!ConnectionProfile.getConnectingProfile().isAutomaticPortEnabled())) {

            if (!TextUtils.isEmpty(binding.etPortNumber.getText().toString())) {
                int port = Integer.parseInt(binding.etPortNumber.getText().toString());
                ConnectionProfile.getConnectingProfile().setCustomPort(port);
                Utilities.saveData(this, Constants.KEY_CUSTOM_PORT, String.valueOf(port));

            }
        }

        if (getParent() != null) {
            Utilities.hideKeyboard(this, getParent().getCurrentFocus());
        }

    }


}
