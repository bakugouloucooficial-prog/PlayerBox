package com.playerbox.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.playerbox.app.catalog.FirestoreCatalogRepository
import com.playerbox.app.player.PlayerScreen
import com.playerbox.app.profile.ProfilePhotoStore
import com.playerbox.presentation.CatalogUiState
import com.playerbox.presentation.CatalogViewModel
import com.playerbox.ui.tv.TvDetailsScreen
import com.playerbox.ui.tv.TvHomeScreen

@Composable
fun TvNavigation(email: String, onSignOut: () -> Unit) {
    val context = LocalContext.current
    val photoStore = remember { ProfilePhotoStore(context.applicationContext) }
    var photo by remember(email) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(email) {
        photo = photoStore.loadLocal(email)
        photo = photoStore.sync(email)
    }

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
                    email = email,
                    photo = photo,
                )
            }
            entry<PlayerRoute> { route ->
                val episodes = (state as? CatalogUiState.Content)?.find(route.itemId)?.episodes.orEmpty()
                PlayerScreen(route.url, route.title, episodes)
            }
            entry<DetailsRoute> { route ->
                val item = (state as? CatalogUiState.Content)?.find(route.itemId)
                TvDetailsScreen(
                    onPlay = { url ->
                        if (backStack.lastOrNull() == route) backStack.add(PlayerRoute(url, item?.title.orEmpty(), route.itemId))
                    },
                    item = item,
                    onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                )
            }
        },
    )
}
