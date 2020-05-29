package com.datalayermodule.db.callbacks;


public interface OnErrorCallback {

    /**
     * Called when there's an error in API
     * @param message
     */
    void onError(String message);

}