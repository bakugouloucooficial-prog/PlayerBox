package com.playerbox.core.model

enum class MediaType { MOVIE, SERIES, CHANNEL }

data class MediaItem(
    val id: String,
    val type: MediaType,
    val title: String,
    /** Gênero e ano, ou categoria do canal. */
    val subtitle: String,
    val description: String,
    val emoji: String,
    /** URL HTTPS opcional do vídeo ou stream. */
    val streamUrl: String? = null,
)
