package com.playerbox.app.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.io.IOException
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val SIDE = 320
private const val TIMEOUT_MS = 10_000L

data class SavedPhoto(val image: ImageBitmap, val synced: Boolean)

/** Foto de perfil guardada na conta (Firestore), com uma cópia no aparelho. */
class ProfilePhotoStore(private val context: Context) {

    private fun file(email: String): File {
        val name = email.lowercase().toByteArray().joinToString("") { "%02x".format(it) }.takeLast(80)
        return File(context.filesDir, "profile_$name.jpg")
    }

    private fun document() = FirebaseAuth.getInstance().currentUser?.uid
        ?.let { FirebaseFirestore.getInstance().collection("users").document(it) }

    /** Cópia do aparelho; responde na hora, mesmo sem internet. */
    suspend fun loadLocal(email: String): ImageBitmap? = withContext(Dispatchers.IO) {
        val target = file(email)
        if (target.exists()) BitmapFactory.decodeFile(target.path)?.asImageBitmap() else null
    }

    /** Busca a foto da conta. Sem resposta, mantém a cópia do aparelho. */
    suspend fun sync(email: String): ImageBitmap? {
        val reference = document() ?: return loadLocal(email)
        val result = reference.get().finished()
        if (result == null || !result.isSuccessful) return loadLocal(email)
        val stored = result.result.getString("photo")
        return withContext(Dispatchers.IO) {
            val target = file(email)
            when {
                // Conta ainda sem registro: envia a foto que já estava no aparelho.
                stored == null -> if (target.exists()) {
                    val bytes = target.readBytes()
                    reference.set(mapOf("photo" to Base64.encodeToString(bytes, Base64.NO_WRAP)))
                }
                stored.isEmpty() -> target.delete()
                else -> try {
                    target.writeBytes(Base64.decode(stored, Base64.DEFAULT))
                } catch (e: IllegalArgumentException) {
                    // Registro inválido: continua com a cópia do aparelho.
                } catch (e: IOException) {
                    // Sem espaço no aparelho: continua com a cópia anterior.
                }
            }
            loadLocal(email)
        }
    }

    /** Retorna null se a imagem escolhida não puder ser lida ou gravada. */
    suspend fun save(email: String, uri: Uri): SavedPhoto? {
        val bitmap = withContext(Dispatchers.IO) {
            val cropped = loadCropped(context, uri, SIDE, SIDE) ?: return@withContext null
            try {
                file(email).outputStream().use { cropped.compress(Bitmap.CompressFormat.JPEG, 85, it) }
                cropped
            } catch (e: IOException) {
                null
            }
        } ?: return null
        return SavedPhoto(bitmap.asImageBitmap(), upload(bitmap.toJpegBase64(85)))
    }

    /** Retorna false se a conta não pôde ser atualizada. */
    suspend fun delete(email: String): Boolean {
        withContext(Dispatchers.IO) { file(email).delete() }
        return upload("")
    }

    private suspend fun upload(photo: String): Boolean {
        val reference = document() ?: return false
        return reference.set(mapOf("photo" to photo)).finished()?.isSuccessful == true
    }

    private suspend fun <T> Task<T>.finished(): Task<T>? = withTimeoutOrNull(TIMEOUT_MS) {
        suspendCancellableCoroutine<Task<T>> { continuation ->
            addOnCompleteListener { continuation.resume(it) }
        }
    }
}
