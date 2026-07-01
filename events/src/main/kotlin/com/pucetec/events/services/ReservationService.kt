package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.entities.Reservation
import com.pucetec.events.entities.ReservationStatus
import com.pucetec.events.exceptions.*
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ReservationService(
    private val reservationRepository: ReservationRepository,
    private val attendeeRepository: AttendeeRepository,
    private val eventRepository: EventRepository
) {

    fun getAllReservations(): List<ReservationResponse> {
        return reservationRepository.findAll().map { it.toResponse() }
    }

    @Transactional
    fun createReservation(request: ReservationRequest): ReservationResponse {
        val attendee = attendeeRepository.findById(request.attendeeId)
            .orElseThrow { AttendeeNotFoundException("Attendee not found with id: ${request.attendeeId}") }

        val event = eventRepository.findById(request.eventId)
            .orElseThrow { EventNotFoundException("Event not found with id: ${request.eventId}") }

        if (event.availableTickets <= 0) {
            throw SoldOutException("No available tickets for this event")
        }

        val activeReservationsCount = reservationRepository.countByAttendeeAndStatus(attendee, ReservationStatus.ACTIVE)
        if (activeReservationsCount >= 4) {
            throw ReservationLimitExceededException("Attendee has reached the limit of 4 active reservations")
        }

        val reservation = Reservation(
            attendee = attendee,
            event = event,
            status = ReservationStatus.ACTIVE,
            createdAt = LocalDateTime.now()
        )

        event.availableTickets -= 1
        eventRepository.save(event)

        return reservationRepository.save(reservation).toResponse()
    }

    @Transactional
    fun cancelReservation(id: Long): ReservationResponse {
        val reservation = reservationRepository.findById(id)
            .orElseThrow { ReservationNotFoundException("Reservation not found with id: $id") }

        if (reservation.status == ReservationStatus.CANCELLED) {
            throw ReservationAlreadyCancelledException("Reservation is already cancelled")
        }

        reservation.status = ReservationStatus.CANCELLED
        val event = reservation.event
        event.availableTickets += 1
        eventRepository.save(event)

        return reservationRepository.save(reservation).toResponse()
    }
}
