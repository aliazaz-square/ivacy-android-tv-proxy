package com.ivacy.ui.language;

import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;


import com.ivacy.R;
import com.ivacy.databinding.ActivityLanguageBinding;
import com.purevpn.common.Utilities;

/**
 * Created by asad on 8/30/17.
 */

public class LanguagePresenter implements LanguageContract.Presenter {

    private final LanguageContract.View mView;
    LanguageActivity mActivity;

    ActivityLanguageBinding binding;

    public LanguagePresenter(LanguageContract.View mView, LanguageActivity mActivity,  ActivityLanguageBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.binding = binding;
    }

    @Override
    public void start() {

    }

    @Override
    public void listViewInit() {
        String[] languages = new String[]{
                "English"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(mActivity, R.layout.item_language, languages) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView textView = (TextView) super.getView(position, convertView, parent);

                textView.setTextColor(Color.parseColor("#1e1e1e"));
                textView.setTypeface(
                        Utilities.INSTANCE.getFontsAssets(getContext().getAssets(), "Muli-Regular"));

                return textView;
            }};

        binding.listview.setAdapter(adapter);

    }

    @Override
    public void listItemClick() {

    }
}
