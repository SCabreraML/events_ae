package com.pucetec.events.services

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.repositories.AttendeeRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class AttendeeServiceTest {

    @Mock
    lateinit var attendeeRepository: AttendeeRepository

    @InjectMocks
    lateinit var attendeeService: AttendeeService

    @Test
    fun `should create attendee successfully`() {
        val request = AttendeeRequest("John Doe", "john@example.com")
        val attendee = Attendee(id = 1L, name = "John Doe", email = "john@example.com")

        `when`(attendeeRepository.save(any(Attendee::class.java))).thenReturn(attendee)

        val response = attendeeService.createAttendee(request)

        assertEquals(1L, response.id)
        assertEquals("John Doe", response.name)
        assertEquals("john@example.com", response.email)
    }

    @Test
    fun `should throw BlankFieldException when name is blank`() {
        val request = AttendeeRequest("", "john@example.com")
        assertThrows<BlankFieldException> {
            attendeeService.createAttendee(request)
        }
    }

    @Test
    fun `should throw BlankFieldException when email is blank`() {
        val request = AttendeeRequest("John Doe", " ")
        assertThrows<BlankFieldException> {
            attendeeService.createAttendee(request)
        }
    }
}
