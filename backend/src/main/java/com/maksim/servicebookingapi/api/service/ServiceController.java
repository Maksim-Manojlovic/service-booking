package com.maksim.servicebookingapi.api.service;

import com.maksim.servicebookingapi.api.service.dto.CreateServiceRequest;
import com.maksim.servicebookingapi.api.service.dto.ServiceResponse;
import com.maksim.servicebookingapi.service.service.ServiceCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/providers/{providerId}/services")
public class ServiceController {

    private final ServiceCatalogService serviceCatalogService;

    public ServiceController(ServiceCatalogService serviceCatalogService) {
        this.serviceCatalogService = serviceCatalogService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceResponse create(
            @PathVariable Long providerId,
            @Valid @RequestBody CreateServiceRequest req
    ) {
        return serviceCatalogService.createForProvider(providerId, req);
    }

    @GetMapping
    public List<ServiceResponse> list(@PathVariable Long providerId) {
        return serviceCatalogService.listForProvider(providerId);
    }
}
