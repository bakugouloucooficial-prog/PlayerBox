package com.playerbox.ui.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import com.playerbox.core.design.PlayerBoxLogo

/** Tela provisória de identidade; a HomeScreen a substitui na próxima etapa de interface. */
@Composable
fun MobileBrandScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        PlayerBoxLogo(
            markSize = 56.dp,
            textStyle = MaterialTheme.typography.headlineLarge,
        )
    }
}
