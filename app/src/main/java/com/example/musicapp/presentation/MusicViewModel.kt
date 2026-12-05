package com.example.musicapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.musicapp.domain.repository.MusicRepository
import com.example.musicapp.domain.usecase.GetMusicCatalog
import com.example.musicapp.domain.usecase.ToggleFavorite
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MusicViewModel(repository: MusicRepository) : ViewModel() {
    private val toggleFavorite = ToggleFavorite()
    private val _state = MutableStateFlow(
        GetMusicCatalog(repository)().let { catalog ->
            MusicUiState(catalog = catalog, currentTrackId = catalog.tracks.first().id)
        }
    )
    val state: StateFlow<MusicUiState> = _state.asStateFlow()

    fun navigate(tab: MusicTab) = _state.update { it.copy(tab = tab, selectedMood = null) }
    fun exploreMood(mood: String) = _state.update {
        it.copy(tab = MusicTab.EXPLORE, selectedGenre = "All", searchQuery = "", selectedMood = mood)
    }
    fun openPlayer() = _state.update { it.copy(isPlayerOpen = true) }
    fun closePlayer() = _state.update { it.copy(isPlayerOpen = false) }
    fun playTrack(trackId: String) = _state.update { it.copy(currentTrackId = trackId, isPlaying = true) }
    fun togglePlayback() = _state.update { it.copy(isPlaying = !it.isPlaying) }
    fun toggleShuffle() = _state.update { it.copy(isShuffling = !it.isShuffling) }
    fun skip(direction: Int) = _state.update {
        val tracks = it.catalog.tracks
        val current = tracks.indexOfFirst { track -> track.id == it.currentTrackId }.coerceAtLeast(0)
        val nextTrack = if (it.isShuffling && direction > 0 && tracks.size > 1) {
            tracks.filterNot { track -> track.id == it.currentTrackId }.random()
        } else {
            tracks[(current + direction + tracks.size) % tracks.size]
        }
        it.copy(currentTrackId = nextTrack.id, isPlaying = true)
    }
    fun toggleFavorite(trackId: String) = _state.update {
        it.copy(likedTrackIds = toggleFavorite(it.likedTrackIds, trackId))
    }
    fun updateSearch(query: String) = _state.update { it.copy(searchQuery = query) }
    fun selectGenre(genre: String) = _state.update { it.copy(selectedGenre = genre) }
    fun selectMood(mood: String?) = _state.update { it.copy(selectedMood = mood) }
    fun resetFilters() = _state.update { it.copy(selectedGenre = "All", selectedMood = null, searchQuery = "") }

    class Factory(private val repository: MusicRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(MusicViewModel::class.java))
            return MusicViewModel(repository) as T
        }
    }
}
