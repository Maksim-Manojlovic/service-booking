package com.maksim.servicebookingapi.api.service.dto;

import java.math.BigDecimal;

public record ServiceResponse(
        Long id,
        Long providerId,
        String name,
        Integer durationMinutes,
        BigDecimal price
) {}
