package com.playerbox.app.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.playerbox.app.profile.ProfilePhotoStore
import com.playerbox.presentation.CatalogUiState
import com.playerbox.presentation.CatalogViewModel
import com.playerbox.ui.mobile.MobileDetailsScreen
import com.playerbox.ui.mobile.MobileHomeScreen
import com.playerbox.ui.mobile.MobileProfileScreen
import com.playerbox.ui.mobile.ProfileAvatar
import kotlinx.coroutines.launch

@Composable
fun MobileNavigation(email: String, onSignOut: () -> Unit) {
    val viewModel: CatalogViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(HomeRoute)

    val context = LocalContext.current
    val photoStore = remember { ProfilePhotoStore(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var photo by remember(email) { mutableStateOf<ImageBitmap?>(null) }
    var photoMessage by remember(email) { mutableStateOf<String?>(null) }
    LaunchedEffect(email) { photo = photoStore.load(email) }

    // Seletor de fotos do Android: não pede permissão de acesso à galeria.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = photoStore.save(email, uri)
                if (saved != null) photo = saved
                photoMessage = if (saved == null) "Não foi possível usar essa imagem." else null
            }
        }
    }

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
                    account = {
                        ProfileAvatar(
                            photo = photo,
                            email = email,
                            size = 40.dp,
                            modifier = Modifier.clickable {
                                if (backStack.lastOrNull() == HomeRoute) backStack.add(ProfileRoute)
                            },
                        )
                    },
                )
            }
            entry<ProfileRoute> {
                MobileProfileScreen(
                    email = email,
                    photo = photo,
                    message = photoMessage,
                    onPickPhoto = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onRemovePhoto = {
                        scope.launch {
                            photoStore.delete(email)
                            photo = null
                            photoMessage = null
                        }
                    },
                    onSignOut = onSignOut,
                    onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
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
