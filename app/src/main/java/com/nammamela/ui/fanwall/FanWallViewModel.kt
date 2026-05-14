package com.nammamela.ui.fanwall

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.nammamela.data.model.FanComment
import java.util.UUID

class FanWallViewModel : ViewModel() {
    
    // Using MutableStateList to manage the state locally for the simulated fan wall
    private val _comments = mutableStateListOf<FanComment>()
    val comments: List<FanComment> get() = _comments

    fun postComment(message: String) {
        if (message.isBlank()) return
        
        val newComment = FanComment(
            id = UUID.randomUUID().toString(),
            userName = "Anonymous Fan", // Hardcoded user for this simulation
            message = message.trim()
        )
        
        // Add to the top of the list so new comments appear immediately
        _comments.add(0, newComment)
    }
}
