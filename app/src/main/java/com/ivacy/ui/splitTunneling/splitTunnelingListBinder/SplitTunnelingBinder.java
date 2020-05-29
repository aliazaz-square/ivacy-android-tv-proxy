package com.ivacy.ui.splitTunneling.splitTunnelingListBinder;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.view.View;
import android.widget.ListView;
import android.widget.RelativeLayout;

import com.ivacy.common.Utilities;
import com.ivacy.common.logger.Log;
import com.ivacy.databinding.ActivitySplitTunnelingBinding;
import com.ivacy.ui.Constants;
import com.ivacy.ui.main.MainActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Created by asad on 9/6/17.
 */

public class SplitTunnelingBinder {
    public List<SplitTunnelingModel> appList;
    Context context;
    private ArrayList<ApplicationInfo> apps = new ArrayList<>();
    ActivitySplitTunnelingBinding binding;
    public static SplitTunnelingAdapter splitAdapter;

    public SplitTunnelingBinder(Context context, ActivitySplitTunnelingBinding binding) {
        this.context = context;
        this.binding = binding;
        appList = new ArrayList<>();
        listInit();
    }

    private void listInit(){
        apps = new ArrayList<>();
        appList = new ArrayList<>();
        new GetAppList(false).execute();
    }

    class GetAppList extends AsyncTask<String, Void, Void> {
        boolean isDialogShow;

        public GetAppList(boolean isDialogShow) {
            this.isDialogShow = isDialogShow;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            binding.rlProgressBar.setVisibility(View.VISIBLE);
            binding.pbLoader.setVisibility(View.VISIBLE);
        }

        @Override
        protected Void doInBackground(String... params) {
            final PackageManager mPm = context.getPackageManager();
            List<ApplicationInfo> installedPackages = mPm.getInstalledApplications(PackageManager.GET_META_DATA);
            // Remove apps not using Internet
            int androidSystemUid = 0;
            ApplicationInfo system = null;


            try {
                system = mPm.getApplicationInfo("android", PackageManager.GET_META_DATA);
                androidSystemUid = system.uid;
                apps.add(system);
            } catch (PackageManager.NameNotFoundException e) {
            }
            for (ApplicationInfo app : installedPackages) {

                if (mPm.checkPermission(Manifest.permission.INTERNET, app.packageName) ==
                        PackageManager.PERMISSION_GRANTED &&
                        app.uid != androidSystemUid &&
                        !app.packageName.equalsIgnoreCase("com.ivacy")) {

                    apps.add(app);
                }
            }
            Collections.sort(apps, new ApplicationInfo.DisplayNameComparator(mPm));
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);

            binding.rlProgressBar.setVisibility(View.GONE);
            binding.pbLoader.setVisibility(View.GONE);

            List<SplitTunnelingModel> appslist = new ArrayList<>();

            SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                    Context.MODE_PRIVATE);

            MainActivity.selectedApps = Utilities.getSetData(context, Constants.SPLIT_TUNNELING_SETS);

            Log.e("toString",MainActivity.selectedApps.toString());
            for(int i=0; i<apps.size(); i++){
                SplitTunnelingModel app = new SplitTunnelingModel();

                app.setAppInfo(apps.get(i));
                if(MainActivity.selectedApps.contains(app.getAppInfo().packageName)){
                    app.setChecked(true);
                }else{
                    app.setChecked(false);
                }

                appslist.add(app);
            }

            appList = appslist;

            splitAdapter = new SplitTunnelingAdapter(context, appList);
            binding.list.setAdapter(splitAdapter);
        }
    }

}
