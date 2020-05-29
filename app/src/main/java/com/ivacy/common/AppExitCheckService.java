package com.ivacy.common;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import com.ivacy.ui.Constants;
import com.ivacy.ui.splash.SplashActivity;

/**
 * Created by munib on 10/14/17.
 */



public class AppExitCheckService extends Service {

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("ClearFromRecentService", "Service Started");
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("ClearFromRecentService", "Service Destroyed");
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Log.e("ClearFromRecentService", "END");
        //Code here
        //Utilities.saveBoolean(getApplicationContext(), Constants.APP_OPEN,false);
        //Utilities.saveBoolean(getApplicationContext(), Constants.NO_THANKS_CHK, false);
        //Utilities.saveData(getApplicationContext(), Constants.APP_EXIT_TIME, Utilities.getCurrentAppTime());
        //Utilities.saveData(getApplicationContext(), Constants.PREVIOUS_LAUNCH_TIME, Utilities.getSaveData(this, Constants.LAUNCH_TIME));
        stopSelf();
    }
}
