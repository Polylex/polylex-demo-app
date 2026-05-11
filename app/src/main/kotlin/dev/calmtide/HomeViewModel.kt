package dev.calmtide

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.polylex.Polylex
import dev.polylex.PolylexException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for the demo's footer status line. The home content itself
 * is fully driven by stringResource() — Polylex's ContextWrapper
 * handles the translation lookup transparently, so the UI doesn't
 * need to plumb anything.
 */
sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Active(
        val locale: String,
        val translationCount: Int,
    ) : HomeUiState

    data class Error(val message: String) : HomeUiState
}

class HomeViewModel : ViewModel() {

    private val _state = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun refresh(force: Boolean = false) {
        viewModelScope.launch {
            try {
                if (force) Polylex.forceRefresh() else Polylex.refresh()
                _state.value = HomeUiState.Active(
                    locale = Polylex.activeLocale() ?: "?",
                    translationCount = Polylex.translationCount(),
                )
            } catch (e: PolylexException) {
                _state.value = HomeUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    /**
     * Pre-fetch the chosen locale; on success, invoke [onApplied] which
     * the activity uses to flip the AppCompat application locale and
     * recreate itself. Per the SDK's preflight pattern — never commit
     * a locale switch that can't actually be served.
     */
    fun switchToLocale(localeTag: String, onApplied: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val ok = Polylex.setActiveLocale(localeTag)
                if (ok) {
                    _state.value = HomeUiState.Active(
                        locale = Polylex.activeLocale() ?: localeTag,
                        translationCount = Polylex.translationCount(),
                    )
                }
                onApplied(ok)
            } catch (e: PolylexException) {
                _state.value = HomeUiState.Error(e.message ?: "Unknown error")
                onApplied(false)
            }
        }
    }
}
