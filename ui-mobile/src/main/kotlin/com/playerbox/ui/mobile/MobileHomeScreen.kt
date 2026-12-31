package com.playerbox.ui.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class DemoTitle(
    val name: String,
    val genre: String,
    val emoji: String,
    val description: String,
)

private val demoTitles = listOf(
    DemoTitle("Além do Horizonte", "Aventura • 2026", "🌌", "Uma jornada começa quando ninguém está olhando."),
    DemoTitle("Código Fantasma", "Suspense • 2025", "👾", "Um mistério digital que vai mudar tudo."),
    DemoTitle("Planeta Selvagem", "Documentário • 2024", "🌿", "Explore lugares extraordinários da natureza."),
    DemoTitle("Última Estação", "Drama • 2026", "🚉", "Toda despedida esconde uma nova história."),
)

@Composable
fun MobileHomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Início", "Filmes", "Séries", "TV ao vivo")
    val selectedLabel = tabs[selectedTab]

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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("PLAYER", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("BOX", color = MaterialTheme.colorScheme.primary, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    }
                    Surface(shape = RoundedCornerShape(50), color = Color(0xFF211B35)) {
                        Text("PB", modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        when (selectedTab) {
                            0 -> "Bem-vindo ao Player Box"
                            1 -> "Explore filmes"
                            2 -> "Suas séries"
                            else -> "TV ao vivo"
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                    )
                    Text("Seu próximo play começa aqui.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                }
            }

            if (selectedTab == 0) {
                item {
                    HeroCard(onClick = { selectedTab = 1 })
                }
                item {
                    SectionTitle("Em destaque", "DEMO")
                    TitleRow(demoTitles)
                }
                item {
                    SectionTitle("Continue explorando", null)
                    TitleRow(demoTitles.reversed())
                }
            } else {
                item {
                    SectionTitle(
                        when (selectedTab) {
                            1 -> "Filmes populares"
                            2 -> "Séries para descobrir"
                            else -> "Canais disponíveis em breve"
                        },
                        "DEMO",
                    )
                    if (selectedTab == 3) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF191725)),
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("📡", fontSize = 34.sp)
                                Text("A área de TV ao vivo está chegando", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("Em uma próxima versão, você poderá adicionar canais autorizados e assistir diretamente pelo app.", color = Color(0xFFB8B3C8), fontSize = 13.sp)
                            }
                        }
                    } else {
                        TitleRow(demoTitles)
                    }
                }
            }

            item {
                Text(
                    "Conteúdo demonstrativo • Player Box V0.2",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    color = Color(0xFF777285),
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun HeroCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(220.dp)
            .background(
                Brush.linearGradient(listOf(Color(0xFF43217B), Color(0xFF171426), Color(0xFF11101B))),
                RoundedCornerShape(24.dp),
            )
            .padding(22.dp),
    ) {
        Column(
            modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.78f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("DESTAQUE DA SEMANA", color = Color(0xFFD5B8FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Uma nova experiência de entretenimento.", color = Color.White, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
            Text("Descubra títulos e explore seu catálogo.", color = Color(0xFFD0C9DD), fontSize = 12.sp)
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9A63F5), contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Explorar agora", fontWeight = FontWeight.Bold)
            }
        }
        Text("▶", modifier = Modifier.align(Alignment.CenterEnd), color = Color.White.copy(alpha = 0.16f), fontSize = 54.sp)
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
private fun TitleRow(titles: List<DemoTitle>) {
    LazyRow(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(titles) { title ->
            Card(
                modifier = Modifier.width(145.dp).clickable { },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1927)),
            ) {
                Column {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(112.dp).background(
                            Brush.linearGradient(listOf(Color(0xFF56358C), Color(0xFF242033))),
                            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(title.emoji, fontSize = 42.sp)
                    }
                    Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(title.genre, color = Color(0xFFAAA4B9), fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
