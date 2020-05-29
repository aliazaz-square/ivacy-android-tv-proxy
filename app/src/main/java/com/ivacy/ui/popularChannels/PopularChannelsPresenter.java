package com.ivacy.ui.popularChannels;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;

import com.datalayermodule.db.callbacks.CollectionCallback;
import com.datalayermodule.db.dbModels.channels.ChannelsRepository;
import com.datalayermodule.db.dbModels.countries.CountriesRepository;
import com.datalayermodule.db.dbModels.countries.CountriesTable;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityPopularChannelsBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.ivacy.ui.popularChannels.popularChannelsListBinder.PopularChannelsBinder;
import com.ivacy.ui.popularChannels.popularChannelsListBinder.PopularChannelsModel;
import com.ivacy.ui.pricing.PricingActivity;

import io.realm.RealmList;

/**
 * Created by asad on 9/8/17.
 */

public class PopularChannelsPresenter implements PopularChannelsContract.Presenter {

    private final PopularChannelsContract.View mView;
    PopularChannelsActivity mActivity;

    ActivityPopularChannelsBinding binding;
    IvacyRepository repository;

    public PopularChannelsPresenter(PopularChannelsContract.View mView, PopularChannelsActivity mActivity, IvacyRepository repository,  ActivityPopularChannelsBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.repository = repository;
        this.binding = binding;
    }

    @Override
    public void start() {

    }

    @Override
    public void listViewInit() {
        binding.listview.setEmptyView(binding.empty);
        PopularChannelsBinder list = new PopularChannelsBinder(mActivity);
        binding.setContext(mActivity);
        binding.setChannelList(list);
    }

    @Override
    public void listItemClick(int pos) {

        try {

            ConnectionProfile.getConnectingProfile().setSelectedServerType("Channel");

            PopularChannelsModel channel = (PopularChannelsModel) binding.listview.getItemAtPosition(pos);
            ConnectionProfile.getConnectingProfile().setChannelId(Integer.parseInt(channel.getChannelId()));
            ConnectionProfile.getConnectingProfile().setCityId(0);
            ConnectionProfile.getConnectingProfile().setCityName("");

            if (!Utilities.getSavedBoolean(mActivity, Constants.LOGIN_CHK)) {
                Intent intent = new Intent(mActivity, LoginActivity.class);
                mActivity.startActivity(intent);
                ((Activity) mActivity).overridePendingTransition(R.anim.enter, R.anim.exit);
                return;
            }

            if (ConnectionProfile.getConnectingProfile().getiIsPremium() < 1) {
                Intent intent = new Intent(mActivity, PricingActivity.class);
                mActivity.startActivity(intent);
                ((Activity) mActivity).overridePendingTransition(R.anim.enter, R.anim.exit);
                return;
            }

            CountriesRepository countriesRepository = new CountriesRepository();
            countriesRepository.getAllCountryByChannelId(channel.getChannelId(), new CollectionCallback<CountriesTable>() {
                @Override
                public void onSuccess(RealmList<CountriesTable> list) {
                    if (list != null) {
                        ConnectionProfile.getConnectingProfile().setCountryId(Integer.valueOf(list.get(0).getId()));
                        ConnectionProfile.getConnectingProfile().setCountryName(list.get(0).getName());
                        Resources resources = mActivity.getResources();

                        int resourceId = resources.getIdentifier("ic_flag_" + list.get(0).getIso_code().toLowerCase(), "drawable",
                                mActivity.getPackageName());
                        ConnectionProfile.getConnectingProfile().setCountryIcon(resourceId);


                        Intent intent = new Intent(mActivity, MainActivity.class);
                        mActivity.startActivity(intent);
                        MainActivity.viewPager.setCurrentItem(1);
                        ConnectionProfile.getConnectingProfile().setSmartConnectEnabled(false);
                        QuickConnectPresenter.updateBottomView(mActivity, true);

                    }
                }

                @Override
                public void onError(String message) {

                }
            });

        }catch (Exception e){

        }


    }

    @Override
    public void onClickRequestChannel() {
        if(mActivity!=null && !mActivity.isFinishing()) {
            PopularChannelsDailog dailog = new PopularChannelsDailog(mActivity, repository);
            dailog.show();
        }
    }
}
