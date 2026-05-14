package com.nammamela.data.model

enum class CastRole {
    LEAD, COMEDIAN, SINGER
}

data class CastMember(
    val id: String,
    val name: String,
    val role: CastRole,
    val imageUrl: String,
    val bio: String = "Experienced artist in rural theater.",
    val awards: List<String> = emptyList(),
    val galleryUrls: List<String> = emptyList()
)
