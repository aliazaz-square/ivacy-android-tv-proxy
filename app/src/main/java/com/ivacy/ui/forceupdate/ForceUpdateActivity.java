package com.ivacy.ui.forceupdate;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.View;

import androidx.databinding.DataBindingUtil;

import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.activities.BaseActionBarActivity;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.ActivityForceUpdateBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.aboutIvacy.AboutIvacyContract;

import javax.inject.Inject;

/**
 * Created by munib on 10/14/17.
 */



public class ForceUpdateActivity extends BaseActionBarActivity implements ForceUpdateContract.View {

    private ForceUpdateContract.Presenter mPresenter;
    ActivityForceUpdateBinding binding;

    @Inject
    public IvacyRepository ivacyRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_force_update);

        AppController.get(this).getComponent().injectForceUpdateActivity(this);
        mPresenter = new ForceUpdatePresenter(this, this, binding);

        onClickInit();
        initView();

        if(getIntent().getExtras().getInt("force_update_chk") == 1){
            binding.noThanks.setVisibility(View.GONE);
        }else{
            binding.noThanks.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public void setPresenter(ForceUpdateContract.Presenter presenter) {

    }

    @Override
    public void onClickInit() {
        binding.btnUpdateNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mPresenter.onClickUpdate();
            }
        });

        binding.noThanks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //mPresenter.onClickNoThanks();
            }
        });
    }

    @Override
    public void initView() {
        try {

            binding.tvHeading.setText(getIntent().getExtras().getString("update_title"));
            binding.tvDesc.setText(getIntent().getExtras().getString("update_description"));
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N){
                binding.tvWhatsNewDesc.setText(Html.fromHtml(getIntent().getExtras().getString("update_release_notes"), Html.FROM_HTML_MODE_COMPACT));
            }else{
                binding.tvWhatsNewDesc.setText(Html.fromHtml(getIntent().getExtras().getString("update_release_notes")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void onBackPressed() {

    }

}
