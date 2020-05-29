package com.ivacy.ui.splitTunneling;

import android.content.Context;
import android.widget.CheckBox;
import android.widget.TextView;

import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;
import com.ivacy.ui.main.DrawerItemModel;
import com.ivacy.ui.main.MainActivity;
import com.ivacy.ui.main.MainActivityContract;

/**
 * Created by asad on 8/29/17.
 */

public class SplitTunnelingContract {
    public interface View extends BaseView<SplitTunnelingContract.Presenter> {
        void onClickInit();
    }

    public interface Presenter extends BasePresenter {
        void listViewInit();
        void listItemClick(CheckBox itemCheck, TextView tvAppName,String packageName);
    }
}
