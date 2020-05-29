package com.ivacy.ui.help;

import com.ivacy.data.models.HelpBody;
import com.ivacy.data.source.IvacyRepository;
import com.ivacy.databinding.FragmentHelpBinding;
import com.ivacy.databinding.FragmentHelpBrowserBinding;
import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;
import com.ivacy.ui.feedback.FeedbackContract;

/**
 * Created by asad on 9/5/17.
 */

public class HelpContract {
    public interface View extends BaseView<FeedbackContract.Presenter> {
        void onClickInit();
        void gotoHelpFrag();
        void gotoHelpBrowserFrag(String htmlData);
    }

    public interface Presenter extends BasePresenter {
        void listViewInit(FragmentHelpBinding helpBinding);
        void listItemClick(int position);
        void populateListView(FragmentHelpBinding helpBinding,HelpBody helpContent);
        void gotoSupportTicketAct();
        void onClickContact();
        void startWebView(String htmlData, FragmentHelpBrowserBinding helpBrowserBinding);
    }
}
