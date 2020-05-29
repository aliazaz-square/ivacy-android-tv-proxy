package com.ivacy.ui.protocols;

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
import com.ivacy.databinding.ActivityProtocolsBinding;

import javax.inject.Inject;

public class ProtocolsActivity extends BaseActionBarActivity implements ProtocolsContract.View {

    private ProtocolsContract.Presenter mPresenter;
    ActivityProtocolsBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_protocols);

        AppController.get(this).getComponent().injectProtocolsActivity(this);

        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();

        mPresenter = new ProtocolsPresenter(this, this, binding);
        setupToolbar(binding.toolbar, getResources().getString(R.string.protocol));
        mPresenter.listViewInit();
        onClickInit();
    }

    @Override
    public void setPresenter(ProtocolsContract.Presenter presenter) {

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
        binding.lvProtocols.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                Protocol protocol = (Protocol)binding.lvProtocols.getItemAtPosition(i);

                mPresenter.listItemClick(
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
