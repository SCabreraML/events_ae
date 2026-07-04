package com.pucetec.exam2.services

import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.ParkingSpaceStatus
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.BusinessException
import com.pucetec.exam2.exceptions.ParkingFullException
import com.pucetec.exam2.exceptions.ResourceNotFoundException
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.util.*

@ExtendWith(MockitoExtension::class)
class ParkingServiceTest {

    @Mock
    lateinit var parkingSpaceRepository: ParkingSpaceRepository

    @Mock
    lateinit var ticketRepository: TicketRepository

    @InjectMocks
    lateinit var parkingService: ParkingService

    @Test
    fun `getAvailableSpaces should return available spaces`() {
        val spaces = listOf(ParkingSpace(1L, "A1", ParkingSpaceStatus.AVAILABLE))
        `when`(parkingSpaceRepository.findByStatus(ParkingSpaceStatus.AVAILABLE)).thenReturn(spaces)

        val result = parkingService.getAvailableSpaces()

        assertEquals(1, result.size)
        assertEquals("A1", result[0].code)
        verify(parkingSpaceRepository).findByStatus(ParkingSpaceStatus.AVAILABLE)
    }

    @Test
    fun `registerEntry should succeed when space available`() {
        val plate = "ABC-123"
        val space = ParkingSpace(1L, "A1", ParkingSpaceStatus.AVAILABLE)

        `when`(parkingSpaceRepository.countByStatus(ParkingSpaceStatus.OCCUPIED)).thenReturn(0)
        `when`(ticketRepository.findByPlateAndExitTimeIsNull(plate)).thenReturn(Optional.empty())
        `when`(parkingSpaceRepository.findByStatus(ParkingSpaceStatus.AVAILABLE)).thenReturn(listOf(space))
        `when`(parkingSpaceRepository.save(any(ParkingSpace::class.java))).thenAnswer { it.arguments[0] as ParkingSpace }
        `when`(ticketRepository.save(any(Ticket::class.java))).thenAnswer { it.arguments[0] as Ticket }

        val result = parkingService.registerEntry(plate)

        assertNotNull(result)
        assertEquals(plate, result.plate)
        assertEquals(ParkingSpaceStatus.OCCUPIED, space.status)
        verify(parkingSpaceRepository).save(space)
        verify(ticketRepository).save(any(Ticket::class.java))
    }

    @Test
    fun `registerEntry should throw ParkingFullException when full`() {
        val plate = "ABC-123"
        `when`(parkingSpaceRepository.countByStatus(ParkingSpaceStatus.OCCUPIED)).thenReturn(20)

        assertThrows(ParkingFullException::class.java) {
            parkingService.registerEntry(plate)
        }
    }

    @Test
    fun `registerEntry should throw BusinessException when vehicle already in`() {
        val plate = "ABC-123"
        val ticket = Ticket(plate = plate, parkingSpace = ParkingSpace(1L, "A1"))

        `when`(parkingSpaceRepository.countByStatus(ParkingSpaceStatus.OCCUPIED)).thenReturn(0)
        `when`(ticketRepository.findByPlateAndExitTimeIsNull(plate)).thenReturn(Optional.of(ticket))

        assertThrows(BusinessException::class.java) {
            parkingService.registerEntry(plate)
        }
    }

    @Test
    fun `registerEntry should throw ResourceNotFoundException when no space available in DB`() {
        val plate = "ABC-123"

        `when`(parkingSpaceRepository.countByStatus(ParkingSpaceStatus.OCCUPIED)).thenReturn(10)
        `when`(ticketRepository.findByPlateAndExitTimeIsNull(plate)).thenReturn(Optional.empty())
        `when`(parkingSpaceRepository.findByStatus(ParkingSpaceStatus.AVAILABLE)).thenReturn(emptyList())

        assertThrows(ResourceNotFoundException::class.java) {
            parkingService.registerEntry(plate)
        }
    }

    @Test
    fun `registerExit should succeed`() {
        val plate = "ABC-123"
        val space = ParkingSpace(1L, "A1", ParkingSpaceStatus.OCCUPIED)
        val ticket = Ticket(id = 1L, plate = plate, parkingSpace = space)

        `when`(ticketRepository.findByPlateAndExitTimeIsNull(plate)).thenReturn(Optional.of(ticket))
        `when`(parkingSpaceRepository.save(any(ParkingSpace::class.java))).thenAnswer { it.arguments[0] as ParkingSpace }
        `when`(ticketRepository.save(any(Ticket::class.java))).thenAnswer { it.arguments[0] as Ticket }

        val result = parkingService.registerExit(plate)

        assertNotNull(result.exitTime)
        assertEquals(ParkingSpaceStatus.AVAILABLE, space.status)
        verify(parkingSpaceRepository).save(space)
        verify(ticketRepository).save(ticket)
    }

    @Test
    fun `registerExit should throw ResourceNotFoundException when no active ticket`() {
        val plate = "ABC-123"
        `when`(ticketRepository.findByPlateAndExitTimeIsNull(plate)).thenReturn(Optional.empty())

        assertThrows(ResourceNotFoundException::class.java) {
            parkingService.registerExit(plate)
        }
    }
}
