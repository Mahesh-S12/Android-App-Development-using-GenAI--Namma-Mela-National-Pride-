package com.nammamela.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nammamela.data.model.Seat

@Database(entities = [Seat::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun seatDao(): SeatDao
}
