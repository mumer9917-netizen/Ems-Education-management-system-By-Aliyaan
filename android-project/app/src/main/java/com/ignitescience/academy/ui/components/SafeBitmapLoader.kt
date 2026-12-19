package com.ignitescience.academy.ui.components

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File

object SafeBitmapLoader {

    fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    fun decodeSampledBitmapFromResource(
        res: Resources,
        @DrawableRes resId: Int,
        reqWidth: Int = 384,
        reqHeight: Int = 384
    ): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(res, resId, bounds)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds, reqWidth, reqHeight)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeResource(res, resId, opts)
        }.getOrNull()
    }

    fun decodeSampledBitmapFromFile(
        path: String?,
        reqWidth: Int = 384,
        reqHeight: Int = 384
    ): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds, reqWidth, reqHeight)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(path, opts)
        }.getOrNull()
    }
}

@Composable
fun rememberSafeResourceBitmap(
    @DrawableRes resId: Int,
    maxSizePx: Int = 384
): Bitmap? {
    val resources = LocalContext.current.resources
    return remember(resId, maxSizePx) {
        SafeBitmapLoader.decodeSampledBitmapFromResource(resources, resId, maxSizePx, maxSizePx)
    }
}

@Composable
fun rememberSafeFileBitmap(
    path: String?,
    maxSizePx: Int = 384
): Bitmap? {
    return remember(path, maxSizePx) {
        SafeBitmapLoader.decodeSampledBitmapFromFile(path, maxSizePx, maxSizePx)
    }
}
