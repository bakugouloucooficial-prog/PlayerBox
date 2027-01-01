package com.playerbox.app.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Recorta no centro para a proporção pedida e devolve no tamanho final; null se não puder ler. */
fun loadCropped(context: Context, uri: Uri, width: Int, height: Int): Bitmap? {
    return try {
        val bitmap = decode(context, uri, maxOf(width, height)) ?: return null
        val scale = maxOf(width.toFloat() / bitmap.width, height.toFloat() / bitmap.height)
        val cropWidth = (width / scale).toInt().coerceIn(1, bitmap.width)
        val cropHeight = (height / scale).toInt().coerceIn(1, bitmap.height)
        val cropped = Bitmap.createBitmap(
            bitmap,
            (bitmap.width - cropWidth) / 2,
            (bitmap.height - cropHeight) / 2,
            cropWidth,
            cropHeight,
        )
        Bitmap.createScaledBitmap(cropped, width, height, true)
    } catch (e: IOException) {
        null
    } catch (e: SecurityException) {
        null
    }
}

/** Capa 2:3 pequena o bastante para ser guardada dentro do próprio título. */
suspend fun encodeCover(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    loadCropped(context, uri, 400, 600)?.toJpegBase64(80)
}

fun Bitmap.toJpegBase64(quality: Int): String {
    val output = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.JPEG, quality, output)
    return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
}

private fun decode(context: Context, uri: Uri, target: Int): Bitmap? {
    // ImageDecoder já respeita a rotação da foto.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val largest = maxOf(info.size.width, info.size.height)
            decoder.setTargetSampleSize(maxOf(1, largest / (target * 2)))
        }
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    val options = BitmapFactory.Options().apply {
        inSampleSize = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / (target * 2))
    }
    val bitmap = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    } ?: return null

    val orientation = context.contentResolver.openInputStream(uri)?.use {
        ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    }
    val degrees = when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> return bitmap
    }
    val matrix = Matrix().apply { postRotate(degrees) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
