package com.playerbox.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.playerbox.core.design.PbColors
import com.playerbox.core.design.PlayerBoxLogo
import com.playerbox.presentation.AuthUiState

@Composable
fun TvLoginScreen(
    state: AuthUiState,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    onModeChange: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var creating by rememberSaveable { mutableStateOf(false) }
    val focus = remember { FocusMemory("email") {} }
    val submit = { if (creating) onSignUp(email, password) else onSignIn(email, password) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 48.dp, vertical = 27.dp),
        horizontalArrangement = Arrangement.spacedBy(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PlayerBoxLogo(markSize = 56.dp, textStyle = MaterialTheme.typography.headlineLarge)
            Text(
                if (creating) "Crie sua conta" else "Entre na sua conta",
                style = MaterialTheme.typography.titleLarge,
                color = PbColors.OnDark,
            )
        }
        Column(
            modifier = Modifier
                .width(380.dp)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TvTextField(
                label = "E-mail",
                value = email,
                onValueChange = { email = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.restorableFocus("email", focus),
            )
            TvTextField(
                label = "Senha",
                value = password,
                onValueChange = { password = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                password = true,
            )
            state.message?.let { Text(it, color = PbColors.PurpleLight) }
            if (state.isLoading) {
                Text("Aguarde…", color = PbColors.OnDark)
            }
            TvButton(
                label = if (creating) "Criar conta" else "Entrar",
                onClick = { submit() },
                selected = true,
                modifier = Modifier.fillMaxWidth(),
            )
            TvButton(
                label = if (creating) "Já tenho conta" else "Criar uma conta",
                onClick = {
                    creating = !creating
                    onModeChange()
                },
                modifier = Modifier.fillMaxWidth(),
            )
            if (!creating) {
                TvButton(
                    label = "Esqueci minha senha",
                    onClick = { onResetPassword(email) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun TvTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
    password: Boolean = false,
) {
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = PbColors.OnDarkMuted, fontSize = 13.sp)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = PbColors.OnDark, fontSize = 18.sp),
            cursorBrush = SolidColor(PbColors.PurpleLight),
            keyboardOptions = keyboardOptions,
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
                onDone = { focusManager.moveFocus(FocusDirection.Down) },
            ),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                // Sem isto, o campo de texto pode prender o direcional do controle.
                .onPreviewKeyEvent { event ->
                    val direction = when (event.key) {
                        Key.DirectionUp -> FocusDirection.Up
                        Key.DirectionDown -> FocusDirection.Down
                        else -> return@onPreviewKeyEvent false
                    }
                    if (event.type == KeyEventType.KeyDown) focusManager.moveFocus(direction)
                    true
                },
            decorationBox = { field ->
                Box(
                    Modifier
                        .background(PbColors.Surface, shape)
                        .border(
                            width = if (focused) 3.dp else 1.dp,
                            color = if (focused) PbColors.PurpleLight else Color(0xFF4A3F66),
                            shape = shape,
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    field()
                }
            },
        )
    }
}
