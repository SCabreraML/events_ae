package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.entities.Event
import com.pucetec.events.entities.Reservation
import com.pucetec.events.entities.ReservationStatus
import com.pucetec.events.exceptions.*
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class ReservationServiceTest {

    @Mock
    lateinit var reservationRepository: ReservationRepository
    @Mock
    lateinit var attendeeRepository: AttendeeRepository
    @Mock
    lateinit var eventRepository: EventRepository

    @InjectMocks
    lateinit var reservationService: ReservationService

    @Test
    fun `should get all reservations`() {
        val attendee = Attendee(1L, "John", "john@example.com")
        val event = Event(1L, "Concert", "Stadium", 100, 100)
        val reservations = listOf(
            Reservation(1L, attendee, event, ReservationStatus.ACTIVE)
        )
        `when`(reservationRepository.findAll()).thenReturn(reservations)

        val result = reservationService.getAllReservations()

        assertEquals(1, result.size)
        assertEquals("ACTIVE", result[0].status)
    }

    @Test
    fun `should create reservation successfully`() {
        val attendee = Attendee(1L, "John", "john@example.com")
        val event = Event(1L, "Concert", "Stadium", 100, 10)
        val request = ReservationRequest(1L, 1L)
        val reservation = Reservation(1L, attendee, event, ReservationStatus.ACTIVE)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        `when`(reservationRepository.countByAttendeeAndStatus(attendee, ReservationStatus.ACTIVE)).thenReturn(0)
        `when`(reservationRepository.save(any(Reservation::class.java))).thenReturn(reservation)

        val result = reservationService.createReservation(request)

        assertEquals(1L, result.id)
        assertEquals("ACTIVE", result.status)
        assertEquals(9, event.availableTickets)
        verify(eventRepository).save(event)
    }

    @Test
    fun `should throw AttendeeNotFoundException when attendee does not exist`() {
        val request = ReservationRequest(1L, 1L)
        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.empty())

        assertThrows<AttendeeNotFoundException> {
            reservationService.createReservation(request)
        }
    }

    @Test
    fun `should throw EventNotFoundException when event does not exist`() {
        val attendee = Attendee(1L, "John", "john@example.com")
        val request = ReservationRequest(1L, 1L)
        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.empty())

        assertThrows<EventNotFoundException> {
            reservationService.createReservation(request)
        }
    }

    @Test
    fun `should throw SoldOutException when no tickets available`() {
        val attendee = Attendee(1L, "John", "john@example.com")
        val event = Event(1L, "Concert", "Stadium", 100, 0)
        val request = ReservationRequest(1L, 1L)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))

        assertThrows<SoldOutException> {
            reservationService.createReservation(request)
        }
    }

    @Test
    fun `should throw ReservationLimitExceededException when attendee has 4 active reservations`() {
        val attendee = Attendee(1L, "John", "john@example.com")
        val event = Event(1L, "Concert", "Stadium", 100, 10)
        val request = ReservationRequest(1L, 1L)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        `when`(reservationRepository.countByAttendeeAndStatus(attendee, ReservationStatus.ACTIVE)).thenReturn(4)

        assertThrows<ReservationLimitExceededException> {
            reservationService.createReservation(request)
        }
    }

    @Test
    fun `should cancel reservation successfully`() {
        val attendee = Attendee(1L, "John", "john@example.com")
        val event = Event(1L, "Concert", "Stadium", 100, 9)
        val reservation = Reservation(1L, attendee, event, ReservationStatus.ACTIVE)

        `when`(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation))
        `when`(reservationRepository.save(any(Reservation::class.java))).thenReturn(reservation)

        val result = reservationService.cancelReservation(1L)

        assertEquals("CANCELLED", result.status)
        assertEquals(10, event.availableTickets)
        verify(eventRepository).save(event)
    }

    @Test
    fun `should throw ReservationNotFoundException when reservation does not exist`() {
        `when`(reservationRepository.findById(1L)).thenReturn(Optional.empty())

        assertThrows<ReservationNotFoundException> {
            reservationService.cancelReservation(1L)
        }
    }

    @Test
    fun `should throw ReservationAlreadyCancelledException when reservation is already cancelled`() {
        val attendee = Attendee(1L, "John", "john@example.com")
        val event = Event(1L, "Concert", "Stadium", 100, 10)
        val reservation = Reservation(1L, attendee, event, ReservationStatus.CANCELLED)

        `when`(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation))

        assertThrows<ReservationAlreadyCancelledException> {
            reservationService.cancelReservation(1L)
        }
    }
}
