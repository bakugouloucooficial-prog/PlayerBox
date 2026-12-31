package com.playerbox.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.playerbox.presentation.CatalogUiState
import com.playerbox.presentation.CatalogViewModel
import com.playerbox.ui.mobile.MobileDetailsScreen
import com.playerbox.ui.mobile.MobileHomeScreen
import com.playerbox.ui.mobile.MobilePlayerScreen

@Composable
fun MobileNavigation() {
    val viewModel: CatalogViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(HomeRoute)
    val catalog = (state as? CatalogUiState.Content)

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
                val item = catalog?.find(route.itemId)
                MobileDetailsScreen(
                    item = item,
                    onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                    onPlay = { selected ->
                        if (!selected.streamUrl.isNullOrBlank() && backStack.lastOrNull() == route) {
                            backStack.add(PlayerRoute(selected.id))
                        }
                    },
                )
            }
            entry<PlayerRoute> { route ->
                val item = catalog?.find(route.itemId)
                if (item?.streamUrl.isNullOrBlank()) {
                    MobileDetailsScreen(
                        item = item,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        onPlay = { },
                    )
                } else {
                    MobilePlayerScreen(
                        title = item!!.title,
                        streamUrl = item.streamUrl!!,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                    )
                }
            }
        },
    )
}
