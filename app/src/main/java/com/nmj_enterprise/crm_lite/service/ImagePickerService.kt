package com.nmj_enterprise.crm_lite.service

import android.app.Activity
import android.content.ContentResolver
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.util.Base64
import java.io.ByteArrayOutputStream

class ImagePickerService {
    fun pickImage(activity: Activity) {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        activity.startActivityForResult(intent, 1001)
    }

    fun handleImageResult(
        contentResolver: ContentResolver,
        data: Intent?,
        maxWidth: Int = 800,
        maxHeight: Int = 800,
        quality: Int = 80
    ): Pair<Bitmap, String>? {
        val uri = data?.data ?: return null
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri))
        } else {
            MediaStore.Images.Media.getBitmap(contentResolver, uri)
        }

        val compressedBitmap = compressBitmap(bitmap, maxWidth, maxHeight, quality)
        val base64String = convertToBase64(compressedBitmap)
        return Pair(compressedBitmap, base64String)
    }

    private fun compressBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int, quality: Int): Bitmap {
        val aspectRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
        val width = if (aspectRatio > 1) maxWidth else (maxHeight * aspectRatio).toInt()
        val height = if (aspectRatio > 1) (maxWidth / aspectRatio).toInt() else maxHeight

        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, width, height, true)

        val outputStream = ByteArrayOutputStream()
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        return resizedBitmap
    }

    private fun convertToBase64(bitmap: Bitmap): String {
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, output)
        val byteArray = output.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    fun loadImageFromBase64(base64String: String): Bitmap? {
        return try {
            val decodedBytes = Base64.decode(base64String.substringAfter(","), Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: IllegalArgumentException) {
            null // Handle invalid Base64 strings
        }
    }
}