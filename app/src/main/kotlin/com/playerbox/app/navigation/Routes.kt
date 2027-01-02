package com.playerbox.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Rotas compartilhadas entre celular e TV. */
@Serializable
data object HomeRoute : NavKey

@Serializable
data class DetailsRoute(val itemId: String) : NavKey

@Serializable
data object ProfileRoute : NavKey

@Serializable
data object AdminRoute : NavKey

@Serializable
data class PlayerRoute(val url: String, val title: String = "", val itemId: String = "") : NavKey
