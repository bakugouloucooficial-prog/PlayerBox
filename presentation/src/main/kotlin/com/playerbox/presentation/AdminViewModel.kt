package com.playerbox.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playerbox.core.data.CatalogAdmin
import com.playerbox.core.data.CatalogException
import com.playerbox.core.model.Episode
import com.playerbox.core.model.MediaItem
import com.playerbox.core.model.MediaType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val items: List<MediaItem> = emptyList(),
    val isBusy: Boolean = false,
    val message: String? = null,
    /** Aumenta a cada alteração gravada; a tela usa para limpar o formulário. */
    val changes: Int = 0,
)

class AdminViewModel(private val admin: CatalogAdmin) : ViewModel() {
    private val _state = MutableStateFlow(AdminUiState())
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    fun load() = execute(changed = false) {}

    fun save(
        id: String,
        type: MediaType,
        title: String,
        subtitle: String,
        description: String,
        videoUrl: String,
        cover: String,
        episodes: List<Episode>,
    ) {
        val url = videoUrl.trim()
        val problem = when {
            title.isBlank() -> "Digite o nome."
            url.isNotEmpty() && !url.startsWith("https://") -> "O link do vídeo precisa começar com https://"
            episodes.any { !it.videoUrl.startsWith("https://") } -> "Os links dos episódios precisam começar com https://"
            else -> null
        }
        if (problem != null) {
            _state.update { it.copy(message = problem) }
            return
        }
        execute(changed = true, success = "Salvo.") {
            admin.save(
                MediaItem(id, type, title.trim(), subtitle.trim(), description.trim(), "🎬", url, cover,
                    if (type == MediaType.SERIES) episodes else emptyList(),
                ),
            )
        }
    }

    fun delete(id: String) = execute(changed = true, success = "Excluído.") { admin.delete(id) }

    private fun execute(changed: Boolean, success: String? = null, action: suspend () -> Unit) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, message = null) }
        viewModelScope.launch {
            try {
                action()
                if (changed) _state.update { it.copy(changes = it.changes + 1, message = success) }
                val items = admin.published()
                _state.update { it.copy(items = items, isBusy = false) }
            } catch (e: CatalogException) {
                _state.update { it.copy(isBusy = false, message = e.message) }
            }
        }
    }
}
