package com.playerbox.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.playerbox.core.design.PbColors
import com.playerbox.core.design.PosterArt
import com.playerbox.core.model.MediaItem

@Composable
fun TvDetailsScreen(item: MediaItem?, onPlay: (String) -> Unit, onBack: () -> Unit) {
    val focus = remember { FocusMemory(if (item == null || (item.videoUrl.isEmpty() && item.episodes.isEmpty())) "voltar" else "assistir") {} }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 48.dp, vertical = 27.dp),
        horizontalArrangement = Arrangement.spacedBy(40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (item != null) {
            PosterArt(
                item.id,
                Modifier.width(240.dp).height(360.dp).clip(RoundedCornerShape(24.dp)),
                item.cover,
            )
        }
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (item == null) {
                Text("Título não disponível.", color = PbColors.OnDark)
            } else {
                Text(item.title, style = MaterialTheme.typography.headlineLarge, color = PbColors.OnDark)
                Text(item.subtitle, color = PbColors.PurpleLight)
                Text(item.description, style = MaterialTheme.typography.bodyLarge, color = PbColors.OnDark)
                if (item.episodes.isNotEmpty()) {
                    val first = item.episodes.first()
                    TvButton(
                        label = "▶  Assistir T${first.season} E${first.number}",
                        onClick = { onPlay(first.videoUrl) },
                        selected = true,
                        modifier = Modifier.restorableFocus("assistir", focus),
                    )
                    item.episodes.forEach { episode ->
                        TvButton(
                            label = "T${episode.season} E${episode.number}  ${episode.title}",
                            onClick = { onPlay(episode.videoUrl) },
                        )
                    }
                } else if (item.videoUrl.isNotEmpty()) {
                    TvButton(
                        label = "▶  Assistir",
                        onClick = { onPlay(item.videoUrl) },
                        selected = true,
                        modifier = Modifier.restorableFocus("assistir", focus),
                    )
                } else {
                    Text("Este título ainda não tem vídeo.", color = PbColors.OnDarkMuted, fontSize = 12.sp)
                }
            }
            TvButton("Voltar", onBack, modifier = Modifier.restorableFocus("voltar", focus))
        }
    }
}
