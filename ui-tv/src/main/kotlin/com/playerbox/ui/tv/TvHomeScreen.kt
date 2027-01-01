package com.playerbox.ui.tv

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.playerbox.core.design.PbColors
import com.playerbox.core.design.PlayerBoxLogo
import com.playerbox.core.design.PosterArt
import com.playerbox.core.model.MediaItem
import com.playerbox.presentation.CatalogUiState
import kotlinx.coroutines.launch

private val Tabs = listOf("Início", "Filmes", "Séries", "TV ao vivo")

@Composable
fun TvHomeScreen(
    state: CatalogUiState,
    onOpenItem: (String) -> Unit,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
    email: String,
    photo: ImageBitmap?,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var lastFocused by rememberSaveable { mutableStateOf("menu:0") }
    val focus = remember { FocusMemory(lastFocused) { lastFocused = it } }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 48.dp, end = 48.dp, top = 27.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayerBoxLogo(
                markSize = 32.dp,
                textStyle = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                modifier = Modifier.padding(end = 20.dp),
            )
            Tabs.forEachIndexed { index, label ->
                TvButton(
                    label = label,
                    onClick = { selectedTab = index },
                    selected = selectedTab == index,
                    modifier = Modifier.restorableFocus("menu:$index", focus),
                )
            }
            Spacer(Modifier.weight(1f))
            TvAvatar(photo, email)
            TvButton("Sair", onSignOut)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 27.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val content = state as? CatalogUiState.Content
            val featured = content?.let { it.movies.firstOrNull() ?: it.series.firstOrNull() }
            if (selectedTab == 0 && featured != null) {
                item(key = "hero") {
                    TvHero(
                        item = featured,
                        onClick = { onOpenItem(featured.id) },
                        buttonModifier = Modifier
                            .restorableFocus("hero", focus)
                            // Ao voltar para o botão, mostra o destaque inteiro.
                            .onFocusChanged { if (it.isFocused) scope.launch { listState.animateScrollToItem(0) } },
                    )
                }
            } else {
                item(key = "titulo") {
                    Text(
                        Tabs[selectedTab],
                        modifier = Modifier.padding(start = 48.dp, top = 12.dp),
                        style = MaterialTheme.typography.headlineLarge,
                        color = PbColors.OnDark,
                    )
                }
            }

            when (state) {
                CatalogUiState.Loading -> item {
                    Text("Carregando…", modifier = Modifier.padding(horizontal = 48.dp, vertical = 24.dp), color = PbColors.OnDark)
                }

                CatalogUiState.Error -> item {
                    Column(Modifier.padding(horizontal = 48.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Não foi possível carregar o catálogo.", color = PbColors.OnDark)
                        TvButton("Tentar novamente", onRetry)
                    }
                }

                is CatalogUiState.Content -> when (selectedTab) {
                    0 -> {
                        mediaRow("destaque", "Destaques de hoje", state.movies, focus, onOpenItem)
                        mediaRow("explorar", "Séries para descobrir", state.series, focus, onOpenItem)
                    }

                    1 -> mediaRow("filmes", "Filmes", state.movies, focus, onOpenItem)
                    2 -> mediaRow("series", "Séries para descobrir", state.series, focus, onOpenItem)
                    else -> mediaRow("canais", "Canais de demonstração", state.channels, focus, onOpenItem)
                }
            }

            item {
                Text(
                    "Player Box V0.2",
                    modifier = Modifier.padding(start = 48.dp),
                    color = PbColors.OnDarkMuted,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

private fun LazyListScope.mediaRow(
    rowId: String,
    title: String,
    media: List<MediaItem>,
    focus: FocusMemory,
    onOpenItem: (String) -> Unit,
) {
    item(key = rowId) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                title,
                modifier = Modifier.padding(start = 48.dp),
                style = MaterialTheme.typography.titleLarge,
                color = PbColors.OnDark,
            )
            LazyRow(
                contentPadding = PaddingValues(start = 48.dp, end = 48.dp, top = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                items(media, key = { it.id }) { entry ->
                    TvMediaCard(
                        item = entry,
                        onClick = { onOpenItem(entry.id) },
                        modifier = Modifier.restorableFocus("$rowId:${entry.id}", focus),
                    )
                }
            }
        }
    }
}

@Composable
private fun TvHero(item: MediaItem, onClick: () -> Unit, buttonModifier: Modifier) {
    Box(Modifier.fillMaxWidth().height(270.dp)) {
        PosterArt(item.id, Modifier.matchParentSize())
        Box(
            Modifier.matchParentSize().background(
                Brush.horizontalGradient(0.1f to PbColors.Background, 0.7f to Color.Transparent),
            ),
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(0.6f to Color.Transparent, 1f to PbColors.Background),
            ),
        )
        if (item.cover.isNotEmpty()) {
            PosterArt(
                item.id,
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 64.dp)
                    .width(160.dp)
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp)),
                item.cover,
            )
        }
        Column(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 48.dp).width(420.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("EM DESTAQUE", color = PbColors.PurpleLight, fontSize = 12.sp)
            Text(item.title.uppercase(), color = PbColors.OnDark, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(item.description, color = PbColors.OnDark, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            TvButton("Mais informações", onClick, modifier = buttonModifier, selected = true)
        }
    }
}

/** Foto da conta; sem foto, a primeira letra do e-mail. */
@Composable
private fun TvAvatar(photo: ImageBitmap?, email: String) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(PbColors.PurpleDark),
        contentAlignment = Alignment.Center,
    ) {
        if (photo != null) {
            Image(photo, contentDescription = "Foto do perfil", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Text(email.take(1).uppercase(), color = PbColors.OnDark, fontSize = 16.sp)
        }
    }
}
