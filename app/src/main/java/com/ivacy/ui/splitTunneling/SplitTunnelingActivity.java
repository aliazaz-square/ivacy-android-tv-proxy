package com.ivacy.ui.splitTunneling;


import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivitySplitTunnelingBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.splitTunneling.splitTunnelingListBinder.SplitTunnelingAdapter;
import com.ivacy.ui.splitTunneling.splitTunnelingListBinder.SplitTunnelingBinder;
import com.squareup.picasso.Picasso;

import java.util.Locale;

import javax.inject.Inject;

public class SplitTunnelingActivity extends BaseActionBarActivity implements SplitTunnelingContract.View {

    @Inject
    IvacyRepository ivacyRepository;
    @Inject
    Picasso picasso;

    private SplitTunnelingContract.Presenter mPresenter;
    private ActivitySplitTunnelingBinding binding;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppController.get(this).getComponent().injectSplitTunnelingActivity(this);

        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        binding = DataBindingUtil.setContentView(this, R.layout.activity_split_tunneling);
        mPresenter = new SplitTunnelingPresenter(this, this, binding);

        setupToolbar(binding.toolbar, getResources().getString(R.string.split_tunneling));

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
    }


    @Override
    public void onClickInit() {

        binding.scSplitTunneling.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    mPresenter.listViewInit();
                    binding.contentLayout.setVisibility(View.GONE);
                    binding.ivSearch.setVisibility(View.VISIBLE);
                    binding.mainLayout.setVisibility(View.VISIBLE);
                    binding.turnOnSplitTunneling.setText(getString(R.string.turn_off_split_tunneling));
                } else {
                    binding.contentLayout.setVisibility(View.VISIBLE);
                    binding.ivSearch.setVisibility(View.GONE);
                    binding.llSearch.setVisibility(View.GONE);
                    binding.mainLayout.setVisibility(View.GONE);
                    binding.turnOnSplitTunneling.setText(getString(R.string.turn_on_split_tunneling));

                }
            }
        });

        binding.list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                mPresenter.listItemClick((CheckBox) view.findViewById(R.id.app_selected)
                        , (TextView) view.findViewById(R.id.app_name), SplitTunnelingAdapter.packagesList.get(i).getAppInfo().packageName);
            }
        });

        binding.ivSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.llSearch.setVisibility(View.VISIBLE);

                binding.etSearch.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void afterTextChanged(Editable arg0) {
                        // TODO Auto-generated method stub
                        String text = binding.etSearch.getText().toString().toLowerCase(Locale.getDefault());
                        if(SplitTunnelingBinder.splitAdapter!=null)
                            SplitTunnelingBinder.splitAdapter.filter(text);
                    }

                    @Override
                    public void beforeTextChanged(CharSequence arg0, int arg1,
                                                  int arg2, int arg3) {
                        // TODO Auto-generated method stub
                    }

                    @Override
                    public void onTextChanged(CharSequence arg0, int arg1, int arg2,
                                              int arg3) {
                        // TODO Auto-generated method stub
                    }
                });

            }
        });

        if(ConnectionProfile.getConnectingProfile().isSplitTunnelingEnabled()){
            binding.scSplitTunneling.setChecked(true);
        }

    }

    @Override
    public void setPresenter(SplitTunnelingContract.Presenter presenter) {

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

        Utilities.saveBoolean(this, Constants.KEY_SPLIT_TUNNELING,binding.scSplitTunneling.isChecked());
        ConnectionProfile.getConnectingProfile().setSplitTunnelingEnabled(binding.scSplitTunneling.isChecked());

        Utilities.saveData(this, Constants.KEY_APPLICATION_PACKAGES,MainActivity.selectedApps.toString());

        Utilities.hideKeyboard(this);
    }
}
