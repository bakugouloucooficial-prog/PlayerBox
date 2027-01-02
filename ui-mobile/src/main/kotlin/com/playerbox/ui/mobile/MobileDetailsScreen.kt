package com.playerbox.ui.mobile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playerbox.core.design.PbColors
import com.playerbox.core.design.PosterArt
import com.playerbox.core.model.MediaItem

@Composable
fun MobileDetailsScreen(item: MediaItem?, onPlay: (String) -> Unit, onBack: () -> Unit) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TextButton(onClick = onBack) {
                Text("← Voltar", color = PbColors.PurpleLight)
            }
            if (item == null) {
                Text("Título não disponível.", color = PbColors.OnDark)
            } else {
                val shape = RoundedCornerShape(24.dp)
                PosterArt(
                    item.id,
                    if (item.cover.isEmpty()) {
                        Modifier.fillMaxWidth().height(220.dp).clip(shape)
                    } else {
                        Modifier.align(Alignment.CenterHorizontally).width(220.dp).height(330.dp).clip(shape)
                    },
                    item.cover,
                )
                Text(item.title, style = MaterialTheme.typography.headlineLarge, color = PbColors.OnDark)
                Text(item.subtitle, color = PbColors.PurpleLight)
                Text(item.description, style = MaterialTheme.typography.bodyLarge, color = PbColors.OnDark)
                if (item.episodes.isNotEmpty()) {
                    val first = item.episodes.first()
                    Button(onClick = { onPlay(first.videoUrl) }, modifier = Modifier.fillMaxWidth()) {
                        Text("▶  Assistir T${first.season} E${first.number}")
                    }
                    Text("Episódios", style = MaterialTheme.typography.titleLarge, color = PbColors.OnDark)
                    item.episodes.forEach { episode ->
                        OutlinedButton(onClick = { onPlay(episode.videoUrl) }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "T${episode.season} E${episode.number}  ${episode.title}",
                                modifier = Modifier.fillMaxWidth(),
                                color = PbColors.OnDark,
                            )
                        }
                    }
                } else if (item.videoUrl.isNotEmpty()) {
                    Button(onClick = { onPlay(item.videoUrl) }, modifier = Modifier.fillMaxWidth()) {
                        Text("▶  Assistir")
                    }
                } else {
                    Text("Este título ainda não tem vídeo.", color = PbColors.OnDarkMuted, fontSize = 12.sp)
                }
            }
        }
    }
}
