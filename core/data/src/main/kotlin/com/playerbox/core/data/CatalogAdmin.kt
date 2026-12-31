package com.playerbox.core.data

import com.playerbox.core.model.MediaItem

class CatalogException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Gestão dos títulos publicados. As operações falham com [CatalogException]. */
interface CatalogAdmin {
    suspend fun published(): List<MediaItem>

    /** Um item com id vazio é criado; com id preenchido é atualizado. */
    suspend fun save(item: MediaItem)

    suspend fun delete(id: String)
}
