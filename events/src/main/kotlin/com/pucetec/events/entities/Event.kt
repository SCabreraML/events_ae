package com.pucetec.events.entities

import jakarta.persistence.*

@Entity
@Table(name = "events")
class Event(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var venue: String,

    @Column(nullable = false)
    var totalTickets: Int,

    @Column(nullable = false)
    var availableTickets: Int
)
