package com.nammamela.data.model

data class FanComment(
    val id: String,
    val userName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
