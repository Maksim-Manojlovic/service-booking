package com.maksim.servicebookingapi.api.availability;

import com.maksim.servicebookingapi.api.availability.dto.AvailabilityResponse;
import com.maksim.servicebookingapi.api.availability.dto.CreateAvailabilityRequest;
import com.maksim.servicebookingapi.service.availability.AvailabilityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/providers/{providerId}/availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AvailabilityResponse create(@PathVariable Long providerId,
                                       @Valid @RequestBody CreateAvailabilityRequest req) {
        return availabilityService.create(providerId, req);
    }

    @GetMapping
    public List<AvailabilityResponse> list(@PathVariable Long providerId) {
        return availabilityService.list(providerId);
    }
}
