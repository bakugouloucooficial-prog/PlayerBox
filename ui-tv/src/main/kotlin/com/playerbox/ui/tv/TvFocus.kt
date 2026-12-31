package com.playerbox.ui.tv

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onGloballyPositioned

/** Lembra qual elemento deve receber o foco quando a tela aparece. */
internal class FocusMemory(val target: String, val onFocused: (String) -> Unit) {
    var pending = true
}

@Composable
internal fun Modifier.restorableFocus(key: String, memory: FocusMemory): Modifier {
    val requester = remember { FocusRequester() }
    var placed by remember { mutableStateOf(false) }

    LaunchedEffect(placed) {
        if (placed && memory.pending && memory.target == key) {
            memory.pending = false
            requester.requestFocus()
        }
    }

    return this
        .focusRequester(requester)
        .onFocusChanged { if (it.isFocused) memory.onFocused(key) }
        .onGloballyPositioned { placed = true }
}
