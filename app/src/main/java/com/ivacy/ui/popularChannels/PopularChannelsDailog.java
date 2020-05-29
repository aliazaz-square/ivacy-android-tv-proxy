package com.ivacy.ui.popularChannels;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;

import androidx.databinding.DataBindingUtil;

import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.models.Header;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.DailogPopularChannelsBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.ItemsBinder;
import com.ivacy.ui.popularChannels.popularChannelsListBinder.PopularChannelsAdapter;
import com.ivacy.ui.popularChannels.popularChannelsListBinder.PopularChannelsModel;

/**
 * Created by asad on 9/8/17.
 */

public class PopularChannelsDailog extends Dialog implements
        android.view.View.OnClickListener {

    public BaseActionBarActivity main;
    public Dialog d;
    public DailogPopularChannelsBinding binding;
    IvacyRepository repository;

    public PopularChannelsDailog(BaseActionBarActivity main, IvacyRepository repository) {
        super(main);
        // TODO Auto-generated constructor stub
        this.main = main;
        this.repository = repository;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = DataBindingUtil.inflate(LayoutInflater.from(getContext()), R.layout.dailog_popular_channels, null, false);
        setContentView(binding.getRoot());
        binding.tvOk.setOnClickListener(this);
        binding.tvCancel.setOnClickListener(this);
        binding.tvThankyouOk.setOnClickListener(this);
        binding.llSuccess.setVisibility(View.GONE);
        binding.llAddChannel.setVisibility(View.VISIBLE);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.tvCancel:
                dismiss();
                break;
            case R.id.tvThankyouOk:
                dismiss();
                break;
            case R.id.tvOk:
                addChannel();
                break;
            default:
                break;
        }
    }

    private void addChannel(){
        String channelName = binding.etChannelName.getText().toString();
        String location = binding.etChannelLocation.getText().toString();
        String ip = "127.0.0.1";

        Utilities.hideKeyboard(main);

        if(channelName.trim().length() > 0){

            String clientId = Utilities.getSaveData(main, Constants.CLIENT_ID);
            if(TextUtils.isEmpty(clientId)){
                Utilities.toast(main, main.getResources().getString(R.string.please_login_first_request_channel));
            }else {

                if (!Utilities.connection(main) || !Utilities.isNetworkConnected()) {
                    Utilities.toast(main, main.getString(R.string.connect_internet_message));
                }else {
                    if (main.progressDailog != null && !main.isFinishing()) {
                        main.progressDailog.show();
                    }
                }

                repository.requestChannel(channelName, clientId, location, ip, main.progressDailog, new GeneralCallback<Header>() {
                    @Override
                    public void onSuccess(Header responseObject) {
                        resetFields();
                        binding.llAddChannel.setVisibility(View.GONE);
                        binding.llSuccess.setVisibility(View.VISIBLE);

                        binding.tvSuccess.setText(responseObject.getMessage());

                    }

                    @Override
                    public void onError(String message) {
                        Utilities.showSnackBarMultiline(main, message);
                    }

                    @Override
                    public void onError(int code, String message) {

                    }

                    @Override
                    public void onNetworkError(String message) {
                        Utilities.showSnackBarMultiline(main, main.getString(R.string.connect_internet_message));
                    }
                });
            }
        } else {
            Utilities.toast(main, main.getResources().getString(R.string.fill_channel_fields));
        }

    }

    private void resetFields(){
        binding.tvChannelName.setText("");
        binding.tvChannelLocation.setText("");
    }

}
