package com.playerbox.core.data

import com.playerbox.core.model.MediaItem
import com.playerbox.core.model.MediaType

/** Catálogo fictício, criado só para testar a interface e a reprodução. */
class DemoCatalogRepository : CatalogRepository {
    override suspend fun getCatalog(): List<MediaItem> = listOf(
        MediaItem(
            "m1",
            MediaType.MOVIE,
            "Além do Horizonte",
            "Aventura • 2026",
            "Uma jornada começa quando ninguém está olhando. Este título usa um vídeo público de demonstração para testar o player.",
            "🌌",
            "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        ),
        MediaItem("m2", MediaType.MOVIE, "Código Fantasma", "Suspense • 2025", "Um mistério digital que vai mudar tudo.", "👾"),
        MediaItem("m3", MediaType.MOVIE, "Planeta Selvagem", "Documentário • 2024", "Explore lugares extraordinários da natureza.", "🌿"),
        MediaItem("m4", MediaType.MOVIE, "Última Estação", "Drama • 2026", "Toda despedida esconde uma nova história.", "🚉"),
        MediaItem("s1", MediaType.SERIES, "Órbita Sete", "Ficção científica • 2026", "A tripulação de uma estação distante recebe um sinal sem origem.", "🛰️"),
        MediaItem("s2", MediaType.SERIES, "Ruas de Néon", "Policial • 2025", "Uma investigadora segue pistas por uma cidade que nunca dorme.", "🌃"),
        MediaItem("s3", MediaType.SERIES, "Maré Alta", "Drama • 2024", "Uma família reabre o velho farol e os segredos voltam à tona.", "🌊"),
        MediaItem("c1", MediaType.CHANNEL, "Box Notícias", "Canal fictício • Notícias", "Canal de demonstração para testar a interface.", "📰"),
        MediaItem("c2", MediaType.CHANNEL, "Box Esportes", "Canal fictício • Esportes", "Canal de demonstração para testar a interface.", "⚽"),
        MediaItem("c3", MediaType.CHANNEL, "Box Natureza", "Canal fictício • Documentários", "Canal de demonstração para testar a interface.", "🦜"),
    )
}
