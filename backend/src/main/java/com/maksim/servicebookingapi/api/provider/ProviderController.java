package com.maksim.servicebookingapi.api.provider;

import com.maksim.servicebookingapi.api.provider.dto.CreateProviderRequest;
import com.maksim.servicebookingapi.api.provider.dto.ProviderResponse;
import com.maksim.servicebookingapi.service.provider.ProviderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RestController
@RequestMapping("/providers")
public class ProviderController {

    private final ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProviderResponse create(@Valid @RequestBody CreateProviderRequest req) {
        return providerService.create(req);
    }

    @GetMapping("/{id}")
    public ProviderResponse getById(@PathVariable Long id) {
        return providerService.getById(id);
    }

    @GetMapping
    public List<ProviderResponse> list() {
        return providerService.list();
    }
}
