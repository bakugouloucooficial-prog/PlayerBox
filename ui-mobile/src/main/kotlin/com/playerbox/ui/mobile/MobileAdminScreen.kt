package com.playerbox.ui.mobile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playerbox.core.design.PbColors
import com.playerbox.core.design.PosterArt
import com.playerbox.core.model.Episode
import com.playerbox.core.model.MediaItem
import com.playerbox.core.model.MediaType
import com.playerbox.presentation.AdminUiState

@Composable
fun MobileAdminScreen(
    state: AdminUiState,
    onSave: (String, MediaType, String, String, String, String, String, List<Episode>) -> Unit,
    pickedCover: String?,
    onPickCover: () -> Unit,
    onCoverUsed: () -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
) {
    var id by rememberSaveable(state.changes) { mutableStateOf("") }
    var isSeries by rememberSaveable(state.changes) { mutableStateOf(false) }
    var title by rememberSaveable(state.changes) { mutableStateOf("") }
    var subtitle by rememberSaveable(state.changes) { mutableStateOf("") }
    var description by rememberSaveable(state.changes) { mutableStateOf("") }
    var videoUrl by rememberSaveable(state.changes) { mutableStateOf("") }
    var cover by rememberSaveable(state.changes) { mutableStateOf("") }
    LaunchedEffect(pickedCover) {
        if (pickedCover != null) {
            cover = pickedCover
            onCoverUsed()
        }
    }
    var episodes by rememberSaveable(state.changes, stateSaver = EpisodesSaver) {
        mutableStateOf(emptyList<Episode>())
    }
    var toDelete by remember { mutableStateOf<MediaItem?>(null) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = onBack) { Text("← Voltar", color = PbColors.PurpleLight) }
                    Text("Painel de admin", style = MaterialTheme.typography.headlineLarge, color = PbColors.OnDark)
                    Text(
                        if (id.isEmpty()) "Novo título" else "Editando",
                        style = MaterialTheme.typography.titleLarge,
                        color = PbColors.OnDark,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !isSeries, onClick = { isSeries = false }, label = { Text("Filme") })
                        FilterChip(selected = isSeries, onClick = { isSeries = true }, label = { Text("Série") })
                    }
                    Field("Nome", title) { title = it }
                    Field("Gênero e ano", subtitle) { subtitle = it }
                    Field("Sinopse", description, singleLine = false) { description = it }
                    if (isSeries) {
                        EpisodeEditor(episodes, formKey = state.changes) { episodes = it }
                    } else {
                        Field("Link do vídeo (https, .mp4 ou .m3u8)", videoUrl) { videoUrl = it }
                    }
                    if (cover.isNotEmpty()) {
                        PosterArt(
                            id,
                            Modifier.width(120.dp).height(180.dp).clip(RoundedCornerShape(12.dp)),
                            cover,
                        )
                        TextButton(onClick = { cover = "" }) { Text("Remover capa", color = PbColors.PurpleLight) }
                    }
                    Button(onClick = onPickCover, modifier = Modifier.fillMaxWidth()) {
                        Text(if (cover.isEmpty()) "Escolher capa da galeria" else "Trocar capa")
                    }
                    Text(
                        "Publique só vídeos que você tem direito de distribuir.",
                        color = PbColors.OnDarkMuted,
                        fontSize = 12.sp,
                    )
                    state.message?.let { Text(it, color = PbColors.PurpleLight) }
                    Button(
                        onClick = {
                            val type = if (isSeries) MediaType.SERIES else MediaType.MOVIE
                            val link = if (isSeries && episodes.isNotEmpty()) "" else videoUrl
                            onSave(id, type, title, subtitle, description, link, cover, episodes)
                        },
                        enabled = !state.isBusy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (state.isBusy) "Aguarde…" else "Salvar")
                    }
                    Text(
                        "Publicados (${state.items.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = PbColors.OnDark,
                    )
                }
            }
            items(state.items, key = { it.id }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(item.title, color = PbColors.OnDark)
                        Text(
                            (if (item.type == MediaType.SERIES) "Série" else "Filme") +
                                when {
                                    item.episodes.isNotEmpty() -> " • ${item.episodes.size} episódio(s)"
                                    item.videoUrl.isEmpty() -> " • sem vídeo"
                                    else -> " • com vídeo"
                                },
                            color = PbColors.OnDarkMuted,
                            fontSize = 12.sp,
                        )
                        Row {
                            TextButton(onClick = {
                                id = item.id
                                isSeries = item.type == MediaType.SERIES
                                title = item.title
                                subtitle = item.subtitle
                                description = item.description
                                videoUrl = item.videoUrl
                                cover = item.cover
                                episodes = item.episodes
                            }) { Text("Editar", color = PbColors.PurpleLight) }
                            TextButton(onClick = { toDelete = item }) {
                                Text("Excluir", color = PbColors.PurpleLight)
                            }
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Excluir título?") },
            text = { Text(item.title) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(item.id)
                    toDelete = null
                }) { Text("Excluir", color = PbColors.PurpleLight) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancelar", color = PbColors.OnDark) }
            },
        )
    }
}

private val EpisodesSaver = listSaver<List<Episode>, String>(
    save = { list -> list.flatMap { listOf("${it.season}", "${it.number}", it.title, it.videoUrl) } },
    restore = { values -> values.chunked(4).map { Episode(it[0].toInt(), it[1].toInt(), it[2], it[3]) } },
)

/** Lista de episódios da série. Adicionar com a mesma temporada e número substitui. */
@Composable
private fun EpisodeEditor(episodes: List<Episode>, formKey: Int, onChange: (List<Episode>) -> Unit) {
    var season by rememberSaveable(formKey) { mutableStateOf("1") }
    var number by rememberSaveable(formKey) { mutableStateOf("1") }
    var name by rememberSaveable(formKey) { mutableStateOf("") }
    var link by rememberSaveable(formKey) { mutableStateOf("") }
    var problem by rememberSaveable(formKey) { mutableStateOf<String?>(null) }

    Text("Episódios (${episodes.size})", style = MaterialTheme.typography.titleLarge, color = PbColors.OnDark)
    episodes.forEach { episode ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "T${episode.season} E${episode.number}  ${episode.title}",
                modifier = Modifier.weight(1f),
                color = PbColors.OnDark,
            )
            TextButton(onClick = {
                season = "${episode.season}"
                number = "${episode.number}"
                name = episode.title
                link = episode.videoUrl
            }) { Text("Editar", color = PbColors.PurpleLight) }
            TextButton(onClick = { onChange(episodes - episode) }) { Text("Tirar", color = PbColors.PurpleLight) }
        }
    }
    Field("Temporada", season, keyboard = KeyboardType.Number) { season = it }
    Field("Número do episódio", number, keyboard = KeyboardType.Number) { number = it }
    Field("Nome do episódio", name) { name = it }
    Field("Link do episódio (https)", link) { link = it }
    problem?.let { Text(it, color = PbColors.PurpleLight) }
    OutlinedButton(
        onClick = {
            val s = season.trim().toIntOrNull()
            val n = number.trim().toIntOrNull()
            val url = link.trim()
            if (s == null || n == null || s < 1 || n < 1) {
                problem = "Temporada e número precisam ser maiores que zero."
            } else if (!url.startsWith("https://")) {
                problem = "O link precisa começar com https://"
            } else {
                val others = episodes.filterNot { it.season == s && it.number == n }
                onChange((others + Episode(s, n, name.trim(), url)).sortedWith(compareBy({ it.season }, { it.number })))
                number = "${n + 1}"
                name = ""
                link = ""
                problem = null
            }
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Adicionar episódio à lista")
    }
    Text("Depois de adicionar, toque em Salvar.", color = PbColors.OnDarkMuted, fontSize = 12.sp)
}

@Composable
private fun Field(
    label: String,
    value: String,
    singleLine: Boolean = true,
    keyboard: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = Modifier.fillMaxWidth(),
    )
}
