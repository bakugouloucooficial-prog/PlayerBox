package com.playerbox.presentation

import com.playerbox.core.model.MediaItem
import com.playerbox.core.model.MediaType

sealed interface CatalogUiState {
    data object Loading : CatalogUiState

    data object Error : CatalogUiState

    data class Content(val items: List<MediaItem>) : CatalogUiState {
        val movies: List<MediaItem> = items.filter { it.type == MediaType.MOVIE }
        val series: List<MediaItem> = items.filter { it.type == MediaType.SERIES }
        val channels: List<MediaItem> = items.filter { it.type == MediaType.CHANNEL }

        fun find(id: String): MediaItem? = items.firstOrNull { it.id == id }
    }
}
