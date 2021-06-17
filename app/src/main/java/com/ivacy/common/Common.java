package com.ivacy.common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.ivacy.BuildConfig;
import com.ivacy.data.models.UserModel;
import com.ivacy.ui.ConnectionProfile;
import com.ivacy.ui.Constants;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import timber.log.Timber;

/**
 * Common
 */

public class Common {

    private static final String INTERNET_TAG = "Internet check handleMessage() called with : ";
    public static final String DEVICE_TYPE_ANDROID = "android";
    private static String deviceType;
    public static final String LIB_NAME = "Xyz";
    public static final String API_URLS = "API_URLS";
    public static final String CA_ATOM_WINDOWS = "[[INLINE]]-----BEGIN CERTIFICATE-----\n" +
            "MIIEoTCCA4mgAwIBAgIJANysBdFD6U2oMA0GCSqGSIb3DQEBBQUAMIGRMQswCQYD\n" +
            "VQQGEwJISzELMAkGA1UECBMCSEsxETAPBgNVBAcTCEhvbmdLb25nMRAwDgYDVQQK\n" +
            "EwdQdXJlVlBOMQswCQYDVQQLEwJJVDEQMA4GA1UEAxMHUHVyZVZQTjEQMA4GA1UE\n" +
            "KRMHUHVyZVZQTjEfMB0GCSqGSIb3DQEJARYQbWFpbEBob3N0LmRvbWFpbjAeFw0x\n" +
            "NDA0MTAwNzI5NDlaFw0yNDA0MDcwNzI5NDlaMIGRMQswCQYDVQQGEwJISzELMAkG\n" +
            "A1UECBMCSEsxETAPBgNVBAcTCEhvbmdLb25nMRAwDgYDVQQKEwdQdXJlVlBOMQsw\n" +
            "CQYDVQQLEwJJVDEQMA4GA1UEAxMHUHVyZVZQTjEQMA4GA1UEKRMHUHVyZVZQTjEf\n" +
            "MB0GCSqGSIb3DQEJARYQbWFpbEBob3N0LmRvbWFpbjCCASIwDQYJKoZIhvcNAQEB\n" +
            "BQADggEPADCCAQoCggEBAJYqtUkQTlf/pHcGXuuII8S3pfI0fwFbs7l/1RP3nX3n\n" +
            "v1vyuvLi7h0jWsgJU0XM7LJywiRFJ8zsMLH7KZnIg7bscb50GY75WIq7C2NnWnnS\n" +
            "7zzyCCm2XD/2xZPym2lVRytpnWJbpemSS6Hdz7xI3q2FmixuBa1t5FeKsXfeaGGg\n" +
            "+ohwLvamnGHJYUYu3Nu0EWVzzy5wgT0c2C5jleGxl3kxRimD8FpnlAVdqyt0ib/f\n" +
            "f9XanaotSopIHUZmpYjT+udRC2+harlNKvOXYgDRl1mpimCvlzEWpZAo8dyBCxWl\n" +
            "xlBIT8OA8rimGi1XviknuOlWu2cGi13Ug8mCG0MjOQ0CAwEAAaOB+TCB9jAdBgNV\n" +
            "HQ4EFgQUt+1vJ2X2ho12PUDhdo2CsSHYXbYwgcYGA1UdIwSBvjCBu4AUt+1vJ2X2\n" +
            "ho12PUDhdo2CsSHYXbahgZekgZQwgZExCzAJBgNVBAYTAkhLMQswCQYDVQQIEwJI\n" +
            "SzERMA8GA1UEBxMISG9uZ0tvbmcxEDAOBgNVBAoTB1B1cmVWUE4xCzAJBgNVBAsT\n" +
            "AklUMRAwDgYDVQQDEwdQdXJlVlBOMRAwDgYDVQQpEwdQdXJlVlBOMR8wHQYJKoZI\n" +
            "hvcNAQkBFhBtYWlsQGhvc3QuZG9tYWluggkA3KwF0UPpTagwDAYDVR0TBAUwAwEB\n" +
            "/zANBgkqhkiG9w0BAQUFAAOCAQEAAhLQQmkKWJdyGqgMSKOWXSKN2WXTDjIdb9bK\n" +
            "Q8uHeq0LYCcPoRh8VYJg2X4UWR/KO9pKaG+iZJw4Jqz4GQJjjJLKHfsWwj790ay0\n" +
            "7U5KT08qmxFaxZUYn663H9b0+Zud1spTsTJjVe1eoRk6IDbbB4OMUzN9zyWEn6er\n" +
            "xi6llIAjQX1qtlBQasmTAbRtbSsCsZAxL2kXysULIdLrQP0iTgMQqqkv5zvpdEKN\n" +
            "3ciKCd8OHEhHOlAwA0/DNy3dg3Et0F2hNMDJhqMpxXsbKtGJ/rzGXQF2geEVzLZA\n" +
            "o42I1wBOSZLTX1fO1gl3gAGS9aYg5o31rrpBKzQewitJgIuc+Q==\n" +
            "-----END CERTIFICATE-----";
    public static final String CA_ATOM_LINUX = "[[INLINE]]-----BEGIN CERTIFICATE-----\n" +
            "MIIE6DCCA9CgAwIBAgIJAMjXFoeo5uSlMA0GCSqGSIb3DQEBCwUAMIGoMQswCQYD\n" +
            "VQQGEwJISzEQMA4GA1UECBMHQ2VudHJhbDELMAkGA1UEBxMCSEsxGDAWBgNVBAoT\n" +
            "D1NlY3VyZS1TZXJ2ZXJDQTELMAkGA1UECxMCSVQxGDAWBgNVBAMTD1NlY3VyZS1T\n" +
            "ZXJ2ZXJDQTEYMBYGA1UEKRMPU2VjdXJlLVNlcnZlckNBMR8wHQYJKoZIhvcNAQkB\n" +
            "FhBtYWlsQGhvc3QuZG9tYWluMB4XDTE2MDExNTE1MzQwOVoXDTI2MDExMjE1MzQw\n" +
            "OVowgagxCzAJBgNVBAYTAkhLMRAwDgYDVQQIEwdDZW50cmFsMQswCQYDVQQHEwJI\n" +
            "SzEYMBYGA1UEChMPU2VjdXJlLVNlcnZlckNBMQswCQYDVQQLEwJJVDEYMBYGA1UE\n" +
            "AxMPU2VjdXJlLVNlcnZlckNBMRgwFgYDVQQpEw9TZWN1cmUtU2VydmVyQ0ExHzAd\n" +
            "BgkqhkiG9w0BCQEWEG1haWxAaG9zdC5kb21haW4wggEiMA0GCSqGSIb3DQEBAQUA\n" +
            "A4IBDwAwggEKAoIBAQDluufhyLlyvXzPUL16kAWAdivl1roQv3QHbuRshyKacf/1\n" +
            "Er1JqEbtW3Mx9Fvr/u27qU2W8lQI6DaJhU2BfijPe/KHkib55mvHzIVvoexxya26\n" +
            "nk79F2c+d9PnuuMdThWQO3El5a/i2AASnM7T7piIBT2WRZW2i8RbfJaTT7G7LP7O\n" +
            "pMKIV1qyBg/cWoO7cIWQW4jmzqrNryIkF0AzStLN1DxvnQZwgXBGv0CwuAkfQuNS\n" +
            "Lu0PQgPp0PhdukNZFllv5D29IhPr0Z+kwPtrAgPQo+lHlOBHBMUpDT4XChTPeAvM\n" +
            "aUSBsqmonAE8UUHEabWrqYN/kWNHCNkYXMkiVmK1AgMBAAGjggERMIIBDTAdBgNV\n" +
            "HQ4EFgQU456ijsFrYnzHBShLAPpOUqQ+Z2cwgd0GA1UdIwSB1TCB0oAU456ijsFr\n" +
            "YnzHBShLAPpOUqQ+Z2ehga6kgaswgagxCzAJBgNVBAYTAkhLMRAwDgYDVQQIEwdD\n" +
            "ZW50cmFsMQswCQYDVQQHEwJISzEYMBYGA1UEChMPU2VjdXJlLVNlcnZlckNBMQsw\n" +
            "CQYDVQQLEwJJVDEYMBYGA1UEAxMPU2VjdXJlLVNlcnZlckNBMRgwFgYDVQQpEw9T\n" +
            "ZWN1cmUtU2VydmVyQ0ExHzAdBgkqhkiG9w0BCQEWEG1haWxAaG9zdC5kb21haW6C\n" +
            "CQDI1xaHqObkpTAMBgNVHRMEBTADAQH/MA0GCSqGSIb3DQEBCwUAA4IBAQCvga2H\n" +
            "MwOtUxWH/inL2qk24KX2pxLg939JNhqoyNrUpbDHag5xPQYXUmUpKrNJZ0z+o/Zn\n" +
            "NUPHydTSXE7Z7E45J0GDN5E7g4pakndKnDLSjp03NgGsCGW+cXnz6UBPM5FStFvG\n" +
            "dDeModeSUyoS9fjk+mYROvmiy5EiVDP91sKGcPLR7Ym0M7zl2aaqV7bb98HmMoBO\n" +
            "xpeZQinof67nKrCsgz/xjktWFgcmPl4/PQSsmqQD0fTtWxGuRX+FzwvF2OCMCAJg\n" +
            "p1RqJNlk2g50/kBIoJVPPCfjDFeDU5zGaWGSQ9+z1L6/z7VXdjUiHL0ouOcHwbiS\n" +
            "4ZjTr9nMn6WdAHU2\n" +
            "-----END CERTIFICATE-----";

    public static String getDeviceType() {
        return deviceType;
    }

    public static void setDeviceType(String deviceType) {
        Common.deviceType = deviceType;
    }

    public static <T> String getJSON(Object object) {
        try {
            Gson gson = new Gson();
            return gson.toJson(object);
        } catch (Exception e) {
            Timber.d(e);
        }
        return null;
    }


    public static <T> JsonElement getJSONAsTree(Object object) {
        try {
            Gson gson = new Gson();
            return gson.toJsonTree(object);
        } catch (Exception e) {
            Timber.d(e);
        }
        return null;
    }


    public static <T> String getJSON(Object object, Class<T> classOfT) {
        Gson gson = new Gson();
        return gson.toJson(object, classOfT);
    }


    public static <T> void printJSON(String TAG, Object object) {
        Gson gson = new Gson();
        String jsonStr = gson.toJson(object);
        Timber.i(TAG, jsonStr);
    }

    public static <T> T getObjectFromGSON(String object, Class<T> classOfT) {
        Gson gson = new Gson();
        try {
            return gson.fromJson(object, classOfT);
        } catch (Exception e) {
            Timber.d(e);

        }
        return null;
    }

    public static String convertStreamToString(InputStream is) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        reader.close();
        return sb.toString();
    }

    public static String getStringFromFile(String filePath) {
        try {
            File fl = new File(filePath);
            FileInputStream fin = new FileInputStream(fl);
            String ret = convertStreamToString(fin);
            //Make sure you close all streams.
            fin.close();
            return ret;
        } catch (Exception e) {
            Timber.d(e);
        }
        return "";

    }


    public static String getStringFromFile(File filePath, String fileName) {
        try {
            File fl = new File(filePath, fileName);
            FileInputStream fin = new FileInputStream(fl);
            String ret = convertStreamToString(fin);
            //Make sure you close all streams.
            fin.close();
            return ret;
        } catch (Exception e) {
            Timber.d(e);
        }
        return "";

    }

    public static InputStream getStringFromAssetsFile(Context context, String filePath) {
        try {
            return context.getAssets().open(filePath);
        } catch (IOException e) {
            Timber.d(e);
        }
        return null;


    }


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

    public static void saveData(Context context, String key, String value) {
        try {
            SharedPreferences sp = context.getSharedPreferences(context.getPackageName(),
                    Context.MODE_PRIVATE);
            sp.edit().putString(key, value).apply();
        } catch (Exception e) {
            Timber.d(e);
        }
    }

    public static void saveBoolean(Context context, String key, boolean value) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(context.getPackageName(),
                Context.MODE_PRIVATE);
        sp.edit().putBoolean(key, value).apply();
    }


    public static String getSaveData(Context context, String key) {
        try {
            SharedPreferences sp = context.getSharedPreferences(context.getPackageName(),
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

    public static String getCurrentTime(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_FORMAT, Locale.US);
        return sdf.format(calendar.getTime());
    }

    public static int getTimesDifferenceInInteger(String dateStart, String dateStop) {

        //HH converts hour in 24 hours format (0-23), day calculation
        SimpleDateFormat format = new SimpleDateFormat(Constants.DATE_TIME_FORMAT, Locale.US);

        if (!TextUtils.isEmpty(dateStart) && !TextUtils.isEmpty(dateStop)) {
            try {

                Date d1 = format.parse(dateStart);
                Date d2 = format.parse(dateStop);

                //in milliseconds
                long diff = d2.getTime() - d1.getTime();

                long diffSeconds = (diff / 1000);

                return (int) diffSeconds;

            } catch (Exception e) {
                Timber.d(e);
                return 0;
            }
        } else {
            return 0;
        }

    }

    public static double getTimesDifferenceInDouble(String dateStart, String dateStop) {

        //HH converts hour in 24 hours format (0-23), day calculation
        SimpleDateFormat format = new SimpleDateFormat(Constants.DATE_TIME_FORMAT, Locale.US);

        if (!TextUtils.isEmpty(dateStart) && !TextUtils.isEmpty(dateStop)) {
            try {
                Date d1 = format.parse(dateStart);
                Date d2 = format.parse(dateStop);

                //in milliseconds
                long diff = d2.getTime() - d1.getTime();

                double diffSeconds = (double) diff / 1000;

                return roundOffDoubleValue(diffSeconds);

            } catch (Exception e) {
                Timber.d(e);
                return 0;
            }
        } else {
            return 0;
        }

    }

    public static double roundOffDoubleValue(double doubleValue) {
        try {
            BigDecimal bd = new BigDecimal(doubleValue).setScale(2, RoundingMode.HALF_UP);
            return bd.doubleValue();
        } catch (Exception e) {
            return 0.00;
        }
    }

    public static HashMap<String, Float> sortHasMapByValue(HashMap<String, Float> hm) {
        // Create a list from elements of HashMap
        List<Map.Entry<String, Float>> list =
                new LinkedList<Map.Entry<String, Float>>(hm.entrySet());

        // Sort the list
        Collections.sort(list, new Comparator<Map.Entry<String, Float>>() {
            public int compare(Map.Entry<String, Float> o1,
                               Map.Entry<String, Float> o2) {
                return (o1.getValue()).compareTo(o2.getValue());
            }
        });

        // put data from sorted list to hashmap
        HashMap<String, Float> temp = new LinkedHashMap<String, Float>();
        for (Map.Entry<String, Float> aa : list) {
            temp.put(aa.getKey(), aa.getValue());
        }
        return temp;
    }

    public static String getAppVersion() {
        return BuildConfig.VERSION_NAME;
    }

    public static String objectToString(Object object) {
        try {
            Gson gson = new Gson();
            return gson.toJson(object);
        } catch (Exception e) {
            Timber.d(e);
            return "";
        }
    }

    public static boolean isValidJsonObject(String text) {
        if (text == null)
            return false;
        try {
            Gson gson = new Gson();
            gson.fromJson(text, JSONObject.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String getDeviceModelAndroid() {

        if (Common.getDeviceType() != null && Common.getDeviceType().equals("androidtv")) {
            String modelName = android.os.Build.MODEL;
            boolean isAmazonDevice = Build.MANUFACTURER.equalsIgnoreCase("amazon");
            boolean isSONY = modelName.equalsIgnoreCase("BRAVIA*");
            if (isAmazonDevice) {
                return "android_tv_fire_stick";
            } else if (isSONY) {
                return "android_tv_sony";
            } else {
                return "android_tv";
            }
        }
        return DEVICE_TYPE_ANDROID;
    }

    public static boolean isConnected(Context context) {
        ConnectivityManager
                cm = (ConnectivityManager) context
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = null;
        if (cm != null) {
            activeNetwork = cm.getActiveNetworkInfo();
        }
        return activeNetwork != null
                && activeNetwork.isConnectedOrConnecting();
    }

    public static boolean isJUnitTest() {
        StackTraceElement[] list = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : list) {
            if (element.getClassName().startsWith("org.junit.")) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param ports multiport range in string
     */
    public static List<String> portManipulation(String ports) {

        ArrayList<String> ranges = new ArrayList<>();

        if (ports != null && !ports.equals("") && ports.contains(",")) {
            String[] commaSeparatedPorts = ports.split(",");
            for (String commaSeparatedPort : commaSeparatedPorts) {
                if (commaSeparatedPort.contains("-")) {
                    commaSeparatedPort = commaSeparatedPort.trim();
                    ranges.add(commaSeparatedPort);
                } else {
                    commaSeparatedPort = commaSeparatedPort.trim();
                    ranges.add(commaSeparatedPort + "-" + commaSeparatedPort);
                }
            }

        }
        return ranges;
    }

    public static String pingIp(String ip) throws Exception {
        Runtime runtime = Runtime.getRuntime();
        Process mIpAddressProcess = runtime.exec("/system/bin/ping -c 1 " + ip);
        int mExitValue = mIpAddressProcess.waitFor();
        if (mExitValue == 0) {
            Timber.d("Ping is working");
            return "Internet is working";
        } else {
            Timber.d("Ping is not working");
            return null;
        }

    }

    public static void checkUrlReachable(String url) throws Exception {

        URL urlHttp = new URL(url);
        HttpURLConnection connection = (HttpURLConnection) urlHttp.openConnection();

        try {
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Connection", "close");
            connection.setConnectTimeout(1000);
            connection.connect();
            int respCode = connection.getResponseCode();
            if (200 <= respCode && respCode <= 399) {
                Timber.d("Internet is Available");
            }

        } catch (Exception e) {
            throw e;
        } finally {
            connection.disconnect();
        }

    }


    @SuppressWarnings("unchecked")
    public static <E> E[] arrayListToArray(List<E> list) {
        int s;
        if (list == null || (s = list.size()) < 1)
            return null;
        E[] temp;
        E typeHelper = list.get(0);

        try {
            Object o = Array.newInstance(typeHelper.getClass(), s);
            temp = (E[]) o;

            for (int i = 0; i < list.size(); i++)
                Array.set(temp, i, list.get(i));
        } catch (Exception e) {
            return null;
        }

        return temp;
    }

    public interface ConnectivityInterface {
        void isBrowsing(boolean isBrowsing);

    }

    static void isNetworkAvailable(final String host, final Handler handler, final int timeout) {
        // ask fo message '0' (not connected) or '1' (connected) on 'handler'
        // the answer must be send before before within the 'timeout' (in milliseconds)

        new Thread() {
            private boolean responded = false;

            @Override
            public void run() {
                // set 'responded' to TRUE if is able to connect with google mobile (responds fast)
                new Thread() {
                    @Override
                    public void run() {
                        try {
                            checkUrlReachable(host);
                            responded = true;
                        } catch (Exception e) {
                            //Timber.d(e);
                            responded = false;
                        }
                    }
                }.start();

                try {
                    int waited = 0;
                    while (!responded && (waited < timeout)) {
                        sleep(100);
                        if (!responded) {
                            waited += 100;
                        }
                    }
                } catch (InterruptedException e) {
                    //Timber.d(e);
                } // do nothing
                finally {
                    if (!responded) {
                        handler.sendEmptyMessage(0);
                    } else {
                        handler.sendEmptyMessage(1);
                    }
                }
            }
        }.start();
    }


    static void isNetworkAvailableWithPing(final String host, final Handler handler, final int timeout) {
        // ask fo message '0' (not connected) or '1' (connected) on 'handler'
        // the answer must be send before before within the 'timeout' (in milliseconds)

        new Thread() {
            private boolean responded = false;

            @Override
            public void run() {
                // set 'responded' to TRUE if is able to connect with google mobile (responds fast)
                new Thread() {
                    @Override
                    public void run() {
                        try {
                            Common.pingIp(host);
                            responded = true;
                        } catch (Exception e) {
                            Timber.d(e);
                            responded = false;
                        }
                    }
                }.start();

                try {
                    int waited = 0;
                    while (!responded && (waited < timeout)) {
                        sleep(100);
                        if (!responded) {
                            waited += 100;
                        }
                    }
                } catch (InterruptedException e) {
                    Timber.d(e);
                } // do nothing
                finally {
                    if (!responded) {
                        handler.sendEmptyMessage(0);
                    } else {
                        handler.sendEmptyMessage(1);
                    }
                }
            }
        }.start();
    }


    /**
     * Get IP address from first non-localhost interface
     *
     * @param useIPv4 true=return ipv4, false=return ipv6
     * @return address or empty string
     */
    public static String getIPAddress(boolean useIPv4) {
        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface networkInterface : interfaces) {
                if (networkInterface.getDisplayName().equalsIgnoreCase("tun0")) {
                    List<InetAddress> addressList = Collections.list(networkInterface.getInetAddresses());
                    for (InetAddress address : addressList) {
                        if (!address.isLoopbackAddress()) {
                            String sAddress = address.getHostAddress();
                            boolean isIPv4 = sAddress.indexOf(':') < 0;

                            if (useIPv4) {
                                if (isIPv4)
                                    return sAddress;
                            } else {
                                if (!isIPv4) {
                                    int delimiter = sAddress.indexOf('%'); // drop ip6 zone suffix
                                    return delimiter < 0 ? sAddress.toUpperCase() : sAddress.substring(0, delimiter).toUpperCase();
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {

        } // for now eat exceptions
        return "";
    }

    public static void setUserProfile(Context context, UserModel userResponseObject) {
        Utilities.saveData(context
                , Constants.CLIENT_ID
                , userResponseObject.getClientId());

        Utilities.saveData(context
                , Constants.LOGIN_RESPONSE
                , Utilities.getJSON(userResponseObject));

        Utilities.saveData(context
                , Constants.PROFILE_RESPONSE
                , Utilities.getJSON(userResponseObject));

        Utilities.saveBoolean(context
                , Constants.LOGIN_CHK
                , true);

        ConnectionProfile.getConnectingProfile().setEmail(userResponseObject.getEmail());
        ConnectionProfile.getConnectingProfile().setClientId(userResponseObject.getClientId());
        ConnectionProfile.getConnectingProfile().setUuid(userResponseObject.getUuid());
        ConnectionProfile.getConnectingProfile().setUsername(userResponseObject.getUsername());
        ConnectionProfile.getConnectingProfile().setFirstname(userResponseObject.getFirstName());
        ConnectionProfile.getConnectingProfile().setLastname(userResponseObject.getLastName());
        ConnectionProfile.getConnectingProfile().setPlan(userResponseObject.getPlan());
        ConnectionProfile.getConnectingProfile().setExpiry(userResponseObject.getExpiry());
        ConnectionProfile.getConnectingProfile().setiIsPremium(userResponseObject.getIsPremium());
        ConnectionProfile.getConnectingProfile().setsVPNUserName(userResponseObject.getsVPNUserName());
        ConnectionProfile.getConnectingProfile().setsVPNPassword(userResponseObject.getsVPNPassword());
        ConnectionProfile.getConnectingProfile().setsSKU(userResponseObject.getsSKU());
        ConnectionProfile.getConnectingProfile().setsGUID(userResponseObject.getsGUID());

        int subscriberId = userResponseObject.getSubscriberId();
        if (subscriberId > 0)
            ConnectionProfile.getConnectingProfile().setSubscriptionId(subscriberId);
    }

}
