package com.ivacy.core.helper

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.ConnectivityManager
import android.provider.Settings
import android.text.TextUtils
import com.google.gson.Gson
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.ivacy.core.helper.Constants.AF_CONVERSION_DATA
import com.ivacy.core.helper.Constants.AppsFlyerCD
import com.ivacy.core.helper.Constants.DATE_TIME_FORMAT
import com.ivacy.core.helper.Constants.IVACY_LAST_SUCCESS_URL
import com.ivacy.core.model.Resource
import com.squareup.moshi.Moshi
import org.json.JSONObject
import java.lang.IllegalArgumentException
import java.lang.StringBuilder
import java.lang.reflect.ParameterizedType
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


object Utilities {
    fun <T> mapModel(t: T, response: String, type: ParameterizedType): Resource<T> {
        return try {
            val moshi = Moshi.Builder().build()
            val adapter = moshi.adapter<T>(type)
            val fromJson = adapter.fromJson(response)
            if (fromJson != null) {
                Resource.Success(fromJson)
            } else {
                Resource.Error(java.lang.Exception("Something went wrong"))
            }

        } catch (e: Exception) {
            Resource.Error(e)
        }

    }

    fun <T> getObjectFromMoshi(response: String, classOfT: Class<T>): T? {
        val moshi = Moshi.Builder().build()
        val jsonAdapter = moshi.adapter(classOfT)
        return try {
            jsonAdapter.fromJson(response)
        } catch (e: java.lang.Exception) {
            null
        }
    }


    fun getSaveData(context: Context, key: String): String? {
        return try {
            val sp = context.applicationContext.getSharedPreferences(
                context.packageName,
                Context.MODE_PRIVATE
            )
            sp.getString(key, null)
        } catch (e: java.lang.Exception) {
            null
        }
    }

    fun getSavedBoolean(context: Context, key: String?): Boolean {
        val sp = context.applicationContext.getSharedPreferences(
            context.packageName,
            Context.MODE_PRIVATE
        )
        return sp.getBoolean(key, false)
    }

    fun saveData(context: Context, key: String?, value: String?) {
        try {
            val sp = context.applicationContext.getSharedPreferences(
                context.packageName,
                Context.MODE_PRIVATE
            )
            sp.edit().putString(key, value).apply()
        } catch (e: java.lang.Exception) {
            null
        }
    }

    fun saveBoolean(context: Context, key: String?, value: Boolean) {
        val sp = context.applicationContext.getSharedPreferences(
            context.packageName,
            Context.MODE_PRIVATE
        )
        sp.edit().putBoolean(key, value).apply()
    }

    fun getCurrentAppTime(): String? {
        val c = Calendar.getInstance()
        val sdf =
            SimpleDateFormat(DATE_TIME_FORMAT, Locale.US)
        return sdf.format(c.time)
    }


    fun <T> getJSON(objectData: T): String {
        return Gson().toJson(objectData)
    }

    fun getDeviceType(): String {
        return "android"
    }

    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }

    fun getDateTime(): String {
        val date = Calendar.getInstance().time
        val sdf = SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.US)
        return sdf.format(date)
    }

    fun getSignature(dateTime: String): String {
        return md5(dateTime + StringValuesHelper().getSignatureSalt())
    }

    fun getPE(dateTime: String): String {
        return md5(dateTime + StringValuesHelper().getPESalt() + "1")
    }

    fun getToken(clientId: String?): String {
        return md5(clientId + StringValuesHelper().getSignatureSalt())
    }

    fun getLocale(): String {
        return "en"
    }

    fun md5(s: String): String {
        try {
            // Create MD5 Hash
            val digest = MessageDigest.getInstance("MD5")
            digest.update(s.toByteArray())
            val messageDigest = digest.digest()

            // Create Hex String
            val hexString = StringBuilder()
            for (aMessageDigest in messageDigest) {
                var h = Integer.toHexString(0xFF and aMessageDigest.toInt())
                while (h.length < 2) h = "0$h"
                hexString.append(h)
            }
            return hexString.toString()
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
        return ""
    }

    fun getAppVersion(context: Context): String {
        val manager = context.packageManager
        var info: PackageInfo? = null
        try {
            info = manager.getPackageInfo(
                context.packageName, 0
            )
            return info.versionName
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        return ""
    }

    fun getDomainUrl(context: Context): String {
        return getSaveData(context, IVACY_LAST_SUCCESS_URL) ?: ApiUrls.base_url
    }

    fun getAppsFlyerExtras(context: Context): String {
        var appsFlyerCDJson = ""
        try {
            //HashMap<String, String> appsFlyerCD = new HashMap<>();
            val appsFlyerCD = JSONObject(
                getSaveData(
                    context,
                    AppsFlyerCD
                ) ?: ""
            )
            //Log.e("appsFlyerCD", appsFlyerCD.toString());
            val extraDataAF = JSONObject()
            extraDataAF.put(AF_CONVERSION_DATA, appsFlyerCD)
            appsFlyerCDJson = extraDataAF.toString()
            //Log.e("appsFlyerCDJson", appsFlyerCDJson);
        } catch (ex: java.lang.Exception) {
            return ""
        }
        return appsFlyerCDJson
    }

    fun getRetryDomainUrl(
        baseUrl: String,
        context: Context,
        retry: ArrayList<Boolean>
    ): String {
        if (!TextUtils.isEmpty(getSaveData(context, IVACY_LAST_SUCCESS_URL))) {
            if (getSaveData(context, IVACY_LAST_SUCCESS_URL) == baseUrl) {
                if (baseUrl != ApiUrls.base_url && baseUrl != ApiUrls.secondary_base_url) {
                    retry[0] = true
                }
            }
        }

        if (baseUrl != ApiUrls.base_url) {
            return ApiUrls.base_url
        } else if (baseUrl != ApiUrls.secondary_base_url) {
            return ApiUrls.secondary_base_url
        }
        return baseUrl
    }

    @Throws(WriterException::class)
    fun textToImageEncode(value: String?): Bitmap? {

        val bitMatrix: BitMatrix? = try {
            MultiFormatWriter().encode(
                value,
                BarcodeFormat.QR_CODE,
                500, 500, null
            )
        } catch (ex: IllegalArgumentException) {
            return null
        }
        if (bitMatrix != null) {
            val bitMatrixWidth: Int = bitMatrix.width
            val bitMatrixHeight: Int = bitMatrix.height
            val pixels = IntArray(bitMatrixWidth * bitMatrixHeight)
            for (y in 0 until bitMatrixHeight) {
                val offset = y * bitMatrixWidth
                for (x in 0 until bitMatrixWidth) {
                    pixels[offset + x] = if (bitMatrix.get(x, y)) Color.parseColor("#000000")
                    else Color.parseColor("#FFFFFF")
                }
            }
            val bitmap =
                Bitmap.createBitmap(bitMatrixWidth, bitMatrixHeight, Bitmap.Config.ARGB_4444)
            bitmap.setPixels(pixels, 0, 500, 0, 0, bitMatrixWidth, bitMatrixHeight)
            return bitmap
        }
        return null
    }

    fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return cm.activeNetworkInfo != null
    }
    fun connection(context: Context): Boolean {
        val connection = ConnectivityHelper(context)
        return connection.isConnectingToInternet()
    }


}