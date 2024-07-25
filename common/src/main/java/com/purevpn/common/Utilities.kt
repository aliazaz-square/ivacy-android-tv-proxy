package com.purevpn.common

import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Point
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.preference.PreferenceManager
import android.provider.Settings
import android.text.Html

import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.util.Base64
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.purevpn.common.encryption.SecurePreferences

import org.json.JSONObject

import java.math.BigInteger
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Arrays
import java.util.Calendar
import java.util.Date
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.Locale
import java.util.regex.Pattern
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

import cz.msebera.android.httpclient.client.methods.HttpGet
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient
import timber.log.Timber
import java.io.*
import java.net.*
import java.nio.charset.Charset


object Utilities {


    val TAG = Utilities::class.java.name
    val USER_OBJECT = "user_object"
    val FILE_NAME_MODES_ICON_UNZIP = "modes_icons"
    val APP_VERSION_CODE = "APP_VERSION_CODE"
    val COUNTRY_OBJECT = "PROXY_COUNTRY_OBJECT"
    val CHANNEL_OBJECT = "PROXY_CHANNEL_OBJECT"
    val SESSION_ID = "SESSION_ID"
    var KEY_CONNECTION_MADE = "purevpn_is_connection_made"
    var KEY_CONNECTED_TIME = "purevpn_connected_time"
    var KEY_SPLIT_TUNNELING_PACKAGES = "SPLIT_TUNNELING_PACKAGES"
    var KEY_SPLIT_TUNNELING = "SPLIT_TUNNELING"
    var CHANNELS = "CHANNELS"
    var COUNTRIES = "COUNTRIES"
    val API_OBJECT = "proxy_api_object"
    val ACCESS_TOKEN = "access_token"
    val IS_LOGGED_IN = "is_logged_in"
    val PAID = "paid"
    val FREE = "free"
    val ACTIVE = "active"
    const val EXPIRED = "expired"
    const val DISABLED = "disabled"
    const val CONNECTION_OBJECT = "connection_object"
    const val PACKAGE_NAME = "free.androidtv.vpn.proxy.purevpn"
    const val VERSION_CODE = 29
    const val ACCESS_TOKEN_TIME = "access_toke_time"


    val date: String
        get() {
            val c = Calendar.getInstance()
            val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
            return df.format(c.time)
        }

    val salt: String
        get() = "*PVPN123#"

    var lastSortCountry = SORT.BY_ALPHABETICALLY
    var lastSortCity = SORT.BY_ALPHABETICALLY

    val currentDate: String
        get() {
            val c = Calendar.getInstance()
            val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
            return df.format(c.time)
        }


    val abi: String
        get() {
            try {
                return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    Arrays.toString(Build.SUPPORTED_ABIS)
                } else {
                    Build.CPU_ABI
                }
            } catch (e: Exception) {
                return "null"
            }

        }

    fun connection(context: Context): Boolean {
        val connection = ConnectionDetector(context)
        return connection.isConnectingToInternet

    }

    fun getIpAddress(host: String): String? {
        try {
            return InetAddress.getByName(host).hostAddress
        } catch (e: Exception) {
            e.printStackTrace()
            return try {
                InetAddress.getByName(host).hostAddress
            } catch (e1: UnknownHostException) {
                e1.printStackTrace()
                try {
                    InetAddress.getByName(host).hostAddress
                } catch (e2: UnknownHostException) {
                    e2.printStackTrace()
                    null
                }

            }

        }

    }

    fun <T> saveSet(context: Context, key_map: String, inputMap: Set<T>) {
        val pSharedPref = context.getSharedPreferences(PACKAGE_NAME, Context.MODE_PRIVATE)
        if (pSharedPref != null) {
            val jsonString = getJSON<Any>(inputMap)
            val editor = pSharedPref.edit()
            editor.remove(key_map).apply()
            editor.putString(key_map, jsonString)
            editor.apply()
        }
    }

    fun loadSet(context: Context, key: String): Set<String> {

        val outputMap = HashSet<String>()
        val pSharedPref = context.getSharedPreferences(PACKAGE_NAME, Context.MODE_PRIVATE)

        try {
            if (pSharedPref != null) {
                val jsonString = pSharedPref.getString(key, "[]")
                val arrayList = jsonString?.let { getArrayListFromGSON<String>(it) }
                if (arrayList != null && arrayList.size > 0) {
                    outputMap.addAll(arrayList)
                }

            }
        } catch (e: Exception) {
            e.printStackTrace()
            return HashSet()
        }

        return outputMap
    }


    fun getSplitArray(context: Context): Array<String>? {
        var packages: Array<String>? = null
        val strings: Set<String> = loadSet(context, KEY_SPLIT_TUNNELING_PACKAGES)
        if (strings.isNotEmpty()) {
            packages = strings.toTypedArray()

        }
        return packages
    }


    @Throws(UnsupportedEncodingException::class)
    fun getParamsStrings(params: Map<String, String>): String {
        val stringBuilder = StringBuilder()
        var firstIterate = true
        for (key in params.keys) {
            stringBuilder.append(if (firstIterate) "?" else "&").append(key).append("=")
                .append(URLEncoder.encode(params[key], "UTF-8"))
            firstIterate = false
        }
        return stringBuilder.toString()
    }


    enum class SORT {
        BY_ALPHABETICALLY,
        BY_PING
    }

    fun dpFromPx(context: Context, px: Float): Float {
        return px / context.resources.displayMetrics.density
    }

    fun pxFromDp(context: Context, dp: Float): Float {
        return dp * context.resources.displayMetrics.density
    }

    fun <T> printJSON(TAG: String, `object`: Any, classOfT: Class<T>) {
        val gson = Gson()
        val jsonStr = gson.toJson(`object`, classOfT)
        Log.i(TAG, jsonStr)
    }

    fun <T> getJSON(`object`: Any?): String {
        val gson = Gson()
        return gson.toJson(`object`)
    }

    fun <T> getJSON(`object`: Any, classOfT: Class<T>): String {
        val gson = Gson()
        return gson.toJson(`object`, classOfT)
    }

    fun <T> printJSON(TAG: String, `object`: Any) {
        val gson = Gson()
        val jsonStr = gson.toJson(`object`)
        Log.i(TAG, jsonStr)
    }

    fun <T> getObjectFromGSON(`object`: String, classOfT: Class<T>): T? {
        val gson = Gson()
        try {
            return gson.fromJson(`object`, classOfT)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return null
    }

    @TargetApi(Build.VERSION_CODES.KITKAT)
    fun <T> getArrayListFromGSON(`object`: String): ArrayList<T>? {
        try {
            val stream = ByteArrayInputStream(`object`.toByteArray(StandardCharsets.UTF_8))
            val br = BufferedReader(InputStreamReader(stream))
            val gson = Gson()
            return gson.fromJson<ArrayList<T>>(br, object : TypeToken<ArrayList<T>>() {

            }.type)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return null
    }

    fun removedSharePreference(context: Context) {
        try {
            val sp = context.applicationContext.getSharedPreferences(
                PACKAGE_NAME,
                Context.MODE_PRIVATE
            )
            val editor = sp.edit()
            editor.clear()
            editor.apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    fun saveData(context: Context, key: String, value: String) {
        try {
            val sp = context.applicationContext.getSharedPreferences(
                PACKAGE_NAME,
                Context.MODE_PRIVATE
            )
            sp.edit().putString(key, value).apply()
        } catch (e: Exception) {

        }
    }

    fun saveDataSecure(context: Context, key: String, value: String) {
        val preferences = SecurePreferences(context, PACKAGE_NAME, StringsValues.getSalt(), false)
        preferences.put(key, value)
    }


    fun saveBoolean(context: Context, key: String, value: Boolean) {
        val sp = context.applicationContext.getSharedPreferences(
            PACKAGE_NAME,
            Context.MODE_PRIVATE
        )
        sp.edit().putBoolean(key, value).apply()
    }

    fun saveInt(context: Context, key: String, value: Int) {
        val sp = context.applicationContext.getSharedPreferences(
            PACKAGE_NAME,
            Context.MODE_PRIVATE
        )
        sp.edit().putInt(key, value).apply()
    }

    fun saveLong(context: Context, key: String, value: Long) {
        val sp = context.applicationContext.getSharedPreferences(
            PACKAGE_NAME,
            Context.MODE_PRIVATE
        )
        sp.edit().putLong(key, value).apply()
    }

    fun getSavedLong(context: Context, key: String): Long {
        val sp = context.applicationContext.getSharedPreferences(PACKAGE_NAME, Context.MODE_PRIVATE)
        return sp.getLong(key, -1)
    }

    fun getSavedInt(context: Context, key: String): Int {
        val sp = context.applicationContext.getSharedPreferences(PACKAGE_NAME, Context.MODE_PRIVATE)
        return sp.getInt(key, -1)
    }

    fun getSavedIntDefaultValueOne(context: Context, key: String): Int {
        val sp = context.applicationContext.getSharedPreferences(
            PACKAGE_NAME,
            Context.MODE_PRIVATE
        )
        return sp.getInt(key, 1)
    }

    fun getSaveData(context: Context, key: String): String? {
        try {
            val sp = context.applicationContext.getSharedPreferences(
                PACKAGE_NAME,
                Context.MODE_PRIVATE
            )
            return sp.getString(key, null)
        } catch (e: Exception) {
            return ""
        }

    }

    fun getSecureSaveData(context: Context, key: String): String {
        val preferences = SecurePreferences(context, PACKAGE_NAME, StringsValues.getSalt(), false)
        return preferences.getString("userId")
    }

    fun getDataFromPreference(context: Context): SharedPreferences {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        printJSON<Any>(TAG, prefs.all)
        return prefs
    }

    fun getSavedBoolean(context: Context, key: String): Boolean {
        val sp = context.applicationContext.getSharedPreferences(
            PACKAGE_NAME,
            Context.MODE_PRIVATE
        )
        return sp.getBoolean(key, false)
    }

    fun getSavedBooleanDefaultTrue(context: Context, key: String): Boolean {
        val sp = context.applicationContext.getSharedPreferences(
            PACKAGE_NAME,
            Context.MODE_PRIVATE
        )
        return sp.getBoolean(key, true)
    }


    fun clearSharedPreferences(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(
            PACKAGE_NAME,
            Context.MODE_PRIVATE
        )
        sp.edit().clear().apply()
    }

    fun hideKeyboard(context: Context, view: View) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun showKeyboard(context: Context, editText: EditText) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(editText, 0)
        editText.requestFocus()
    }

    fun isValidEmail(email: String): Boolean {
        val expression = "^[\\w\\.-]+@([\\w\\-]+\\.)+[A-Z]{2,4}$"
        val pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(email)
        return matcher.matches()
    }

    fun toast(context: Context?, text: String) {
        if (context != null) {
            val toast = Toast.makeText(context, text, Toast.LENGTH_LONG)
            //toast.setGravity(Gravity.BOTTOM, 0, 0);
            toast.show()
        }


    }

    fun isValidUserName(username: String, context: Context): Boolean {
        val expression = "^[0-9a-zA-Z]+$"
        val pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(username)
        return matcher.matches()
    }

    fun hasLollipop(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP
    }

    fun underlineWidgetWithText(widget: TextView, text: String) {
        val content = SpannableString(text)
        content.setSpan(UnderlineSpan(), 0, content.length, 0)
        widget.text = content
    }

    @Throws(UnsupportedEncodingException::class)
    fun getParams(params: Map<String, String>): String {
        val stringBuilder = StringBuilder()
        var firstIterate = true
        for (key in params.keys) {
            stringBuilder.append(if (firstIterate) "?" else "&").append(key).append("=")
                .append(URLEncoder.encode(params[key], "UTF-8"))
            firstIterate = false
        }
        return stringBuilder.toString()
    }

    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context?): String {
        if (context != null)
            return Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            )

        return ""
    }

    fun timeDiff(startDate: String, endDate: String): Boolean {
        val simpleDateFormat = SimpleDateFormat("dd/M/yyyy hh:mm:ss", Locale.ENGLISH)
        var date1: Date? = null
        var date2: Date? = null

        try {
            date1 = simpleDateFormat.parse(startDate)
            date2 = simpleDateFormat.parse(endDate)
        } catch (e: Exception) {
            e.printStackTrace()
        }


        //milliseconds
        var different = date2!!.time - date1!!.time
        val secondsInMilli: Long = 1000
        val minutesInMilli = secondsInMilli * 60
        val hoursInMilli = minutesInMilli * 60
        val daysInMilli = hoursInMilli * 24

        val elapsedDays = different / daysInMilli
        different %= daysInMilli

        val elapsedHours = different / hoursInMilli
        different %= hoursInMilli

        val elapsedMinutes = different / minutesInMilli
        different %= minutesInMilli

        val elapsedSeconds = different / secondsInMilli

        return if (elapsedDays > 0) {
            true
        } else if (elapsedHours > 0) {
            true
        } else
            elapsedMinutes > 30

    }

    fun getData(unixTime: Long, formate: String): String {

        val date = Date(unixTime)
        val sdf = SimpleDateFormat(formate)
        return sdf.format(date)
    }


    fun getFileFromAssets(context: Context, filePath: String, fileName: String): File? {
        var `is`: InputStream? = null
        var outfile: File? = null
        try {
            `is` = context.assets.open(filePath)
        } catch (e: IOException) {
            e.printStackTrace()
        }

        try {
            outfile = File(context.filesDir, fileName)
            //outfile.getParentFile().mkdirs();
            outfile.createNewFile()
            if (`is` == null)
                throw RuntimeException("Stream is null")
            else {
                val out = FileOutputStream(outfile)
                val buf = ByteArray(1028)
                do {
                    val numRead = `is`.read(buf)
                    if (numRead <= 0)
                        break
                    out.write(buf, 0, numRead)
                } while (true)

                `is`.close()
                out.close()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return outfile
    }

    fun getStringFromAssetsFile(context: Context, filePath: String): String? {
        var `is`: InputStream? = null
        try {
            `is` = context.assets.open(filePath)
            return convertStreamToString(`is`)
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return null


    }

    private fun createFileFromInputStream(inputStream: InputStream, fileName: String): File? {

        try {
            val f = File(fileName)
            val outputStream = FileOutputStream(f)
            val buffer = ByteArray(1024)
            val length = inputStream.read(buffer)
            while (length > 0) {
                outputStream.write(buffer, 0, length)
            }

            outputStream.close()
            inputStream.close()

            return f
        } catch (e: IOException) {
            //Logging exception
        }

        return null
    }

    @Throws(Exception::class)
    fun convertStreamToString(`is`: InputStream): String {
        val reader = BufferedReader(InputStreamReader(`is`))
        val sb = StringBuilder()
        val line: String? = reader.readLine()
        while (line != null) {
            sb.append(line).append("\n")
        }
        reader.close()
        return sb.toString()
    }

    fun getStringFromFile(filePath: String): String {
        try {
            val fl = File(filePath)
            val fin = FileInputStream(fl)
            val ret = convertStreamToString(fin)
            //Make sure you close all streams.
            fin.close()
            return ret
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return ""

    }

    fun unzip(context: Context, file: File, destinationFolderName: String): File? {
        val unZipFolder: File? = null
        var name: String? = null
        try {
            val fin = FileInputStream(file.path)
            val zin = ZipInputStream(fin)
            var ze: ZipEntry? = zin.nextEntry
            /*unZipFolder = new File(instance.getFilesDir(), destinationFolderName);
            if (!unZipFolder.exists()) {
                unZipFolder.mkdirs();
            }*/
            while (ze != null) {
                // Log.v("Decompress", "Unzipping " + ze.getName());
                if (ze.isDirectory) {
                    dirChecker(context, ze.name)
                } else {
                    name = ze.name
                    val fout = FileOutputStream(context.filesDir.path + "/" + ze.name)
                    val bytes = ByteArray(1024)
                    val length: Int = zin.read(bytes)
                    while (length >= 0) {
                        fout.write(bytes, 0, length)
                    }

                    zin.closeEntry()
                    fout.close()
                }
            }
            zin.close()
            file.delete()
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("Decompress", "unzip", e)
        }

        /* File f[] = unZipFolder.listFiles();
        for (int i = 0; i <f.length ; i++) {
           Log.e("UnZipFile",f[i].getPath());
           String  jsonString = Utilities.getStringFromFile(f[i].getPath());
            Log.e("String",jsonString);

        }*/


        return unZipFolder
    }

    fun md5(encTarget: String): String {
        var mdEnc: MessageDigest? = null
        try {
            mdEnc = MessageDigest.getInstance("MD5")
        } catch (e: NoSuchAlgorithmException) {
            println("Exception while encrypting to md5")
            e.printStackTrace()
        }
        // Encryption algorithm
        mdEnc!!.update(encTarget.toByteArray(), 0, encTarget.length)
        var md5 = BigInteger(1, mdEnc.digest()).toString(16)
        while (md5.length < 32) {
            md5 = "0$md5"
        }
        return md5
    }

    fun dirChecker(context: Context, dir: String) {
        val f = File(context.filesDir, dir)

        if (!f.isDirectory) {
            f.mkdirs()
        }
    }

    fun getResourceIdByName(activity: AppCompatActivity, isoCode: String): Int {
        try {
            return activity.resources.getIdentifier(isoCode, "drawable", activity.packageName)

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return -1
    }

    fun getDrawableByName(activity: AppCompatActivity, name: String): Drawable? {
        try {
            val resources = activity.resources
            val id = activity.resources.getIdentifier(name, "drawable", activity.packageName)
            return resources.getDrawable(id)

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return null
    }


    /*public static void dirChecker(Context instance) {
        File f = new File(instance.getFilesDir(), "all_json.json");
        if (!f.isDirectory()) {
            f.mkdirs();
        }
    }*/

    fun getAppVersion(context: Context): String {
        val manager = context.packageManager
        var info: PackageInfo? = null
        try {
            info = manager.getPackageInfo(
                PACKAGE_NAME, 0
            )
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }

        return info!!.versionName
    }


    fun share(activity: AppCompatActivity, shareText: String) {
        val sendIntent = Intent()
        sendIntent.action = Intent.ACTION_SEND
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText)
        sendIntent.type = "text/plain"
        activity.startActivity(Intent.createChooser(sendIntent, "Share PureVPN App"))
    }


    fun <T> getMap(list: Collection<T>): LinkedHashMap<String, T> {
        val map = LinkedHashMap<String, T>()
        for (el in list) {
            map[el.toString()] = el
        }
        return map
    }


    fun getWindowHeight(activity: AppCompatActivity): Int {
        val wm = activity.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = wm.defaultDisplay
        val size = Point()
        display.getSize(size)
        return size.y
    }

    fun getWindowWidth(activity: AppCompatActivity): Int {
        val wm = activity.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = wm.defaultDisplay
        val size = Point()
        display.getSize(size)
        return size.x
    }

    fun formatDouble(value: Double): String {
        val df = DecimalFormat("#.##")
        return df.format(value)

    }

    fun getModesIcon(activity: AppCompatActivity, iconId: String): String? {
        val file = File(activity.filesDir, FILE_NAME_MODES_ICON_UNZIP + "/" + iconId + ".png")
        return if (file.exists()) {
            file.absolutePath
        } else {
            null
        }
    }

    fun getImagesFromInternalStorage(
        activity: AppCompatActivity,
        path: String,
        fileExtension: String
    ): String? {
        val file = File(activity.filesDir, path + fileExtension)
        return if (file.exists()) {
            file.absolutePath
        } else {
            null
        }
    }

    fun getDirPath(context: Context): String {
        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).path + "/" + PACKAGE_NAME + "/"
        //return instance.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS).getPath() + "/" + instance.getPackageName() + "/";
    }


    fun changeLanguage(activity: AppCompatActivity, value: String) {
        try {
            val myLocale = Locale(value)
            Locale.setDefault(myLocale)
            val config = android.content.res.Configuration()
            config.locale = myLocale
            activity.baseContext.resources
                .updateConfiguration(config, activity.baseContext.resources.displayMetrics)
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }


    fun saveMap(context: Context, inputMap: HashMap<String, Boolean>) {
        val pSharedPref = context.getSharedPreferences(PACKAGE_NAME, Context.MODE_PRIVATE)
        if (pSharedPref != null) {
            val jsonObject = JSONObject(inputMap as Map<*, *>)
            val jsonString = jsonObject.toString()
            val editor = pSharedPref.edit()
            editor.remove("wifi_map").apply()
            editor.putString("wifi_map", jsonString)
            editor.apply()
        }
    }

    fun loadMap(context: Context): HashMap<String, Boolean>? {
        val outputMap = HashMap<String, Boolean>()
        val pSharedPref = context.getSharedPreferences(PACKAGE_NAME, Context.MODE_PRIVATE)
        try {
            if (pSharedPref != null) {
                val jsonString = pSharedPref.getString("wifi_map", JSONObject().toString())
                val jsonObject = JSONObject(jsonString)
                val keysItr = jsonObject.keys()
                while (keysItr.hasNext()) {
                    val key = keysItr.next()
                    val value = jsonObject.get(key) as Boolean
                    outputMap[key] = value
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }

        return outputMap
    }

    fun <T> saveHashMap(context: Context, key_map: String, inputMap: HashMap<String, T>) {
        val pSharedPref = context.getSharedPreferences(PACKAGE_NAME, Context.MODE_PRIVATE)
        if (pSharedPref != null) {
            val jsonString = getJSON<Any>(inputMap)
            val editor = pSharedPref.edit()
            editor.remove(key_map).apply()
            editor.putString(key_map, jsonString)
            editor.apply()
        }
    }

    fun <T> loadHashMap(
        context: Context,
        key_map: String,
        classOfT: Class<Any>
    ): HashMap<String, Any>? {
        val outputMap = HashMap<String, Any>()
        val pSharedPref = context.getSharedPreferences(PACKAGE_NAME, Context.MODE_PRIVATE)
        try {
            if (pSharedPref != null) {
                val jsonString = pSharedPref.getString(key_map, JSONObject().toString())
                val jsonObject = JSONObject(jsonString)
                val keysItr = jsonObject.keys()
                while (keysItr.hasNext()) {
                    val key = keysItr.next()
                    val value = getObjectFromGSON(jsonObject.get(key).toString(), classOfT)
                    if (value != null)
                        outputMap[key] = value
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }

        return outputMap
    }


    fun isAppVersionChanged(context: Context): Boolean {
        val versionCode = getSavedInt(context, APP_VERSION_CODE)
        return versionCode <= 0 || versionCode != VERSION_CODE

    }

    enum class ConnectionType
    private constructor(val value: String) {
        BY_COUNTRY("Country"),
        NONE("NONE"),
        BY_CHANNELS("Country")
    }

    open fun internetConnectivityAvailable(
        context: Context,
        connectivityListener: ConnectivityListener
    ) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetworkInfo = connectivityManager.activeNetworkInfo
        if (activeNetworkInfo != null && activeNetworkInfo.isConnected) {
            connectivityListener.onConnected()
        } else {
            connectivityListener.onDisconnected()
        }
    }

//    fun internetConnectivityAvailable(duration: Int, connectivityListener: ConnectivityListener) {
//        @SuppressLint("HandlerLeak")
//        val h1 = @SuppressLint("HandlerLeak")
//        object : Handler() {
//            override fun handleMessage(msg: Message) {
//                if (msg.what != 1) { //not connected
//                    isNetworkAvailable("http://appleiphonecell.com", object : Handler() {
//                        override fun handleMessage(msg: Message) {
//                            if (msg.what != 1) {
//                                isNetworkAvailable("http://google.com", object : Handler() {
//                                    override fun handleMessage(msg: Message) {
//                                        if (msg.what != 1) { // code if not connected
//                                            Timber.d("handleMessage() called with: not connected")
//                                            connectivityListener.onDisconnected()
//                                        } else { // code if connected
//                                            connectivityListener.onConnected()
//                                            Timber.d("handleMessage() called with: connected")
//                                        }
//                                    }
//                                }, duration)// code
//                                Timber.d("handleMessage() called with: not connected")
//                            } else { // code if connected
//                                connectivityListener.onConnected()
//                                Timber.d("handleMessage() called with: connected")
//                            }
//                        }
//                    }, duration)
//                    Timber.d("handleMessage() called with: not connected")
//                } else { // connected
//                    connectivityListener.onConnected()
//                    Timber.d("handleMessage() called with: connected")
//
//                }
//            }
//        }
//        isNetworkAvailable("http://captive.apple.com", h1, duration)
//    }


    private fun callConnectivityConnected(connectivityListenerHashMap: HashMap<String, ConnectivityListener>) {
        if (connectivityListenerHashMap.size > 0)
            for (key in connectivityListenerHashMap.keys) {
                connectivityListenerHashMap[key]?.onConnected()
            }
    }

    private fun callConnectivityDisconnected(connectivityListenerHashMap: HashMap<String, ConnectivityListener>) {
        if (connectivityListenerHashMap.size > 0)
            for (key in connectivityListenerHashMap.keys) {
                connectivityListenerHashMap[key]?.onDisconnected()
            }
    }

    internal fun isNetworkAvailable(host: String, handler: Handler, timeout: Int) {
        // ask fo message '0' (not connected) or '1' (connected) on 'handler'
        // the answer must be send before before within the 'timeout' (in milliseconds)

        object : Thread() {
            private var responded = false

            override fun run() {
                // set 'responded' to TRUE if is able to connect with google mobile (responds fast)
                object : Thread() {
                    override fun run() {

                        val requestForTest = HttpGet(host)
                        try {
                            DefaultHttpClient().execute(requestForTest) // can last...
                            responded = true
                        } catch (e: Exception) {
                            e.printStackTrace()
                            responded = false
                        }

                    }
                }.start()

                try {
                    var waited = 0
                    while (!responded && waited < timeout) {
                        Thread.sleep(100)
                        if (!responded) {
                            waited += 100
                        }
                    }
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                } // do nothing
                finally {
                    if (!responded) {
                        handler.sendEmptyMessage(0)
                    } else {
                        handler.sendEmptyMessage(1)
                    }
                }
            }
        }.start()
    }


    fun loadJSONFromAsset(context: Context, filenameWithExtension: String): String? {
        var json: String? = null
        try {
            val `is` = context.assets.open(filenameWithExtension)
            val size = `is`.available()
            val buffer = ByteArray(size)
            `is`.read(buffer)
            `is`.close()
            val charset: Charset = Charsets.UTF_8
            json = String(buffer, charset)
        } catch (ex: IOException) {

            ex.printStackTrace()
            return null
        }

        return json
    }


    fun getBitmapFromBase64(base64: String): Bitmap {
        val decodedString: ByteArray = Base64.decode(base64, Base64.NO_WRAP)
        Timber.e("decodeStringLength: ${decodedString.size}")
        val bitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
        return bitmap
    }

    fun getImageIcon(context: Context, code: String, base64: String): Bitmap? {
        val bitmap: Bitmap
        if (base64 != "") {
            val options = BitmapFactory.Options()
            options.outMimeType = "image/png"  //this could be image/jpeg, image/png, etc
            val file = File(context.filesDir, "$code.png")
            if (!file.exists()) {
                val htmlBase64 = Html.fromHtml(base64).toString()
                val image_data = Base64.decode(htmlBase64, Base64.DEFAULT)
                bitmap = BitmapFactory.decodeByteArray(image_data, 0, image_data.size, options)
                var fileOutputStream: OutputStream? = null
                fileOutputStream = FileOutputStream(file)
                bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    fileOutputStream
                ) // saving the Bitmap to a file compressed as a JPEG with 85% compression rate
                fileOutputStream.flush()// Not really required
                fileOutputStream.close()// do not forget to close the stream
            } else {
                bitmap = BitmapFactory.decodeFile(file.path, options)
            }
            return bitmap
        } else {
            bitmap = BitmapFactory.decodeResource(
                context.resources,
                R.drawable.no_image
            )
        }

        return bitmap
    }

    fun getDeviceType(): String {
        val isAmazonDevice = Build.MANUFACTURER.equals("amazon", ignoreCase = true)
        return if (isAmazonDevice) {
            "android_tv_amazon"
        } else {
            "android_tv"
        }

    }

    fun getResourceId(activity: Activity, isoCode: String): Int {
        try {
            return activity.resources.getIdentifier(isoCode, "drawable", activity.packageName)
        } catch (e: Throwable) {
            e.printStackTrace()
        }

        return -1
    }

    fun getFontsAssets(assetManager: AssetManager, fontName: String): Typeface? {
        return Typeface.createFromAsset(assetManager, "fonts/${fontName}.ttf");
    }

}
