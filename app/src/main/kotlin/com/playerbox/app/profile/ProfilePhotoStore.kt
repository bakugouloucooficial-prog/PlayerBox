package com.playerbox.app.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MAX_SIDE = 512

/** Guarda a foto de perfil só neste aparelho, uma por conta. */
class ProfilePhotoStore(private val context: Context) {

    private fun file(email: String): File {
        val name = email.lowercase().toByteArray().joinToString("") { "%02x".format(it) }.takeLast(80)
        return File(context.filesDir, "profile_$name.jpg")
    }

    suspend fun load(email: String): ImageBitmap? = withContext(Dispatchers.IO) {
        val target = file(email)
        if (target.exists()) BitmapFactory.decodeFile(target.path)?.asImageBitmap() else null
    }

    /** Retorna null se a imagem escolhida não puder ser lida ou gravada. */
    suspend fun save(email: String, uri: Uri): ImageBitmap? = withContext(Dispatchers.IO) {
        try {
            val bitmap = decode(uri) ?: return@withContext null
            val side = minOf(bitmap.width, bitmap.height)
            val square = Bitmap.createBitmap(
                bitmap,
                (bitmap.width - side) / 2,
                (bitmap.height - side) / 2,
                side,
                side,
            )
            val scaled = Bitmap.createScaledBitmap(square, MAX_SIDE, MAX_SIDE, true)
            file(email).outputStream().use { scaled.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            scaled.asImageBitmap()
        } catch (e: IOException) {
            null
        } catch (e: SecurityException) {
            null
        }
    }

    suspend fun delete(email: String) {
        withContext(Dispatchers.IO) { file(email).delete() }
    }

    private fun decode(uri: Uri): Bitmap? {
        // ImageDecoder já respeita a rotação da foto.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val largest = maxOf(info.size.width, info.size.height)
                decoder.setTargetSampleSize(maxOf(1, largest / (MAX_SIDE * 2)))
            }
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val options = BitmapFactory.Options().apply {
            inSampleSize = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / (MAX_SIDE * 2))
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
}
