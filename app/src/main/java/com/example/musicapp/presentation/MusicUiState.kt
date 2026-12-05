package com.example.musicapp.presentation

import com.example.musicapp.domain.model.MusicCatalog
import com.example.musicapp.domain.model.Track

enum class MusicTab(val label: String) { HOME("Home"), EXPLORE("Explore"), LIBRARY("Library") }

data class MusicUiState(
    val catalog: MusicCatalog,
    val tab: MusicTab = MusicTab.HOME,
    val currentTrackId: String,
    val isPlayerOpen: Boolean = false,
    val isPlaying: Boolean = false,
    val isShuffling: Boolean = false,
    val likedTrackIds: Set<String> = setOf("midnight-city-lights"),
    val searchQuery: String = "",
    val selectedGenre: String = "All",
    val selectedMood: String? = null
) {
    val currentTrack: Track get() = catalog.tracks.first { it.id == currentTrackId }
    val featuredTrack: Track get() = catalog.tracks.first { it.id == catalog.featuredTrackId }
    fun track(id: String): Track? = catalog.tracks.firstOrNull { it.id == id }
}
