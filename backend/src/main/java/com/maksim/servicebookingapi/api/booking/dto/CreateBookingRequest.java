package com.maksim.servicebookingapi.api.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateBookingRequest(
        @NotNull Long providerId,
        @NotNull Long serviceId,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @NotBlank String customerName,
        String customerEmail
) {}
