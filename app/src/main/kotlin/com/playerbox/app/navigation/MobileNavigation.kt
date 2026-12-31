package com.playerbox.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.playerbox.presentation.CatalogUiState
import com.playerbox.presentation.CatalogViewModel
import com.playerbox.ui.mobile.MobileDetailsScreen
import com.playerbox.ui.mobile.MobileHomeScreen
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute : NavKey

@Serializable
data class DetailsRoute(val itemId: String) : NavKey

@Composable
fun MobileNavigation() {
    val viewModel: CatalogViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(HomeRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<HomeRoute> {
                MobileHomeScreen(
                    state = state,
                    onOpenItem = { id ->
                        // Evita abrir os detalhes duas vezes com toque duplo.
                        if (backStack.lastOrNull() == HomeRoute) backStack.add(DetailsRoute(id))
                    },
                    onRetry = viewModel::load,
                )
            }
            entry<DetailsRoute> { route ->
                MobileDetailsScreen(
                    item = (state as? CatalogUiState.Content)?.find(route.itemId),
                    onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                )
            }
        },
    )
}
