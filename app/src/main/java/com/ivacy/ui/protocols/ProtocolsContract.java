package com.ivacy.ui.protocols;

import android.widget.RadioButton;
import android.widget.TextView;

import com.datalayermodule.models.Protocol;
import com.ivacy.ui.BasePresenter;
import com.ivacy.ui.BaseView;

/**
 * Created by asad on 8/30/17.
 */

public class ProtocolsContract {
    public interface View extends BaseView<Presenter> {
        void onClickInit();
    }

    public interface Presenter extends BasePresenter {
        void listViewInit();
        void listViewTvInit();
        void listItemTvClick(RadioButton itemCheck, TextView tvProtocol, Protocol protocol);
        void listItemClick(RadioButton itemCheck, TextView tvProtocol, Protocol protocol);
    }
}
