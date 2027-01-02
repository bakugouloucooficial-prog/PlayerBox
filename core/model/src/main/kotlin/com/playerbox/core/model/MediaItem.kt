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
    /** Capa em JPEG codificado em Base64; vazio usa a arte desenhada pelo app. */
    val cover: String = "",
    /** Só séries: episódios em ordem de temporada e número. */
    val episodes: List<Episode> = emptyList(),
)

data class Episode(
    val season: Int,
    val number: Int,
    val title: String,
    val videoUrl: String,
)
