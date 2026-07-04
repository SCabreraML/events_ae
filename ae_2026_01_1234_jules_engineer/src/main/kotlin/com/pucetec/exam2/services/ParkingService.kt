package com.pucetec.exam2.services

import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.ParkingSpaceStatus
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.BusinessException
import com.pucetec.exam2.exceptions.ParkingFullException
import com.pucetec.exam2.exceptions.ResourceNotFoundException
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ParkingService(
    private val parkingSpaceRepository: ParkingSpaceRepository,
    private val ticketRepository: TicketRepository
) {
    private val log = LoggerFactory.getLogger(ParkingService::class.java)
    private val capacidad = 20

    fun getAvailableSpaces(): List<ParkingSpace> {
        log.info("Fetching available parking spaces")
        return parkingSpaceRepository.findByStatus(ParkingSpaceStatus.AVAILABLE)
    }

    @Transactional
    fun registerEntry(plate: String): Ticket {
        log.info("Registering entry for vehicle with plate: $plate")

        // Validation: Capacity
        val occupiedCount = parkingSpaceRepository.countByStatus(ParkingSpaceStatus.OCCUPIED)
        if (occupiedCount >= capacidad) {
            log.warn("Parking is full. Capacity: $capacidad")
            throw ParkingFullException("Parking is full")
        }

        // Additional validation: Vehicle already in
        ticketRepository.findByPlateAndExitTimeIsNull(plate).ifPresent {
            log.warn("Vehicle with plate $plate is already in the parking lot")
            throw BusinessException("Vehicle is already in the parking lot")
        }

        val availableSpace = parkingSpaceRepository.findByStatus(ParkingSpaceStatus.AVAILABLE)
            .firstOrNull() ?: throw ResourceNotFoundException("No available spaces found")

        availableSpace.status = ParkingSpaceStatus.OCCUPIED
        parkingSpaceRepository.save(availableSpace)

        val ticket = Ticket(
            plate = plate,
            parkingSpace = availableSpace
        )
        return ticketRepository.save(ticket)
    }

    @Transactional
    fun registerExit(plate: String): Ticket {
        log.info("Registering exit for vehicle with plate: $plate")

        val ticket = ticketRepository.findByPlateAndExitTimeIsNull(plate)
            .orElseThrow {
                log.warn("No active ticket found for plate: $plate")
                ResourceNotFoundException("Active ticket not found for plate: $plate")
            }

        ticket.exitTime = LocalDateTime.now()
        val space = ticket.parkingSpace
        space.status = ParkingSpaceStatus.AVAILABLE
        parkingSpaceRepository.save(space)

        return ticketRepository.save(ticket)
    }
}
