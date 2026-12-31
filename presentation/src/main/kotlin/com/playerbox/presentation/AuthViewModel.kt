package com.playerbox.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playerbox.core.data.AuthError
import com.playerbox.core.data.AuthException
import com.playerbox.core.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String? = null,
    val isLoading: Boolean = false,
    val message: String? = null,
) {
    val isSignedIn: Boolean get() = email != null
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState(email = repository.currentEmail()))
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isEmpty()) return showMessage("Preencha o e-mail e a senha.")
        execute { repository.signIn(email.trim(), password) }
    }

    fun signUp(email: String, password: String) {
        if (email.isBlank() || password.isEmpty()) return showMessage("Preencha o e-mail e a senha.")
        execute { repository.signUp(email.trim(), password) }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) return showMessage("Digite seu e-mail para recuperar a senha.")
        execute(success = "Se houver uma conta com esse e-mail, enviamos o link. Veja também o spam.") {
            repository.sendPasswordReset(email.trim())
        }
    }

    fun signOut() {
        repository.signOut()
        _state.value = AuthUiState()
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun showMessage(text: String) {
        _state.update { it.copy(message = text) }
    }

    private fun execute(success: String? = null, action: suspend () -> Unit) {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, message = null) }
        viewModelScope.launch {
            try {
                action()
                _state.value = AuthUiState(email = repository.currentEmail(), message = success)
            } catch (e: AuthException) {
                _state.update { it.copy(isLoading = false, message = e.error.toMessage()) }
            }
        }
    }

    private fun AuthError.toMessage(): String = when (this) {
        AuthError.INVALID_EMAIL -> "E-mail inválido."
        AuthError.WRONG_CREDENTIALS -> "E-mail ou senha incorretos."
        AuthError.EMAIL_IN_USE -> "Já existe uma conta com esse e-mail."
        AuthError.WEAK_PASSWORD -> "Senha fraca. Use pelo menos 6 caracteres."
        AuthError.NO_NETWORK -> "Sem conexão com a internet."
        AuthError.TOO_MANY_ATTEMPTS -> "Muitas tentativas. Aguarde um pouco."
        AuthError.UNKNOWN -> "Não foi possível concluir. Tente novamente."
    }
}
