package com.nammamela.data.model

import java.util.Date

data class Ticket(
    val bookingId: String,
    val playTitle: String,
    val seatId: String,
    val row: String,
    val seatNumber: Int,
    val bookingTime: Date,
    val price: Double,
    val qrContent: String,
    val isPaid: Boolean = false
)
