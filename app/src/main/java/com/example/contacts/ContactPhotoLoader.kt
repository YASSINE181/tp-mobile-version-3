package com.example.contacts

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.ImageView
import androidx.core.net.toUri
import java.io.FileNotFoundException
import java.io.IOException

object ContactPhotoLoader {
    fun load(imageView: ImageView, photoUri: String?) {
        imageView.setImageResource(R.drawable.avatar_one)
        if (photoUri.isNullOrBlank()) return

        try {
            val uri = photoUri.toUri()
            if (uri.scheme == "android.resource") {
                imageView.setImageURI(uri)
                return
            }

            val resolver = imageView.context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val options = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, 256, 256)
            }
            val bitmap: Bitmap? = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            }
            if (bitmap != null) imageView.setImageBitmap(bitmap)
        } catch (_: SecurityException) {
            imageView.setImageResource(R.drawable.avatar_one)
        } catch (_: FileNotFoundException) {
            imageView.setImageResource(R.drawable.avatar_one)
        } catch (_: IOException) {
            imageView.setImageResource(R.drawable.avatar_one)
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var sampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / sampleSize >= reqHeight && halfWidth / sampleSize >= reqWidth) {
                sampleSize *= 2
            }
        }
        return sampleSize
    }
}
