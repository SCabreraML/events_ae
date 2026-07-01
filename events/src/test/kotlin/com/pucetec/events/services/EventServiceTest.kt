package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.entities.Event
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.InvalidCapacityException
import com.pucetec.events.repositories.EventRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.util.*

@ExtendWith(MockitoExtension::class)
class EventServiceTest {

    @Mock
    lateinit var eventRepository: EventRepository

    @InjectMocks
    lateinit var eventService: EventService

    @Test
    fun `should get all events`() {
        val events = listOf(
            Event(1L, "Concert", "Stadium", 100, 100),
            Event(2L, "Festival", "Park", 200, 150)
        )
        `when`(eventRepository.findAll()).thenReturn(events)

        val result = eventService.getAllEvents()

        assertEquals(2, result.size)
        assertEquals("Concert", result[0].name)
        assertEquals("Festival", result[1].name)
    }

    @Test
    fun `should get event by id`() {
        val event = Event(1L, "Concert", "Stadium", 100, 100)
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))

        val result = eventService.getEventById(1L)

        assertEquals(1L, result.id)
        assertEquals("Concert", result.name)
    }

    @Test
    fun `should throw EventNotFoundException when event does not exist`() {
        `when`(eventRepository.findById(1L)).thenReturn(Optional.empty())

        assertThrows<EventNotFoundException> {
            eventService.getEventById(1L)
        }
    }

    @Test
    fun `should create event successfully`() {
        val request = EventRequest("Concert", "Stadium", 100)
        val event = Event(1L, "Concert", "Stadium", 100, 100)

        `when`(eventRepository.save(any(Event::class.java))).thenReturn(event)

        val result = eventService.createEvent(request)

        assertEquals(1L, result.id)
        assertEquals(100, result.availableTickets)
    }

    @Test
    fun `should throw BlankFieldException when name is blank`() {
        val request = EventRequest("", "Stadium", 100)
        assertThrows<BlankFieldException> {
            eventService.createEvent(request)
        }
    }

    @Test
    fun `should throw BlankFieldException when venue is blank`() {
        val request = EventRequest("Concert", "", 100)
        assertThrows<BlankFieldException> {
            eventService.createEvent(request)
        }
    }

    @Test
    fun `should throw InvalidCapacityException when totalTickets is less than 1`() {
        val request = EventRequest("Concert", "Stadium", 0)
        assertThrows<InvalidCapacityException> {
            eventService.createEvent(request)
        }
    }
}
