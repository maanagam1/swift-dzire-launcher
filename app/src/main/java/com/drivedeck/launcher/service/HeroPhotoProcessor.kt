package com.drivedeck.launcher.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Imports any user-selected gallery/USB photo into internal app storage,
 * corrects EXIF rotation, downsamples safely for 2GB+ car head units,
 * and applies the exact same feathered superellipse obsidian-blend mask
 * used by the default Swift Dzire family hero portrait.
 */
object HeroPhotoProcessor {

    private const val FILE_NAME = "custom_hero_photo.png"
    private const val TARGET_W = 760
    private const val TARGET_H = 920

    suspend fun importAndStyleHeroPhoto(context: Context, sourceUri: Uri): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appContext = context.applicationContext
                val orientation = readExifOrientation(appContext, sourceUri)
                val decoded = decodeSampledBitmap(appContext, sourceUri, maxDim = 1400)
                    ?: throw IllegalStateException("Selected photo could not be read.")

                val rotated = applyExifRotation(decoded, orientation)
                if (rotated !== decoded) decoded.recycle()

                val cropped = centerCropToTarget(rotated, TARGET_W, TARGET_H)
                if (cropped !== rotated) rotated.recycle()

                val styled = applySuperellipseFeatheredMask(cropped)
                if (styled !== cropped) cropped.recycle()

                val outFile = File(appContext.filesDir, FILE_NAME)
                FileOutputStream(outFile).use { out ->
                    styled.compress(Bitmap.CompressFormat.PNG, 96, out)
                    out.flush()
                }
                styled.recycle()
                outFile
            }
        }

    fun deleteCustomHeroPhoto(context: Context) {
        runCatching {
            val file = File(context.applicationContext.filesDir, FILE_NAME)
            if (file.exists()) file.delete()
        }
    }

    fun loadBitmap(pathOrUri: String?): Bitmap? {
        if (pathOrUri.isNullOrBlank()) return null
        return runCatching {
            val file = if (pathOrUri.startsWith("file://")) {
                File(Uri.parse(pathOrUri).path ?: return null)
            } else {
                File(pathOrUri)
            }
            if (file.exists() && file.length() > 0) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                null
            }
        }.getOrNull()
    }

    private fun readExifOrientation(context: Context, uri: Uri): Int {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    }

    private fun decodeSampledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        val rawW = bounds.outWidth
        val rawH = bounds.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        var sample = 1
        while (max(rawW / sample, rawH / sample) > maxDim) {
            sample *= 2
        }

        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)
        }
    }

    private fun applyExifRotation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun centerCropToTarget(src: Bitmap, dstW: Int, dstH: Int): Bitmap {
        val srcRatio = src.width.toFloat() / src.height.toFloat()
        val dstRatio = dstW.toFloat() / dstH.toFloat()

        val cropW: Int
        val cropH: Int
        val startX: Int
        val startY: Int

        if (srcRatio > dstRatio) {
            cropH = src.height
            cropW = (src.height * dstRatio).roundToInt().coerceIn(1, src.width)
            startX = (src.width - cropW) / 2
            startY = 0
        } else {
            cropW = src.width
            cropH = (src.width / dstRatio).roundToInt().coerceIn(1, src.height)
            startX = 0
            // Slight upward bias keeps faces/heads cleanly framed when cropping portrait shots!
            startY = ((src.height - cropH) * 0.35f).roundToInt().coerceIn(0, src.height - cropH)
        }

        val cropped = Bitmap.createBitmap(src, startX, startY, cropW, cropH)
        val scaled = Bitmap.createScaledBitmap(cropped, dstW, dstH, true)
        if (scaled !== cropped) cropped.recycle()
        return scaled
    }

    private fun applySuperellipseFeatheredMask(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        val halfW = w * 0.50f
        val halfH = h * 0.50f
        val p = 3.0

        for (y in 0 until h) {
            val ny = abs((y - halfH) / halfH).toDouble().pow(p)
            val rowOffset = y * w
            for (x in 0 until w) {
                val nx = abs((x - halfW) / halfW).toDouble().pow(p)
                val dist = (nx + ny).pow(1.0 / p).toFloat()

                val alphaT = ((1.00f - dist) / (1.00f - 0.80f)).coerceIn(0f, 1f)
                val alphaSmooth = alphaT * alphaT * (3f - 2f * alphaT)

                val vigT = ((1.04f - dist) / (1.04f - 0.72f)).coerceIn(0f, 1f)
                val vig = 0.35f + 0.65f * (vigT * vigT * (3f - 2f * vigT))

                val c = pixels[rowOffset + x]
                val r = min(255, (((c ushr 16) and 0xFF) * vig).roundToInt())
                val g = min(255, (((c ushr 8) and 0xFF) * vig).roundToInt())
                val b = min(255, ((c and 0xFF) * vig).roundToInt())
                val a = (alphaSmooth * 255f).roundToInt().coerceIn(0, 255)

                pixels[rowOffset + x] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }
}
