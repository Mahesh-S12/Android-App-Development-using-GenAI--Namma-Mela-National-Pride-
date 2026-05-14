package com.nammamela.data.model

data class DramaPlay(
    val id: String,
    val title: String,
    val posterUrl: String,
    val trailerUrl: String? = null,
    val durationMinutes: Int,
    val description: String
)
