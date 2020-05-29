package com.ivacy.uiTV.protocols;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.databinding.DataBindingUtil;

import com.datalayermodule.models.Protocol;
import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.TvActivityProtocolsBinding;
import com.ivacy.ui.protocols.ProtocolsContract;
import com.ivacy.ui.protocols.ProtocolsPresenter;

import javax.inject.Inject;

/**
 * Created by asad on 1/30/18.
 */

public class ProtocolsTVActivity extends BaseActionBarActivity implements ProtocolsContract.View {

    private ProtocolsContract.Presenter mPresenter;
    TvActivityProtocolsBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.tv_activity_protocols);

        AppController.get(this).getComponent().injectProtocolsTVActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new ProtocolsPresenter(this, this, binding);
        setupToolbarForTV(binding.toolbar, getResources().getString(R.string.protocol));
        mPresenter.listViewTvInit();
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
    public void setPresenter(ProtocolsContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {
        binding.lvProtocols.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                Protocol protocol = (Protocol)binding.lvProtocols.getItemAtPosition(i);

                mPresenter.listItemTvClick(
                        (RadioButton) view.findViewById(R.id.rbtProtocols)
                        , (TextView) view.findViewById(R.id.tvProtocolName), protocol);
            }


        });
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
