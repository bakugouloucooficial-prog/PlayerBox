package com.playerbox.ui.mobile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.playerbox.core.design.PbColors
import com.playerbox.core.design.PlayerBoxLogo
import com.playerbox.presentation.AuthUiState

@Composable
fun MobileLoginScreen(
    state: AuthUiState,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    onModeChange: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    // A senha não é salva no estado do sistema.
    var password by remember { mutableStateOf("") }
    var creating by rememberSaveable { mutableStateOf(false) }
    val submit = { if (creating) onSignUp(email, password) else onSignIn(email, password) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PlayerBoxLogo(markSize = 56.dp, textStyle = MaterialTheme.typography.headlineLarge)
            Text(
                if (creating) "Crie sua conta" else "Entre na sua conta",
                style = MaterialTheme.typography.titleLarge,
                color = PbColors.OnDark,
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("E-mail") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Senha") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
            )
            state.message?.let { Text(it, color = PbColors.PurpleLight) }
            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                Button(onClick = { submit() }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (creating) "Criar conta" else "Entrar")
                }
                TextButton(onClick = {
                    creating = !creating
                    onModeChange()
                }) {
                    Text(
                        if (creating) "Já tenho conta" else "Criar uma conta",
                        color = PbColors.PurpleLight,
                    )
                }
                if (!creating) {
                    TextButton(onClick = { onResetPassword(email) }) {
                        Text("Esqueci minha senha", color = PbColors.OnDarkMuted)
                    }
                }
            }
        }
    }
}
