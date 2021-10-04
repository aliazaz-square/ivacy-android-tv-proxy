package com.ivacy.core.helper

import android.util.Base64
import java.lang.Exception
import java.security.NoSuchAlgorithmException
import javax.crypto.Cipher
import javax.crypto.NoSuchPaddingException
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

class CryptoHelper(var secretKey: String) {

    private var ivspec: IvParameterSpec? = null
    private var keyspec: SecretKeySpec? = null
    private var cipher: Cipher? = null

    private fun cryptoInit() {
        ivspec = IvParameterSpec(secretKey.toByteArray())
        keyspec = SecretKeySpec(secretKey.toByteArray(), "AES")
        try {
            cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        } catch (e: NoSuchAlgorithmException) {
           throw e
        } catch (e: NoSuchPaddingException) {
            throw e
        }
    }

    @Throws(Exception::class)
    fun encrypt(valueToEncrypt: String?): String? {
        cryptoInit()
        return Base64.encodeToString(encryptInternal(valueToEncrypt), Base64.DEFAULT)
    }

    @Throws(Exception::class)
    fun decrypt(valueToDecrypt: String?): String {
        cryptoInit()
        return decryptInternal(valueToDecrypt)?.let { String(it) }.toString()
    }

    @Throws(Exception::class)
    private fun encryptInternal(text: String?): ByteArray? {
        if (text == null || text.isEmpty()) {
            throw Exception("Empty string")
        }
        var encrypted: ByteArray? = null
        encrypted = try {
            cipher!!.init(Cipher.ENCRYPT_MODE, keyspec, ivspec)
            cipher!!.doFinal(text.toByteArray())
        } catch (e: Exception) {
            throw Exception("[encrypt] " + e.message)
        }
        return encrypted
    }

    @Throws(Exception::class)
    private fun decryptInternal(code: String?): ByteArray? {
        if (code == null || code.isEmpty()) {
            throw Exception("Empty string")
        }
        var decrypted: ByteArray? = null
        decrypted = try {
            cipher!!.init(Cipher.DECRYPT_MODE, keyspec, ivspec)
            cipher!!.doFinal(Base64.decode(code, Base64.DEFAULT))
            /*decrypted = cipher.doFinal(
                        Base64.decodeBase64(code));*/
        } catch (e: Exception) {
            throw Exception("[decrypt] " + e.message)
        }
        return decrypted
    }

}