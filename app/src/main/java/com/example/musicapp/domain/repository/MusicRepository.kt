package com.example.musicapp.domain.repository

import com.example.musicapp.domain.model.MusicCatalog

interface MusicRepository {
    fun getCatalog(): MusicCatalog
}
