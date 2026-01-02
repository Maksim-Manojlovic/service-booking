package com.maksim.servicebookingapi.api.booking.dto;

import com.maksim.servicebookingapi.persistence.entity.BookingStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookingResponse(
        Long id,
        Long providerId,
        Long serviceId,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        BookingStatus status,
        String customerName,
        String customerEmail
) {}
