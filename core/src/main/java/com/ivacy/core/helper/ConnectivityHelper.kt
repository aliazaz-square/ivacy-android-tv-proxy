package com.ivacy.core.helper

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkInfo
import java.lang.Exception
import java.net.HttpURLConnection
import java.net.URL

class ConnectivityHelper (val context: Context){

    fun isConnectingToInternet(): Boolean {
        try {
            val connectivity =
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            if (connectivity != null) {
                val info = connectivity.allNetworkInfo
                if (info != null) {
                    for (i in info.indices) {
                        //Log.e("Connection state" , "state is "+info[i].getState());
                        if (info[i].state == NetworkInfo.State.CONNECTED) {
                            var urlConnection: HttpURLConnection? = null
                            return try {
                                val url = URL("https://www.android.com/")
                                urlConnection = url.openConnection() as HttpURLConnection
                                //InputStream in = new BufferedInputStream(urlConnection.getInputStream());
                                url.host == urlConnection.url.host
                            } catch (e: Exception) {
                                e.printStackTrace()
                                false
                            } finally {
                                urlConnection?.disconnect()
                            }
                        }
                    }
                }
            }
        } catch (ex: Exception) { }
        return false
    }
}