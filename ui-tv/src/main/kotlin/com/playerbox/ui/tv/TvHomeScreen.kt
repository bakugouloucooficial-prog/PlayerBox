package com.playerbox.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.playerbox.core.design.PbColors
import com.playerbox.core.design.PlayerBoxLogo
import com.playerbox.core.model.MediaItem
import com.playerbox.presentation.CatalogUiState

private val Tabs = listOf("Início", "Filmes", "Séries", "TV ao vivo")

@Composable
fun TvHomeScreen(
    state: CatalogUiState,
    onOpenItem: (String) -> Unit,
    onRetry: () -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var lastFocused by rememberSaveable { mutableStateOf("menu:0") }
    val focus = remember { FocusMemory(lastFocused) { lastFocused = it } }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .width(220.dp)
                .fillMaxHeight()
                .padding(start = 32.dp, end = 12.dp, top = 27.dp, bottom = 27.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PlayerBoxLogo(
                markSize = 28.dp,
                textStyle = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
            )
            Spacer(Modifier.height(20.dp))
            Tabs.forEachIndexed { index, label ->
                TvButton(
                    label = label,
                    onClick = { selectedTab = index },
                    selected = selectedTab == index,
                    modifier = Modifier
                        .fillMaxWidth()
                        .restorableFocus("menu:$index", focus),
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentPadding = PaddingValues(vertical = 27.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column(Modifier.padding(start = 24.dp, end = 48.dp)) {
                    Text(
                        when (selectedTab) {
                            0 -> "Bem-vindo ao Player Box"
                            1 -> "Explore filmes"
                            2 -> "Suas séries"
                            else -> "TV ao vivo"
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = PbColors.OnDark,
                    )
                    Text("Seu próximo play começa aqui.", color = PbColors.OnDarkMuted)
                }
            }

            when (state) {
                CatalogUiState.Loading -> item {
                    Text("Carregando…", modifier = Modifier.padding(24.dp), color = PbColors.OnDark)
                }

                CatalogUiState.Error -> item {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Não foi possível carregar o catálogo.", color = PbColors.OnDark)
                        TvButton("Tentar novamente", onRetry)
                    }
                }

                is CatalogUiState.Content -> when (selectedTab) {
                    0 -> {
                        mediaRow("destaque", "Em destaque", state.movies, focus, onOpenItem)
                        mediaRow("explorar", "Continue explorando", state.series, focus, onOpenItem)
                    }

                    1 -> mediaRow("filmes", "Filmes", state.movies, focus, onOpenItem)
                    2 -> mediaRow("series", "Séries para descobrir", state.series, focus, onOpenItem)
                    else -> mediaRow("canais", "Canais de demonstração", state.channels, focus, onOpenItem)
                }
            }

            item {
                Text(
                    "Conteúdo demonstrativo • Player Box V0.1",
                    modifier = Modifier.padding(start = 24.dp),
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
                modifier = Modifier.padding(start = 24.dp),
                style = MaterialTheme.typography.titleLarge,
                color = PbColors.OnDark,
            )
            LazyRow(
                contentPadding = PaddingValues(start = 24.dp, end = 48.dp, top = 10.dp, bottom = 10.dp),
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
