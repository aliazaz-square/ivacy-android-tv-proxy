package com.ivacy.core.helper

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.provider.Settings
import android.text.TextUtils
import com.ivacy.core.helper.Constants.AF_CONVERSION_DATA
import com.ivacy.core.helper.Constants.AppsFlyerCD
import com.ivacy.core.helper.Constants.IVACY_LAST_SUCCESS_URL
import com.ivacy.core.model.Resource
import com.squareup.moshi.Moshi
import org.json.JSONObject
import java.lang.StringBuilder
import java.lang.reflect.ParameterizedType
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*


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

}