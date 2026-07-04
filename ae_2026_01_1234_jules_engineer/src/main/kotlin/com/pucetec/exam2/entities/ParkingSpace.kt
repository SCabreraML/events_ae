package com.pucetec.exam2.entities

import jakarta.persistence.*

enum class ParkingSpaceStatus {
    AVAILABLE,
    OCCUPIED
}

@Entity
@Table(name = "parking_spaces")
class ParkingSpace(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true)
    val code: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ParkingSpaceStatus = ParkingSpaceStatus.AVAILABLE
)
