package com.example.disasterreliefmanagementsystem.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import java.io.OutputStream

fun saveBitmapToUri(context: Context, bitmap: Bitmap): Uri? {
    val imageUri: Uri? = context.contentResolver.insert(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "incident_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        }
    )
    imageUri?.let { uri ->
        val outputStream: OutputStream? = context.contentResolver.openOutputStream(uri)
        outputStream.use { out ->
            if (out != null) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            }
        }
    }
    return imageUri
}
