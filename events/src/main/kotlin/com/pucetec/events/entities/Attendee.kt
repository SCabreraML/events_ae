package com.pucetec.events.entities

import jakarta.persistence.*

@Entity
@Table(name = "attendees")
class Attendee(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var email: String
)
