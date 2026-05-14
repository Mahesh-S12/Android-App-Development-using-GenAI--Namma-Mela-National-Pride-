package com.nammamela.ui.seat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nammamela.data.local.SeatDao

class SeatViewModelFactory(private val seatDao: SeatDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SeatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SeatViewModel(seatDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
