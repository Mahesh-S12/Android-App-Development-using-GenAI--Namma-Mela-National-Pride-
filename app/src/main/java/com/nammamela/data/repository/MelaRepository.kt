package com.nammamela.data.repository

import com.nammamela.data.local.SeatDao
import com.nammamela.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date
import java.util.UUID

class MelaRepository(private val seatDao: SeatDao) {

    // Simulating remote/local storage for DramaPlay to allow global access and updates
    private val _currentPlay = MutableStateFlow(
        DramaPlay(
            id = "play_1",
            title = "Kurukshetra: The Epic War",
            posterUrl = "https://images.unsplash.com/photo-1594122230689-45899d9e6f69?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80",
            trailerUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            durationMinutes = 180,
            description = "Experience the monumental mythological epic brought to life with spectacular theatrical effects and powerful performances."
        )
    )
    val currentPlay: StateFlow<DramaPlay> = _currentPlay.asStateFlow()

    // Artist profiles with professional theatrical imagery
    private val _castList = MutableStateFlow(
        listOf(
            CastMember(
                id = "cast_1",
                name = "Dr. Shivaraj",
                role = CastRole.LEAD,
                imageUrl = "https://images.unsplash.com/photo-1534308143481-c55f00be8bd7?auto=format&fit=crop&w=400&q=80",
                bio = "A doyen of the stage with 35 years of experience in mythological dramas. Recipient of the 'Karnataka Kalashree' award.",
                awards = listOf("State Cultural Award", "Lifetime Achievement in Drama"),
                galleryUrls = listOf(
                    "https://images.unsplash.com/photo-1594122230689-45899d9e6f69?auto=format&fit=crop&w=400&q=80",
                    "https://images.unsplash.com/photo-1507676184212-d03ab07a01bf?auto=format&fit=crop&w=400&q=80"
                )
            ),
            CastMember(
                id = "cast_2",
                name = "Rangayana Raghu",
                role = CastRole.COMEDIAN,
                imageUrl = "https://images.unsplash.com/photo-1552058544-f2b08422138a?auto=format&fit=crop&w=400&q=80",
                bio = "The undisputed king of folk comedy. His timing and dialect connect instantly with rural audiences across the state.",
                awards = listOf("Best Comedian - Theater Association 2021"),
                galleryUrls = listOf("https://images.unsplash.com/photo-1583391733956-6c78276477e2?auto=format&fit=crop&w=400&q=80")
            ),
            CastMember(
                id = "cast_3",
                name = "Gubbi Veeranna Jr.",
                role = CastRole.SINGER,
                imageUrl = "https://images.unsplash.com/photo-1533174072545-7a4b6ad7a6c3?auto=format&fit=crop&w=400&q=80",
                bio = "Legacy artist and a master of 'Raga' based theater songs. His voice is the heartbeat of the 'Mela' performance.",
                awards = listOf("Golden Voice Award 2023", "Folk Singer Excellence"),
                galleryUrls = listOf("https://images.unsplash.com/photo-1493225255756-d9584f8606e9?auto=format&fit=crop&w=400&q=80")
            )
        )
    )
    val castList: StateFlow<List<CastMember>> = _castList.asStateFlow()

    private val _lastGeneratedTicket = MutableStateFlow<Ticket?>(null)
    val lastGeneratedTicket: StateFlow<Ticket?> = _lastGeneratedTicket.asStateFlow()

    fun updatePlayDetails(title: String, durationMinutes: Int) {
        val play = _currentPlay.value
        _currentPlay.value = play.copy(title = title, durationMinutes = durationMinutes)
    }

    suspend fun resetAllSeats() {
        seatDao.resetSeats()
    }

    fun generateTicket(seat: Seat) {
        val ticket = Ticket(
            bookingId = UUID.randomUUID().toString().substring(0, 8).uppercase(),
            playTitle = _currentPlay.value.title,
            seatId = seat.id,
            row = seat.row,
            seatNumber = seat.number,
            bookingTime = Date(),
            price = seat.price,
            qrContent = "NAMMA-MELA-TICKET-${seat.id}-${System.currentTimeMillis()}",
            isPaid = true
        )
        _lastGeneratedTicket.value = ticket
    }

    fun verifyPayment(transactionId: String): Boolean {
        // Simulated payment verification logic
        return transactionId.isNotEmpty()
    }

    fun getArtistById(id: String): CastMember? {
        return _castList.value.find { it.id == id }
    }
}
