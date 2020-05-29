package com.ivacy.data.source.callbacks;


public interface OnErrorCallback {

    /**
     * Called when there's an error in API
     * @param message
     */
    void onError(String message);


    /**
     * Called when there's an error in API
     * @param code
     * @param message
     */
    void onError(int code,String message);


    /**
     * Called when there's an error in network / Internet connection
     * @param message
     */
    void onNetworkError(String message);
}