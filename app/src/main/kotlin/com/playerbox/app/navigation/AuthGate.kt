package com.playerbox.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.playerbox.app.auth.FirebaseAuthRepository
import com.playerbox.presentation.AuthViewModel
import com.playerbox.ui.mobile.MobileLoginScreen
import com.playerbox.ui.tv.TvLoginScreen

/** Mostra o login até haver uma conta conectada. */
@Composable
fun AuthGate(isTv: Boolean) {
    val auth: AuthViewModel = viewModel { AuthViewModel(FirebaseAuthRepository()) }
    val state by auth.state.collectAsStateWithLifecycle()

    when {
        state.isSignedIn && isTv -> TvNavigation(email = state.email.orEmpty(), onSignOut = auth::signOut)
        state.isSignedIn -> MobileNavigation(email = state.email.orEmpty(), onSignOut = auth::signOut)
        isTv -> TvLoginScreen(state, auth::signIn, auth::signUp, auth::resetPassword, auth::clearMessage)
        else -> MobileLoginScreen(state, auth::signIn, auth::signUp, auth::resetPassword, auth::clearMessage)
    }
}
