package com.playerbox.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.playerbox.app.catalog.FirestoreCatalogRepository
import com.playerbox.app.player.PlayerScreen
import com.playerbox.presentation.CatalogUiState
import com.playerbox.presentation.CatalogViewModel
import com.playerbox.ui.tv.TvDetailsScreen
import com.playerbox.ui.tv.TvHomeScreen

@Composable
fun TvNavigation(onSignOut: () -> Unit) {
    val viewModel: CatalogViewModel = viewModel { CatalogViewModel(FirestoreCatalogRepository()) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(HomeRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<HomeRoute> {
                TvHomeScreen(
                    state = state,
                    onOpenItem = { id ->
                        // Evita abrir os detalhes duas vezes com clique duplo.
                        if (backStack.lastOrNull() == HomeRoute) backStack.add(DetailsRoute(id))
                    },
                    onRetry = viewModel::load,
                    onSignOut = onSignOut,
                )
            }
            entry<PlayerRoute> { route -> PlayerScreen(route.url) }
            entry<DetailsRoute> { route ->
                TvDetailsScreen(
                    onPlay = { url -> if (backStack.lastOrNull() == route) backStack.add(PlayerRoute(url)) },
                    item = (state as? CatalogUiState.Content)?.find(route.itemId),
                    onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                )
            }
        },
    )
}
