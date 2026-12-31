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
    /** Link direto (https) do vídeo; vazio quando não há vídeo. */
    val videoUrl: String = "",
)
