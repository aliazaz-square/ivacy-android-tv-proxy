package com.ivacy.core.helper

import android.util.Base64
import org.bouncycastle.crypto.DataLengthException
import org.bouncycastle.crypto.InvalidCipherTextException
import org.bouncycastle.crypto.engines.AESEngine
import org.bouncycastle.crypto.modes.GCMBlockCipher
import org.bouncycastle.crypto.params.AEADParameters
import org.bouncycastle.crypto.params.KeyParameter
import java.io.UnsupportedEncodingException
import java.lang.IllegalArgumentException
import java.lang.IllegalStateException
import java.lang.StringBuilder
import java.nio.charset.Charset
import java.security.SecureRandom

object GcmCryptoHelper {
    private val SECURE_RANDOM = SecureRandom()

    // Pre-configured Encryption Parameters
    var nonceBitSize = 128
    var macBitSize = 128
    var keyBitSize = 256

    fun newKey(): ByteArray {
        val key = ByteArray(keyBitSize / 8)
        SECURE_RANDOM.nextBytes(key)
        return key
    }

    fun newIv(): ByteArray {
        val iv = ByteArray(nonceBitSize / 8)
        SECURE_RANDOM.nextBytes(iv)
        return iv
    }

    fun hexToByte(hexStr: String): ByteArray {
        val len = hexStr.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(hexStr[i], 16) shl 4)
                    + Character.digit(hexStr[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }

    fun toHex(data: ByteArray): String {
        val builder = StringBuilder()
        for (b in data) {
            builder.append(Integer.toString(b.toInt(), 16))
        }
        return builder.toString()
    }

    fun encrypt(plainText: String, key: ByteArray, iv: ByteArray?): String {
        var sR = ""
        try {
            val plainBytes = plainText.toByteArray(charset("UTF-8"))
            val cipher = GCMBlockCipher(AESEngine())
            val parameters = AEADParameters(KeyParameter(key), macBitSize, iv, null)
            cipher.init(true, parameters)
            val encryptedBytes = ByteArray(cipher.getOutputSize(plainBytes.size))
            val retLen: Int = cipher.processBytes(plainBytes, 0, plainBytes.size, encryptedBytes, 0)
            cipher.doFinal(encryptedBytes, retLen)
            sR = Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
        } catch (ex: UnsupportedEncodingException) {
            println(ex.message)
        } catch (ex: IllegalArgumentException) {
            println(ex.message)
        } catch (ex: IllegalStateException) {
            println(ex.message)
        } catch (ex: DataLengthException) {
            println(ex.message)
        } catch (ex: InvalidCipherTextException) {
            println(ex.message)
        }
        return sR
    }

    fun decrypt(encryptedText: String, key: ByteArray?, iv: ByteArray?): String {
        var sR = ""
        try {
            val encryptedBytes = Base64.decode(encryptedText, Base64.DEFAULT)
            val cipher = GCMBlockCipher(AESEngine())
            val parameters = AEADParameters(KeyParameter(key), macBitSize, iv, null)
            cipher.init(false, parameters)
            val plainBytes = ByteArray(cipher.getOutputSize(encryptedBytes.size))
            val retLen: Int =
                cipher.processBytes(encryptedBytes, 0, encryptedBytes.size, plainBytes, 0)
            cipher.doFinal(plainBytes, retLen)
            sR = String(plainBytes, Charset.forName("UTF-8"))
        } catch (ex: IllegalArgumentException) {
            println(ex.message)
        } catch (ex: IllegalStateException) {
            println(ex.message)
        } catch (ex: DataLengthException) {
            println(ex.message)
        } catch (ex: InvalidCipherTextException) {
            println(ex.message)
        }
        return sR
    }
}