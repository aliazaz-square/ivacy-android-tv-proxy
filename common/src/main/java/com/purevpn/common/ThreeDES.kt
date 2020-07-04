package com.purevpn.common

import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Created by MONAT on 7/23/2015.
 */
class ThreeDES {

    @Throws(Exception::class)
    fun encryptString(message: String, seckey: String): String {
        val encData = encrypt(message, seckey)

        return Base64.encodeToString(encData, Base64.DEFAULT)
    }

    @Throws(Exception::class)
    fun decryptString(message: String, seckey: String): String {
        val encData = Base64.decode(message, Base64.DEFAULT)

        return decrypt(encData, seckey)
    }

    @Throws(Exception::class)
    private fun encrypt(message: String, seckey: String): ByteArray {
        val md = MessageDigest.getInstance("md5")
        val digestOfPassword = md.digest(seckey.toByteArray(charset("utf-8")))
        val keyBytes = acopyof(digestOfPassword, 24)
        var j = 0
        var k = 16
        while (j < 8) {
            keyBytes[k++] = keyBytes[j++]
        }

        val key = SecretKeySpec(keyBytes, "DESede")
        val iv = IvParameterSpec(ByteArray(8))
        val cipher = Cipher.getInstance("DESede/CBC/PKCS7Padding")
        cipher.init(Cipher.ENCRYPT_MODE, key, iv)

        val plainTextBytes = message.toByteArray(charset("utf-8"))

        return cipher.doFinal(plainTextBytes)
    }

    @Throws(Exception::class)
    private fun decrypt(message: ByteArray, seckey: String): String {
        val md = MessageDigest.getInstance("md5")
        val digestOfPassword = md.digest(seckey.toByteArray(charset("utf-8")))
        val keyBytes = acopyof(digestOfPassword, 24)
        var j = 0
        var k = 16
        while (j < 8) {
            keyBytes[k++] = keyBytes[j++]
        }

        val key = SecretKeySpec(keyBytes, "DESede")
        val iv = IvParameterSpec(ByteArray(8))
        val decipher = Cipher.getInstance("DESede/CBC/PKCS7Padding")
        decipher.init(Cipher.DECRYPT_MODE, key, iv)

        val plainText = decipher.doFinal(message)

        return String(plainText)//String(plainText, "UTF-8")
    }

    fun acopyof(orig: ByteArray, newlength: Int): ByteArray {
        val copya = ByteArray(newlength)
        for (i in orig.indices) {
            copya[i] = orig[i]
        }
        for (i in orig.size until newlength) {
            copya[i] = 0x0
        }
        return copya
    }

}
