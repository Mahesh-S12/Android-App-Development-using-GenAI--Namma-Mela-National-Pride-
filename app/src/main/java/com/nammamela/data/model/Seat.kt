package com.nammamela.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "seats")
data class Seat(
    @PrimaryKey val id: String,
    val row: String,
    val number: Int,
    val isReserved: Boolean,
    val category: String = "General", // VIP, Gold, General
    val price: Double = 100.0
)
