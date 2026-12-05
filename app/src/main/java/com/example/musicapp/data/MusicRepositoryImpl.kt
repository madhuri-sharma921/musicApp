package com.example.musicapp.data

import com.example.musicapp.domain.model.Artwork
import com.example.musicapp.domain.model.MusicCatalog
import com.example.musicapp.domain.model.Track
import com.example.musicapp.domain.repository.MusicRepository

class MusicRepositoryImpl : MusicRepository {
    override fun getCatalog() = MusicCatalog(
        tracks = listOf(
            Track("midnight-city-lights", "Midnight City Lights", "Nova Lisa", Artwork.MIDNIGHT, "3:40", "Energy", "Pop"),
            Track("after-hours", "After Hours", "The Weekenders", Artwork.SUNSET, "3:52", "Chill", "Indie"),
            Track("slow-motion", "Slow Motion", "Mila June", Artwork.CHILL, "3:18", "Chill", "Pop"),
            Track("island-time", "Island Time", "Palm Avenue", Artwork.TRAVEL, "4:02", "Feel good", "Electronic"),
            Track("blue-hour", "Blue Hour", "Arlo North", Artwork.ENERGY, "3:26", "Energy", "Electronic"),
            Track("still-water", "Still Water", "Lena Shore", Artwork.FOCUS, "3:44", "Focus", "Indie"),
            Track("golden", "Golden", "June Wilder", Artwork.RELAX, "3:31", "Relax", "Pop"),
            Track("soft-place", "A Softer Place", "Mira Sol", Artwork.FEEL_GOOD, "2:58", "Feel good", "Indie"),
            Track("velvet-sky", "Velvet Sky", "The New Shapes", Artwork.INDIE, "3:12", "Energy", "Rock"),
            Track("sunday-morning", "Sunday Morning", "Sofia Lane", Artwork.PORTRAIT, "3:35", "Relax", "Pop")
        ),
        featuredTrackId = "after-hours",
        recentlyPlayedIds = listOf("midnight-city-lights", "slow-motion", "still-water", "velvet-sky")
    )
}
