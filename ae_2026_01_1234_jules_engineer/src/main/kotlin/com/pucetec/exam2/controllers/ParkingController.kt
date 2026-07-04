package com.pucetec.exam2.controllers

import com.pucetec.exam2.dto.EntryRequest
import com.pucetec.exam2.dto.ExitRequest
import com.pucetec.exam2.dto.ParkingSpaceResponse
import com.pucetec.exam2.dto.TicketResponse
import com.pucetec.exam2.mappers.toResponse
import com.pucetec.exam2.services.ParkingService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/parking")
class ParkingController(private val parkingService: ParkingService) {

    @GetMapping("/available")
    fun getAvailableSpaces(): List<ParkingSpaceResponse> {
        return parkingService.getAvailableSpaces().map { it.toResponse() }
    }

    @PostMapping("/entry")
    fun registerEntry(@RequestBody request: EntryRequest): TicketResponse {
        return parkingService.registerEntry(request.plate).toResponse()
    }

    @PostMapping("/exit")
    fun registerExit(@RequestBody request: ExitRequest): TicketResponse {
        return parkingService.registerExit(request.plate).toResponse()
    }
}
