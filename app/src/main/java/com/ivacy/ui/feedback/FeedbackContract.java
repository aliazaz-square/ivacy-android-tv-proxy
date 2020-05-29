package com.ivacy.ui.feedback;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 9/5/17.
 */

public class FeedbackContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
        String getMessage();
        void showMessageError(int resId);
        void resetFields();
        void showResponseError(String message);
        void showNetworkError(String message);
        void showSuccessMessage(String message);
        void showLoginErrorMessage(String message);
        void removeErrors();
    }

    public interface Presenter extends BasePresenter {
        void setFeedbackIcons(int pos);
        void onClickSubmit();
    }
}
