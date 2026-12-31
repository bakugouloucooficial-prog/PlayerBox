package com.playerbox.ui.mobile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playerbox.core.design.PbColors

/** Foto redonda; sem foto, mostra a inicial do e-mail. */
@Composable
fun ProfileAvatar(photo: ImageBitmap?, email: String, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(PbColors.Purple)
            .semantics { contentDescription = "Perfil" },
        contentAlignment = Alignment.Center,
    ) {
        if (photo != null) {
            Image(
                bitmap = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                email.take(1).uppercase(),
                color = PbColors.OnDark,
                fontSize = (size.value * 0.42f).sp,
            )
        }
    }
}

@Composable
fun MobileProfileScreen(
    email: String,
    photo: ImageBitmap?,
    message: String?,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onSignOut: () -> Unit,
    onOpenAdmin: (() -> Unit)?,
    onBack: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
                Text("← Voltar", color = PbColors.PurpleLight)
            }
            Text("Meu perfil", style = MaterialTheme.typography.headlineLarge, color = PbColors.OnDark)
            ProfileAvatar(photo, email, 140.dp)
            Text(email, color = PbColors.OnDark)
            message?.let { Text(it, color = PbColors.PurpleLight) }
            Button(onClick = onPickPhoto, modifier = Modifier.fillMaxWidth()) {
                Text(if (photo == null) "Escolher foto" else "Trocar foto")
            }
            if (photo != null) {
                OutlinedButton(onClick = onRemovePhoto, modifier = Modifier.fillMaxWidth()) {
                    Text("Remover foto", color = PbColors.OnDark)
                }
            }
            Text("A foto fica salva só neste aparelho.", color = PbColors.OnDarkMuted, fontSize = 12.sp)
            if (onOpenAdmin != null) {
                Button(onClick = onOpenAdmin, modifier = Modifier.fillMaxWidth()) {
                    Text("Painel de admin")
                }
            }
            TextButton(onClick = onSignOut) {
                Text("Sair da conta", color = PbColors.PurpleLight)
            }
        }
    }
}
