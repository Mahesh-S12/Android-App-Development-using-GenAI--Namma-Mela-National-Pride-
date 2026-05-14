package com.nammamela.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nammamela.data.model.Seat
import kotlinx.coroutines.flow.Flow

@Dao
interface SeatDao {
    @Query("SELECT * FROM seats ORDER BY row, number")
    fun getSeats(): Flow<List<Seat>>

    @Query("UPDATE seats SET isReserved = :isReserved WHERE id = :seatId")
    suspend fun updateSeatStatus(seatId: String, isReserved: Boolean)

    @Query("UPDATE seats SET isReserved = 0")
    suspend fun resetSeats()
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeats(seats: List<Seat>)
}
