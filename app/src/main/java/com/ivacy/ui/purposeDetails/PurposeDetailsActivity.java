package com.ivacy.ui.purposeDetails;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityPurposeDetailsBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.purposeDetails.purposeDetailsBinderList.PurposeDetailsAdapter;
import com.ivacy.ui.purposeDetails.purposeDetailsBinderList.PurposeDetailsBinder;

import javax.inject.Inject;

public class PurposeDetailsActivity extends BaseActionBarActivity implements PurposeDetailsContract.View {

    private PurposeDetailsContract.Presenter mPresenter;
    public static ActivityPurposeDetailsBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    public static String purposeAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_purpose_details);

        AppController.get(this).getComponent().injectPurposeDetailsActivity(this);

        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new PurposeDetailsPresenter(this, this, binding);

        purposeAction = getIntent().getExtras().getString(Constants.PURPOSE_ACTION);

        mPresenter.listViewInit(getIntent().getExtras().getString(Constants.PURPOSE_ID)
                , getIntent().getExtras().getString(Constants.PURPOSE_ACTION));

        onClickInit();

        initView();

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
    public void initView() {

        try {
            switch (getIntent().getExtras().getString(Constants.PURPOSE_ACTION)){
                case "0":
                    setupToolbar(binding.toolbar, getResources().getString(R.string.stream_online));
                    mPresenter.initPopularChannelView();
                    break;

                case "1":
                    setupToolbar(binding.toolbar, getResources().getString(R.string.download_torrent));
                    mPresenter.initTorrentingView();
                    break;

                case "2":
                    setupToolbar(binding.toolbar, getResources().getString(R.string.unblocking));
                    mPresenter.initUnblockingView();
                    break;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void setPresenter(PurposeDetailsContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {

//        binding.listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
//                mPresenter.listItemClick(i);
//            }
//        });

        binding.scPurspose.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(b){
                    binding.tvHeading.setText(getResources().getString(R.string.turn_off_torrenting));
                    ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(true);
                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");

                    if(PurposeDetailsBinder.advCountriesList != null){
                        PurposeDetailsAdapter purposeDetailsAdapter = new PurposeDetailsAdapter(PurposeDetailsActivity.this, PurposeDetailsBinder.advCountriesList);
                        binding.listview.setAdapter(purposeDetailsAdapter);
                    }

                }else{
                    binding.tvHeading.setText(getResources().getString(R.string.turn_on_torrenting));
                    ConnectionProfile.getConnectingProfile().setSmartTorrentingEnabled(false);
                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureJSON("");
                    ConnectionProfile.getConnectingProfile().setAdvanceFeatureId("");

                    if(PurposeDetailsBinder.countriesList != null){
                        PurposeDetailsAdapter purposeDetailsAdapter = new PurposeDetailsAdapter(PurposeDetailsActivity.this, PurposeDetailsBinder.countriesList);
                        binding.listview.setAdapter(purposeDetailsAdapter);
                    }
                }
            }
        });





        if(getIntent().getExtras().getString(Constants.PURPOSE_ACTION).equals("0")) {
            binding.llDetailDesc.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(getIntent().getExtras().getString(Constants.PURPOSE_ACTION).equals("0")){
                        mPresenter.onClickHeading();
                    }
                }
            });
        }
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
}
