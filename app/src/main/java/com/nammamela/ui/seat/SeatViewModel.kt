package com.nammamela.ui.seat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammamela.data.local.SeatDao
import com.nammamela.data.model.Seat
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SeatViewModel(private val seatDao: SeatDao) : ViewModel() {

    // Read the seats from DB as a StateFlow
    val seats: StateFlow<List<Seat>> = seatDao.getSeats()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun initializeSeatsIfEmpty() {
        viewModelScope.launch {
            // Simulating theater seating generation: 10 rows (A-J), 5 columns
            val mockSeats = mutableListOf<Seat>()
            val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J")
            for (row in rows) {
                val category = when (row) {
                    "A", "B" -> "VIP"
                    "C", "D", "E" -> "Gold"
                    else -> "General"
                }
                val price = when (category) {
                    "VIP" -> 500.0
                    "Gold" -> 250.0
                    else -> 100.0
                }
                for (number in 1..5) {
                    mockSeats.add(
                        Seat(
                            id = "${row}_${number}",
                            row = row,
                            number = number,
                            isReserved = Math.random() < 0.2,
                            category = category,
                            price = price
                        )
                    )
                }
            }
            seatDao.insertSeats(mockSeats)
        }
    }

    fun reserveSeat(seatId: String) {
        viewModelScope.launch {
            seatDao.updateSeatStatus(seatId, true)
        }
    }
}
