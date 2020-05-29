/*
 * Copyright (c) 2012-2015 Arne Schwabe
 * Distributed under the GNU GPL v2 with additional terms. For full terms see the file doc/LICENSE.txt
 */

package com.ivacy.common;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ivacy.AppController;
import com.ivacy.R;
import com.ivacy.data.retrofitResponses.FeedbackPolicyResponse;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;
import com.ivacy.ui.authentication.login.LoginActivity;
import com.ivacy.ui.main.quickConnect.QuickConnectFragment;
import com.ivacy.ui.main.quickConnect.QuickConnectPresenter;
import com.ivacy.ui.pricing.PricingActivity;
import com.ivacy.uiTV.main.MainTVActivity;
import com.ivacy.uiTV.main.MainTVPresenter;
import com.nispok.snackbar.Snackbar;
import com.nispok.snackbar.SnackbarManager;
import com.nispok.snackbar.enums.SnackbarType;
import com.nispok.snackbar.listeners.ActionClickListener;
import com.nispok.snackbar.listeners.EventListener;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;
import java.math.BigInteger;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;


public class Utilities {

    public static final String LIB_NAME = "StringsValues";

    public static String speedTestMethod = "";

    public static String getABI() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                return Arrays.toString(Build.SUPPORTED_ABIS);
            } else {
                return Build.CPU_ABI;
            }
        } catch (Exception e) {
            return "null";
        }
    }

    public static float dpFromPx(final Context context, final float px) {
        return px / context.getResources().getDisplayMetrics().density;
    }

    public static float pxFromDp(final Context context, final float dp) {
        return dp * context.getResources().getDisplayMetrics().density;
    }

    public static <T> void printJSON(String TAG, Object object, Class<T> classOfT) {
        Gson gson = new Gson();
        String jsonStr = gson.toJson(object, classOfT);
        Log.i(TAG, jsonStr);
    }

    public static <T> String getJSON(Object object) {
        Gson gson = new Gson();
        return gson.toJson(object);
    }

    public static <T> String getJSON(Object object, Class<T> classOfT) {
        Gson gson = new Gson();
        return gson.toJson(object, classOfT);
    }

    public static <T> void printJSON(String TAG, Object object) {
        Gson gson = new Gson();
        String jsonStr = gson.toJson(object);
        Log.i(TAG, jsonStr);
    }

    public static <T> T getObjectFromGSON(String object, Class<T> classOfT) {
        Gson gson = new Gson();
        return gson.fromJson(object, classOfT);
    }


    @TargetApi(Build.VERSION_CODES.KITKAT)
    public static <T> ArrayList<T> getArrayListFromGSON(String object) {
        try {
            InputStream stream = new ByteArrayInputStream(object.getBytes(StandardCharsets.UTF_8));
            BufferedReader br = new BufferedReader(new InputStreamReader(stream));
            Gson gson = new Gson();
            return gson.fromJson(br, new TypeToken<ArrayList<T>>() {
            }.getType());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void saveData(Context context, String key, String value) {
        try {
            SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                    Context.MODE_PRIVATE);
            sp.edit().putString(key, value).apply();
        } catch (Exception e) {

        }
    }

    public static void saveBoolean(Context context, String key, boolean value) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE);
        sp.edit().putBoolean(key, value).apply();
    }

    public static void saveSetData(Context context, String key, Set<String> setData) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE);
        sp.edit().putStringSet(key, setData).apply();
    }

    public static void saveInt(Context context, String key, int value) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE);
        sp.edit().putInt(key, value).apply();
    }

    public static void saveLong(Context context, String key, long value) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE);
        sp.edit().putLong(key, value).apply();
    }

    public static long getSavedLong(Context context, String key) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),


                Context.MODE_PRIVATE);
        return sp.getLong(key, -1);
    }

    public static int getSavedInt(Context context, String key) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),


                Context.MODE_PRIVATE);
        return sp.getInt(key, 0);
    }

    public static String getSaveData(Context context, String key) {
        try {
            SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                    Context.MODE_PRIVATE);
            return sp.getString(key, null);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean getSavedBoolean(Context context, String key) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE);
        return sp.getBoolean(key, false);
    }

    public static Set<String> getSetData(Context context, String key) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE);
        return sp.getStringSet(key, new HashSet<String>());
    }

    public static boolean getSavedBooleanDefaultTrue(Context context, String key) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE);
        return sp.getBoolean(key, true);
    }

    public static void clearSharedPreferences(Context context) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE);
        sp.edit().clear().apply();
    }

    public static void hideKeyboard(Activity activity) {
        View view = activity.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    public static void hideKeyboard(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);

    }

    public static void showKeyboard(Context context, EditText editText) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(editText, 0);
        editText.requestFocus();
    }

    public static boolean isValidEmail(String email) {
        String expression = "^[\\w\\.-]+@([\\w\\-]+\\.)+[A-Z]{2,4}$";
        Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    public static void toast(Context context, String text) {

        Toast toast = Toast.makeText(context, text, Toast.LENGTH_SHORT);
        //toast.setGravity(Gravity.BOTTOM, 0, 0);
        toast.show();

    }

    public static boolean isValidUserName(String username, Context context) {
        String expression = "^[0-9a-zA-Z]+$";
        Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(username);
        return matcher.matches();
    }

    public static boolean hasLollipop() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP;
    }

    public static void underlineWidgetWithText(TextView widget, String text) {
        try {
            SpannableString content = new SpannableString(text);
            content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
            widget.setText(content);
        } catch (Exception e) {

        }
    }

    public static String getParams(Map<String, String> params) throws UnsupportedEncodingException {
        StringBuilder stringBuilder = new StringBuilder();
        boolean firstIterate = true;
        for (String key : params.keySet()) {
            stringBuilder.append(firstIterate ? "?" : "&").append(key).append("=").append(URLEncoder.encode(params.get(key), "UTF-8"));
            firstIterate = false;
        }
        return stringBuilder.toString();
    }

    public static String getDeviceId(Context context) {
        return Settings.Secure.getString(context.getContentResolver(),
                Settings.Secure.ANDROID_ID);
    }

    public static String getCurrentAppTime() {
        Calendar c = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String strDate = sdf.format(c.getTime());
        return strDate;
    }

    public static long getTwoDateAndTimesDiff(String dateStart, String dateStop) {

        //HH converts hour in 24 hours format (0-23), day calculation
        SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");

        Date d1 = null;
        Date d2 = null;

        try {
            d1 = format.parse(dateStart);
            d2 = format.parse(dateStop);

            //in milliseconds
            long diff = d2.getTime() - d1.getTime();

            long diffSeconds = (diff / 1000);
            long diffMinutes = ((diff / (1000 * 60)) % 60);
            long diffHours = ((diff / (1000 * 60 * 60)) % 24);
            long diffDays = diff / (24 * 60 * 60 * 1000);

            System.out.print(diffDays + " days, ");
            System.out.print(diffHours + " hours, ");
            System.out.print(diffMinutes + " minutes, ");
            System.out.print(diffSeconds + " seconds.");

            return diffSeconds;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }

    }

    public static long getTwoDateAndTimesDifference(String dateStart, String dateStop) {

        //HH converts hour in 24 hours format (0-23), day calculation
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

        Date d1 = null;
        Date d2 = null;

        try {
            d1 = format.parse(dateStart);
            d2 = format.parse(dateStop);

            //in milliseconds
            long diff = d2.getTime() - d1.getTime();

            long diffSeconds = (diff / 1000);
            long diffMinutes = ((diff / (1000 * 60)) % 60);
            long diffHours = ((diff / (1000 * 60 * 60)) % 24);
            long diffDays = diff / (24 * 60 * 60 * 1000);

            System.out.print(diffDays + " days, ");
            System.out.print(diffHours + " hours, ");
            System.out.print(diffMinutes + " minutes, ");
            System.out.print(diffSeconds + " seconds.");

            return diffSeconds;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }

    }


    public static boolean timeDiff(String startDate, String endDate) {
        SimpleDateFormat simpleDateFormat =
                new SimpleDateFormat("dd/M/yyyy hh:mm:ss");
        Date date1 = null, date2 = null;

        try {
            date1 = simpleDateFormat.parse(startDate);
            date2 = simpleDateFormat.parse(endDate);
        } catch (Exception e) {
            e.printStackTrace();
        }


        //milliseconds
        long different = date2.getTime() - date1.getTime();
        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;
        long daysInMilli = hoursInMilli * 24;

        long elapsedDays = different / daysInMilli;
        different = different % daysInMilli;

        long elapsedHours = different / hoursInMilli;
        different = different % hoursInMilli;

        long elapsedMinutes = different / minutesInMilli;
        different = different % minutesInMilli;

        long elapsedSeconds = different / secondsInMilli;

        if (elapsedDays > 0) {
            return true;
        } else if (elapsedHours > 0) {
            return true;
        } else return elapsedMinutes > 30;

    }

    public static String getData(long unixTime, String formate) {

        long unixSeconds = unixTime;
        Date date = new Date(unixSeconds);
        SimpleDateFormat sdf = new SimpleDateFormat(formate);
        String formattedDate = sdf.format(date);
        return formattedDate;
    }

    public static File getFileFromAssets(Context context, String filePath, String fileName) {
        InputStream is = null;
        File outfile = null;
        try {
            is = context.getAssets().open(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            outfile = new File(context.getFilesDir(), fileName);
            //outfile.getParentFile().mkdirs();
            outfile.createNewFile();
            if (is == null)
                throw new RuntimeException("Stream is null");
            else {
                FileOutputStream out = new FileOutputStream(outfile);
                byte buf[] = new byte[1028];
                do {
                    int numRead = is.read(buf);
                    if (numRead <= 0)
                        break;
                    out.write(buf, 0, numRead);
                } while (true);

                is.close();
                out.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return outfile;
    }

    public static String getStringFromAssetsFile(Context context, String filePath) {
        InputStream is = null;
        try {
            is = context.getAssets().open(filePath);
            return convertStreamToString(is);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;


    }

    private static File createFileFromInputStream(InputStream inputStream, String fileName) {

        try {
            File f = new File(fileName);
            OutputStream outputStream = new FileOutputStream(f);
            byte buffer[] = new byte[1024];
            int length = 0;

            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            inputStream.close();

            return f;
        } catch (IOException e) {
            //Logging exception
        }

        return null;
    }

    public static String convertStreamToString(InputStream is) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line = null;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        reader.close();
        return sb.toString();
    }

/*
    public static void setGoogleAnalyticsEvents(String category, String action, String label) {
        if (!BuildConfig.DEBUG) {
            Tracker tracker = AppController.getTracker();
            tracker.send(new HitBuilders.EventBuilder()
                    .setCategory(category)
                    .setAction(action)
                    .setLabel(label)
                    .build());
        }


    }*/
/*
    public static void setGoogleAnalyticsEvents(String category, String action, String label, long value) {
        if (!BuildConfig.DEBUG) {
            Tracker tracker = AppController.getTracker();
            tracker.send(new HitBuilders.EventBuilder()
                    .setCategory(category)
                    .setAction(action)
                    .setLabel(label)
                    .setValue(value)
                    .build());
        }
    }*/

    public static String getStringFromFile(String filePath) {
        try {
            File fl = new File(filePath);
            FileInputStream fin = new FileInputStream(fl);
            String ret = convertStreamToString(fin);
            //Make sure you close all streams.
            fin.close();
            return ret;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";

    }

    public static File unzip(Context context, File file, String destinationFolderName) {
        File unZipFolder = null;
        String name = null;
        try {
            FileInputStream fin = new FileInputStream(file.getPath());
            ZipInputStream zin = new ZipInputStream(fin);
            ZipEntry ze = null;
            /*unZipFolder = new File(context.getFilesDir(), destinationFolderName);
            if (!unZipFolder.exists()) {
                unZipFolder.mkdirs();
            }*/
            while ((ze = zin.getNextEntry()) != null) {
                // Log.v("Decompress", "Unzipping " + ze.getName());
                if (ze.isDirectory()) {
                    dirChecker(context, ze.getName());
                } else {
                    name = ze.getName();
                    FileOutputStream fout = new FileOutputStream(context.getFilesDir().getPath() + "/" + ze.getName());
                    byte[] bytes = new byte[1024];
                    int length;
                    while ((length = zin.read(bytes)) >= 0) {
                        fout.write(bytes, 0, length);
                    }

                    zin.closeEntry();
                    fout.close();
                }
            }
            zin.close();
            file.delete();
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("Decompress", "unzip", e);
        }

            /* File f[] = unZipFolder.listFiles();
        for (int i = 0; i <f.length ; i++) {
           Log.e("UnZipFile",f[i].getPath());
           String  jsonString = Utilities.getStringFromFile(f[i].getPath());
            Log.e("String",jsonString);

        }*/


        return unZipFolder;
    }

    public static String md5(String encTarget) {
        MessageDigest mdEnc = null;
        try {
            mdEnc = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            System.out.println("Exception while encrypting to md5");
            e.printStackTrace();
        } // Encryption algorithm
        mdEnc.update(encTarget.getBytes(), 0, encTarget.length());
        String md5 = new BigInteger(1, mdEnc.digest()).toString(16);
        while (md5.length() < 32) {
            md5 = "0" + md5;
        }
        return md5;
    }

    public static void dirChecker(Context context, String dir) {
        File f = new File(context.getFilesDir(), dir);

        if (!f.isDirectory()) {
            f.mkdirs();
        }
    }

    public static int getResourceIdByName(Activity activity, String isoCode) {
        try {
            int id = activity.getResources().getIdentifier(isoCode, "drawable", activity.getPackageName());
            return id;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static Drawable getDrawableByName(Activity activity, String name) {
        try {
            Resources resources = activity.getResources();
            int id = activity.getResources().getIdentifier(name, "drawable", activity.getPackageName());
            return resources.getDrawable(id);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /*public static void dirChecker(Context context) {
        File f = new File(context.getFilesDir(), "all_json.json");
        if (!f.isDirectory()) {
            f.mkdirs();
        }
    }*/

    public static String getCurrentDate() {
        Calendar c = Calendar.getInstance();
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return df.format(c.getTime());
    }

    public static String getAppVersion(Context context) {
        PackageManager manager = context.getPackageManager();
        PackageInfo info = null;
        try {
            info = manager.getPackageInfo(
                    context.getPackageName(), 0);
            return info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return "";
    }

    public static void share(Activity activity) {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
//        sendIntent.putExtra(Intent.EXTRA_TEXT, activity.getString(R.string.social_share));
        sendIntent.setType("text/plain");
        activity.startActivity(Intent.createChooser(sendIntent, "Share Ivacy Tv App"));
    }

    public static boolean connection(Context context) {
        ConnectionDetector connection = new ConnectionDetector(context);
        return connection.isConnectingToInternet();
    }

    public static int getWindowHeight(Activity activity) {
        WindowManager wm = (WindowManager) activity.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        return size.y;
    }

    public static int getWindowWidth(Activity activity) {
        WindowManager wm = (WindowManager) activity.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        return size.x;
    }

    public static String formatDouble(double value) {
        DecimalFormat df = new DecimalFormat("#.##");
        return df.format(value);

    }

    public static void showSnackBarMultiline(Context context, String message) {
        if (message.toLowerCase().contains("purevpn")) {
            message = "Something went wrong";
        }
        SnackbarManager.show(
                Snackbar.with(context) // context
                        .type(SnackbarType.MULTI_LINE) // Set is as a multi-line snackbar
                        .text(message) // text to be displayed
                        .duration(Snackbar.SnackbarDuration.LENGTH_LONG) // make it shorter
                        .animation(true)); // where it is displayed
    }

    public static void showSnackBarSingleline(Context context, String message) {

        if (message.toLowerCase().contains("purevpn")) {
            message = "Something went wrong";
        }
        SnackbarManager.show(
                Snackbar.with(context) // context
                        .type(SnackbarType.SINGLE_LINE) // Set is as a multi-line snackbar
                        .text(message) // text to be displayed
                        .duration(Snackbar.SnackbarDuration.LENGTH_SHORT) // make it shorter
                        .animation(true)); // where it is displayed
    }

    public static void hideSnackBar(Context context) {
        if (SnackbarManager.getCurrentSnackbar() != null)
            SnackbarManager.getCurrentSnackbar().dismissAnimation(true);
    }

    public static void showSnackBarActionButton(Context context, String message, String buttonText, ActionClickListener action) {
        SnackbarManager.show(
                Snackbar.with(context)// context
                        .type(SnackbarType.MULTI_LINE)
                        .text(message) // text to display
                        .actionLabel(buttonText) // action button label
                        .actionListener(action) // action button's ActionClickListener
                        .duration(Snackbar.SnackbarDuration.LENGTH_INDEFINITE)
        ); // activity where it is displayed
    }

    public static void showSnackBarEventActionButton(Context context, String message, String buttonText, ActionClickListener action, EventListener event) {
        if (message.toLowerCase().contains("purevpn")) {
            message = "Something went wrong";
        }
        SnackbarManager.show(
                Snackbar.with(context)// context
                        .type(SnackbarType.MULTI_LINE)
                        .eventListener(event)
                        .text(message) // text to display
                        .actionLabel(buttonText) // action button label
                        .actionListener(action) // action button's ActionClickListener
        ); // activity where it is displayed
    }

    public static void enableInternetConnection(Context context) {
        WifiManager wifi = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        wifi.setWifiEnabled(true);
    }

    public static String getImagesFromInternalStorage(Activity activity, String path, String fileExtension) {
        File file = new File(activity.getFilesDir(), path + fileExtension);
        if (file.exists()) {
            return file.getAbsolutePath();
        } else {
            return null;
        }
    }

//    public static String getDirPath(Context context) {
//        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath() + "/" + context.getPackageName() + "/";
//        //return context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS).getPath() + "/" + context.getPackageName() + "/";
//    }

    public static void changeLanguage(Activity activity, String value) {
        try {
            Locale myLocale = new Locale(value);
            Locale.setDefault(myLocale);
            android.content.res.Configuration config = new android.content.res.Configuration();
            config.locale = myLocale;
            activity.getBaseContext().getResources()
                    .updateConfiguration(config, activity.getBaseContext().
                            getResources().getDisplayMetrics());
        } catch (Exception e) {

        }
    }

    public static String capitalize(final String line) {
        if (line.length() > 0) {
            return Character.toUpperCase(line.charAt(0)) + line.substring(1);
        } else if (line.length() == 0) {
            return Character.toUpperCase(line.charAt(0)) + "";
        }
        return line;
    }

    public static int getCountryImageResource(String name, Context context) {
        try {
            Resources resources = context.getResources();
            return resources.getIdentifier(name, "drawable",
                    context.getPackageName());
        } catch (Resources.NotFoundException e) {

            e.printStackTrace();
            return 0;
        }
    }

    public static void clickAnimation(Context context, View view) {
        view.startAnimation(AnimationUtils.loadAnimation(context, R.anim.click_animation));
    }


    /* HOME SCREEN GA EVENTS*/
    public enum PolicyEvent {
        NOT_CONNECTED_TO_VPN,
        CONNECTED_TO_VPN, USER_INACTIVE
    }


    public enum LocalItem {
        MODES, ALL_JSON, FEEDBACK, SPLASH_TAGS
    }

    public enum VersionAction {
        GET, SET
    }

    public enum Languages {
        EN, DE, NL, FR;
    }


    public static void saveObject(Context context, String key, Object object) {
        SharedPreferences.Editor prefsEditor = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE).edit();
        Gson gson = new Gson();
        String json = gson.toJson(object);
        prefsEditor.putString(key, json);
        prefsEditor.apply();

    }

    public static void saveObjectPolicy(Context context, String key, Object object) {
        SharedPreferences.Editor prefsEditor = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE).edit();
        Gson gson = new Gson();
        Type type = new TypeToken<FeedbackPolicyResponse>() {
        }.getType();
        String json = gson.toJson(object, type);
        prefsEditor.putString(key, json);
        prefsEditor.apply();
    }

    public static String getObject(Context context, String key) {
        String json = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE).getString(key, "");
        return json;
    }


    public static boolean isVPNConnected(Context context) {
        if (AppController.getInstance().getAtomManager().getCurrentVpnStatus(context) != null) {
            if (AppController.getInstance().getAtomManager().getCurrentVpnStatus(context).equalsIgnoreCase("CONNECTED")) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean isVPNConnecting(Context context) {
        if (AppController.getInstance().getAtomManager().getCurrentVpnStatus(context) != null) {
            Log.e("disableConnectButton", MainTVPresenter.disableConnectButton + "");
            Log.e("vpnStatus", MainTVPresenter.vpnStatus + "");

            if (AppController.getInstance().getAtomManager().getCurrentVpnStatus(context).equalsIgnoreCase("CONNECTED") || AppController.getInstance().getAtomManager().getCurrentVpnStatus(context).equalsIgnoreCase("CONNECTING") || MainTVPresenter.vpnStatus == MainTVActivity.ConnectionButtonState.CONNECTING || MainTVPresenter.disableConnectButton) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) AppController.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm != null) {
            return cm.getActiveNetworkInfo() != null;
        } else {
            return false;
        }

    }
}
