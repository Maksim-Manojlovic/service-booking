package com.maksim.servicebookingapi.api.slots.dto;

import java.time.LocalTime;

public record TimeSlotResponse(
        LocalTime start,
        LocalTime end
) {}
