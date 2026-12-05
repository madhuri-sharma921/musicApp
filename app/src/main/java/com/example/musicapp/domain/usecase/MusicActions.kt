package com.example.musicapp.domain.usecase

import com.example.musicapp.domain.model.MusicCatalog
import com.example.musicapp.domain.repository.MusicRepository

class GetMusicCatalog(private val repository: MusicRepository) {
    operator fun invoke(): MusicCatalog = repository.getCatalog()
}

class ToggleFavorite {
    operator fun invoke(current: Set<String>, trackId: String): Set<String> =
        if (trackId in current) current - trackId else current + trackId
}
