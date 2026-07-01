package com.pucetec.events.repositories

import com.pucetec.events.entities.Attendee
import com.pucetec.events.entities.Reservation
import com.pucetec.events.entities.ReservationStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ReservationRepository : JpaRepository<Reservation, Long> {
    fun countByAttendeeAndStatus(attendee: Attendee, status: ReservationStatus): Int
}
