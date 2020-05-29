package com.ivacy.ui.help;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.github.nitrico.fontbinder.FontBinder;
import com.google.gson.Gson;
import com.ivacy.R;
import com.ivacy.common.Utilities;
import com.ivacy.common.mixpanel.MixPanelHelper;
import com.ivacy.data.models.HelpBody;
import com.ivacy.data.models.HelpContent;
import com.ivacy.data.retrofitResponses.HelpContentResponse;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.data.source.callbacks.GeneralCallback;
import com.ivacy.databinding.ActivityHelpBinding;
import com.ivacy.databinding.FragmentHelpBinding;
import com.ivacy.databinding.FragmentHelpBrowserBinding;
import com.ivacy.databinding.TvActivityHelpBinding;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.supportTicket.SupportTicketActivity;
import com.ivacy.uiTV.help.HelpTVActivity;

import java.util.Collections;

/**
 * Created by asad on 9/5/17.
 */

public class HelpPresenter implements HelpContract.Presenter {

    private final HelpContract.View mView;
    Activity mActivity;

    ActivityHelpBinding binding;
    IvacyRepository ivacyRepository;
    String[] descriptions;

    TvActivityHelpBinding tvBinding;

    public HelpPresenter(HelpContract.View mView, HelpActivity mActivity,  ActivityHelpBinding binding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.binding = binding;
        ivacyRepository = mActivity.ivacyRepository;
    }

    public HelpPresenter(HelpContract.View mView, HelpTVActivity mActivity, TvActivityHelpBinding tvBinding) {
        this.mView = mView;
        this.mActivity = mActivity;
        this.tvBinding = tvBinding;
        ivacyRepository = mActivity.ivacyRepository;
    }

    @Override
    public void start() {

    }

    @Override
    public void listViewInit(final FragmentHelpBinding helpBinding) {

        Gson gson = new Gson();
        String json = Utilities.getObject(mActivity, "HelpContent");
        HelpBody helpContent = gson.fromJson(json, HelpBody.class);

        if(helpContent != null){
            populateListView(helpBinding, helpContent);
        }else{
            this.ivacyRepository.getHelpContent(new GeneralCallback<HelpContentResponse>() {
                @Override
                public void onSuccess(HelpContentResponse responseObject) {
                    if(responseObject!=null){

                        Collections.sort(responseObject.getBody().getHelpContent(), HelpContent.sortComparator);

                        Utilities.saveObject(mActivity,"HelpContent",responseObject.getBody());
                        Utilities.saveData(mActivity,"HelpContentTimeStamp",responseObject.getBody().getSTimeStamp());

                        populateListView(helpBinding, responseObject.getBody());

                    }

                }

                @Override
                public void onError(String message) {

                }

                @Override
                public void onError(int code, String message) {

                }

                @Override
                public void onNetworkError(String message) {

                }
            });
        }

    }

    @Override
    public void populateListView(final FragmentHelpBinding helpBinding,HelpBody helpContent){

        String[] helpArray = new String[helpContent.getHelpContent().size()];
        descriptions = new String[helpContent.getHelpContent().size()];
        for(int i=0;i<helpContent.getHelpContent().size();i++) {

            helpArray[i] = helpContent.getHelpContent().get(i).getTitle();
            descriptions [i] = helpContent.getHelpContent().get(i).getDescription();
        }

        ArrayAdapter adapter = new ArrayAdapter<String>(mActivity,
                R.layout.item_help, helpArray) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView textView = (TextView) super.getView(position, convertView, parent);
                textView.setTextColor(Color.parseColor("#575757"));
                textView.setTypeface(FontBinder.get("Muli-Regular"));
                //textView.setCompoundDrawables(null, null, mActivity.getResources().getDrawable(R.drawable.chevron_right), null);
                return textView;
            }};

        helpBinding.listview.setAdapter(adapter);
    }

    @Override
    public void listItemClick(int position) {
        if(position<descriptions.length) {
            mView.gotoHelpBrowserFrag(descriptions[position]);
        }
    }



    @Override
    public void startWebView(String htmlData, FragmentHelpBrowserBinding helpBrowserBinding) {
        WebSettings settings = helpBrowserBinding.webView.getSettings();

        settings.setJavaScriptEnabled(true);
        helpBrowserBinding.webView.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);

        helpBrowserBinding.webView.getSettings().setBuiltInZoomControls(false);
        helpBrowserBinding.webView.getSettings().setDisplayZoomControls(false);
        helpBrowserBinding.webView.getSettings().setUseWideViewPort(true);
        helpBrowserBinding.webView.getSettings().setLoadWithOverviewMode(true);

        helpBrowserBinding.webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                //view.loadUrl(url);
                if(!TextUtils.isEmpty(url)){
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    mActivity.startActivity(i);
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {

            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                Toast.makeText(mActivity, "Error:" + description, Toast.LENGTH_SHORT).show();

            }
        });

        helpBrowserBinding.webView.loadData(htmlData, "text/html", "UTF-8");
    }

    @Override
    public void gotoSupportTicketAct() {
        Intent intent = new Intent(mActivity, SupportTicketActivity.class);
        mActivity.startActivity(intent);
        mActivity.overridePendingTransition(R.anim.enter, R.anim.exit);
    }

    @Override
    public void onClickContact() {
        String url = Utilities.getSaveData(mActivity, Constants.SUPPORT);
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setData(Uri.parse(url));
        mActivity.startActivity(i);
    }
}
