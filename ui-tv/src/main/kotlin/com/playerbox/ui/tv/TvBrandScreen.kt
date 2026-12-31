package com.playerbox.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.playerbox.core.design.PlayerBoxLogo

/** Tela provisória de identidade; a HomeScreen a substitui na próxima etapa de interface. */
@Composable
fun TvBrandScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 48.dp, vertical = 27.dp),
        contentAlignment = Alignment.Center,
    ) {
        PlayerBoxLogo(
            markSize = 80.dp,
            textStyle = MaterialTheme.typography.headlineLarge,
        )
    }
}
