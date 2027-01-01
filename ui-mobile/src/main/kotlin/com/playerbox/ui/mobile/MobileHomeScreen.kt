package com.playerbox.ui.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playerbox.core.design.PbColors
import com.playerbox.core.design.PlayerBoxLogo
import com.playerbox.core.design.PosterArt
import com.playerbox.core.model.MediaItem
import com.playerbox.presentation.CatalogUiState

@Composable
fun MobileHomeScreen(
    state: CatalogUiState,
    onOpenItem: (String) -> Unit,
    onRetry: () -> Unit,
    account: @Composable () -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Início", "Filmes", "Séries", "TV ao vivo")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF11101B)) {
                tabs.forEachIndexed { index, label ->
                    val symbol = when (index) {
                        0 -> "⌂"
                        1 -> "▣"
                        2 -> "▤"
                        else -> "◉"
                    }
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Text(symbol, fontSize = 19.sp) },
                        label = { Text(label, fontSize = 10.sp, maxLines = 1) },
                    )
                }
            }
        },
    ) { innerPadding ->
        // No Início, a arte do destaque vai até atrás da barra de status.
        val topPadding = if (selectedTab == 0) 0.dp else innerPadding.calculateTopPadding()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPadding, bottom = innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            if (selectedTab != 0 || state !is CatalogUiState.Content) {
                item { Header(tabs[selectedTab], account) }
            }

            when (state) {
                CatalogUiState.Loading -> item {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                CatalogUiState.Error -> item {
                    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Não foi possível carregar o catálogo.", color = Color.White)
                        Button(onClick = onRetry) { Text("Tentar novamente") }
                    }
                }

                is CatalogUiState.Content -> when (selectedTab) {
                    0 -> {
                        item {
                            val featured = state.movies.firstOrNull() ?: state.series.firstOrNull()
                            if (featured != null) {
                                Hero(featured, onClick = { onOpenItem(featured.id) }, account = account)
                            } else {
                                Header(tabs[0], account)
                            }
                        }
                        item { Section("Destaques de hoje") { TitleRow(state.movies, onOpenItem) } }
                        item { Section("Séries para descobrir") { TitleRow(state.series, onOpenItem) } }
                    }

                    1 -> titleGrid(state.movies, onOpenItem)
                    2 -> titleGrid(state.series, onOpenItem)

                    else -> {
                        item { SectionTitle("Canais de demonstração", "DEMO") }
                        items(state.channels, key = { it.id }) { channel ->
                            ChannelCard(channel, onClick = { onOpenItem(channel.id) })
                        }
                    }
                }
            }

            item {
                Text(
                    "Player Box V0.2",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    color = Color(0xFF777285),
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun Header(title: String, account: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayerBoxLogo(markSize = 36.dp, textStyle = MaterialTheme.typography.titleLarge)
            account()
        }
        Text(title, style = MaterialTheme.typography.headlineLarge, color = Color.White)
    }
}

@Composable
private fun Hero(item: MediaItem, onClick: () -> Unit, account: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().height(460.dp)) {
        PosterArt(item.id, Modifier.matchParentSize(), item.cover)
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(0.35f to Color.Transparent, 1f to PbColors.Background),
            ),
        )
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayerBoxLogo(markSize = 36.dp, textStyle = MaterialTheme.typography.titleLarge)
            account()
        }
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("EM DESTAQUE", color = PbColors.PurpleLight, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(item.title.uppercase(), color = Color.White, fontSize = 38.sp, lineHeight = 40.sp, fontWeight = FontWeight.Black, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text(item.description, color = Color(0xFFD5D0E2), fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Button(onClick = onClick, shape = RoundedCornerShape(10.dp)) {
                Text("Mais informações", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, tag: String?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (tag != null) Text(tag, color = Color(0xFFB58AFF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionTitle(title, null)
        content()
    }
}

@Composable
private fun TitleRow(titles: List<MediaItem>, onOpenItem: (String) -> Unit) {
    LazyRow(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(titles, key = { it.id }) { title ->
            TitleCard(title, onOpenItem, Modifier.width(130.dp))
        }
    }
}

private fun LazyListScope.titleGrid(titles: List<MediaItem>, onOpenItem: (String) -> Unit) {
    items(titles.chunked(2), key = { row -> row.first().id }) { row ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            row.forEach { TitleCard(it, onOpenItem, Modifier.weight(1f)) }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun TitleCard(title: MediaItem, onOpenItem: (String) -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = { onOpenItem(title.id) },
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(160.dp)) {
            PosterArt(title.id, Modifier.matchParentSize(), title.cover)
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color(0xCC000000)),
                ),
            )
            Text(
                title.title,
                modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ChannelCard(channel: MediaItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF191725)),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(channel.emoji, fontSize = 34.sp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(channel.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(channel.subtitle, color = Color(0xFFB8B3C8), fontSize = 12.sp)
            }
        }
    }
}
