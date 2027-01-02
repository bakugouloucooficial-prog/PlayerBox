package com.playerbox.app.catalog

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.playerbox.core.data.CatalogAdmin
import com.playerbox.core.data.CatalogException
import com.playerbox.core.data.CatalogRepository
import com.playerbox.core.data.DemoCatalogRepository
import com.playerbox.core.model.Episode
import com.playerbox.core.model.MediaItem
import com.playerbox.core.model.MediaType
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

private const val TIMEOUT_MS = 12_000L

class FirestoreCatalogRepository(
    private val demo: CatalogRepository = DemoCatalogRepository(),
) : CatalogRepository, CatalogAdmin {

    private val titles get() = FirebaseFirestore.getInstance().collection("titles")

    /** Mostra os títulos publicados; sem nenhum, mostra a demonstração. */
    override suspend fun getCatalog(): List<MediaItem> {
        val demoItems = demo.getCatalog()
        val published = try {
            published()
        } catch (e: CatalogException) {
            emptyList()
        }
        if (published.isEmpty()) return demoItems
        return published + demoItems.filter { it.type == MediaType.CHANNEL }
    }

    override suspend fun published(): List<MediaItem> =
        titles.get().await().documents.mapNotNull { it.toMediaItem() }.sortedBy { it.title.lowercase() }

    override suspend fun save(item: MediaItem) {
        val document = if (item.id.isBlank()) titles.document() else titles.document(item.id)
        val data = mapOf(
            "type" to item.type.name,
            "title" to item.title,
            "subtitle" to item.subtitle,
            "description" to item.description,
            "videoUrl" to item.videoUrl,
            "cover" to item.cover,
            "episodes" to item.episodes.map {
                mapOf("season" to it.season, "number" to it.number, "title" to it.title, "videoUrl" to it.videoUrl)
            },
        )
        document.set(data).await()
    }

    override suspend fun delete(id: String) {
        titles.document(id).delete().await()
    }

    private fun DocumentSnapshot.toMediaItem(): MediaItem? {
        val type = MediaType.entries.firstOrNull { it.name == getString("type") } ?: return null
        val title = getString("title") ?: return null
        return MediaItem(
            id = id,
            type = type,
            title = title,
            subtitle = getString("subtitle").orEmpty(),
            description = getString("description").orEmpty(),
            emoji = "🎬",
            videoUrl = getString("videoUrl").orEmpty(),
            cover = getString("cover").orEmpty(),
            episodes = episodes(),
        )
    }

    private fun DocumentSnapshot.episodes(): List<Episode> =
        (get("episodes") as? List<*>).orEmpty().mapNotNull { entry ->
            val map = entry as? Map<*, *> ?: return@mapNotNull null
            Episode(
                season = (map["season"] as? Number)?.toInt() ?: return@mapNotNull null,
                number = (map["number"] as? Number)?.toInt() ?: return@mapNotNull null,
                title = map["title"] as? String ?: "",
                videoUrl = map["videoUrl"] as? String ?: return@mapNotNull null,
            )
        }.sortedWith(compareBy({ it.season }, { it.number }))

    /** Sem internet, o Firestore pode nunca responder; por isso há um limite de tempo. */
    private suspend fun <T> Task<T>.await(): T {
        val finished = withTimeoutOrNull(TIMEOUT_MS) {
            suspendCancellableCoroutine<Task<T>> { continuation ->
                addOnCompleteListener { continuation.resume(it) }
            }
        } ?: throw CatalogException("Sem resposta. Confira a internet; a alteração pode ser enviada depois.")
        if (!finished.isSuccessful) throw finished.exception.toCatalogException()
        return finished.result
    }

    private fun Exception?.toCatalogException(): CatalogException {
        val message = when ((this as? FirebaseFirestoreException)?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> "Sem permissão. Confira as regras do Firestore."
            FirebaseFirestoreException.Code.NOT_FOUND -> "Crie o banco de dados Firestore no Firebase."
            else -> "Não foi possível acessar o banco de dados."
        }
        return CatalogException(message, this)
    }
}
