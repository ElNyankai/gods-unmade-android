package com.sixseven.godsunmade.ui.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sixseven.godsunmade.data.model.Player
import com.sixseven.godsunmade.data.repository.LeaderboardRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

sealed interface LeaderboardUiState {
    data object Loading : LeaderboardUiState
    data class Success(val podio: List<Player>, val resto: List<Player>, val fromCache: Boolean = false) : LeaderboardUiState
    data class Error(val mensaje: String) : LeaderboardUiState
}

// WhileSubscribed detaches Firestore when the screen is no longer observed.
@OptIn(ExperimentalCoroutinesApi::class)
class LeaderboardViewModel(repository: LeaderboardRepository) : ViewModel() {
    private val retry = MutableStateFlow(0)
    val uiState: StateFlow<LeaderboardUiState> = retry.flatMapLatest {
        repository.observePlayers()
            .map { snapshot -> LeaderboardUiState.Success(snapshot.players.take(3), snapshot.players.drop(3), snapshot.fromCache) as LeaderboardUiState }
            .onStart { emit(LeaderboardUiState.Loading) }
            .catch { emit(LeaderboardUiState.Error(it.message ?: "No se pudo cargar el ranking")) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LeaderboardUiState.Loading)

    fun cargar() { retry.update { it + 1 } }
}
