package com.example.musicapp.domain.model

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val artwork: Artwork,
    val duration: String,
    val mood: String,
    val genre: String
)

enum class Artwork { MIDNIGHT, SUNSET, CHILL, TRAVEL, ENERGY, FOCUS, RELAX, FEEL_GOOD, INDIE, PORTRAIT }

data class MusicCatalog(
    val tracks: List<Track>,
    val featuredTrackId: String,
    val recentlyPlayedIds: List<String>
)

