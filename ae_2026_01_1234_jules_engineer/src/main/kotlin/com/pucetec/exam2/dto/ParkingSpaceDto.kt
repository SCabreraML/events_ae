package com.pucetec.exam2.dto

import com.pucetec.exam2.entities.ParkingSpaceStatus

data class ParkingSpaceResponse(
    val id: Long,
    val code: String,
    val status: ParkingSpaceStatus
)
