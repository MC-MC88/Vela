package com.mc88.vela.system

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File

object NavImages {
    fun file(context: Context, key: String): File = File(context.filesDir, "nav_$key.png")

    fun save(context: Context, key: String, uri: Uri): Boolean = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val options = BitmapFactory.Options().apply {
            inSampleSize = maxOf(1, minOf(bounds.outWidth, bounds.outHeight) / 320)
        }
        val source = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: return@runCatching false
        val side = minOf(source.width, source.height)
        val square = Bitmap.createBitmap(source, (source.width - side) / 2, (source.height - side) / 2, side, side)
        file(context, key).outputStream().use {
            Bitmap.createScaledBitmap(square, 160, 160, true).compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        true
    }.getOrDefault(false)
}
