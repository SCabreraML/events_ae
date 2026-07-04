package com.pucetec.exam2

import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.ParkingSpaceStatus
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean

@SpringBootApplication
class ParkingApplication {
    @Bean
    fun initData(parkingSpaceRepository: ParkingSpaceRepository) = CommandLineRunner {
        if (parkingSpaceRepository.count() == 0L) {
            val spaces = (1..20).map { i ->
                ParkingSpace(code = "P-${i.toString().padStart(2, '0')}", status = ParkingSpaceStatus.AVAILABLE)
            }
            parkingSpaceRepository.saveAll(spaces)
        }
    }
}

fun main(args: Array<String>) {
    runApplication<ParkingApplication>(*args)
}
