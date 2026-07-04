package com.pucetec.exam2.repositories

import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.ParkingSpaceStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ParkingSpaceRepository : JpaRepository<ParkingSpace, Long> {
    fun findByStatus(status: ParkingSpaceStatus): List<ParkingSpace>
    fun countByStatus(status: ParkingSpaceStatus): Long
}
