package com.maksim.servicebookingapi.service.slots;

import com.maksim.servicebookingapi.api.slots.dto.TimeSlotResponse;
import com.maksim.servicebookingapi.service.slots.FreeSlotsService;
import com.maksim.servicebookingapi.service.slots.SlotsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/providers/{providerId}/services/{serviceId}/slots")
public class SlotsController {

    private final SlotsService slotsService;
    private final FreeSlotsService freeSlotsService;

    public SlotsController(SlotsService slotsService, FreeSlotsService freeSlotsService) {
        this.slotsService = slotsService;
        this.freeSlotsService = freeSlotsService;
    }

    @GetMapping
    public List<TimeSlotResponse> getSlots(
            @PathVariable Long providerId,
            @PathVariable Long serviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return slotsService.getSlots(providerId, serviceId, date);
    }

    @GetMapping("/free-slots")
    public List<TimeSlotResponse> getFreeSlots(
            @PathVariable Long providerId,
            @PathVariable Long serviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return freeSlotsService.getFreeSlots(providerId, serviceId, date);
    }
}

