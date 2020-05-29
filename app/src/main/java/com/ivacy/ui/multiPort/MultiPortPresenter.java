package com.ivacy.ui.multiPort;

import com.ivacy.ui.splitTunneling.SplitTunnelingContract;

/**
 * Created by asad on 8/30/17.
 */

public class MultiPortPresenter implements MultiPortContract.Presenter {

    private final MultiPortContract.View mView;

    public MultiPortPresenter(MultiPortContract.View mView) {
        this.mView = mView;

    }


    @Override
    public void start() {

    }
}
