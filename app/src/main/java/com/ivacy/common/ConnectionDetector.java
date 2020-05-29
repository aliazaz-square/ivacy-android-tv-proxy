package com.ivacy.common;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import java.net.HttpURLConnection;
import java.net.URL;

public class ConnectionDetector {

    private Context _context;
    private String TAG = "ConnectionDetector";

    public ConnectionDetector(Context context) {
        this._context = context;
    }

    /**
     * Checking for all possible internet providers
     **/
    public boolean isConnectingToInternet() {
        try{
            ConnectivityManager connectivity = (ConnectivityManager) _context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (connectivity != null) {
                NetworkInfo[] info = connectivity.getAllNetworkInfo();
                if (info != null) {
                    for (int i = 0; i < info.length; i++) {
                        //Log.e("Connection state" , "state is "+info[i].getState());
                        if (info[i].getState() == NetworkInfo.State.CONNECTED) {
                            HttpURLConnection urlConnection = null;
                            try {
                                URL url = new URL("https://www.android.com/");
                                urlConnection = (HttpURLConnection) url.openConnection();
                                //InputStream in = new BufferedInputStream(urlConnection.getInputStream());
                                if (!url.getHost().equals(urlConnection.getURL().getHost())) {
                                    // we were redirected! Kick the user out to the browser to sign on?
                                    return false;
                                }
                                return true;
                            } catch (Exception e) {
                                e.printStackTrace();
                                return false;

                            } finally {
                                if(urlConnection!=null)
                                    urlConnection.disconnect();
                            }
                        }

                    }
                }
            }
        }catch (Exception ex){

        }

        return false;
    }
}
