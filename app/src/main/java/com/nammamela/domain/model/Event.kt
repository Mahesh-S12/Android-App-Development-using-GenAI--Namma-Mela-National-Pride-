package com.nammamela.domain.model

data class Event(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val rating: Double,
    val genre: String,
    val duration: String
)
