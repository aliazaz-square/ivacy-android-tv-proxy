package com.ivacy.ui.supportTicket;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/6/17.
 */

public class SupportTicketContract {
    public interface View extends BaseView<SupportTicketContract.Presenter> {
        void onClickInit();
        String getMessage();
        void showMessageError(int resId);
        void resetFields();
        void showResponseError(String message);
        void showNetworkError(String message);
        void showLoginErrorMessage(String message);
        void showSuccessMessage();
        void removeErrors();
    }

    public interface Presenter extends BasePresenter {
        void submitOnClick();
    }
}
