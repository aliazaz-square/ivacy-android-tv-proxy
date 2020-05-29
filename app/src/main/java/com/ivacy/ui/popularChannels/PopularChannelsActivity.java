package com.ivacy.ui.popularChannels;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.common.logger.Log;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityPopularChannelsBinding;
import com.ivacy.ui.main.MainActivity;

import javax.inject.Inject;

public class PopularChannelsActivity extends BaseActionBarActivity implements PopularChannelsContract.View {

    private PopularChannelsContract.Presenter mPresenter;
    public static ActivityPopularChannelsBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    private Tracker mTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_popular_channels);
        AppController.get(this).getComponent().injectPopularChannelsActivity(this);
        AppController application = (AppController) getApplication();
        mTracker = application.getDefaultTracker();
        mPresenter = new PopularChannelsPresenter(this, this, ivacyRepository, binding);
        setupToolbar(binding.toolbar, getResources().getString(R.string.popular_channel));
        mPresenter.listViewInit();
        onClickInit();
    }

    @Override
    public void setPresenter(PopularChannelsContract.Presenter presenter) {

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
        binding.btRequestChannel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.onClickRequestChannel();
            }
        });

//        binding.listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
//                mPresenter.listItemClick(i);
//            }
//        });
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

}
