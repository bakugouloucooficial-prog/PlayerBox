package com.playerbox.core.data

import com.playerbox.core.model.MediaItem

interface CatalogRepository {
    suspend fun getCatalog(): List<MediaItem>
}
