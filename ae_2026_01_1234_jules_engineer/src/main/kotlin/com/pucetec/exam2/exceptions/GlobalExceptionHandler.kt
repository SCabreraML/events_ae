package com.pucetec.exam2.exceptions

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

data class ExceptionResponse(
    val message: String?,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val status: Int
)

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ParkingFullException::class)
    fun handleParkingFull(ex: ParkingFullException): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message, status = HttpStatus.CONFLICT.value())
        return ResponseEntity(response, HttpStatus.CONFLICT)
    }

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFound(ex: ResourceNotFoundException): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message, status = HttpStatus.NOT_FOUND.value())
        return ResponseEntity(response, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(ex: BusinessException): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message, status = HttpStatus.BAD_REQUEST.value())
        return ResponseEntity(response, HttpStatus.BAD_REQUEST)
    }
}
