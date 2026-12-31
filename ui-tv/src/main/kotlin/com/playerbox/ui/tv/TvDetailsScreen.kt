package com.playerbox.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.playerbox.core.design.PbColors
import com.playerbox.core.model.MediaItem

@Composable
fun TvDetailsScreen(item: MediaItem?, onBack: () -> Unit) {
    val focus = remember { FocusMemory("voltar") {} }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 48.dp, vertical = 27.dp),
        horizontalArrangement = Arrangement.spacedBy(40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (item != null) {
            Box(
                modifier = Modifier
                    .width(260.dp)
                    .height(320.dp)
                    .background(
                        Brush.linearGradient(listOf(PbColors.PurpleDark, PbColors.Surface)),
                        RoundedCornerShape(24.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(item.emoji, fontSize = 96.sp)
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (item == null) {
                Text("Título não disponível.", color = PbColors.OnDark)
            } else {
                Text(item.title, style = MaterialTheme.typography.headlineLarge, color = PbColors.OnDark)
                Text(item.subtitle, color = PbColors.PurpleLight)
                Text(item.description, style = MaterialTheme.typography.bodyLarge, color = PbColors.OnDark)
                Text(
                    "Conteúdo demonstrativo. Esta versão não reproduz vídeo.",
                    color = PbColors.OnDarkMuted,
                    fontSize = 12.sp,
                )
            }
            TvButton("Voltar", onBack, modifier = Modifier.restorableFocus("voltar", focus))
        }
    }
}
