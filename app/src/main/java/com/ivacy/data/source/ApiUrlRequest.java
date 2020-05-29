package com.ivacy.data.source;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.atom.sdk.android.common.ssl.Tls12SocketFactory;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;

import java.net.URL;

public class ApiUrlRequest {

    Context context;

    //Staging Url
    //private final String apiUrl = "https://s3.amazonaws.com/apps-ivacy/staging/android/tv/api_urls.json";

    //Live Url
    private final String apiUrl = "https://s3.amazonaws.com/apps-ivacy/android/tv/api_urls.json";
    private final String feedbackPolicyApiUrl = "https://s3.amazonaws.com/apps-ivacy/android/feedback_policy_android.json";

    public ApiUrlRequest() {

    }

    @SuppressLint("StaticFieldLeak")
    public void getApiUrls(final ApiRequestInterface apiRequestInterface){

        (new AsyncTask<String, String, String>() {
            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                apiRequestInterface.onStart();
            }
            @Override
            protected String doInBackground(String... strings) {
                HttpsURLConnection urlConnection = null;
                StringBuilder sb = null;
                try {
                    URL url = new URL(apiUrl);
                    SSLContext sc = SSLContext.getInstance("TLSv1.2");
                    sc.init(null, null, null);
                    urlConnection = (HttpsURLConnection) url.openConnection();
                    urlConnection.setSSLSocketFactory(new Tls12SocketFactory(sc.getSocketFactory()));
                    InputStream in = new BufferedInputStream(urlConnection.getInputStream());
                    BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                    sb = new StringBuilder();
                    String line = null;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append('\n');
                    }


                } catch (Exception e){
                    //e.printStackTrace();
                    apiRequestInterface.onFail("");
                }
                finally {
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                }
                if (sb != null) {
                    apiRequestInterface.onSuccess(sb.toString());
                }
                return sb != null ? sb.toString() : null;
            }

            @Override
            protected void onPostExecute(String s) {
                super.onPostExecute(s);
                apiRequestInterface.onFail("");
            }
        }).execute();

    }


    @SuppressLint("StaticFieldLeak")
    public void getFeedbackPolicy(final ApiRequestInterface apiRequestInterface){

        (new AsyncTask<String, String, String>() {
            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                apiRequestInterface.onStart();
            }
            @Override
            protected String doInBackground(String... strings) {
                HttpsURLConnection urlConnection = null;
                StringBuilder sb = null;
                try {

                    URL url = new URL(feedbackPolicyApiUrl);
                    SSLContext sc = SSLContext.getInstance("TLSv1.2");
                    sc.init(null, null, null);
                    urlConnection = (HttpsURLConnection) url.openConnection();
                    urlConnection.setSSLSocketFactory(new Tls12SocketFactory(sc.getSocketFactory()));
                    InputStream in = new BufferedInputStream(urlConnection.getInputStream());
                    BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                    sb = new StringBuilder();
                    String line = null;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append('\n');
                    }

                } catch (Exception e){
                    //Log.e("exception feedback",e.toString()+"");
                    //e.printStackTrace();
                    apiRequestInterface.onFail("");
                }
                finally {
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                }
                if (sb != null) {
                    apiRequestInterface.onSuccess(sb.toString());
                }
                return sb != null ? sb.toString() : null;
            }

            @Override
            protected void onPostExecute(String s) {
                super.onPostExecute(s);
                apiRequestInterface.onFail("");
            }
        }).execute();

    }


    public interface ApiRequestInterface{
        void onStart();
        void onSuccess(String response);
        void onFail(String error);
    }
}
