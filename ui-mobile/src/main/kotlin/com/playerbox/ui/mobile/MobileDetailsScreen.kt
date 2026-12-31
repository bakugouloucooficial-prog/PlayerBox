package com.playerbox.ui.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playerbox.core.design.PbColors
import com.playerbox.core.model.MediaItem

@Composable
fun MobileDetailsScreen(
    item: MediaItem?,
    onBack: () -> Unit,
    onPlay: (MediaItem) -> Unit,
) {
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.linearGradient(listOf(PbColors.PurpleDark, PbColors.Surface)),
                            RoundedCornerShape(24.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(item.emoji, fontSize = 80.sp)
                }

                Text(item.title, style = MaterialTheme.typography.headlineLarge, color = PbColors.OnDark)
                Text(item.subtitle, color = PbColors.PurpleLight)

                Text("SINOPSE", color = PbColors.PurpleLight, style = MaterialTheme.typography.labelLarge)
                Text(item.description, style = MaterialTheme.typography.bodyLarge, color = PbColors.OnDark)

                if (!item.streamUrl.isNullOrBlank()) {
                    Button(
                        onClick = { onPlay(item) },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PbColors.PurpleLight,
                            contentColor = PbColors.OnDark,
                        ),
                    ) {
                        Text("▶  ASSISTIR AGORA", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Vídeo de demonstração • reprodução pela internet",
                        color = PbColors.OnDarkMuted,
                        fontSize = 12.sp,
                    )
                } else {
                    Text(
                        "Vídeo ainda não disponível para este título.",
                        color = PbColors.OnDarkMuted,
                        fontSize = 12.sp,
                    )
                }

                Text(
                    "Filmes e séries semelhantes poderão aparecer aqui quando o catálogo estiver conectado.",
                    color = PbColors.OnDarkMuted,
                    fontSize = 12.sp,
                )
            }
        }
    }
}
