package com.datalayermodule.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.text.Html
import android.util.Base64
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

open class BitmapCreator {

    fun getBitmapFromBase64(base64: String): Bitmap {
        val decodedString: ByteArray = Base64.decode(base64, Base64.NO_WRAP)
        val bitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
        return bitmap
    }

    fun getImageIcon(context: Context, code: String, base64: String): Bitmap? {
        var bitmap: Bitmap

        if (base64 != "") {
            try {
                val options = BitmapFactory.Options()
                options.outMimeType = "image/png"  //this could be image/jpeg, image/png, etc
                val file = File(context.filesDir, "$code.png")
                if (!file.exists()) {
                    val htmlBase64 = Html.fromHtml(base64).toString()
                    val imageData = Base64.decode(htmlBase64, Base64.DEFAULT)
                    bitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.size, options)
                    var fileOutputStream: OutputStream? = null
                    fileOutputStream = FileOutputStream(file)
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream) // saving the Bitmap to a file compressed as a JPEG with 85% compression rate
                    fileOutputStream.flush()// Not really required
                    fileOutputStream.close()// do not forget to close the stream
                } else {
                    bitmap = BitmapFactory.decodeFile(file.path, options)
                }
                return bitmap
            }catch (e:Exception){
                bitmap = BitmapFactory.decodeResource(context.resources,
                        android.R.drawable.ic_menu_report_image)
                return bitmap
            }
        } else {
            bitmap = BitmapFactory.decodeResource(context.resources,
                    android.R.drawable.ic_menu_report_image)
        }

        return bitmap
    }
}