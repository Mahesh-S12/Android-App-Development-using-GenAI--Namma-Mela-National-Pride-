package com.nammamela.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammamela.data.model.CastMember
import com.nammamela.data.model.DramaPlay
import com.nammamela.data.repository.MelaRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: MelaRepository) : ViewModel() {
    
    // Connected to the Repository to allow global state updates
    val tonightPlay: StateFlow<DramaPlay> = repository.currentPlay
    val castList: StateFlow<List<CastMember>> = repository.castList

    fun updatePlayDetails(newTitle: String, newDuration: Int) {
        repository.updatePlayDetails(newTitle, newDuration)
    }

    fun resetSeats() {
        viewModelScope.launch {
            repository.resetAllSeats()
        }
    }
}

class HomeViewModelFactory(private val repository: MelaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
